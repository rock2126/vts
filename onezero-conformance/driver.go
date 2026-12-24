package main

import (
	"context"
	"fmt"
	"os"
	"path/filepath"
	"sort"
	"strings"
	"sync"
	"time"

	"decode/utils/onezero"
)

// CaseStatus 用例执行状态。
type CaseStatus string

const (
	StatusPass   CaseStatus = "PASS"
	StatusFail   CaseStatus = "FAIL"
	StatusSkip   CaseStatus = "SKIP"
	StatusManual CaseStatus = "MANUAL" // 人工辅助（需在线方协助触发）
	StatusVerify CaseStatus = "VERIFY" // 系统校验型（如限流、断连），仅产出证据
)

// CaseMode 表示用例的执行类型。
type CaseMode string

const (
	ModeAuto     CaseMode = "auto"     // 客户端自动执行
	ModeAssisted CaseMode = "assisted" // 需要 oneZero 协助（人工 / Helpdesk）
	ModeVerify   CaseMode = "verify"   // 系统行为验证（仅观察）
)

// CaseInfo 用例元数据。
type CaseInfo struct {
	Part  int
	ID    string // 如 "1.a"
	Title string
	Mode  CaseMode
	Run   func(ctx context.Context, d *Driver) (CaseStatus, string, error)
}

// CaseResult 单个用例运行结果。
type CaseResult struct {
	Info     CaseInfo
	Status   CaseStatus
	Message  string
	Duration time.Duration
	StartAt  time.Time
	Err      error
}

// Driver 编排所有 FIX 会话与用例。
type Driver struct {
	Cfg    *Config
	Quote  *onezero.QuoteClient
	Trade  *onezero.TradeClient
	Inq    *onezero.InquiryClient
	LogDir string

	cases      []CaseInfo
	results    []CaseResult
	rawWriters map[string]*FixLogWriter

	// 事件捕获
	mu            sync.Mutex
	snapshots     map[string][]onezero.MarketDataSnapshot
	incrementals  map[string][]onezero.MarketDataIncremental
	cancels       []onezero.QuoteCancelMsg
	execReports   []onezero.ExecutionReport
	cancelRejects []onezero.OrderCancelRejectMsg
	posAcks       []onezero.PositionRequestAck
	posReports    []onezero.PositionReportMsg
	collAcks      []onezero.CollateralInquiryAck
	collReports   []onezero.CollateralReportMsg
	secStatuses   []onezero.SecurityStatusMsg
}

// NewDriver 仅初始化结构（不连接）。
func NewDriver(cfg *Config, logDir string) *Driver {
	return &Driver{
		Cfg:          cfg,
		LogDir:       logDir,
		rawWriters:   map[string]*FixLogWriter{},
		snapshots:    map[string][]onezero.MarketDataSnapshot{},
		incrementals: map[string][]onezero.MarketDataIncremental{},
	}
}

// Register 注册一组用例。
func (d *Driver) Register(cases ...CaseInfo) {
	d.cases = append(d.cases, cases...)
}

// SortedCases 返回按 (Part, ID) 排序后的用例。
func (d *Driver) SortedCases() []CaseInfo {
	out := make([]CaseInfo, len(d.cases))
	copy(out, d.cases)
	sort.SliceStable(out, func(i, j int) bool {
		if out[i].Part != out[j].Part {
			return out[i].Part < out[j].Part
		}
		return out[i].ID < out[j].ID
	})
	return out
}

