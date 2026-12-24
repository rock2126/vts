package main

import (
	"context"
	"fmt"
	"strings"
	"time"
)

// RegisterPart1 — Connectivity & Authentication，严格按官方 1.a–1.i 编号。
func RegisterPart1(d *Driver) {
	d.Register(
		CaseInfo{Part: 1, ID: "1.a", Mode: ModeAuto, Title: "Client 打开到 oneZero FIX Server 的 Socket 连接", Run: case1aSocket},
		CaseInfo{Part: 1, ID: "1.b", Mode: ModeAuto, Title: "Client 发送 Logon (35=A)", Run: case1bClientLogon},
		CaseInfo{Part: 1, ID: "1.c", Mode: ModeAuto, Title: "oneZero 返回 Logon Response (35=A)", Run: case1cServerLogon},
		CaseInfo{Part: 1, ID: "1.d", Mode: ModeAuto, Title: "Client/oneZero 周期交换 Heartbeat (35=0)", Run: case1dHeartbeat},
		CaseInfo{Part: 1, ID: "1.e", Mode: ModeVerify, Title: "Client 发送 Logout (35=5)，oneZero ACK Logout (35=5)", Run: case1eClientLogout},
		CaseInfo{Part: 1, ID: "1.f", Mode: ModeAssisted, Title: "oneZero 发送 Logout (35=5)，Client ACK Logout (35=5)", Run: case1fServerLogout},
		CaseInfo{Part: 1, ID: "1.g", Mode: ModeAuto, Title: "Client 用错误密码 (554) Logon → oneZero 返回 Reject", Run: case1gInvalidPassword},
		CaseInfo{Part: 1, ID: "1.h", Mode: ModeVerify, Title: "Trade/Quote 双方 ResetSeqNumFlag (141)=Y 行为约定", Run: case1hResetSeq},
		CaseInfo{Part: 1, ID: "1.i", Mode: ModeAssisted, Title: "Optional: ResendRequest (35=2) — 双方修改 SeqNum 触发重发", Run: case1iResend},
	)
}

// 1.a Socket：Driver.Connect 已建立 TCP+TLS 连接；这里仅断言会话存在。
func case1aSocket(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	if d.Quote == nil && d.Trade == nil && d.Inq == nil {
		return StatusSkip, "no session enabled", nil
	}
	return StatusPass, "TCP/TLS socket established for all enabled sessions", nil
}

// 1.b Client Logon：Driver.Connect 内部已发送 35=A；fixlog 中可见 ">>> 35=A"。
func case1bClientLogon(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	out := FilterMsgs(msgs, "", ">>>", "A")
	if len(out) == 0 {
		return StatusFail, "no outbound 35=A captured in fixlog", nil
	}
	return StatusPass, fmt.Sprintf("captured %d outbound 35=A Logon", len(out)), nil
}

// 1.c oneZero Logon Response：fixlog 中可见 "<<< 35=A"。
func case1cServerLogon(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	in := FilterMsgs(msgs, "", "<<<", "A")
	if len(in) == 0 {
		return StatusFail, "no inbound 35=A Logon Response captured", nil
	}
	connected := (d.Quote == nil || d.Quote.IsConnected()) &&
		(d.Trade == nil || d.Trade.IsConnected()) &&
		(d.Inq == nil || d.Inq.IsConnected())
	if !connected {
		return StatusFail, "received Logon but session not in connected state", nil
	}
	return StatusPass, fmt.Sprintf("captured %d inbound 35=A; sessions connected", len(in)), nil
}

// 1.d Heartbeat：等待短窗口确认双向心跳保持。
func case1dHeartbeat(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	wait := 10 * time.Second
	select {
	case <-time.After(wait):
	case <-ctx.Done():
		return StatusSkip, "ctx canceled", nil
	}
	stillUp := (d.Quote == nil || d.Quote.IsConnected()) &&
		(d.Trade == nil || d.Trade.IsConnected()) &&
		(d.Inq == nil || d.Inq.IsConnected())
	if !stillUp {
		return StatusFail, "session dropped during heartbeat window", nil
	}
	msgs, _ := LoadFixLogs(d.LogDir)
	hbOut := len(FilterMsgs(msgs, "", ">>>", "0"))
	hbIn := len(FilterMsgs(msgs, "", "<<<", "0"))
	return StatusPass, fmt.Sprintf("session held %s; fixlog: 35=0 out=%d in=%d", wait, hbOut, hbIn), nil
}

