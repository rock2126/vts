import { useEffect, useState } from 'react'
import { Form, FormInstance, Segmented } from 'antd'
import { FormattedMessage, useIntl } from '@umijs/max'
import ProFormSelect from '@/components/Admin/Form/ProFormSelect'
import { stores } from '@/context/mobxProvider'
import { observer } from 'mobx-react'
import { paymentCategoryLabel, paymentChannelLabel, paymentMethodId, paymentNetworkName } from '@/utils/paymentFlow'

function WithdrawalMethodSelect({ form }: { form: FormInstance; methodInfo?: Wallet.fundsMethodPageListItem }) {
  const intl = useIntl()
  const methods = stores.wallet.withdrawalMethods
  const selected = Form.useWatch('methodId', form)
  const current = methods.find((method) => paymentMethodId(method) === String(selected))
  useEffect(() => {
    form.setFieldsValue({
      type: current?.paymentType,
      currency: current?.baseCurrency,
      symbol: current?.symbol,
      exchangeRate: current?.exchangeRate
    })
  }, [form, selected, current?.paymentType, current?.baseCurrency, current?.symbol, current?.exchangeRate])
  const [emptyCategory, setEmptyCategory] = useState('Crypto')
  const category = current ? (current.paymentType === 'CHAIN' ? 'Crypto' : 'Fiat') : emptyCategory
  const available = methods.filter((method) => method.paymentType === (category === 'Crypto' ? 'CHAIN' : 'OTC'))
  const reset = (id?: string) => {
    form.setFieldsValue({
      methodId: id,
      toAccountId: undefined,
      bankCard: undefined,
      bankName: undefined,
      crypto: undefined,
      chain: undefined
    })
  }
  return (
    <div>
      <div className="mb-6">
        <Segmented
          options={[
            { label: paymentCategoryLabel('Fiat', intl.locale), value: 'Fiat' },
            { label: paymentCategoryLabel('Crypto', intl.locale), value: 'Crypto' }
          ]}
          value={category}
          size="large"
          style={{ width: 280 }}
          block
          onChange={(value) => {
            const type = String(value)
            setEmptyCategory(type)
            const first = methods.find((m) => m.paymentType === (type === 'Crypto' ? 'CHAIN' : 'OTC'))
            reset(first ? paymentMethodId(first) : undefined)
          }}
        />
      </div>
      <ProFormSelect
        name="methodId"
        label={<FormattedMessage id={category === 'Crypto' ? 'mt.paymentNetwork' : 'mt.zhifufangshi'} defaultMessage="Payment method" />}
        allowClear={false}
        placeholder={intl.formatMessage({ id: 'mt.xuanzechujinfangshi' })}
        rules={[{ required: true }]}
        fieldProps={{ onChange: (id) => reset(String(id)) }}
        options={available.map((method) => ({
          value: paymentMethodId(method),
          label: category === 'Crypto' ? `${method.symbol} · ${paymentNetworkName(method)}` : paymentChannelLabel(method, intl.locale)
        }))}
      />
      {!available.length && (
        <div className="text-secondary text-sm">
          <FormattedMessage id="mt.paymentNoChannels" defaultMessage="No payment methods are currently available" />
        </div>
      )}
    </div>
  )
}
export default observer(WithdrawalMethodSelect)
