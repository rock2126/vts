package main

// verify.go — 解析 .fixlog 文件，对各 Part 的字段级断言提供基础设施。
// fixlog 格式（FixLogWriter）：
//   <UTC HH:MM:SS.mmm> <dir> <raw with | as field separator>
// 其中 dir 为 ">>>" (出) 或 "<<<" (入)。

import (
	"bufio"
	"fmt"
	"os"
	"path/filepath"
	"sort"
	"strconv"
	"strings"
)

// FixMsg 表示一条解析后的 FIX 报文。
type FixMsg struct {
	Session   string         // 文件名前缀，例如 "quote" / "trade" / "inquiry"
	Direction string         // ">>>" out / "<<<" in
	Raw       string         // 原始报文（| 分隔）
	OrderKeys []int          // 出现顺序的 tag 列表（含重复）
	Fields    map[int]string // 仅保留首次出现，便于 GetField 查询
}

// Get returns the value (first occurrence) of a tag, or "" if absent.
func (m *FixMsg) Get(tag int) string { return m.Fields[tag] }

// MsgType 返回 35 字段。
func (m *FixMsg) MsgType() string { return m.Fields[35] }

// Has 判断 tag 是否存在。
func (m *FixMsg) Has(tag int) bool { _, ok := m.Fields[tag]; return ok }

// LoadFixLogs 读取 LogDir 下所有 .fixlog 文件。
func LoadFixLogs(dir string) ([]FixMsg, error) {
	matches, err := filepath.Glob(filepath.Join(dir, "*.fixlog"))
	if err != nil {
		return nil, err
	}
	sort.Strings(matches)
	var all []FixMsg
	for _, path := range matches {
		base := filepath.Base(path)
		// "quote-150405.fixlog" -> session = "quote"
		session := base
		if i := strings.IndexByte(base, '-'); i > 0 {
			session = base[:i]
		}
		f, err := os.Open(path)
		if err != nil {
			return nil, err
		}
		scanner := bufio.NewScanner(f)
		scanner.Buffer(make([]byte, 1024*1024), 16*1024*1024)
		for scanner.Scan() {
			line := scanner.Text()
			if line == "" {
				continue
			}
			// 拆分前两段：timestamp / direction / raw（raw 内含空格在 FIX 中不应出现，但保险起见用 SplitN）
			parts := strings.SplitN(line, " ", 3)
			if len(parts) < 3 {
				continue
			}
			dir := parts[1]
			raw := parts[2]
			msg := parseFixRaw(raw)
			msg.Session = session
			msg.Direction = dir
			all = append(all, msg)
		}
		f.Close()
		if err := scanner.Err(); err != nil {
			return nil, err
		}
	}
	return all, nil
}

func parseFixRaw(raw string) FixMsg {
	m := FixMsg{Raw: raw, Fields: map[int]string{}}
	for _, kv := range strings.Split(raw, "|") {
		if kv == "" {
			continue
		}
		idx := strings.IndexByte(kv, '=')
		if idx <= 0 {
			continue
		}
		tag, err := strconv.Atoi(kv[:idx])
		if err != nil {
			continue
		}
		val := kv[idx+1:]
		m.OrderKeys = append(m.OrderKeys, tag)
		if _, exists := m.Fields[tag]; !exists {
			m.Fields[tag] = val
		}
	}
	return m
}

// FilterMsgs 按 session / direction / msgType 过滤；空字符串表示不过滤。
func FilterMsgs(msgs []FixMsg, session, direction, msgType string) []FixMsg {
	out := make([]FixMsg, 0, len(msgs))
	for _, m := range msgs {
		if session != "" && m.Session != session {
			continue
		}
		if direction != "" && m.Direction != direction {
			continue
		}
		if msgType != "" && m.MsgType() != msgType {
			continue
		}
		out = append(out, m)
	}
	return out
}

// LoadAllMsgs 是 driver 上下文的快捷调用。
func (d *Driver) LoadAllMsgs() ([]FixMsg, error) { return LoadFixLogs(d.LogDir) }

// firstNTags 返回前 N 个 tag（用于 8/9/35 顺序断言）。
func firstNTags(m FixMsg, n int) []int {
	if len(m.OrderKeys) < n {
		return m.OrderKeys
	}
	return m.OrderKeys[:n]
}

// formatLine 截断展示。
func formatLine(s string, max int) string {
	if len(s) <= max {
		return s
	}
	return s[:max] + "…"
}

// failExample 拼出失败示例文本。
func failExample(prefix string, m FixMsg) string {
	return fmt.Sprintf("%s [%s %s] %s", prefix, m.Session, m.Direction, formatLine(m.Raw, 160))
}