// 1.e Client Logout：主动在所选会话上发送 35=5，等待 oneZero 回 ACK 35=5，再扫 fixlog 出结果。
// 注意：本用例会主动断开所操作的会话（默认行情会话）；整体跑批时应安排在该会话其余用例之后。
func case1eClientLogout(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	sess, sent := d.LogoutPrimary(5 * time.Second)
	if !sent {
		return StatusSkip, "no connected session available to initiate Logout", nil
	}
	// 给 RawMessageHook 落盘（含对端 ACK）留出时间。
	time.Sleep(300 * time.Millisecond)

	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	out := FilterMsgs(msgs, sess, ">>>", "5")
	in := FilterMsgs(msgs, sess, "<<<", "5")
	if len(out) == 0 {
		return StatusFail, fmt.Sprintf("[%s] Logout 已发起但 fixlog 未捕获 >>>35=5", sess), nil
	}
	if len(in) == 0 {
		return StatusVerify, fmt.Sprintf("[%s] 已发出 >>>35=5 (x%d)，但窗口内未观察到 <<<35=5 ACK", sess, len(out)), nil
	}
	return StatusPass, fmt.Sprintf("[%s] Client Logout 成功：>>>35=5 x%d，oneZero ACK <<<35=5 x%d", sess, len(out), len(in)), nil
}

// 1.f Server Logout：需 oneZero 协助触发；客户端已开启 AutoAckServerLogout，会自动回 ACK。
func case1fServerLogout(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	return StatusManual, "请由 oneZero 主动发送 35=5 Logout；客户端已启用 AutoAckServerLogout，会自动回 ACK 后断开（fixlog 末尾出现 <<<35=5 紧跟 >>>35=5）。触发后重跑 -mode verify 可据 fixlog 核验。", nil
}

// 1.g Invalid Password：用独立的一次性连接发送错误密码 Logon(35=A)，
// 期望 oneZero 拒绝（35=3 Reject 或 35=5 Logout）且不接受登录，再扫 fixlog 出结果。
// 该探测连接与主会话隔离，不影响正在使用真实密码的 quote/trade 会话。
func case1gInvalidPassword(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	sess, err := d.ProbeInvalidLogon(ctx, 8*time.Second)
	if err != nil {
		return StatusSkip, "invalid-password probe setup failed: " + err.Error(), err
	}
	// 给 RawMessageHook 落盘（含服务端拒绝报文）留出时间。
	time.Sleep(300 * time.Millisecond)

	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	out := FilterMsgs(msgs, sess, ">>>", "A")
	if len(out) == 0 {
		return StatusFail, "[invalidpw] 未捕获 >>>35=A（错误密码 Logon 未发出）", nil
	}
	if accepted := FilterMsgs(msgs, sess, "<<<", "A"); len(accepted) > 0 {
		return StatusFail, "[invalidpw] 异常：错误密码竟被接受（收到 <<<35=A Logon Response）", nil
	}

	rej := FilterMsgs(msgs, sess, "<<<", "3") // 会话级 Reject(35=3)
	lo := FilterMsgs(msgs, sess, "<<<", "5")  // Logout(35=5)
	if len(rej) == 0 && len(lo) == 0 {
		return StatusVerify, "[invalidpw] 已发出错误密码 Logon 且未被接受，但窗口内未捕获 35=3/35=5 拒绝报文（疑似服务端直接断开 TCP，请人工确认）", nil
	}

	var reason string
	if len(rej) > 0 {
		reason = "Reject(35=3): " + rej[len(rej)-1].Get(58)
	}
	if len(lo) > 0 {
		reason = strings.TrimSpace(reason + " Logout(35=5): " + lo[len(lo)-1].Get(58))
	}
	return StatusPass, fmt.Sprintf("[invalidpw] 错误密码 Logon 被拒绝（未登录成功）：%s", reason), nil
}

// 1.h ResetSeqNum：Quote 会话每次 Logon 携带 141=Y（重置序号）；Trade 会话省略 141。
func case1hResetSeq(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	// Quote session: every Logon must carry 141=Y (ResetSeqNumFlag=Yes).
	// Trade session: conventionally omits 141 (sequence persisted across sessions).
	quoteLogons := FilterMsgs(msgs, "quote", ">>>", "A")
	if len(quoteLogons) == 0 {
		return StatusSkip, "no outbound 35=A from Quote session captured", nil
	}
	bad := 0
	var ex FixMsg
	for _, msg := range quoteLogons {
		if msg.Get(141) != "Y" {
			bad++
			ex = msg
		}
	}
	if bad > 0 {
		return StatusFail, fmt.Sprintf("%d Quote Logon(s) missing 141=Y. e.g. %s", bad, failExample("", ex)), nil
	}
	tradeLogons := FilterMsgs(msgs, "trade", ">>>", "A")
	return StatusPass, fmt.Sprintf("Quote Logon 141=Y: %d/%d (100%%) | Trade Logon (141 omitted): %d",
		len(quoteLogons), len(quoteLogons), len(tradeLogons)), nil
}

// 1.i Optional ResendRequest：需 oneZero 协助制造序列号缺口。
func case1iResend(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	return StatusManual, "Optional：请由 oneZero 协助修改任一侧 SeqNum 触发 35=2 ResendRequest；客户端应回 35=4 SequenceReset GapFill", nil
}