// Connect 建立按需启用的会话。
func (d *Driver) Connect(ctx context.Context) error {
	if d.Cfg.QuoteSession.Enabled {
		hook, err := d.openHook("quote")
		if err != nil {
			return err
		}
		qc, err := onezero.NewQuoteClient(onezero.QuoteClientConfig{
			Host:                d.Cfg.QuoteSession.Host,
			Port:                d.Cfg.QuoteSession.Port,
			SenderCompID:        d.Cfg.QuoteSession.SenderCompID,
			TargetCompID:        d.Cfg.QuoteSession.TargetCompID,
			SenderSubID:         d.Cfg.QuoteSession.SenderSubID,
			OnBehalfOfCompID:    d.Cfg.QuoteSession.OnBehalfOfCompID,
			Username:            d.Cfg.QuoteSession.Username,
			Password:            d.Cfg.QuoteSession.Password,
			HeartBeatInt:        d.Cfg.QuoteSession.HeartBeatInt,
			ReconnectWait:       d.Cfg.QuoteSession.ReconnectWait,
			UseTLS:              d.Cfg.QuoteSession.UseTLS,
			InsecureSkipVerify:  d.Cfg.QuoteSession.InsecureSkipVerify,
			TLSServerName:       d.Cfg.QuoteSession.TLSServerName,
			LogPrefix:           firstNonEmpty(d.Cfg.QuoteSession.LogPrefix, "[Conf-Quote]"),
			ResetSeqNumOnLogon:  d.Cfg.QuoteSession.ResetSeqNumOnLogon,
			AutoAckServerLogout: derefBool(d.Cfg.QuoteSession.AutoAckServerLogout),
			RequestID:           fmt.Sprintf("OZ-Q-%d", time.Now().Unix()),
			RawMessageHook:      hook.Hook,
			OnSnapshot:          d.onSnapshot,
			OnIncremental:       d.onIncremental,
			OnQuoteCancel:       d.onQuoteCancel,
		})
		if err != nil {
			return fmt.Errorf("init quote client: %w", err)
		}
		d.Quote = qc
		qc.Start(ctx)
	}

	if d.Cfg.TradeSession.Enabled {
		hook, err := d.openHook("trade")
		if err != nil {
			return err
		}
		tc, err := onezero.NewTradeClient(onezero.TradeClientConfig{
			Host:                d.Cfg.TradeSession.Host,
			Port:                d.Cfg.TradeSession.Port,
			SenderCompID:        d.Cfg.TradeSession.SenderCompID,
			TargetCompID:        d.Cfg.TradeSession.TargetCompID,
			SenderSubID:         d.Cfg.TradeSession.SenderSubID,
			OnBehalfOfCompID:    d.Cfg.TradeSession.OnBehalfOfCompID,
			Username:            d.Cfg.TradeSession.Username,
			Password:            d.Cfg.TradeSession.Password,
			HeartBeatInt:        d.Cfg.TradeSession.HeartBeatInt,
			ReconnectWait:       d.Cfg.TradeSession.ReconnectWait,
			UseTLS:              d.Cfg.TradeSession.UseTLS,
			InsecureSkipVerify:  d.Cfg.TradeSession.InsecureSkipVerify,
			TLSServerName:       d.Cfg.TradeSession.TLSServerName,
			LogPrefix:           firstNonEmpty(d.Cfg.TradeSession.LogPrefix, "[Conf-Trade]"),
			Account:             d.Cfg.Trading.Account,
			ResetSeqNumOnLogon:  d.Cfg.TradeSession.ResetSeqNumOnLogon,
			AutoAckServerLogout: derefBool(d.Cfg.TradeSession.AutoAckServerLogout),
			RawMessageHook:      hook.Hook,
			OnExecutionReport:   d.onExecutionReport,
			OnOrderCancelReject: d.onOrderCancelReject,
		})
		if err != nil {
			return fmt.Errorf("init trade client: %w", err)
		}
		d.Trade = tc
		tc.Start(ctx)
	}

	if d.Cfg.InquirySession.Enabled {
		hook, err := d.openHook("inquiry")
		if err != nil {
			return err
		}
		ic, err := onezero.NewInquiryClient(onezero.InquiryClientConfig{
			Host:                   d.Cfg.InquirySession.Host,
			Port:                   d.Cfg.InquirySession.Port,
			SenderCompID:           d.Cfg.InquirySession.SenderCompID,
			TargetCompID:           d.Cfg.InquirySession.TargetCompID,
			SenderSubID:            d.Cfg.InquirySession.SenderSubID,
			OnBehalfOfCompID:       d.Cfg.InquirySession.OnBehalfOfCompID,
			Username:               d.Cfg.InquirySession.Username,
			Password:               d.Cfg.InquirySession.Password,
			HeartBeatInt:           d.Cfg.InquirySession.HeartBeatInt,
			ReconnectWait:          d.Cfg.InquirySession.ReconnectWait,
			UseTLS:                 d.Cfg.InquirySession.UseTLS,
			InsecureSkipVerify:     d.Cfg.InquirySession.InsecureSkipVerify,
			TLSServerName:          d.Cfg.InquirySession.TLSServerName,
			LogPrefix:              firstNonEmpty(d.Cfg.InquirySession.LogPrefix, "[Conf-Inquiry]"),
			ResetSeqNumOnLogon:     d.Cfg.InquirySession.ResetSeqNumOnLogon,
			AutoAckServerLogout:    derefBool(d.Cfg.InquirySession.AutoAckServerLogout),
			RawMessageHook:         hook.Hook,
			OnSecurityStatus:       d.onSecurityStatus,
			OnPositionRequestAck:   d.onPositionRequestAck,
			OnPositionReport:       d.onPositionReport,
			OnCollateralInquiryAck: d.onCollateralInquiryAck,
			OnCollateralReport:     d.onCollateralReport,
		})
		if err != nil {
			return fmt.Errorf("init inquiry client: %w", err)
		}
		d.Inq = ic
		ic.Start(ctx)
	}

	// 等待主要会话登录成功（最多 60s — 包含隧道转发 + TLS 握手 + Logon ACK）
	deadline := time.Now().Add(60 * time.Second)
	for time.Now().Before(deadline) {
		ok := true
		if d.Quote != nil && !d.Quote.IsConnected() {
			ok = false
		}
		if d.Trade != nil && !d.Trade.IsConnected() {
			ok = false
		}
		if d.Inq != nil && !d.Inq.IsConnected() {
			ok = false
		}
		if ok {
			return nil
		}
		time.Sleep(200 * time.Millisecond)
	}
	return fmt.Errorf("session(s) failed to log in within 60s")
}

