import React from 'react'

export type CustomMenuIconName =
  | 'myAccount'
  | 'deposit'
  | 'withdrawal'
  | 'depositAndwithdrawalRecord'
  | 'trade'
  | 'copyTrading'
  | 'tradingSignals'
  | 'marketNews'
  | 'economicCalendar'
  | 'setting'

const iconMap: Record<CustomMenuIconName, (size: number) => React.ReactNode> = {
  // 账户：现代线框钱包图标
  myAccount: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M19 7V6a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-3" />
      <path d="M21 9h-5a2 2 0 0 0-2 2v2a2 2 0 0 0 2 2h5a1 1 0 0 0 1-1v-4a1 1 0 0 0-1-1Z" />
      <circle cx="17" cy="12" r="0.9" fill="currentColor" stroke="none" />
    </svg>
  ),
  // 入金：圆形币/资金流入图标
  deposit: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M19 7V6a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-1" />
      <path d="M21 12h-9" />
      <path d="m15 9-3 3 3 3" />
    </svg>
  ),
  // 出金：钱包/资金流出图标
  withdrawal: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M19 7V6a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-1" />
      <path d="M12 12h9" />
      <path d="m18 9 3 3-3 3" />
    </svg>
  ),
  // 出入金记录：账单/流水明细单据图标
  depositAndwithdrawalRecord: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M6 3h9l4 4v14a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z" />
      <path d="M14 3v5h5" />
      <path d="M9 12h6" />
      <path d="M9 16h6" />
      <path d="M9 8h2" />
    </svg>
  ),
  // 交易：K 线蜡烛图图标
  trade: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M7 4v3" />
      <rect x="5" y="7" width="4" height="8" rx="1" />
      <path d="M7 15v5" />
      <path d="M17 4v5" />
      <rect x="15" y="9" width="4" height="7" rx="1" />
      <path d="M17 16v4" />
    </svg>
  ),
  // 跟单：双人协同/跟随交易图标
  copyTrading: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <circle cx="9" cy="8" r="3.5" />
      <path d="M3 19.5c0-3.2 2.7-5.5 6-5.5s6 2.3 6 5.5" />
      <circle cx="16.5" cy="9.5" r="2.5" />
      <path d="M16.5 14.5c2.5 0 4.5 1.8 4.5 4.5" />
    </svg>
  ),
  // 交易信号：现代线框折线趋势图标
  tradingSignals: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M3 3v18h18" />
      <path d="m7 15 4-4 3 3 5-6" />
    </svg>
  ),
  // 新闻：现代线框资讯文档图标
  marketNews: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <rect x="4" y="3.5" width="16" height="17" rx="2" />
      <path d="M8 8.5h8" />
      <path d="M8 12.5h8" />
      <path d="M8 16.5h5" />
    </svg>
  ),
  // 经济日历：现代线框日历图标
  economicCalendar: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <rect x="3" y="4.5" width="18" height="16.5" rx="2" />
      <path d="M16 2.5v4" />
      <path d="M8 2.5v4" />
      <path d="M3 9.5h18" />
      <path d="M8 13.5h2" />
      <path d="M14 13.5h2" />
      <path d="M8 17h2" />
      <path d="M14 17h2" />
    </svg>
  ),
  // 设置：现代线框齿轮图标
  setting: (size) => (
    <svg
      viewBox="0 0 24 24"
      width={size}
      height={size}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <circle cx="12" cy="12" r="3" />
      <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33h.01a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82v.01a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1Z" />
    </svg>
  )
}

export function hasCustomMenuIcon(name?: string): name is CustomMenuIconName {
  return Boolean(name && name in iconMap)
}

export default function MenuIcon({ name, size = 20 }: { name: CustomMenuIconName; size?: number }) {
  return (
    <span className="anticon inline-flex items-center justify-center align-middle" aria-hidden="true">
      {iconMap[name](size)}
    </span>
  )
}
