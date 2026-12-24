package main

import (
	"context"
	"flag"
	"fmt"
	"os"
	"os/signal"
	"path/filepath"
	"strings"
	"syscall"
	"time"
)

func main() {
	var (
		cfgPath   = flag.String("config", "configs/conformance.yaml", "path to conformance config yaml")
		partFlag  = flag.Int("part", 0, "run only given Part (1-9); 0 = all")
		caseFlag  = flag.String("case", "", "run only given case ID (e.g. 5.a)")
		modeFlag  = flag.String("mode", "all", "filter by mode: auto / assisted / verify / all")
		reportOut = flag.String("report-out", "", "Markdown report path; default = <log-dir>/report.md")
		listOnly  = flag.Bool("list", false, "list all cases and exit (no FIX connection)")
		keepAlive = flag.Bool("keepalive", false, "connect all enabled sessions and stay connected until interrupted (SIGINT/SIGTERM); no cases run")
		subscribe = flag.String("subscribe", "", "comma-separated symbols to subscribe in keepalive mode (e.g. EURUSD,GBPUSD)")
	)
	flag.Parse()

	cfg, err := LoadConfig(*cfgPath)
	if err != nil {
		fmt.Fprintf(os.Stderr, "config error: %v\n", err)
		os.Exit(2)
	}

	logDir := cfg.Logging.Dir
	if err := os.MkdirAll(logDir, 0o755); err != nil {
		fmt.Fprintf(os.Stderr, "mkdir log dir: %v\n", err)
		os.Exit(2)
	}

	d := NewDriver(cfg, logDir)
	RegisterPart1(d)
	RegisterPart2(d)
	RegisterPart3(d)
	RegisterPart4(d)
	RegisterPart5(d)
	RegisterPart6(d)
	RegisterPart7(d)
	RegisterPart8(d)
	RegisterPart9(d)

	if *listOnly {
		fmt.Printf("Registered cases (%d):\n", len(d.SortedCases()))
		for _, c := range d.SortedCases() {
			fmt.Printf("  [Part %d] %-5s %-9s  %s\n", c.Part, c.ID, c.Mode, c.Title)
		}
		return
	}

	ctx, cancel := signal.NotifyContext(context.Background(), syscall.SIGINT, syscall.SIGTERM)
	defer cancel()

	fmt.Printf("Connecting FIX sessions (log dir: %s)\n", logDir)
	if err := d.Connect(ctx); err != nil {
		fmt.Fprintf(os.Stderr, "connect: %v\n", err)
		d.Close()
		os.Exit(1)
	}
	defer d.Close()

	// 给行情订阅留出回调注册时间。
	time.Sleep(500 * time.Millisecond)

	// keepalive 模式：保持两个会话长连接（心跳 + 自动重连），不跑用例。
	if *keepAlive {
		if syms := splitCSV(*subscribe); len(syms) > 0 && d.Quote != nil {
			fmt.Printf("Subscribing quote symbols: %v\n", syms)
			d.Quote.SubscribeSymbols(syms)
		}
		fmt.Println("Sessions connected. Holding open (heartbeat + auto-reconnect). Press Ctrl-C to stop.")
		ticker := time.NewTicker(30 * time.Second)
		defer ticker.Stop()
		for {
			select {
			case <-ctx.Done():
				fmt.Println("\nInterrupted — closing sessions.")
				return
			case <-ticker.C:
				fmt.Printf("[%s] status — quote=%s trade=%s inquiry=%s\n",
					time.Now().UTC().Format("15:04:05"),
					connState(d.Quote != nil, d.Quote.IsConnected()),
					connState(d.Trade != nil, d.Trade.IsConnected()),
					connState(d.Inq != nil, d.Inq.IsConnected()))
			}
		}
	}

	d.Run(ctx, *partFlag, *caseFlag, *modeFlag)

	out := *reportOut
	if out == "" {
		out = filepath.Join(logDir, "report.md")
	}
	if err := WriteMarkdownReport(out, *cfgPath, d.Results()); err != nil {
		fmt.Fprintf(os.Stderr, "write report: %v\n", err)
	} else {
		fmt.Printf("\nReport: %s\n", out)
	}
}

// splitCSV 拆分逗号分隔的符号列表，去空白并丢弃空项。
func splitCSV(s string) []string {
	var out []string
	for _, p := range strings.Split(s, ",") {
		if p = strings.TrimSpace(p); p != "" {
			out = append(out, p)
		}
	}
	return out
}

// connState 返回会话连接状态文案。
func connState(enabled, connected bool) string {
	if !enabled {
		return "disabled"
	}
	if connected {
		return "UP"
	}
	return "down"
}
