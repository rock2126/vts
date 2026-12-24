package main

import (
	"fmt"
	"os"
	"sort"
	"strings"
	"time"
)

// WriteMarkdownReport 把所有结果输出到 Markdown 文件。
func WriteMarkdownReport(path string, cfgPath string, results []CaseResult) error {
	if err := os.MkdirAll(parentDir(path), 0o755); err != nil {
		return err
	}
	f, err := os.Create(path)
	if err != nil {
		return err
	}
	defer f.Close()

	fmt.Fprintf(f, "# oneZero FIX 4.4 Conformance Report\n\n")
	fmt.Fprintf(f, "- Generated at: %s\n", time.Now().UTC().Format(time.RFC3339))
	fmt.Fprintf(f, "- Config: `%s`\n\n", cfgPath)

	// 汇总
	stats := map[CaseStatus]int{}
	for _, r := range results {
		stats[r.Status]++
	}
	fmt.Fprintf(f, "## Summary\n\n")
	fmt.Fprintf(f, "| Status | Count |\n|--------|-------|\n")
	for _, s := range []CaseStatus{StatusPass, StatusFail, StatusVerify, StatusManual, StatusSkip} {
		fmt.Fprintf(f, "| %s | %d |\n", s, stats[s])
	}
	fmt.Fprintf(f, "| **Total** | **%d** |\n\n", len(results))

	// 按 Part 分组
	byPart := map[int][]CaseResult{}
	parts := []int{}
	for _, r := range results {
		if _, ok := byPart[r.Info.Part]; !ok {
			parts = append(parts, r.Info.Part)
		}
		byPart[r.Info.Part] = append(byPart[r.Info.Part], r)
	}
	sort.Ints(parts)

	for _, p := range parts {
		fmt.Fprintf(f, "## Part %d\n\n", p)
		fmt.Fprintf(f, "| ID | Mode | Status | Duration | Title | Notes |\n")
		fmt.Fprintf(f, "|----|------|--------|----------|-------|-------|\n")
		for _, r := range byPart[p] {
			notes := r.Message
			if r.Err != nil {
				notes = fmt.Sprintf("ERR: %v · %s", r.Err, r.Message)
			}
			notes = strings.ReplaceAll(notes, "|", "\\|")
			fmt.Fprintf(f, "| %s | %s | %s | %v | %s | %s |\n",
				r.Info.ID, r.Info.Mode, r.Status, r.Duration.Round(time.Millisecond),
				strings.ReplaceAll(r.Info.Title, "|", "\\|"), notes)
		}
		fmt.Fprintln(f)
	}

	fmt.Fprintf(f, "## Evidence\n\n")
	fmt.Fprintf(f, "原始 FIX 报文（已替换 SOH 为 `|`）见 `*.fixlog`，与本报告同目录。\n")

	return nil
}

func parentDir(p string) string {
	if i := strings.LastIndexByte(p, '/'); i > 0 {
		return p[:i]
	}
	return "."
}
