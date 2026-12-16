import { Alert, Spin } from 'antd'
import { FormattedMessage, useIntl } from '@umijs/max'
import { RefObject } from 'react'
import { QRCodeCanvas } from 'qrcode.react'
import Button from '@/components/Base/Button'
import BubbleSpinner from '@/components/Base/BubbleSpinner'
import { copyToClipboard, formatNum } from '@/utils'
import { acceptsDepositAmount, paymentMethodId, paymentNetworkName } from '@/utils/paymentFlow'

type Props = {
  amount: unknown
  asset: string
  networks: Wallet.fundsMethodPageListItem[]
  selected?: string
  order?: Wallet.GenerateDepositOrderDetailResult
  remaining: number
  status: string
  loading: boolean
  canvasRef: RefObject<HTMLDivElement>
  hideActions?: boolean
  loadNetwork: (method: Wallet.fundsMethodPageListItem) => void
  clearPayment: () => void
  download: () => void
  onRecords: () => void
}
export default function CryptoDepositPaymentStep({
  amount,
  asset,
  networks,
  selected,
  order,
  remaining,
  status,
  loading,
  canvasRef,
  hideActions,
  loadNetwork,
  clearPayment,
  download,
  onRecords
}: Props) {
  const intl = useIntl()
  const t = (id: string, fallback: string, values?: Record<string, any>) =>
    intl.formatMessage({ id: `mt.${id}`, defaultMessage: fallback }, values)
  const active = networks.find((m) => paymentMethodId(m) === selected)
  const displayAmount = (value: unknown) =>
    value === null || value === undefined || !Number.isFinite(Number(value))
      ? '—'
      : formatNum(value, { precision: Math.max(2, Math.min(6, String(Number(value)).split('.')[1]?.length || 0)) })
  return (
    <>
      <div className="flex flex-wrap gap-4 items-start justify-between rounded-xl border border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] p-6 mb-6">
        <div>
          <div className="text-secondary mb-2">{t('paymentOrderAmount', 'Order amount')}</div>
          <div className="text-3xl font-semibold">{displayAmount(order?.baseOrderAmount ?? amount)} USD</div>
        </div>
        <div className="text-right text-sm">
          <div className="text-secondary break-all">{order?.orderNo || '—'}</div>
          {order && (
            <div className="mt-3">
              {t('paymentExpires', 'Expires in {time}', {
                time: `${Math.floor(remaining / 60)}:${String(remaining % 60).padStart(2, '0')}`
              })}
            </div>
          )}
        </div>
      </div>
      <div className="flex gap-3 flex-wrap mb-6" role="tablist" aria-label={t('paymentNetwork', 'Network')}>
        {networks.map((network) => (
          <Button
            htmlType="button"
            role="tab"
            aria-selected={selected === paymentMethodId(network)}
            key={paymentMethodId(network)}
            disabled={loading || !acceptsDepositAmount(network, amount)}
            title={`${network.singleAmountMin}–${network.singleAmountMax} USD`}
            onClick={() => loadNetwork(network)}
            className={`!h-[40px] !px-5 !rounded-lg disabled:opacity-40 transition-colors ${
              selected === paymentMethodId(network)
                ? '!bg-[#ecfccb] !text-[#14171a] !border-[#84cc16] dark:!bg-[#baf640] dark:!text-[#111618] dark:!border-[#baf640]'
                : '!bg-white !border-[#e2e8f0] !text-[#334155] dark:!bg-[#222830] dark:!border-[#2f3844] dark:!text-[#e2e8f0]'
            }`}
          >
            {paymentNetworkName(network)}
          </Button>
        ))}
      </div>
      {networks
        .filter((network) => !acceptsDepositAmount(network, amount))
        .map((network) => (
          <div className="text-secondary text-sm mb-4" key={`limit-${paymentMethodId(network)}`}>
            {t('paymentNetworkDisabled', '{network} requires {min}–{max} USD. Edit the amount to use this network.', {
              network: paymentNetworkName(network),
              min: displayAmount(network.singleAmountMin),
              max: displayAmount(network.singleAmountMax)
            })}
          </div>
        ))}
      {loading && (
        <div className="text-center py-16">
          <Spin indicator={<BubbleSpinner size={24} />} />
        </div>
      )}
      {order && active && (
        <>
          <div className="grid grid-cols-1 md:grid-cols-[220px_1fr] gap-7 border border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] rounded-xl p-5 md:p-6">
            <div ref={canvasRef} className="flex flex-col items-center justify-center">
              {remaining > 0 && status === 'WAIT' ? (
                <div className="p-2.5 rounded-xl bg-white">
                  <QRCodeCanvas value={order.address || ''} size={200} level="H" />
                </div>
              ) : (
                <div className="w-[200px] h-[200px] flex items-center justify-center rounded-xl bg-[#f8fafc] dark:bg-[#222830] text-secondary">
                  {status === 'SUCCESS' ? t('paymentReceived', 'Deposit received') : t('paymentExpired', 'Order expired')}
                </div>
              )}
            </div>
            <div className="min-w-0">
              <div className="text-secondary mb-3">{t('paymentSend', 'Send exactly')}</div>
              <div className="text-3xl font-semibold mb-5">
                {displayAmount(order.orderAmount)} <span className="text-lg">{asset}</span>
              </div>
              <div className="border border-[#e2e8f0] dark:border-[#2b333d] bg-[#f8fafc] dark:bg-[#161a1e] rounded-xl p-4 break-all">
                <div className="text-secondary text-sm mb-2">
                  <FormattedMessage id="mt.chongbidizhi" />
                </div>
                {order.address}
              </div>
              <Button className="mt-4" disabled={remaining <= 0 || status !== 'WAIT'} onClick={() => copyToClipboard(order.address || '')}>
                <FormattedMessage id="mt.fuzhi" />
              </Button>
            </div>
          </div>
          <dl className="text-sm my-6 space-y-3">
            <div className="flex justify-between gap-4">
              <dt className="text-secondary">{t('paymentExchangeRate', 'Exchange rate')}</dt>
              <dd>
                1 USD ≈{' '}
                {formatNum(Number(order.exchangeRate) * (1 + Number(order.exchangeDifferencePercentage || 0) / 100), {
                  precision: 6
                })}{' '}
                {asset}
              </dd>
            </div>
            <div className="flex justify-between gap-4">
              <dt className="text-secondary">
                <FormattedMessage id="mt.shouxufei" />
              </dt>
              <dd>{displayAmount(order.baseHandlingFee)} USD</dd>
            </div>
            <div className="flex justify-between gap-4">
              <dt className="text-secondary">{t('paymentEstimatedCredit', 'Estimated account credit')}</dt>
              <dd>{displayAmount(order.baseOrderAmount)} USD</dd>
            </div>
          </dl>
          <Alert
            type="warning"
            showIcon
            message={t(
              'paymentNetworkWarning',
              'Only send {asset} on {network}. Other assets or networks cannot be credited automatically.',
              { asset, network: paymentNetworkName(active) }
            )}
          />
          {status === 'SUCCESS' && (
            <Alert
              className="mt-4"
              type="success"
              showIcon
              message={`${t('paymentReceived', 'Deposit received')} · ${displayAmount(order.baseReceiptAmount)} USD`}
            />
          )}
          {(remaining <= 0 || status === 'FAIL') && status !== 'SUCCESS' && (
            <Alert
              className="mt-4"
              type="info"
              message={t(
                'paymentExpiredInfo',
                'This order has expired. Do not use it for a new transfer. Transfers already sent will be checked by support.'
              )}
            />
          )}
        </>
      )}
      <div className="flex flex-wrap gap-3 mt-6">
        <Button disabled={loading} onClick={() => clearPayment()}>
          {t('paymentEditAmount', 'Edit amount')}
        </Button>
        {!hideActions && (
          <Button disabled={!order || remaining <= 0 || status !== 'WAIT'} onClick={download}>
            <FormattedMessage id="mt.xiazaierweima" />
          </Button>
        )}
        <Button onClick={onRecords}>
          <FormattedMessage id="mt.chakanjindu" />
        </Button>
      </div>
    </>
  )
}