// Close 仅关闭日志写入器；FIX 会话由调用方通过 context cancel 终止。
func (d *Driver) Close() {
	for _, w := range d.rawWriters {
		w.Close()
	}
}

// LogoutPrimary 对一个已连接的会话主动发送 Logout(35=5) 并等待对端 ACK。
// 优先选择行情(quote)会话，以尽量保留交易会话供后续人工联调；其次 trade，再次 inquiry。
// 返回所操作会话的日志前缀名（"quote"/"trade"/"inquiry"，与 fixlog 文件名前缀一致）与是否已发出 Logout。
func (d *Driver) LogoutPrimary(timeout time.Duration) (string, bool) {
	switch {
	case d.Quote != nil && d.Quote.IsConnected():
		return "quote", d.Quote.Logout(timeout)
	case d.Trade != nil && d.Trade.IsConnected():
		return "trade", d.Trade.Logout(timeout)
	case d.Inq != nil && d.Inq.IsConnected():
		return "inquiry", d.Inq.Logout(timeout)
	default:
		return "", false
	}
}

// invalidPasswordProbe 是 Part 1.g 用的伪造密码——刻意不等于任何真实凭据，
// 且为固定常量以免在 fixlog 中泄露真实密码片段。
const invalidPasswordProbe = "WRONG-PASSWORD-CONFORMANCE-1G"

// ProbeInvalidLogon 以错误密码发起一次性 Logon(35=A)，捕获 oneZero 的拒绝响应。
// 复用某个已启用会话的连接参数（优先 quote），但使用伪造密码、强制 141=Y、单次尝试不重连，
// 并将报文写入独立的 "invalidpw" fixlog 以便校验与留证。
// 返回所用 fixlog session 名（"invalidpw"）；wait 为单次尝试的最长等待窗口。
func (d *Driver) ProbeInvalidLogon(ctx context.Context, wait time.Duration) (string, error) {
	var tmpl *SessionCfg
	switch {
	case d.Cfg.QuoteSession.Enabled:
		tmpl = &d.Cfg.QuoteSession
	case d.Cfg.TradeSession.Enabled:
		tmpl = &d.Cfg.TradeSession
	case d.Cfg.InquirySession.Enabled:
		tmpl = &d.Cfg.InquirySession
	default:
		return "", fmt.Errorf("no enabled session to probe invalid logon")
	}

	hook, err := d.openHook("invalidpw")
	if err != nil {
		return "", err
	}

	resetTrue := true
	sess, err := onezero.NewSession(onezero.SessionConfig{
		Host:               tmpl.Host,
		Port:               tmpl.Port,
		SenderCompID:       tmpl.SenderCompID,
		TargetCompID:       tmpl.TargetCompID,
		SenderSubID:        tmpl.SenderSubID,
		OnBehalfOfCompID:   tmpl.OnBehalfOfCompID,
		Username:           tmpl.Username,
		Password:           invalidPasswordProbe,
		HeartBeatInt:       tmpl.HeartBeatInt,
		ReconnectWait:      tmpl.ReconnectWait,
		UseTLS:             tmpl.UseTLS,
		InsecureSkipVerify: tmpl.InsecureSkipVerify,
		TLSServerName:      tmpl.TLSServerName,
		LogPrefix:          "[Conf-InvalidPW]",
		ResetSeqNumOnLogon: &resetTrue, // 强制 141=Y，避免污染 1.h 的全局 141 断言
		SingleAttempt:      true,       // 单次尝试，失败不重连
		RawMessageHook:     hook.Hook,
	}, nil)
	if err != nil {
		return "", err
	}

	pctx, pcancel := context.WithTimeout(ctx, wait)
	defer pcancel()

	done := make(chan struct{})
	go func() {
		sess.Start(pctx) // SingleAttempt：单次连接结束即返回
		close(done)
	}()
	select {
	case <-done:
	case <-time.After(wait):
		// 服务端异常地保持连接：放弃等待（goroutine 随进程退出回收）。
	}
	return "invalidpw", nil
}

