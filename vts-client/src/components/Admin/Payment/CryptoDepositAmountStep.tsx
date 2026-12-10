import { Form, Input, Select, FormInstance, Card } from 'antd'
import { FormattedMessage, useIntl } from '@umijs/max'
import Button from '@/components/Base/Button'
import TransferToFormSelectItem from '@/pages/admin/deposit/process/comp/TransferToFormSelectItem'
import { acceptsDepositAmount, paymentNetworkName, validDepositAmount } from '@/utils/paymentFlow'

type Props = {
  form: FormInstance
  networks: Wallet.fundsMethodPageListItem[]
  assets: string[]
  asset: string
  disabled: boolean
  mobile?: boolean
  hideActions?: boolean
  next: () => void
  onAssetChange: (value: string) => void
}
export default function CryptoDepositAmountStep({
  form,
  networks,
  assets,
  asset,
  disabled,
  mobile,
  hideActions,
  next,
  onAssetChange
}: Props) {
  const intl = useIntl()
  const t = (id: string, fallback: string, values?: Record<string, any>) =>
    intl.formatMessage({ id: `mt.${id}`, defaultMessage: fallback }, values)
  const amount = Form.useWatch('amount', form)
  const minimum = networks.length ? Math.min(...networks.map((m) => Number(m.singleAmountMin))) : 0
  const maximum = networks.length ? Math.max(...networks.map((m) => Number(m.singleAmountMax))) : 0
  return (
    <div className="grid grid-cols-1 lg:grid-cols-[500px_1fr] gap-8 items-start">
      <Card className="!rounded-xl" styles={{ body: { padding: 24 } }}>
        <div className="mb-6">
          <TransferToFormSelectItem form={form} />
        </div>
        {assets.length > 1 && (
          <Select
            value={asset}
            onChange={(value) => {
              onAssetChange(value)
            }}
            options={assets.map((value) => ({ value, label: value }))}
            className="w-full max-w-[600px] mb-5"
          />
        )}
        <div className="text-sm text-primary font-medium mb-3">{t('paymentDepositAmount', 'Deposit amount')}</div>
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
            className="font-medium"
            style={{ fontSize: 24, height: 52 }}
            placeholder="0.00"
          />
        </Form.Item>
        <div className="grid grid-cols-4 gap-3 my-6">
          {[5, 10, 50, 200].map((value) => (
            <Button
              key={value}
              htmlType="button"
              className={`!h-[40px] !rounded-lg !font-medium transition-colors ${
                Number(amount) === value
                  ? '!border-[#84cc16] !bg-[#ecfccb] !text-[#14171a] dark:!border-[#baf640] dark:!bg-[rgba(186,246,64,0.16)] dark:!text-[#baf640]'
                  : '!bg-[#f8fafc] !border-[#e2e8f0] !text-[#334155] hover:!border-[#94a3b8] dark:!bg-[#222830] dark:!border-[#2f3844] dark:!text-[#e2e8f0] dark:hover:!border-[#475569]'
              }`}
              disabled={!networks.some((m) => acceptsDepositAmount(m, value))}
              onClick={() => {
                form.setFieldValue('amount', String(value))
                form.validateFields(['amount']).catch(() => {})
              }}
            >
              ${value}
            </Button>
          ))}
        </div>
        <div className="rounded-lg border border-[#e2e8f0] dark:border-[#2b333d] bg-[#f8fafc] dark:bg-[#161a1e] p-4 flex items-center justify-between">
          <div>
            <div className="font-semibold text-lg text-[#111827] dark:text-[#f8fafc]">{asset}</div>
            <div className="text-secondary mt-1">{networks.map(paymentNetworkName).join(' / ')}</div>
          </div>
          <span className="text-[#3f6212] dark:text-[#baf640] font-semibold">✓</span>
        </div>
        <p className="text-secondary text-sm mt-5 mb-8">
          {t(
            'paymentNetworkNext',
            'Select a network on the next step. Its limits, fees and payment amount will be shown before you transfer.'
          )}
        </p>
        {!hideActions && (
          <Button type="primary" className="w-full" height={46} disabled={disabled} onClick={next}>
            <FormattedMessage id="mt.jixu" />
          </Button>
        )}
      </Card>
      <Card className="!rounded-xl" title={<FormattedMessage id="mt.rujinxuzhi" />} styles={{ body: { padding: 24 } }}>
        <div className="text-sm text-secondary leading-7">
          {t(
            'paymentNetworkNext',
            'Select a network on the next step. Its limits, fees and payment amount will be shown before you transfer.'
          )}
        </div>
        <div className="mt-5 border-t border-[#e2e8f0] dark:border-[#262c33] pt-4 text-sm text-secondary">
          {minimum}–{maximum} USD
        </div>
      </Card>
    </div>
  )
}
