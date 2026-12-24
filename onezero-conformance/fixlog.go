package main

import (
	"fmt"
	"os"
	"strings"
	"sync"
	"time"
)

// FixLogWriter 把每条 FIX 报文（已替换 SOH 为 |）持久化到文件。
type FixLogWriter struct {
	mu sync.Mutex
	f  *os.File
}

// NewFixLogWriter 在指定路径创建/追加 fixlog 文件。
func NewFixLogWriter(path string) (*FixLogWriter, error) {
	f, err := os.OpenFile(path, os.O_APPEND|os.O_CREATE|os.O_WRONLY, 0o644)
	if err != nil {
		return nil, err
	}
	return &FixLogWriter{f: f}, nil
}

// Hook 实现 onezero.SessionConfig.RawMessageHook 签名。
func (w *FixLogWriter) Hook(direction, raw string) {
	if w == nil || w.f == nil {
		return
	}
	w.mu.Lock()
	defer w.mu.Unlock()
	ts := time.Now().UTC().Format("20060102-15:04:05.000")
	// raw 可能含换行，统一替换以便 grep。
	clean := strings.ReplaceAll(raw, "\n", " ")
	fmt.Fprintf(w.f, "%s %s %s\n", ts, direction, clean)
}

// Close 关闭底层文件。
func (w *FixLogWriter) Close() error {
	w.mu.Lock()
	defer w.mu.Unlock()
	if w.f == nil {
		return nil
	}
	err := w.f.Close()
	w.f = nil
	return err
}
