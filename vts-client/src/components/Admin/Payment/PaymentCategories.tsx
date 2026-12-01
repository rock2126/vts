import { BankOutlined, WalletOutlined, RightOutlined, LockOutlined } from '@ant-design/icons'
import { FormattedMessage, useSearchParams } from '@umijs/max'
import { useState } from 'react'
import { getEnv } from '@/env'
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
  const [category, setCategory] = useState<string>(search.get('category') || '')
  const active = category || (methods.some((method) => method.paymentType === 'CHAIN') ? 'Crypto' : 'Fiat')
  const groups = paymentGroups(methods, active === 'Crypto')
  return (
    <div className="w-full max-w-[1050px]">
      <div role="tablist" aria-label="Fiat / Crypto" className="flex border-b border-gray-150 mb-6">
        {['Fiat', 'Crypto'].map((type) => (
          <button
            key={type}
            type="button"
            role="tab"
            aria-selected={active === type}
            onClick={() => setCategory(type)}
            className={`flex-1 py-4 text-lg font-semibold border-b-2 ${
              active === type ? 'border-primary text-primary' : 'border-transparent text-secondary'
            }`}
          >
            {type}
          </button>
        ))}
      </div>
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {groups.map((group) => {
          const method = group[0]
          return (
            <button
              key={paymentMethodId(method)}
              type="button"
              disabled={!unlocked}
              onClick={() =>
                push(
                  appendHideParamIfNeeded(
                    `${mobile ? '/app' : ''}/${mobile && direction === 'withdrawal' ? 'withdraw' : direction}/process/${paymentMethodId(
                      method
                    )}${accountId ? `?tradeAccountId=${encodeURIComponent(accountId)}` : ''}`
                  )
                )
              }
              className="flex items-center gap-4 border border-gray-150 rounded-2xl p-6 text-left hover:border-primary disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <span className="w-12 h-12 bg-gray-50 rounded-full flex items-center justify-center text-xl">
                {active === 'Crypto' ? <WalletOutlined /> : <BankOutlined />}
              </span>
              <span className="flex-1">
                <span className="block text-primary text-lg font-semibold">
                  {active === 'Crypto' ? method.symbol : method.channelRevealName}
                </span>
                <span className="block text-secondary text-sm mt-1">
                  {active === 'Crypto' ? group.map(paymentNetworkName).join(' / ') : method.symbol}
                </span>
              </span>
              {unlocked ? <RightOutlined /> : <LockOutlined />}
            </button>
          )
        })}
      </div>
      {!groups.length && (
        <div className="text-secondary text-center py-10">
          <FormattedMessage id="mt.paymentNoChannels" defaultMessage="No payment methods are currently available" />
        </div>
      )}
    </div>
  )
}
