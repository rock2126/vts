package main

import (
	"fmt"
	"os"
	"strings"
	"time"

	"gopkg.in/yaml.v3"
)

// Config 一致性测试配置（与 conformance.yaml 对应）。
type Config struct {
	QuoteSession   SessionCfg `yaml:"quote_session"`
	TradeSession   SessionCfg `yaml:"trade_session"`
	InquirySession SessionCfg `yaml:"inquiry_session"`
	Inquiry        InquiryCfg `yaml:"inquiry"`
	Trading        TradingCfg `yaml:"trading"`
	Logging        LogCfg     `yaml:"logging"`
}

// TradingCfg 下单相关配置。
type TradingCfg struct {
	// Account 下单 Account(Tag 1)，oneZero 要求 35=D 必带；填 oneZero 分配的交易账号。
	Account string `yaml:"account"`
}

// SessionCfg FIX 会话配置。
type SessionCfg struct {
	Enabled            bool          `yaml:"enabled"`
	Host               string        `yaml:"host"`
	Port               int           `yaml:"port"`
	UseTLS             bool          `yaml:"use_tls"`
	InsecureSkipVerify bool          `yaml:"insecure_skip_verify"`
	TLSServerName      string        `yaml:"tls_server_name"`
	SenderCompID       string        `yaml:"sender_comp_id"`
	TargetCompID       string        `yaml:"target_comp_id"`
	SenderSubID        string        `yaml:"sender_sub_id"`
	OnBehalfOfCompID   string        `yaml:"on_behalf_of_comp_id"`
	Username           string        `yaml:"username"`
	Password           string        `yaml:"password"`
	HeartBeatInt       int           `yaml:"heart_beat_int"`
	ReconnectWait      time.Duration `yaml:"reconnect_wait"`
	ResetSeqNumOnLogon *bool         `yaml:"reset_seq_num_on_logon"`
	// AutoAckServerLogout 控制收到对端主动 Logout(35=5) 时是否自动回 ACK(Part 1.f)。
	// nil 默认 = true（一致性测试桥要求客户端 ACK 后断开）。
	AutoAckServerLogout *bool  `yaml:"auto_ack_server_logout"`
	LogPrefix           string `yaml:"log_prefix"`
}

// InquiryCfg 持仓 / 保证金查询用配置。
type InquiryCfg struct {
	MarginAccount     string   `yaml:"margin_account"`
	TestSymbols       []string `yaml:"test_symbols"`
	UnsupportedSymbol string   `yaml:"unsupported_symbol"`
}

// LogCfg 日志输出目录。
type LogCfg struct {
	Dir string `yaml:"dir"`
}

// LoadConfig 解析 yaml 并展开环境变量。
func LoadConfig(path string) (*Config, error) {
	raw, err := os.ReadFile(path)
	if err != nil {
		return nil, fmt.Errorf("read config: %w", err)
	}
	expanded := os.ExpandEnv(string(raw))

	var c Config
	if err := yaml.Unmarshal([]byte(expanded), &c); err != nil {
		return nil, fmt.Errorf("parse yaml: %w", err)
	}

	c.applyDefaults()
	if err := c.validate(); err != nil {
		return nil, err
	}
	return &c, nil
}

func (c *Config) applyDefaults() {
	for _, s := range []*SessionCfg{&c.QuoteSession, &c.TradeSession, &c.InquirySession} {
		if s.HeartBeatInt <= 0 {
			s.HeartBeatInt = 30
		}
		if s.ReconnectWait <= 0 {
			s.ReconnectWait = 5 * time.Second
		}
		if s.AutoAckServerLogout == nil {
			// 一致性测试默认：收到对端 Logout 自动 ACK（Part 1.f）。
			t := true
			s.AutoAckServerLogout = &t
		}
	}
	if c.Logging.Dir == "" {
		c.Logging.Dir = "logs/conformance/" + time.Now().Format("2006-01-02")
	}
	if c.Inquiry.UnsupportedSymbol == "" {
		c.Inquiry.UnsupportedSymbol = "XXX/YYY"
	}
	if len(c.Inquiry.TestSymbols) == 0 {
		c.Inquiry.TestSymbols = []string{"EURUSD", "GBPUSD", "XAUUSD"}
	}
}

func (c *Config) validate() error {
	enabled := []SessionCfg{}
	if c.QuoteSession.Enabled {
		enabled = append(enabled, c.QuoteSession)
	}
	if c.TradeSession.Enabled {
		enabled = append(enabled, c.TradeSession)
	}
	if c.InquirySession.Enabled {
		enabled = append(enabled, c.InquirySession)
	}
	if len(enabled) == 0 {
		return fmt.Errorf("no FIX session enabled in config")
	}
	for _, s := range enabled {
		if s.Host == "" || s.Port == 0 || s.SenderCompID == "" || s.TargetCompID == "" {
			return fmt.Errorf("session %q missing host/port/sender/target", s.LogPrefix)
		}
	}
	return nil
}

// MaskPassword 遮蔽密码字段（用于日志输出）。
func MaskPassword(s string) string {
	if s == "" {
		return ""
	}
	return strings.Repeat("*", len(s))
}