// Run 执行筛选后的用例集合。
func (d *Driver) Run(ctx context.Context, partFilter int, caseFilter string, modeFilter string) {
	// 在 (Part, ID) 排序基础上，把"拆除型"用例（如 1.e 主动 Logout）稳定地移到末尾，
	// 确保整体跑批时它们在同会话其余用例之后执行。
	ordered := d.SortedCases()
	sort.SliceStable(ordered, func(i, j int) bool {
		return !isTeardownCase(ordered[i].ID) && isTeardownCase(ordered[j].ID)
	})

	for _, c := range ordered {
		if partFilter > 0 && c.Part != partFilter {
			continue
		}
		if caseFilter != "" && c.ID != caseFilter {
			continue
		}
		if modeFilter != "all" && string(c.Mode) != modeFilter {
			continue
		}

		startedAt := time.Now()
		fmt.Printf("\n========== [%s] %s (%s) ==========\n", c.ID, c.Title, c.Mode)
		var (
			status CaseStatus
			msg    string
			err    error
		)
		func() {
			defer func() {
				if r := recover(); r != nil {
					status = StatusFail
					err = fmt.Errorf("panic: %v", r)
				}
			}()
			status, msg, err = c.Run(ctx, d)
		}()
		dur := time.Since(startedAt)

		d.results = append(d.results, CaseResult{
			Info:     c,
			Status:   status,
			Message:  msg,
			Duration: dur,
			StartAt:  startedAt,
			Err:      err,
		})

		if err != nil {
			fmt.Printf("[%s] %s (%v) — %v\n", c.ID, status, dur.Round(time.Millisecond), err)
		} else {
			fmt.Printf("[%s] %s (%v) — %s\n", c.ID, status, dur.Round(time.Millisecond), msg)
		}
	}
}

// Results 返回所有结果（按记录顺序）。
func (d *Driver) Results() []CaseResult { return d.results }

// ─── Hook & Event Capture ─────────────────────────────────────────────

func (d *Driver) openHook(name string) (*FixLogWriter, error) {
	if d.rawWriters[name] != nil {
		return d.rawWriters[name], nil
	}
	if err := os.MkdirAll(d.LogDir, 0o755); err != nil {
		return nil, err
	}
	fp := filepath.Join(d.LogDir, fmt.Sprintf("%s-%s.fixlog", name, time.Now().Format("150405")))
	w, err := NewFixLogWriter(fp)
	if err != nil {
		return nil, err
	}
	d.rawWriters[name] = w
	return w, nil
}

func (d *Driver) onSnapshot(m *onezero.MarketDataSnapshot) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.snapshots[m.Symbol] = append(d.snapshots[m.Symbol], *m)
}

func (d *Driver) onIncremental(m *onezero.MarketDataIncremental) {
	d.mu.Lock()
	defer d.mu.Unlock()
	for _, e := range m.Entries {
		d.incrementals[e.Symbol] = append(d.incrementals[e.Symbol], *m)
	}
}

func (d *Driver) onQuoteCancel(m *onezero.QuoteCancelMsg) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.cancels = append(d.cancels, *m)
}

func (d *Driver) onExecutionReport(m *onezero.ExecutionReport) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.execReports = append(d.execReports, *m)
}

func (d *Driver) onOrderCancelReject(m *onezero.OrderCancelRejectMsg) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.cancelRejects = append(d.cancelRejects, *m)
}

func (d *Driver) onPositionRequestAck(m *onezero.PositionRequestAck) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.posAcks = append(d.posAcks, *m)
}

func (d *Driver) onPositionReport(m *onezero.PositionReportMsg) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.posReports = append(d.posReports, *m)
}

