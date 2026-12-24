package main

import (
	"context"
	"fmt"
	"strconv"
	"time"
)

// RegisterPart7 — Corporate Action / CFD Dividend (35=f)。
func RegisterPart7(d *Driver) {
	d.Register(
		CaseInfo{Part: 7, ID: "7.a", Mode: ModeAssisted, Title: "被动接收 35=f CFD Dividend / Split", Run: case7aPassive},
		CaseInfo{Part: 7, ID: "7.b", Mode: ModeAuto, Title: "校验已收到 35=f 的字段完整性 (Symbol / CorporateAction)", Run: case7bValidate},
	)
}

func case7aPassive(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	if d.Inq == nil {
		return StatusSkip, "inquiry session disabled", nil
	}
	wait := 30 * time.Second
	WaitFor(ctx, wait, func() bool { return len(d.CapturedSecurityStatus()) > 0 })
	if got := len(d.CapturedSecurityStatus()); got > 0 {
		return StatusPass, fmt.Sprintf("received %d SecurityStatus(35=f) within %s", got, wait), nil
	}
	return StatusManual, "未收到 35=f；请联系 oneZero 推送一次股息/拆股测试事件", nil
}

func case7bValidate(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs := d.CapturedSecurityStatus()
	if len(msgs) == 0 {
		return StatusSkip, "no SecurityStatus received in this session", nil
	}
	// 官方 7.b：校验 short(333)/long(332)/currency(15)/CorporateAction(292)=A/symbol(55)。
	fixMsgs, _ := LoadFixLogs(d.LogDir)
	fs := FilterMsgs(fixMsgs, "", "<<<", "f")
	if len(fs) == 0 {
		return StatusVerify, fmt.Sprintf("received %d 35=f via SDK但 fixlog 未抓到；请手工核验 short(333)/long(332)/currency(15)/CA(292)=A/symbol(55)", len(msgs)), nil
	}
	required := []int{333, 332, 15, 292, 55}
	bad := 0
	var ex FixMsg
	for _, m := range fs {
		for _, t := range required {
			if !m.Has(t) {
				bad++
				ex = m
				break
			}
		}
		if m.Get(292) != "A" {
			bad++
			ex = m
		}
	}
	if bad > 0 {
		return StatusFail, fmt.Sprintf("%d 35=f missing %v or 292≠A. e.g. %s", bad, required, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("validated %d 35=f messages with %v + 292=A", len(fs), required), nil
}

// 官方 Part 8：8.a 发请求并收到 Ack+Reports；8.b Client 核验 Ack 与 Reports 数量。
// Position 与 Collateral 各一组，以 -pos / -coll 后缀区分。

func RegisterPart8(d *Driver) {
	d.Register(
		CaseInfo{Part: 8, ID: "8.a-pos", Mode: ModeAuto, Title: "[Pos] RequestForPositions(35=AN) → 35=AO Ack + N × 35=AP Reports", Run: case8aPositions},
		CaseInfo{Part: 8, ID: "8.b-pos", Mode: ModeVerify, Title: "[Pos] Client 核验收到 35=AO Ack 与所有 35=AP Reports", Run: case8bPosVerify},
		CaseInfo{Part: 8, ID: "8.a-coll", Mode: ModeAuto, Title: "[Coll] CollateralInquiry(35=BB) → 35=BG Ack + N × 35=BA Reports", Run: case8cCollateral},
		CaseInfo{Part: 8, ID: "8.b-coll", Mode: ModeVerify, Title: "[Coll] Client 核验收到 35=BG Ack 与所有 35=BA Reports", Run: case8dCollVerify},
	)
}

func case8aPositions(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	if d.Inq == nil {
		return StatusSkip, "inquiry session disabled", nil
	}
	if d.Cfg.Inquiry.MarginAccount == "" {
		return StatusSkip, "inquiry.margin_account not configured", nil
	}
	d.ResetCaptures()
	posReqID := newClOrdID("POS")
	if err := d.Inq.SendRequestForPositions(posReqID, []string{d.Cfg.Inquiry.MarginAccount}); err != nil {
		return StatusFail, "send AN error", err
	}
	if !WaitFor(ctx, 10*time.Second, func() bool {
		for _, a := range d.CapturedPosAcks() {
			if a.PosReqID == posReqID {
				return true
			}
		}
		return false
	}) {
		return StatusFail, "no AO Ack in 10s", nil
	}
	return StatusPass, fmt.Sprintf("AO acks=%d AP reports=%d", len(d.CapturedPosAcks()), len(d.CapturedPosReports())), nil
}

func case8bPosVerify(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	acks := d.CapturedPosAcks()
	reports := d.CapturedPosReports()
	if len(acks) == 0 {
		return StatusSkip, "no 35=AO captured — run 8.a-pos first", nil
	}
	totalExpected := 0
	for _, a := range acks {
		totalExpected += a.TotalNumPosReports
	}
	if totalExpected != len(reports) {
		return StatusFail, fmt.Sprintf("AO TotalNumPosReports sum=%d but received %d 35=AP", totalExpected, len(reports)), nil
	}
	return StatusPass, fmt.Sprintf("%d AO ack received; reports=%d match TotalNumPosReports sum", len(acks), len(reports)), nil
}

func case8cCollateral(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	if d.Inq == nil {
		return StatusSkip, "inquiry session disabled", nil
	}
	if d.Cfg.Inquiry.MarginAccount == "" {
		return StatusSkip, "inquiry.margin_account not configured", nil
	}
	d.ResetCaptures()
	collID := newClOrdID("COLL")
	if err := d.Inq.SendCollateralInquiry(collID, []string{d.Cfg.Inquiry.MarginAccount}); err != nil {
		return StatusFail, "send BB error", err
	}
	if !WaitFor(ctx, 10*time.Second, func() bool {
		for _, a := range d.CapturedCollAcks() {
			if a.CollInquiryID == collID {
				return true
			}
		}
		return false
	}) {
		return StatusFail, "no BG Ack in 10s", nil
	}
	return StatusPass, fmt.Sprintf("BG acks=%d BA reports=%d", len(d.CapturedCollAcks()), len(d.CapturedCollReports())), nil
}

func case8dCollVerify(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	acks := d.CapturedCollAcks()
	reports := d.CapturedCollReports()
	if len(acks) == 0 {
		return StatusSkip, "no 35=BG captured — run 8.a-coll first", nil
	}
	totalExpected := 0
	for _, a := range acks {
		totalExpected += a.TotNumReports
	}
	if totalExpected != len(reports) {
		return StatusFail, fmt.Sprintf("BG TotNumReports sum=%d but received %d 35=BA", totalExpected, len(reports)), nil
	}
	return StatusPass, fmt.Sprintf("%d BG ack received; reports=%d match TotNumReports sum", len(acks), len(reports)), nil
}

// ─── Part 9 — 字段一致性 / 计数核对 / 私有字段透传 ─────────────────────

func RegisterPart9(d *Driver) {
	d.Register(
		CaseInfo{Part: 9, ID: "9.a-pos", Mode: ModeVerify, Title: "[Pos] PosReqID(710) 在 35=AO/35=AP 中等于请求 ID", Run: case9aPosReqID},
		CaseInfo{Part: 9, ID: "9.b-pos", Mode: ModeVerify, Title: "[Pos] 35=AO TotalNumPosReports(727) 与收到的 35=AP 计数匹配", Run: case9bPosCount},
		CaseInfo{Part: 9, ID: "9.c-pos", Mode: ModeVerify, Title: "[Pos] 35=AP 包含 PosReqResult(728) / PartyID(448) / Symbol(55)", Run: case9cPosFields},
		CaseInfo{Part: 9, ID: "9.a-coll", Mode: ModeVerify, Title: "[Coll] CollInquiryID(909) 在 35=BG/35=BA 中等于请求 ID", Run: case9aCollID},
		CaseInfo{Part: 9, ID: "9.b-coll", Mode: ModeVerify, Title: "[Coll] 35=BG TotNumReports(911) 与收到的 35=BA 计数匹配", Run: case9bCollCount},
		CaseInfo{Part: 9, ID: "9.c-coll", Mode: ModeVerify, Title: "[Coll] 35=BA 包含 Currency(15) / Quantity(53) / PartyID(448) / OZ 私有字段 8880-8882", Run: case9cCollFields},
	)
}

func case9aPosReqID(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	reqIDs := map[string]bool{}
	for _, msg := range FilterMsgs(msgs, "", ">>>", "AN") {
		if id := msg.Get(710); id != "" {
			reqIDs[id] = true
		}
	}
	if len(reqIDs) == 0 {
		return StatusSkip, "no outbound 35=AN captured — run 8.a-pos first", nil
	}
	resps := append(FilterMsgs(msgs, "", "<<<", "AO"), FilterMsgs(msgs, "", "<<<", "AP")...)
	orphan := 0
	var ex FixMsg
	for _, r := range resps {
		if !reqIDs[r.Get(710)] {
			orphan++
			ex = r
		}
	}
	if orphan > 0 {
		return StatusFail, fmt.Sprintf("%d AO/AP with unknown PosReqID. e.g. %s", orphan, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("PosReqID matches across %d responses", len(resps)), nil
}

func case9bPosCount(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	acks := FilterMsgs(msgs, "", "<<<", "AO")
	reports := FilterMsgs(msgs, "", "<<<", "AP")
	if len(acks) == 0 {
		return StatusSkip, "no 35=AO captured", nil
	}
	mismatched := 0
	var ex FixMsg
	for _, a := range acks {
		want := a.Get(727)
		if want == "" {
			continue
		}
		expected, _ := strconv.Atoi(want)
		actual := 0
		for _, r := range reports {
			if r.Get(710) == a.Get(710) {
				actual++
			}
		}
		if expected != actual {
			mismatched++
			ex = a
		}
	}
	if mismatched > 0 {
		return StatusFail, fmt.Sprintf("%d AO with TotalNumPosReports mismatch. e.g. %s", mismatched, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("AO TotalNumPosReports matches AP count (%d acks / %d reports)", len(acks), len(reports)), nil
}

func case9cPosFields(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	reports := FilterMsgs(msgs, "", "<<<", "AP")
	if len(reports) == 0 {
		return StatusSkip, "no 35=AP captured", nil
	}
	required := []int{728, 448, 55}
	bad := 0
	var ex FixMsg
	for _, r := range reports {
		for _, t := range required {
			if !r.Has(t) {
				bad++
				ex = r
				break
			}
		}
	}
	if bad > 0 {
		return StatusFail, fmt.Sprintf("%d AP missing %v. e.g. %s", bad, required, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("all %d AP include %v", len(reports), required), nil
}

func case9aCollID(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	reqIDs := map[string]bool{}
	for _, msg := range FilterMsgs(msgs, "", ">>>", "BB") {
		if id := msg.Get(909); id != "" {
			reqIDs[id] = true
		}
	}
	if len(reqIDs) == 0 {
		return StatusSkip, "no outbound 35=BB captured — run 8.a-coll first", nil
	}
	resps := append(FilterMsgs(msgs, "", "<<<", "BG"), FilterMsgs(msgs, "", "<<<", "BA")...)
	orphan := 0
	var ex FixMsg
	for _, r := range resps {
		if !reqIDs[r.Get(909)] {
			orphan++
			ex = r
		}
	}
	if orphan > 0 {
		return StatusFail, fmt.Sprintf("%d BG/BA with unknown CollInquiryID. e.g. %s", orphan, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("CollInquiryID matches across %d responses", len(resps)), nil
}

func case9bCollCount(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	acks := FilterMsgs(msgs, "", "<<<", "BG")
	reports := FilterMsgs(msgs, "", "<<<", "BA")
	if len(acks) == 0 {
		return StatusSkip, "no 35=BG captured", nil
	}
	mismatched := 0
	var ex FixMsg
	for _, a := range acks {
		want := a.Get(911)
		if want == "" {
			continue
		}
		expected, _ := strconv.Atoi(want)
		actual := 0
		for _, r := range reports {
			if r.Get(909) == a.Get(909) {
				actual++
			}
		}
		if expected != actual {
			mismatched++
			ex = a
		}
	}
	if mismatched > 0 {
		return StatusFail, fmt.Sprintf("%d BG with TotNumReports mismatch. e.g. %s", mismatched, failExample("", ex)), nil
	}
	return StatusPass, fmt.Sprintf("BG TotNumReports matches BA count (%d acks / %d reports)", len(acks), len(reports)), nil
}

func case9cCollFields(ctx context.Context, d *Driver) (CaseStatus, string, error) {
	msgs, st, m, e := loadOrFail(d)
	if st != "" {
		return st, m, e
	}
	reports := FilterMsgs(msgs, "", "<<<", "BA")
	if len(reports) == 0 {
		return StatusSkip, "no 35=BA captured", nil
	}
	std := []int{15, 53, 448} // Currency, Quantity, PartyID
	oz := []int{8880, 8881, 8882}
	bad := 0
	missingOZ := 0
	var ex FixMsg
	for _, r := range reports {
		for _, t := range std {
			if !r.Has(t) {
				bad++
				ex = r
				break
			}
		}
		for _, t := range oz {
			if !r.Has(t) {
				missingOZ++
				break
			}
		}
	}
	if bad > 0 {
		return StatusFail, fmt.Sprintf("%d BA missing %v. e.g. %s", bad, std, failExample("", ex)), nil
	}
	if missingOZ > 0 {
		return StatusVerify, fmt.Sprintf("%d/%d BA missing OZ private 8880-8882; check LP support", missingOZ, len(reports)), nil
	}
	return StatusPass, fmt.Sprintf("all %d BA include %v + OZ 8880-8882", len(reports), std), nil
}
