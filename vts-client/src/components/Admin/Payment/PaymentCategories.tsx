import { BankOutlined, WalletOutlined, RightOutlined, LockOutlined } from '@ant-design/icons'
import { FormattedMessage, useSearchParams } from '@umijs/max'
import { Button } from 'antd'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { useState } from 'react'
import { paymentGroups, paymentMethodId, paymentNetworkName } from '@/utils/paymentFlow'
import { push } from '@/utils/navigator'
import { appendHideParamIfNeeded } from '@/utils/request'

type Props = {
  methods: Wallet.fundsMethodPageListItem[]
  direction: 'deposit' | 'withdrawal'
  unlocked: boolean
  accountId?: string
  mobile?: boolean
}

export default function PaymentCategories({ methods, direction, unlocked, accountId, mobile }: Props) {
  const [search] = useSearchParams()
  const [expanded, setExpanded] = useState(search.get('category') || '')
  const style = useEmotionCss(({ token }) => ({
    maxWidth: 1050,
    '.payment-entry-grid': { display: 'grid', gridTemplateColumns: 'repeat(2, minmax(0, 1fr))', gap: 24 },
    '.payment-entry': {
      display: 'block',
      width: '100%',
      height: 'auto',
      padding: 0,
      textAlign: 'left',
      whiteSpace: 'normal',
      borderRadius: 12,
      boxShadow: 'none',
      overflow: 'hidden',
      background: token.colorBgContainer,
      border: `1px solid ${token.colorBorderSecondary}`,
      color: token.colorText,
      '> span': { display: 'block', width: '100%' },
      '&:not(:disabled):hover': { borderColor: token.colorTextSecondary, color: token.colorText, background: token.colorBgContainer },
      '&:disabled': { opacity: 0.5, background: token.colorBgContainer },
      '.payment-entry-heading': { display: 'flex', alignItems: 'center', gap: 14, padding: '24px 24px 20px' },
      '.payment-entry-icon': {
        width: 42,
        height: 42,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        borderRadius: 10,
        background: token.colorFillQuaternary,
        fontSize: 24
      },
      '.payment-entry-title': { flex: 1, fontSize: 18, fontWeight: 600 },
      '.payment-entry-description': {
        display: 'block',
        borderTop: `1px solid ${token.colorBorderSecondary}`,
        padding: '16px 24px',
        color: token.colorTextSecondary,
        fontSize: 13,
        lineHeight: '22px',
        minHeight: 55
      }
    },
    '.payment-options': { marginTop: 28, borderTop: `1px solid ${token.colorBorderSecondary}`, paddingTop: 24 },
    '@media (max-width: 767px)': { '.payment-entry-grid': { gridTemplateColumns: '1fr', gap: 14 } }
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
          return (
            <Button
              key={type}
              className="payment-entry"
              disabled={!unlocked || !ready}
              onClick={() => (options.length === 1 ? navigate(options[0][0]) : setExpanded(type))}
            >
              <span className="payment-entry-heading">
                <span className="payment-entry-icon">{type === 'Fiat' ? <BankOutlined /> : <WalletOutlined />}</span>
                <span className="payment-entry-title">{type}</span>
                {!unlocked ? <LockOutlined /> : ready ? <RightOutlined /> : null}
              </span>
              <span className="payment-entry-description">
                {!ready ? (
                  <FormattedMessage id="mt.paymentNoChannels" defaultMessage="No payment methods are currently available" />
                ) : type === 'Fiat' ? (
                  options.map((group) => group[0].channelRevealName).join(' / ')
                ) : (
                  options.map((group) => `${group[0].symbol} · ${group.map(paymentNetworkName).join(' / ')}`).join(' · ')
                )}
              </span>
            </Button>
          )
        })}
      </div>
      {groups.length > 1 && (
        <div className="payment-options">
          <div className="text-base font-medium mb-4">{expanded}</div>
          <div className="payment-entry-grid">
            {groups.map((group) => (
              <Button className="payment-entry" key={paymentMethodId(group[0])} onClick={() => navigate(group[0])} disabled={!unlocked}>
                <span className="payment-entry-heading">
                  <span className="payment-entry-title">{expanded === 'Crypto' ? group[0].symbol : group[0].channelRevealName}</span>
                  <RightOutlined />
                </span>
              </Button>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
