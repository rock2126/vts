import { useIntl, useLocation } from '@umijs/max'
import { Dropdown } from 'antd'
import React, { useMemo, useState } from 'react'

import { HeaderTheme } from '@/components/Admin/Header/types'
import MenuIcon, { CustomMenuIconName } from '@/components/Admin/MenuIcon'
import { push } from '@/utils/navigator'

interface PaymentsDropdownProps {
  theme?: HeaderTheme
}

interface PaymentMenuItem {
  key: string
  path: string
  matchPrefix: string
  labelId: string
  iconName: CustomMenuIconName
}

/**
 * Top header "Payments & Wallet" icon dropdown (Deposit / Withdraw / Transaction History),
 * matching the visual weight, alignment, and light/dark dropdown styling of InsightsDropdown.
 */
export default function PaymentsDropdown({ theme = 'black' }: PaymentsDropdownProps) {
  const intl = useIntl()
  const { pathname } = useLocation()
  const [open, setOpen] = useState(false)
  const isDark = theme === 'white'

  const items: PaymentMenuItem[] = useMemo(
    () => [
      {
        key: 'deposit',
        path: '/deposit',
        matchPrefix: '/deposit',
        labelId: 'menu.deposit',
        iconName: 'deposit'
      },
      {
        key: 'withdrawal',
        path: '/withdrawal',
        matchPrefix: '/withdrawal',
        labelId: 'menu.withdrawal',
        iconName: 'withdrawal'
      },
      {
        key: 'record',
        path: '/record',
        matchPrefix: '/record',
        labelId: 'menu.depositAndwithdrawalRecord',
        iconName: 'depositAndwithdrawalRecord'
      }
    ],
    []
  )

  const activeItem = useMemo(() => items.find((item) => pathname.includes(item.matchPrefix)), [items, pathname])

  const renderPanel = () => (
    <div
      className="min-w-[180px] p-1.5 rounded-xl border"
      style={{
        background: isDark ? '#1e232a' : '#ffffff',
        borderColor: isDark ? '#2f3742' : '#e5e7eb',
        boxShadow: isDark ? '0 12px 28px rgba(0, 0, 0, 0.5)' : '0 10px 28px rgba(15, 23, 42, 0.12)'
      }}
    >
      <div className="px-3 pt-1.5 pb-1 text-[12px] font-medium" style={{ color: isDark ? '#94a3b8' : '#64748b' }}>
        {intl.formatMessage({ id: 'header.paymentsAndWallet' })}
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
              <MenuIcon name={item.iconName} size={17} />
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
          aria-label={intl.formatMessage({ id: 'header.paymentsAndWallet' })}
          className="w-9 h-9 rounded-lg border-0 bg-transparent flex items-center justify-center cursor-pointer transition-colors hover:bg-[#fbfbfb] dark:hover:bg-[#222222]"
          style={{
            color: isDark ? '#ffffff' : '#000000'
          }}
          onClick={() => {
            setOpen(false)
            if (!activeItem) {
              push('/deposit')
            }
          }}
        >
          {/* 22px crisp payment card / wallet stroke icon matching sibling header icons */}
          <svg
            width="22"
            height="22"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2.05"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <rect x="2.5" y="5" width="19" height="14" rx="2.5" />
            <path d="M2.5 10h19" />
            <path d="M7 15h4" />
          </svg>
        </button>
      </Dropdown>
    </div>
  )
}
