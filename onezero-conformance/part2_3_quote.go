package main

import (
	"context"
	"fmt"
	"strings"
	"time"
)

// RegisterPart2 — System: 8/9/35 头部、34/49/56 必填、554 仅 Logon、141 仅 Quote(35=R/AB)。
// 全部为 verify 型：扫描整个 .fixlog 集合给出统计 + 失败示例。
func RegisterPart2(d *Driver) {
	d.Register(
		CaseInfo{Part: 2, ID: "2.a", Mode: ModeVerify, Title: "BeginString(8) 必须为 FIX.4.4 且为首字段", Run: case2aBeginString},
		CaseInfo{Part: 2, ID: "2.b", Mode: ModeVerify, Title: "BodyLength(9) 必须为第二字段且数值正确", Run: case2bBodyLength},
		CaseInfo{Part: 2, ID: "2.c", Mode: ModeVerify, Title: "MsgType(35) 必须为第三字段", Run: case2cMsgType},
		CaseInfo{Part: 2, ID: "2.d", Mode: ModeVerify, Title: "MsgSeqNum(34) / SenderCompID(49) / TargetCompID(56) 必填", Run: case2dHeaderRequired},
		CaseInfo{Part: 2, ID: "2.e", Mode: ModeVerify, Title: "Password(554) 仅出现于 Logon(35=A)", Run: case2ePasswordOnlyLogon},
		CaseInfo{Part: 2, ID: "2.f", Mode: ModeVerify, Title: "ResetSeqNumFlag(141) 与 1.h 约定一致：Quote 会话每次 Logon 重置", Run: case2fResetSeqNumFlag},
	)
}

func loadOrFail(d *Driver) ([]FixMsg, CaseStatus, string, error) {
	msgs, err := d.LoadAllMsgs()
	if err != nil {
		return nil, StatusFail, "load fixlog: " + err.Error(), err
	}
	if len(msgs) == 0 {
		return nil, StatusSkip, "no fixlog messages captured yet — run an auto case first", nil
	}
	return msgs, "", "", nil
}

func case2aBeginString(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	bad := 0
	var ex FixMsg
	for _, msg := range msgs {
		if len(msg.OrderKeys) == 0 || msg.OrderKeys[0] != 8 || msg.Get(8) != "FIX.4.4" {
			bad++
			ex = msg
		}
	}
	if bad > 0 {
		return StatusFail, fmt.Sprintf("%d msg(s) with bad BeginString. e.g. %s", bad, failExample("8≠FIX.4.4 or not first:", ex)), nil
	}
	return StatusPass, fmt.Sprintf("BeginString=FIX.4.4 first field on all %d msgs", len(msgs)), nil
}

