import CryptoDepositAmountStep from './CryptoDepositAmountStep'
import CryptoDepositPaymentStep from './CryptoDepositPaymentStep'
import { Tag, Steps } from 'antd'
import { Form, Alert } from 'antd'
import { FormattedMessage, useIntl, useModel, useSearchParams } from '@umijs/max'
import { forwardRef, useEffect, useImperativeHandle, useMemo, useRef, useState } from 'react'
import { observer } from 'mobx-react'
import Button from '@/components/Base/Button'
import { stores, useStores } from '@/context/mobxProvider'
import useDepositAccount from '@/hooks/useDepositAccount'
import { generateDepositOrder, getDepositOrderDetail } from '@/services/api/wallet'
import { acceptsDepositAmount, paymentMethodId } from '@/utils/paymentFlow'
import { isOwnedDepositAccountId } from '@/utils/depositAccount'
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
  const eligible = networks.filter((m) => acceptsDepositAmount(m, amount))
  const disabled =
    loading ||
    !isOwnedDepositAccountId(account, accounts) ||
    !eligible.length ||
    (phase > 0 && (!order || remaining <= 0 || status !== 'WAIT'))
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
      <div className="flex items-center justify-between mb-7">
        <Tag className="!px-3 !py-1 !rounded-md !m-0">Crypto · {asset}</Tag>
        <Button type="text" onClick={() => push(mobile ? '/app/deposit?category=Fiat' : '/deposit?category=Fiat')}>
          Fiat
        </Button>
      </div>
      <Steps
        className="!mb-8 max-w-[600px]"
        current={phase}
        size="small"
        items={[{ title: t('paymentDepositAmount', 'Deposit amount') }, { title: t('paymentNetwork', 'Blockchain network') }]}
      />
      <Form
        form={form}
        layout="vertical"
        initialValues={{ toAccountId: initialAccount }}
        onValuesChange={() => {
          if (phase > 0) clearPayment()
        }}
      >
        {phase === 0 ? (
          <CryptoDepositAmountStep
            form={form}
            networks={networks}
            asset={asset}
            assets={assets as string[]}
            disabled={disabled}
            mobile={mobile}
            hideActions={hideActions}
            next={next}
            onAssetChange={(value) => {
              setAsset(value)
              clearPayment()
            }}
          />
        ) : (
          <CryptoDepositPaymentStep
            amount={amount}
            asset={asset}
            networks={networks}
            selected={selected}
            order={order}
            remaining={remaining}
            status={status}
            loading={loading}
            canvasRef={canvasRef}
            hideActions={hideActions}
            loadNetwork={loadNetwork}
            clearPayment={clearPayment}
            download={download}
            onRecords={() => push(recordUrl)}
          />
        )}
        {error && <Alert className="mt-5" type="error" showIcon message={error} />}
      </Form>
    </div>
  )
}
export default observer(forwardRef(CryptoDepositForm))