func (d *Driver) onCollateralInquiryAck(m *onezero.CollateralInquiryAck) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.collAcks = append(d.collAcks, *m)
}

func (d *Driver) onCollateralReport(m *onezero.CollateralReportMsg) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.collReports = append(d.collReports, *m)
}

func (d *Driver) onSecurityStatus(m *onezero.SecurityStatusMsg) {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.secStatuses = append(d.secStatuses, *m)
}

// ResetCaptures 在用例开始前清空全局事件缓冲，避免跨用例污染。
func (d *Driver) ResetCaptures() {
	d.mu.Lock()
	defer d.mu.Unlock()
	d.snapshots = map[string][]onezero.MarketDataSnapshot{}
	d.incrementals = map[string][]onezero.MarketDataIncremental{}
	d.cancels = nil
	d.execReports = nil
	d.cancelRejects = nil
	d.posAcks = nil
	d.posReports = nil
	d.collAcks = nil
	d.collReports = nil
	d.secStatuses = nil
}

// CapturedSnapshots / Incrementals / etc. 提供线程安全只读访问。
func (d *Driver) CapturedSnapshots(symbol string) []onezero.MarketDataSnapshot {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.MarketDataSnapshot(nil), d.snapshots[strings.ToUpper(symbol)]...)
}

func (d *Driver) CapturedIncrementals(symbol string) []onezero.MarketDataIncremental {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.MarketDataIncremental(nil), d.incrementals[strings.ToUpper(symbol)]...)
}

func (d *Driver) CapturedCancels() []onezero.QuoteCancelMsg {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.QuoteCancelMsg(nil), d.cancels...)
}

func (d *Driver) CapturedExecutions() []onezero.ExecutionReport {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.ExecutionReport(nil), d.execReports...)
}

func (d *Driver) CapturedCancelRejects() []onezero.OrderCancelRejectMsg {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.OrderCancelRejectMsg(nil), d.cancelRejects...)
}

func (d *Driver) CapturedPosAcks() []onezero.PositionRequestAck {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.PositionRequestAck(nil), d.posAcks...)
}

func (d *Driver) CapturedPosReports() []onezero.PositionReportMsg {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.PositionReportMsg(nil), d.posReports...)
}

func (d *Driver) CapturedCollAcks() []onezero.CollateralInquiryAck {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.CollateralInquiryAck(nil), d.collAcks...)
}

func (d *Driver) CapturedCollReports() []onezero.CollateralReportMsg {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.CollateralReportMsg(nil), d.collReports...)
}

func (d *Driver) CapturedSecurityStatus() []onezero.SecurityStatusMsg {
	d.mu.Lock()
	defer d.mu.Unlock()
	return append([]onezero.SecurityStatusMsg(nil), d.secStatuses...)
}

// ensureQuote 确保至少有一条 symbol 的快照；若没有则发起订阅并等待最多 8s。
// 适用于单独运行 Part 5 等跳过 Part 3 的场景。
func (d *Driver) ensureQuote(ctx context.Context, symbol string) bool {
	if len(d.CapturedSnapshots(symbol)) > 0 {
		return true
	}
	if d.Quote == nil {
		return false
	}
	d.Quote.SubscribeSymbols([]string{symbol})
	return WaitFor(ctx, 8*time.Second, func() bool {
		return len(d.CapturedSnapshots(symbol)) > 0
	})
}

// WaitFor 在 timeout 内每 100ms 轮询 cond，命中返回 true。
func WaitFor(ctx context.Context, timeout time.Duration, cond func() bool) bool {
	deadline := time.Now().Add(timeout)
	for time.Now().Before(deadline) {
		if ctx.Err() != nil {
			return false
		}
		if cond() {
			return true
		}
		time.Sleep(100 * time.Millisecond)
	}
	return cond()
}

func firstNonEmpty(vals ...string) string {
	for _, v := range vals {
		if v != "" {
			return v
		}
	}
	return ""
}

// derefBool 解引用 *bool，nil 视为 false。
func derefBool(p *bool) bool { return p != nil && *p }

// teardownCaseIDs 标记会主动断开会话的"拆除型"用例。
// 这些用例在整体跑批时必须排在同会话其余用例之后执行，否则会拖垮后续用例。
var teardownCaseIDs = map[string]bool{
	"1.e": true, // Client 主动 Logout，会断开行情会话
}

func isTeardownCase(id string) bool { return teardownCaseIDs[id] }