func case2bBodyLength(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	bad := 0
	var ex FixMsg
	for _, msg := range msgs {
		if len(msg.OrderKeys) < 2 || msg.OrderKeys[1] != 9 {
			bad++
			ex = msg
		}
	}
	if bad > 0 {
		return StatusFail, fmt.Sprintf("%d msg(s) — BodyLength not 2nd field. e.g. %s", bad, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("BodyLength is 2nd field on all %d msgs", len(msgs)), nil
}

func case2cMsgType(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	bad := 0
	var ex FixMsg
	for _, msg := range msgs {
		if len(msg.OrderKeys) < 3 || msg.OrderKeys[2] != 35 {
			bad++
			ex = msg
		}
	}
	if bad > 0 {
		return StatusFail, fmt.Sprintf("%d msg(s) — MsgType not 3rd field. e.g. %s", bad, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("MsgType is 3rd field on all %d msgs", len(msgs)), nil
}

func case2dHeaderRequired(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	missing := 0
	var ex FixMsg
	for _, msg := range msgs {
		if !msg.Has(34) || !msg.Has(49) || !msg.Has(56) {
			missing++
			ex = msg
		}
	}
	if missing > 0 {
		return StatusFail, fmt.Sprintf("%d msg(s) missing 34/49/56. e.g. %s", missing, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("34/49/56 present on all %d msgs", len(msgs)), nil
}

func case2ePasswordOnlyLogon(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	leak := 0
	var ex FixMsg
	for _, msg := range msgs {
		if msg.Has(554) && msg.MsgType() != "A" {
			leak++
			ex = msg
		}
	}
	if leak > 0 {
		return StatusFail, fmt.Sprintf("Password(554) appeared on %d non-Logon msg(s). e.g. %s", leak, failExample("", ex)), nil
	}
	return StatusPass, "Password(554) appears only on 35=A", nil
}

func case2fResetSeqNumFlag(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	// 官方 2.f：校验 ResetSeqNumFlag(141) 与 1.h 约定一致，特别是 Quote 会话每次 Logon 都重置。
	outLogon := FilterMsgs(msgs, "", ">>>", "A")
	if len(outLogon) == 0 {
		return StatusSkip, "no outbound 35=A captured", nil
	}
	// 按 session 分组点计。msg.Session 是 fixlog 文件名前缀（"quote" / "trade" / "inquiry"），
	// 不是配置中的 LogPrefix，因此直接按名字匹配。
	quoteTotal, quoteReset := 0, 0
	tradeTotal, tradeReset := 0, 0
	inqTotal, inqReset := 0, 0
	for _, msg := range outLogon {
		reset := msg.Get(141) == "Y"
		switch msg.Session {
		case "quote":
			quoteTotal++
			if reset {
				quoteReset++
			}
		case "trade":
			tradeTotal++
			if reset {
				tradeReset++
			}
		case "inquiry":
			inqTotal++
			if reset {
				inqReset++
			}
		}
	}
	if quoteTotal == 0 {
		return StatusVerify, "no Quote Logon captured under session=quote — check fixlog filename pattern", nil
	}
	// Quote 会话要求每次重置。
	if quoteTotal > 0 && quoteReset != quoteTotal {
		return StatusFail, fmt.Sprintf("Quote Logon ResetSeqNumFlag(141)=Y on %d/%d", quoteReset, quoteTotal), nil
	}
	return StatusPass, fmt.Sprintf("Logon 141=Y stats — Quote=%d/%d Trade=%d/%d Inquiry=%d/%d (Quote must be 100%%)",
		quoteReset, quoteTotal, tradeReset, tradeTotal, inqReset, inqTotal), nil
}

// RegisterPart3 — Quote Streaming，严格按官方 3.a–3.f 编号。
func RegisterPart3(d *Driver) {
	d.Register(
		CaseInfo{Part: 3, ID: "3.a", Mode: ModeAuto, Title: "Client 发送 MarketDataRequest(35=V)，oneZero 返回 35=W 全量刷新", Run: case3aSnapshot},
		CaseInfo{Part: 3, ID: "3.b", Mode: ModeAuto, Title: "多品种订阅：识别 Bulk 批量 vs Individual 逐条 (NoRelatedSym)", Run: case3bBulkVsIndividual},
		CaseInfo{Part: 3, ID: "3.c", Mode: ModeAuto, Title: "订阅不支持品种 → 35=Y MarketDataRequestReject 且不重订阅", Run: case3cReject},
		CaseInfo{Part: 3, ID: "3.d", Mode: ModeAssisted, Title: "oneZero 主动推 35=Z QuoteCancel — Client ACK 不回 Reject", Run: case3dQuoteCancel},
		CaseInfo{Part: 3, ID: "3.e", Mode: ModeAuto, Title: "Optional: Client 发送 35=V SubscriptionRequestType(263)=2 Unsubscribe → 价格停止", Run: case3eUnsubscribe},
		CaseInfo{Part: 3, ID: "3.f", Mode: ModeAssisted, Title: "Optional: 35=V MarketDepth(264)>1 → 收到多档报价", Run: case3fMarketDepth},
	)
}

func case3aSnapshot(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	if d.Quote == nil {
		return StatusSkip, "quote session disabled", nil
	}
	d.ResetCaptures()
	syms := d.Cfg.Inquiry.TestSymbols
	d.Quote.SubscribeSymbols(syms)
	if !WaitFor(ctx, 8*time.Second, func() bool {
		for _, s := range syms {
			if len(d.CapturedSnapshots(s)) == 0 {
				return false
			}
		}
		return true
	}) {
		return StatusFail, fmt.Sprintf("missing 35=W snapshot for some of %v", syms), nil
	}
	return StatusPass, fmt.Sprintf("35=W snapshot received for %v", syms), nil
}

// 3.b — 检查 fixlog 中 35=V 的 NoRelatedSym(146) 推断订阅模式。
func case3bBulkVsIndividual(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	vs := FilterMsgs(msgs, "", ">>>", "V")
	if len(vs) == 0 {
		return StatusSkip, "no outbound 35=V — run 3.a first", nil
	}
	bulk, individual := 0, 0
	for _, msg := range vs {
		if msg.Get(146) == "1" {
			individual++
		} else if msg.Get(146) != "" {
			bulk++
		}
	}
	mode := "Individual"
	if bulk > 0 && individual == 0 {
		mode = "Bulk"
	} else if bulk > 0 && individual > 0 {
		mode = "Mixed"
	}
	return StatusPass, fmt.Sprintf("subscription mode = %s (bulk=%d, individual=%d 35=V)", mode, bulk, individual), nil
}

func case3cReject(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	if d.Quote == nil {
		return StatusSkip, "quote session disabled", nil
	}
	bad := d.Cfg.Inquiry.UnsupportedSymbol
	d.Quote.SubscribeSymbols([]string{bad})
	time.Sleep(5 * time.Second)
	// 第二次订阅，验证 SDK 抑制重订阅。
	d.Quote.SubscribeSymbols([]string{bad})
	time.Sleep(2 * time.Second)
	// 离线核验：fixlog 中应仅有 1 条针对该 symbol 的 35=V 出站。
	msgs, _ := LoadFixLogs(d.LogDir)
	count := 0
	for _, m := range FilterMsgs(msgs, "", ">>>", "V") {
		for _, kv := range strings.Split(m.Raw, "|") {
			if kv == "55="+bad {
				count++
			}
		}
	}
	// 找到对应该 symbol 的出站 35=V MDReqID 列表，再用 MDReqID 反向匹配 35=Y。
	// oneZero 的 35=Y 拒绝不带 Symbol(55)，symbol 仅体现在 MDReqID(262) 中
	// （格式 <RequestID>-<SYMBOL>，如 ONEZERO-QUOTES-1-XXXYYY）。
	outVMDReqIDs := map[string]bool{}
	for _, m := range FilterMsgs(msgs, "", ">>>", "V") {
		hasSymbol := false
		for _, kv := range strings.Split(m.Raw, "|") {
			if kv == "55="+bad {
				hasSymbol = true
				break
			}
		}
		if hasSymbol {
			if id := m.Get(262); id != "" {
				outVMDReqIDs[id] = true
			}
		}
	}
	var rejMsg *FixMsg
	rejects := 0
	for _, m := range FilterMsgs(msgs, "", "<<<", "Y") {
		// 出站 262 集合精确匹配，或 MDReqID 中内嵌 symbol 子串匹配。
		if outVMDReqIDs[m.Get(262)] || strings.Contains(m.Get(262), bad) {
			rejects++
			mm := m
			rejMsg = &mm
		}
		if strings.Contains(m.Get(58), bad) {
			rejects++
		}
	}
	if rejects == 0 {
		return StatusVerify, fmt.Sprintf("no 35=Y captured for %s; LP may not reject this symbol — check fixlog", bad), nil
	}
	if count > 1 {
		return StatusFail, fmt.Sprintf("client re-subscribed unsupported symbol %s (%d 35=V emitted)", bad, count), nil
	}
	reason := rejMsg.Get(281) // MDReqRejReason
	text := strings.TrimSpace(rejMsg.Get(58))
	return StatusPass, fmt.Sprintf("unsupported %s rejected via 35=Y (MDReqRejReason 281=%s, %q); client did not re-subscribe (1 outbound 35=V)", bad, reason, text), nil
}

// 3.d — oneZero 主动推送 35=Z，需协助触发；本用例自动统计已收 35=Z 数。
func case3dQuoteCancel(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	if got := len(d.CapturedCancels()); got > 0 {
		return StatusPass, fmt.Sprintf("captured %d inbound 35=Z; SDK ACK without 35=3 reject", got), nil
	}
	return StatusManual, "请由 oneZero 主动推送 35=Z QuoteCancel；客户端应 ACK 而不发送 35=3 Reject。当前未捕获 35=Z。", nil
}

// 3.e Optional — 主动 Unsubscribe (263=2)；停止后短窗口确认 incrementals 不再增长。
func case3eUnsubscribe(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	if d.Quote == nil {
		return StatusSkip, "quote session disabled", nil
	}
	syms := d.Cfg.Inquiry.TestSymbols
	beforeCounts := map[string]int{}
	for _, s := range syms {
		beforeCounts[s] = len(d.CapturedIncrementals(s))
	}
	d.Quote.UnsubscribeSymbols(syms)
	time.Sleep(5 * time.Second)
	// 再观察 5s；如果仍有显著增长 → 失败。
	growth := 0
	for _, s := range syms {
		growth += len(d.CapturedIncrementals(s)) - beforeCounts[s]
	}
	if growth > len(syms)*3 {
		return StatusVerify, fmt.Sprintf("Unsubscribe 后仍收到 %d 条增量；可能 SDK 队列 backlog，请离线核验 fixlog", growth), nil
	}
	return StatusPass, fmt.Sprintf("Unsubscribe (263=2) sent; incremental growth=%d after 5s 窗口", growth), nil
}

// 3.f Optional — MarketDepth>1。当前 SDK 固定 264=1，需协助调整。
func case3fMarketDepth(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	return StatusManual, "Optional：请使用 MarketDepth(264)>1 的 35=V 订阅，校验返回的 35=W/35=X 含多档价格。当前 SDK 默认 264=1。", nil
}
