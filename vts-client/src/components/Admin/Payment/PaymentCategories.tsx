import { FormattedMessage, useIntl, useSearchParams } from '@umijs/max'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { useState } from 'react'
import { useTheme } from '@/context/themeProvider'
import { paymentCategoryLabel, paymentChannelLabel, paymentGroups, paymentMethodId, paymentNetworkName } from '@/utils/paymentFlow'
import { push } from '@/utils/navigator'
import { appendHideParamIfNeeded } from '@/utils/request'

type Props = {
  methods: Wallet.fundsMethodPageListItem[]
  direction: 'deposit' | 'withdrawal'
  unlocked: boolean
  accountId?: string
  mobile?: boolean
}

function FiatIcon() {
  return (
    <svg
      width="22"
      height="22"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M3 10h18" />
      <path d="M5 10v8" />
      <path d="M10 10v8" />
      <path d="M14 10v8" />
      <path d="M19 10v8" />
      <path d="M3 20h18" />
      <path d="M12 3 3 8v2h18V8l-9-5Z" />
    </svg>
  )
}

function CryptoIcon() {
  return (
    <svg
      width="22"
      height="22"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <rect x="3" y="6" width="18" height="13" rx="2.5" />
      <path d="M3 10h18" />
      <path d="M16 14.5h2.5" />
      <path d="M7 6V4.5A1.5 1.5 0 0 1 8.5 3h7A1.5 1.5 0 0 1 17 4.5V6" />
    </svg>
  )
}

function ChevronIcon() {
  return (
    <svg
      width="16"
      height="16"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="m9 6 6 6-6 6" />
    </svg>
  )
}

function LockIcon() {
  return (
    <svg
      width="15"
      height="15"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <rect x="5" y="11" width="14" height="10" rx="2" />
      <path d="M8 11V7a4 4 0 0 1 8 0v4" />
    </svg>
  )
}

