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
            <path d="M4 5a2 2 0 0 1 2-2h11a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V5Z" />
            <path d="M8 8h7M8 12h7M8 16h4" strokeLinecap="round" />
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
      trigger={['hover', 'click']}
      placement="bottomLeft"
      open={open}
      onOpenChange={setOpen}
    >
      <button
        type="button"
        className="flex items-center gap-1.5 h-9 px-3 rounded-lg border-0 cursor-pointer transition-colors"
        style={{
          background: activeItem ? (isLightText ? 'rgba(255, 255, 255, 0.12)' : 'rgba(15, 23, 42, 0.06)') : 'transparent',
          color: isLightText ? '#f8fafc' : '#111827',
          fontSize: 14,
          fontWeight: activeItem ? 600 : 500
        }}
      >
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
          <path d="M4 5a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V5Z" />
          <path d="M8 9h8M8 13h5M8 17h3" strokeLinecap="round" />
        </svg>
        <span>{intl.formatMessage({ id: 'insights.menu.title' })}</span>
        <svg
          width="13"
          height="13"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          style={{
            transform: open ? 'rotate(180deg)' : 'rotate(0deg)',
            transition: 'transform 0.16s ease'
          }}
        >
          <path d="m6 9 6 6 6-6" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </button>
    </Dropdown>
  )
}
