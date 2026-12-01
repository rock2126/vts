import { Form, Input, Select, Alert, Spin } from 'antd'
import { FormattedMessage, useIntl, useModel, useSearchParams } from '@umijs/max'
import { forwardRef, useEffect, useImperativeHandle, useMemo, useRef, useState } from 'react'
import { observer } from 'mobx-react'
import { QRCodeCanvas } from 'qrcode.react'
import Button from '@/components/Base/Button'
import { stores, useStores } from '@/context/mobxProvider'
import useDepositAccount from '@/hooks/useDepositAccount'
import TransferToFormSelectItem from '@/pages/admin/deposit/process/comp/TransferToFormSelectItem'
import { generateDepositOrder, getDepositOrderDetail } from '@/services/api/wallet'
import { acceptsDepositAmount, paymentMethodId, paymentNetworkName, validDepositAmount } from '@/utils/paymentFlow'
import { isOwnedDepositAccountId } from '@/utils/depositAccount'
import { copyToClipboard, formatNum } from '@/utils'
import { push } from '@/utils/navigator'

type Props = {
  methodId: string
  mobile?: boolean
  hideActions?: boolean
  onDisabledChange?: (disabled: boolean) => void
  onStepChange?: (step: number) => void
}

function CryptoDepositForm({ methodId, mobile, hideActions, onDisabledChange, onStepChange }: Props, ref: any) {
  const intl = useIntl()
  const t = (id: string, fallback: string, values?: Record<string, any>) =>
    intl.formatMessage({ id: `mt.${id}`, defaultMessage: fallback }, values)
  const [form] = Form.useForm()
  const { initialState } = useModel('@@initialState')
  const accounts = initialState?.currentUser?.accountList || []
  const { trade } = useStores()
  const [search] = useSearchParams()
  const initialAccount = useDepositAccount(form, search.get('tradeAccountId'), trade.currentAccountInfo.id, accounts)
  const amount = Form.useWatch('amount', form)
  const account = Form.useWatch('toAccountId', form)
  const methods = stores.wallet.depositMethods
  const initialMethod = methods.find((m) => paymentMethodId(m) === methodId)
  const [asset, setAsset] = useState(initialMethod?.symbol || 'USDT')
  const networks = methods.filter((m) => m.paymentType === 'CHAIN' && m.symbol === asset)
  const assets = Array.from(
    new Set(
      methods
        .filter((m) => m.paymentType === 'CHAIN')
        .map((m) => m.symbol)
        .filter(Boolean)
    )
  )
  const [phase, setPhase] = useState(0)
  const [selected, setSelected] = useState<string>()
  const [order, setOrder] = useState<Wallet.GenerateDepositOrderDetailResult>()
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [remaining, setRemaining] = useState(0)
  const [status, setStatus] = useState('WAIT')
  const generation = useRef(0)
  const busy = useRef(false)
  const canvasRef = useRef<HTMLDivElement>(null)
  const active = networks.find((m) => paymentMethodId(m) === selected)
  const eligible = networks.filter((m) => acceptsDepositAmount(m, amount))
  const disabled =
    loading ||
    !isOwnedDepositAccountId(account, accounts) ||
    !eligible.length ||
    (phase > 0 && (!order || remaining <= 0 || status !== 'WAIT'))
  const minimum = networks.length ? Math.min(...networks.map((m) => Number(m.singleAmountMin))) : 0
  const maximum = networks.length ? Math.max(...networks.map((m) => Number(m.singleAmountMax))) : 0
  const go = (step: number) => {
    setPhase(step)
    onStepChange?.(step)
  }
  const clearPayment = () => {
    generation.current += 1
    setOrder(undefined)
    setSelected(undefined)
    setError('')
    setStatus('WAIT')
    go(0)
  }

  useEffect(() => {
    onDisabledChange?.(disabled)
  }, [disabled, onDisabledChange])
  useEffect(
    () => () => {
      generation.current += 1
    },
    []
  )

  const loadNetwork = async (network: Wallet.fundsMethodPageListItem) => {
    if (busy.current || !acceptsDepositAmount(network, form.getFieldValue('amount'))) return
    busy.current = true
    const request = ++generation.current
    const values = form.getFieldsValue(true)
    setLoading(true)
    setError('')
    setOrder(undefined)
    setSelected(paymentMethodId(network))
    setStatus('WAIT')
    try {
      const query = { channelId: paymentMethodId(network), tradeAccountId: String(values.toAccountId) }
      let result = await getDepositOrderDetail(query)
      if (!result.success) throw new Error(result.msg || t('depositRequestFailed', 'Unable to load the deposit order. Please try again.'))
      if (!result.data?.id) {
        const created = await generateDepositOrder({
          tradeAccountId: values.toAccountId,
          channelId: query.channelId,
          baseOrderAmount: values.amount
        })
        if (!created.success || !created.data?.id)
          throw new Error(created.msg || t('depositRequestFailed', 'Unable to load the deposit order. Please try again.'))
        result = await getDepositOrderDetail({ id: String(created.data.id) })
      }
      if (request !== generation.current) return
      const data = result.data
      if (!result.success || !data?.address)
        throw new Error(result.msg || t('depositAddressUnavailable', 'No deposit address was returned. Please contact support.'))
      if (!Number(data.baseOrderAmount) || Number(data.baseOrderAmount) !== Number(values.amount) || Number(data.orderAmount) <= 0)
        throw new Error(
          t('paymentExistingAmount', 'This network has an unfinished order for another amount. Review that order or wait for it to expire.')
        )
      if (String(data.tradeAccountId) !== String(values.toAccountId) || String(data.channelId) !== query.channelId)
        throw new Error(t('depositRequestFailed', 'Unable to load the deposit order. Please try again.'))
      setOrder(data)
      go(1)
    } catch (e: any) {
      if (request === generation.current)
        setError(e.message || t('depositRequestFailed', 'Unable to load the deposit order. Please try again.'))
    } finally {
      busy.current = false
      if (request === generation.current) setLoading(false)
    }
  }

  const next = async () => {
    try {
      await form.validateFields()
      const available = networks.filter((m) => acceptsDepositAmount(m, form.getFieldValue('amount')))
      const preferred = available.find((m) => paymentMethodId(m) === methodId) || available[0]
      if (preferred) {
        go(1)
        await loadNetwork(preferred)
      }
    } catch {
      /* Field errors are rendered by Form. */
    }
  }
  const download = () => {
    if (!order || remaining <= 0) return
    const canvas = canvasRef.current?.querySelector('canvas')
    if (!canvas) return
    const a = document.createElement('a')
    a.href = canvas.toDataURL('image/png')
    a.download = 'deposit-address.png'
    a.click()
  }
  useImperativeHandle(ref, () => ({ onSubmit: next, download }))

  const expires = useMemo(
    () => (order ? new Date(String(order.createTime).replace(' ', 'T')).getTime() + Number(order.canncelOrderTime || 5) * 60000 : 0),
    [order]
  )
  useEffect(() => {
    if (!order) return
    const tick = () => setRemaining(Math.max(0, Math.ceil((expires - Date.now()) / 1000)))
    tick()
    const timer = setInterval(tick, 1000)
    return () => clearInterval(timer)
  }, [expires, order])

  // Poll the owned order detail, rather than treating provider acceptance as account credit.
  useEffect(() => {
    if (!order?.id) return
    let cancelled = false
    const check = async () => {
      const result = await getDepositOrderDetail({ id: String(order.id) })
      if (cancelled || !result.success) return
      const value = String(result.data?.status || 'WAIT')
      setStatus(value)
      if (value === 'SUCCESS') setOrder((old) => (old ? { ...old, baseReceiptAmount: result.data?.baseReceiptAmount } : old))
    }
    const timer = setInterval(check, 5000)
    return () => {
      cancelled = true
      clearInterval(timer)
    }
  }, [order?.id])

  const recordUrl = mobile ? '/app/record/payment?key=deposit' : '/record?key=deposit'
  return (
    <div className="max-w-[1060px] mx-auto w-full">
      <div className="flex border-b border-gray-150 mb-8">
        <button
          type="button"
          onClick={() => push(mobile ? '/app/deposit?category=Fiat' : '/deposit?category=Fiat')}
          className="flex-1 py-4 text-secondary"
        >
          Fiat
        </button>
        <div className="flex-1 py-4 text-primary font-semibold text-center border-b-2 border-primary">Crypto</div>
      </div>
      <Form
        form={form}
        layout="vertical"
        initialValues={{ toAccountId: initialAccount }}
        onValuesChange={() => {
          if (phase > 0) clearPayment()
        }}
      >
        {phase === 0 ? (
          <>
            <div className="max-w-[600px] mx-auto">
              <TransferToFormSelectItem form={form} />
            </div>
            {assets.length > 1 && (
              <Select
                value={asset}
                onChange={(value) => {
                  setAsset(value)
                  clearPayment()
                }}
                options={assets.map((value) => ({ value, label: value }))}
                className="w-full max-w-[600px] mb-5"
              />
            )}
            <div className="text-secondary text-center mt-8 mb-3">{t('paymentDepositAmount', 'Deposit amount')}</div>
            <Form.Item
              name="amount"
              rules={[
                {
                  validator: async (_, value) => {
                    if (!validDepositAmount(value))
                      throw new Error(t('paymentAmountRequired', 'Enter a positive amount with up to six decimal places'))
                    if (!networks.some((m) => acceptsDepositAmount(m, value)))
                      throw new Error(
                        t('paymentAmountLimits', 'No network supports this amount. Limits: {min}–{max} USD', { min: minimum, max: maximum })
                      )
                  }
                }
              ]}
            >
              <Input
                autoComplete="off"
                inputMode="decimal"
                aria-label={t('paymentDepositAmount', 'Deposit amount')}
                suffix="USD"
                className="text-center font-semibold"
                style={{ fontSize: mobile ? 40 : 60, height: mobile ? 80 : 104, border: 0, boxShadow: 'none' }}
                placeholder="0.00"
              />
            </Form.Item>
            <div className="grid grid-cols-4 gap-3 my-6">
              {[5, 10, 50, 200].map((value) => (
                <button
                  key={value}
                  type="button"
                  className={`py-4 rounded-xl border font-semibold ${
                    Number(amount) === value ? 'border-primary bg-white' : 'border-transparent bg-gray-50'
                  }`}
                  disabled={!networks.some((m) => acceptsDepositAmount(m, value))}
                  onClick={() => {
                    form.setFieldValue('amount', String(value))
                    form.validateFields(['amount']).catch(() => {})
                  }}
                >
                  ${value}
                </button>
              ))}
            </div>
            <div className="bg-gray-50 rounded-2xl p-6 flex items-center justify-between">
              <div>
                <div className="font-semibold text-lg">{asset}</div>
                <div className="text-secondary mt-1">{networks.map(paymentNetworkName).join(' / ')}</div>
              </div>
              <span className="text-primary">✓</span>
            </div>
            <p className="text-secondary text-sm mt-5 mb-8">
              {t(
                'paymentNetworkNext',
                'Select a network on the next step. Its limits, fees and payment amount will be shown before you transfer.'
              )}
            </p>
            {!hideActions && (
              <Button type="primary" className="w-full" height={50} disabled={disabled} onClick={next}>
                <FormattedMessage id="mt.jixu" />
              </Button>
            )}
          </>
        ) : (
          <>
            <div className="flex flex-wrap gap-4 items-start justify-between rounded-2xl bg-gray-50 p-6 mb-6">
              <div>
                <div className="text-secondary mb-2">{t('paymentOrderAmount', 'Order amount')}</div>
                <div className="text-3xl font-semibold">{formatNum(amount, { precision: 6 })} USD</div>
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
                <button
                  type="button"
                  role="tab"
                  aria-selected={selected === paymentMethodId(network)}
                  key={paymentMethodId(network)}
                  disabled={loading || !acceptsDepositAmount(network, amount)}
                  title={`${network.singleAmountMin}–${network.singleAmountMax} USD`}
                  onClick={() => loadNetwork(network)}
                  className={`px-5 py-3 rounded-xl border disabled:opacity-40 ${
                    selected === paymentMethodId(network) ? 'bg-primary text-white border-primary' : 'border-gray-150 text-primary'
                  }`}
                >
                  {paymentNetworkName(network)}
                </button>
              ))}
            </div>
            {loading && (
              <div className="text-center py-16">
                <Spin />
              </div>
            )}
            {order && active && (
              <>
                <div className="grid grid-cols-1 md:grid-cols-[220px_1fr] gap-7 border border-gray-150 rounded-2xl p-5 md:p-7">
                  <div ref={canvasRef} className="flex flex-col items-center justify-center">
                    {remaining > 0 && status === 'WAIT' ? (
                      <QRCodeCanvas value={order.address || ''} size={200} level="H" />
                    ) : (
                      <div className="w-[200px] h-[200px] flex items-center justify-center bg-gray-50 text-secondary">
                        {status === 'SUCCESS' ? t('paymentReceived', 'Deposit received') : t('paymentExpired', 'Order expired')}
                      </div>
                    )}
                  </div>
                  <div className="min-w-0">
                    <div className="text-secondary mb-3">{t('paymentSend', 'Send exactly')}</div>
                    <div className="text-3xl font-semibold mb-5">
                      {formatNum(order.orderAmount, { precision: 6 })} <span className="text-lg">{asset}</span>
                    </div>
                    <div className="border border-gray-150 rounded-xl p-4 break-all">
                      <div className="text-secondary text-sm mb-2">
                        <FormattedMessage id="mt.chongbidizhi" />
                      </div>
                      {order.address}
                    </div>
                    <Button
                      className="mt-4"
                      disabled={remaining <= 0 || status !== 'WAIT'}
                      onClick={() => copyToClipboard(order.address || '')}
                    >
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
                    <dd>{formatNum(order.baseHandlingFee, { precision: 6 })} USD</dd>
                  </div>
                  <div className="flex justify-between gap-4">
                    <dt className="text-secondary">{t('paymentEstimatedCredit', 'Estimated account credit')}</dt>
                    <dd>{formatNum(order.baseOrderAmount, { precision: 6 })} USD</dd>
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
                    message={`${t('paymentReceived', 'Deposit received')} · ${formatNum(order.baseReceiptAmount, { precision: 6 })} USD`}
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
              <Button onClick={() => push(recordUrl)}>
                <FormattedMessage id="mt.chakanjindu" />
              </Button>
            </div>
          </>
        )}
        {error && <Alert className="mt-5" type="error" showIcon message={error} />}
      </Form>
    </div>
  )
}
export default observer(forwardRef(CryptoDepositForm))
