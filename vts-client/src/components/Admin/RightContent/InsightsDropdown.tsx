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
 * background, no tooltip label, hover dropdown + click to enter Insights workspace.
 */
export default function InsightsDropdown({ theme = 'black' }: InsightsDropdownProps) {
  const intl = useIntl()
  const { pathname } = useLocation()
  const [open, setOpen] = useState(false)
  const isLightText = theme === 'white'

  const items: InsightMenuItem[] = useMemo(
    () => [
      {
        key: 'trading-signals',
        path: '/trading-signals',
        labelId: 'insights.menu.tradingSignals',
        icon: (
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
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
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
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
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
            <rect x="3" y="4.5" width="18" height="16.5" rx="2" />
            <path d="M16 2.5v4M8 2.5v4M3 9.5h18" strokeLinecap="round" />
          </svg>
        )
      }
    ],
    []
  )

  const activeItem = useMemo(() => items.find((item) => pathname.includes(item.path)), [items, pathname])

  const menuItems = useMemo(
    () =>
      items.map((item) => {
        const isActive = activeItem?.key === item.key
        return {
          key: item.key,
          label: (
            <div
              className="flex items-center gap-2.5 py-1 px-1 min-w-[140px]"
              style={{
                fontWeight: isActive ? 600 : 400
              }}
            >
              <span className="inline-flex items-center justify-center opacity-80">{item.icon}</span>
              <span>{intl.formatMessage({ id: item.labelId })}</span>
            </div>
          ),
          onClick: () => {
            setOpen(false)
            push(item.path)
          }
        }
      }),
    [items, activeItem, intl]
  )

  return (
    <Dropdown
      menu={{
        items: menuItems,
        selectedKeys: activeItem ? [activeItem.key] : []
      }}
      trigger={['hover']}
      placement="bottom"
      open={open}
      onOpenChange={setOpen}
    >
      <button
        type="button"
        aria-label={intl.formatMessage({ id: 'insights.menu.title' })}
        className="w-9 h-9 rounded-lg border-0 bg-transparent flex items-center justify-center cursor-pointer transition-colors hover:bg-[#fbfbfb] dark:hover:bg-[#222222]"
        style={{
          color: isLightText ? '#ffffff' : '#000000'
        }}
        onClick={() => {
          setOpen(false)
          if (!activeItem) {
            push('/trading-signals')
          }
        }}
      >
        {/* 24px full-bleed stroke icon matching sibling globe / message / headset / profile icons */}
        <svg
          width="24"
          height="24"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.05"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="M3 4v15a1 1 0 0 0 1 1h17" />
          <path d="m7 14 4-4 3 3 6-6.5" />
          <path d="M16.5 6.5H20V10" />
        </svg>
      </button>
    </Dropdown>
  )
}