export default function PaymentCategories({ methods, direction, unlocked, accountId, mobile }: Props) {
  const intl = useIntl()
  const { theme } = useTheme()
  const isDark = theme.isDark
  const [search] = useSearchParams()
  const [expanded, setExpanded] = useState(search.get('category') || '')
  const style = useEmotionCss(() => ({
    maxWidth: 960,
    '.payment-entry-grid': {
      display: 'grid',
      gridTemplateColumns: 'repeat(2, minmax(0, 1fr))',
      gap: 20
    },
    '.payment-entry': {
      appearance: 'none',
      display: 'flex',
      flexDirection: 'column',
      width: '100%',
      padding: 0,
      textAlign: 'left',
      borderRadius: 16,
      overflow: 'hidden',
      background: isDark ? '#1b2026' : '#ffffff',
      border: `1px solid ${isDark ? '#2b333d' : '#e2e8f0'}`,
      boxShadow: isDark ? '0 1px 2px rgba(0, 0, 0, 0.28)' : '0 1px 2px rgba(15, 23, 42, 0.04)',
      color: isDark ? '#f3f4f6' : '#111827',
      cursor: 'pointer',
      transition: 'border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease, background-color 0.2s ease',
      '&:not(:disabled):hover': {
        borderColor: isDark ? '#baf640' : '#14171a',
        boxShadow: isDark ? '0 12px 24px -12px rgba(0, 0, 0, 0.55)' : '0 12px 24px -12px rgba(15, 23, 42, 0.16)',
        transform: 'translateY(-2px)',
        '.payment-entry-icon': {
          background: isDark ? '#baf640' : '#14171a',
          color: isDark ? '#111618' : '#baf640',
          borderColor: isDark ? '#baf640' : '#14171a'
        },
        '.payment-entry-action': {
          background: isDark ? '#baf640' : '#14171a',
          color: isDark ? '#111618' : '#baf640',
          transform: 'translateX(2px)'
        }
      },
      '&:not(:disabled):focus-visible': {
        outline: `2px solid ${isDark ? '#baf640' : '#14171a'}`,
        outlineOffset: 2
      },
      '&:disabled': {
        cursor: 'not-allowed',
        background: isDark ? '#171b20' : '#f8fafc',
        borderColor: isDark ? '#262c33' : '#e2e8f0',
        boxShadow: 'none',
        '.payment-entry-icon': {
          background: isDark ? '#222830' : '#eef2f6',
          borderColor: isDark ? '#2b333d' : '#e2e8f0',
          color: '#64748b'
        },
        '.payment-entry-title': {
          color: '#64748b'
        },
        '.payment-entry-footer': {
          background: isDark ? '#14181d' : '#f3f6f9',
          borderTopColor: isDark ? '#262c33' : '#e2e8f0'
        },
        '.payment-chip': {
          background: isDark ? '#1b2026' : '#ffffff',
          borderColor: isDark ? '#2b333d' : '#e2e8f0',
          color: '#64748b'
        },
        '.payment-chip-symbol': {
          background: isDark ? '#262c33' : '#e2e8f0',
          borderColor: isDark ? '#262c33' : '#e2e8f0',
          color: '#94a3b8'
        }
      },
      '.payment-entry-heading': {
        display: 'flex',
        alignItems: 'center',
        gap: 14,
        padding: mobile ? '18px 18px 16px' : '22px 24px 20px'
      },
      '.payment-entry-icon': {
        width: 44,
        height: 44,
        flexShrink: 0,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        borderRadius: 12,
        background: isDark ? '#232a32' : '#f3f5f8',
        border: `1px solid ${isDark ? '#2f3844' : '#e6ebf1'}`,
        color: isDark ? '#f3f4f6' : '#14171a',
        transition: 'background-color 0.2s ease, color 0.2s ease, border-color 0.2s ease'
      },
      '.payment-entry-meta': {
        flex: 1,
        minWidth: 0
      },
      '.payment-entry-title': {
        display: 'block',
        fontSize: 17,
        fontWeight: 600,
        lineHeight: '24px',
        color: isDark ? '#f3f4f6' : '#111827',
        letterSpacing: '-0.01em'
      },
      '.payment-entry-action': {
        width: 34,
        height: 34,
        flexShrink: 0,
        borderRadius: '50%',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        background: isDark ? '#232a32' : '#f3f5f8',
        color: isDark ? '#cbd5e1' : '#374151',
        transition: 'background-color 0.2s ease, color 0.2s ease, transform 0.2s ease'
      },
      '.payment-entry-action-locked': {
        background: isDark ? '#222830' : '#eef2f6',
        color: '#64748b'
      },
      '.payment-entry-footer': {
        display: 'flex',
        flexWrap: 'wrap',
        alignItems: 'center',
        gap: 8,
        borderTop: `1px solid ${isDark ? '#262c33' : '#eef2f6'}`,
        background: isDark ? '#161a1e' : '#fafbfc',
        padding: mobile ? '12px 18px' : '14px 24px',
        minHeight: 54
      },
      '.payment-chip': {
        display: 'inline-flex',
        alignItems: 'center',
        padding: '3px 10px',
        borderRadius: 7,
        background: isDark ? '#222830' : '#ffffff',
        border: `1px solid ${isDark ? '#2f3844' : '#e2e8f0'}`,
        color: isDark ? '#cbd5e1' : '#475569',
        fontSize: 12,
        fontWeight: 500,
        lineHeight: '18px'
      },
      '.payment-chip-symbol': {
        display: 'inline-flex',
        alignItems: 'center',
        padding: '3px 9px',
        borderRadius: 7,
        background: isDark ? '#baf640' : '#14171a',
        border: `1px solid ${isDark ? '#baf640' : '#14171a'}`,
        color: isDark ? '#111618' : '#baf640',
        fontSize: 12,
        fontWeight: 600,
        lineHeight: '18px',
        letterSpacing: '0.02em'
      },
      '.payment-empty-text': {
        fontSize: 13,
        color: '#64748b',
        lineHeight: '20px'
      }
    },
    '.payment-options': {
      marginTop: 28,
      borderTop: `1px solid ${isDark ? '#262c33' : '#e5e7eb'}`,
      paddingTop: 22
    },
    '.payment-options-title': {
      fontSize: 15,
      fontWeight: 600,
      color: isDark ? '#f3f4f6' : '#111827',
      marginBottom: 16
    },
    '@media (max-width: 767px)': {
      '.payment-entry-grid': { gridTemplateColumns: '1fr', gap: 14 }
    }
  }))
  const navigate = (method: Wallet.fundsMethodPageListItem) =>
    push(
      appendHideParamIfNeeded(
        `${mobile ? '/app' : ''}/${mobile && direction === 'withdrawal' ? 'withdraw' : direction}/process/${paymentMethodId(method)}${
          accountId ? `?tradeAccountId=${encodeURIComponent(accountId)}` : ''
        }`
      )
    )
  const groups = expanded ? paymentGroups(methods, expanded === 'Crypto') : []
  return (
    <div className={style}>
      <div className="payment-entry-grid">
        {['Fiat', 'Crypto'].map((type) => {
          const options = paymentGroups(methods, type === 'Crypto')
          const ready = options.length > 0
          const isCrypto = type === 'Crypto'
          const isActive = unlocked && ready
          return (
            <button
              type="button"
              key={type}
              className="payment-entry"
              disabled={!isActive}
              onClick={() => (options.length === 1 ? navigate(options[0][0]) : setExpanded(type))}
            >
              <span className="payment-entry-heading">
                <span className="payment-entry-icon">{isCrypto ? <CryptoIcon /> : <FiatIcon />}</span>
                <span className="payment-entry-meta">
                  <span className="payment-entry-title">{paymentCategoryLabel(type, intl.locale)}</span>
                </span>
                {!unlocked ? (
                  <span className="payment-entry-action payment-entry-action-locked">
                    <LockIcon />
                  </span>
                ) : ready ? (
                  <span className="payment-entry-action">
                    <ChevronIcon />
                  </span>
                ) : null}
              </span>
              <span className="payment-entry-footer">
                {!ready ? (
                  <span className="payment-empty-text">
                    <FormattedMessage id="mt.paymentNoChannels" defaultMessage="No payment methods are currently available" />
                  </span>
                ) : !isCrypto ? (
                  options.map((group) => (
                    <span className="payment-chip" key={paymentMethodId(group[0])}>
                      {paymentChannelLabel(group[0], intl.locale)}
                    </span>
                  ))
                ) : (
                  options.map((group) => (
                    <span className="inline-flex flex-wrap items-center gap-2" key={paymentMethodId(group[0])}>
                      {group[0].symbol && <span className="payment-chip-symbol">{group[0].symbol}</span>}
                      {group.map((item) => (
                        <span className="payment-chip" key={paymentMethodId(item)}>
                          {paymentNetworkName(item)}
                        </span>
                      ))}
                    </span>
                  ))
                )}
              </span>
            </button>
          )
        })}
      </div>
      {groups.length > 1 && (
        <div className="payment-options">
          <div className="payment-options-title">{paymentCategoryLabel(expanded, intl.locale)}</div>
          <div className="payment-entry-grid">
            {groups.map((group) => (
              <button
                type="button"
                className="payment-entry"
                key={paymentMethodId(group[0])}
                onClick={() => navigate(group[0])}
                disabled={!unlocked}
              >
                <span className="payment-entry-heading">
                  <span className="payment-entry-meta">
                    <span className="payment-entry-title">
                      {expanded === 'Crypto' ? group[0].symbol : paymentChannelLabel(group[0], intl.locale)}
                    </span>
                  </span>
                  <span className="payment-entry-action">
                    <ChevronIcon />
                  </span>
                </span>
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
