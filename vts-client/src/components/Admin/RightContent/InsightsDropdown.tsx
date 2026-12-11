import { useIntl, useLocation } from '@umijs/max'
import { Dropdown } from 'antd'
import React, { useMemo, useState } from 'react'

import { HeaderTheme } from '@/components/Admin/Header/types'
import { push } from '@/utils/navigator'

interface InsightsDropdownProps {
  theme?: HeaderTheme
}

interface InsightMenuItem {
  key: string
  path: string
  labelId: string
  icon: React.ReactNode
}

/**
 * Top header Insights icon button aligned visually with sibling header icons
 * (globe, message, support, account): crisp 24px vector stroke, transparent default
 * background, no tooltip label, explicit light/dark dropdown styling.
 */
export default function InsightsDropdown({ theme = 'black' }: InsightsDropdownProps) {
  const intl = useIntl()
  const { pathname } = useLocation()
  const [open, setOpen] = useState(false)
  const isDark = theme === 'white'

  const items: InsightMenuItem[] = useMemo(
    () => [
      {
        key: 'trading-signals',
        path: '/trading-signals',
        labelId: 'insights.menu.tradingSignals',
        icon: (
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9">
            <path d="M3 3v18h18" strokeLinecap="round" strokeLinejoin="round" />
            <path d="m7 15 4-4 3 3 5-6" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
        )
      },
      {
        key: 'market-news',
        path: '/market-news',
        labelId: 'insights.menu.news',
        icon: (
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9">
            <rect x="4" y="3.5" width="16" height="17" rx="2" />
            <path d="M8 8.5h8M8 12.5h8M8 16.5h5" strokeLinecap="round" />
          </svg>
        )
      },
      {
        key: 'economic-calendar',
        path: '/economic-calendar',
        labelId: 'insights.menu.economicCalendar',
        icon: (
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9">
            <rect x="3" y="4.5" width="18" height="16.5" rx="2" />
            <path d="M16 2.5v4M8 2.5v4M3 9.5h18" strokeLinecap="round" />
          </svg>
        )
      }
    ],
    []
  )

  const activeItem = useMemo(() => items.find((item) => pathname.includes(item.path)), [items, pathname])

  const renderPanel = () => (
    <div
      className="min-w-[168px] p-1.5 rounded-xl border"
      style={{
        background: isDark ? '#1e232a' : '#ffffff',
        borderColor: isDark ? '#2f3742' : '#e5e7eb',
        boxShadow: isDark ? '0 12px 28px rgba(0, 0, 0, 0.5)' : '0 10px 28px rgba(15, 23, 42, 0.12)'
      }}
    >
      <div className="px-3 pt-1.5 pb-1 text-[12px] font-medium" style={{ color: isDark ? '#94a3b8' : '#64748b' }}>
        {intl.formatMessage({ id: 'insights.menu.title' })}
      </div>
      {items.map((item) => {
        const isActive = activeItem?.key === item.key
        return (
          <button
            key={item.key}
            type="button"
            className="w-full flex items-center gap-2.5 px-3 py-2.5 rounded-lg border-0 text-left cursor-pointer transition-colors"
            style={{
              background: isActive ? (isDark ? '#2c3440' : '#f1f5f9') : 'transparent',
              color: isDark ? (isActive ? '#ffffff' : '#e2e8f0') : isActive ? '#111827' : '#334155',
              fontSize: 14,
              fontWeight: isActive ? 600 : 400
            }}
            onMouseEnter={(e) => {
              if (!isActive) {
                e.currentTarget.style.background = isDark ? '#262d37' : '#f8fafc'
                e.currentTarget.style.color = isDark ? '#ffffff' : '#111827'
              }
            }}
            onMouseLeave={(e) => {
              if (!isActive) {
                e.currentTarget.style.background = 'transparent'
                e.currentTarget.style.color = isDark ? '#e2e8f0' : '#334155'
              }
            }}
            onClick={() => {
              setOpen(false)
              push(item.path)
            }}
          >
            <span className="inline-flex items-center justify-center shrink-0" style={{ opacity: isActive ? 1 : 0.85 }}>
              {item.icon}
            </span>
            <span className="flex-1 whitespace-nowrap">{intl.formatMessage({ id: item.labelId })}</span>
            {isActive && <span className="w-1.5 h-1.5 rounded-full shrink-0" style={{ background: isDark ? '#ffda00' : '#111827' }} />}
          </button>
        )
      })}
    </div>
  )

  return (
    <div className="flex items-center justify-center h-9">
      <Dropdown dropdownRender={renderPanel} trigger={['hover']} placement="bottom" open={open} onOpenChange={setOpen}>
        <button
          type="button"
          aria-label={intl.formatMessage({ id: 'insights.menu.title' })}
          className="w-9 h-9 rounded-lg border-0 bg-transparent flex items-center justify-center cursor-pointer transition-colors hover:bg-[#fbfbfb] dark:hover:bg-[#222222]"
          style={{
            color: isDark ? '#ffffff' : '#000000'
          }}
          onClick={() => {
            setOpen(false)
            if (!activeItem) {
              push('/trading-signals')
            }
          }}
        >
          {/* 22px crisp stroke icon aligned vertically & visually with sibling header icons */}
          <svg
            width="22"
            height="22"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2.1"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <path d="M3 4v15a1 1 0 0 0 1 1h17" />
            <path d="m7 14 4-4 3 3 6-6.5" />
            <path d="M16.5 6.5H20V10" />
          </svg>
        </button>
      </Dropdown>
    </div>
  )
}
