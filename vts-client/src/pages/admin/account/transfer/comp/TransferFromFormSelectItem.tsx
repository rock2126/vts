import { FormattedMessage, useIntl, useModel, useSearchParams } from '@umijs/max'
import { Form, FormInstance } from 'antd'
import classNames from 'classnames'
import { useEffect, useState } from 'react'

import ProFormSelect from '@/components/Admin/Form/ProFormSelect'
import SelectSuffixIcon from '@/components/Base/SelectSuffixIcon'
import { DEFAULT_CURRENCY_DECIMAL } from '@/constants'
import { formatNum, toFixed } from '@/utils'
import { getAccountSynopsisByLng } from '@/utils/business'

type IProps = {
  form: FormInstance
}

/**转出表单项 */
export default function TransferFromFormSelectItem({ form }: IProps) {
  const [open, setOpen] = useState(false)
  const intl = useIntl()
  const { initialState } = useModel('@@initialState')
  const [searchParams] = useSearchParams()
  const currentUser = initialState?.currentUser
  const accountList = (currentUser?.accountList || []).filter((v) => !v.isSimulate) // 真实账号

  const fromAccountId = Form.useWatch('fromAccountId', form) // 转出
  const toAccountId = Form.useWatch('toAccountId', form) // 转入
  const fromAccountInfo = accountList.find((item) => item.id === fromAccountId) // 转出账号信息
  const toAccountInfo = accountList.find((item) => item.id === toAccountId) // 转入账号信息

  // 当前账户占用的保证金 = 逐仓保证金 + 全仓保证金（可用保证金）
  const occupyMargin = Number(toFixed(Number(fromAccountInfo?.margin || 0) + Number(fromAccountInfo?.isolatedMargin || 0)))
  const money = fromAccountInfo?.money || 0
  // 可用余额
  const availableMoney = Number(toFixed(money - occupyMargin))

  const searchFrom = searchParams.get('from')

  useEffect(() => {
    form.setFieldValue('fromAccountId', searchFrom)
  }, [searchFrom])

  return (
    <ProFormSelect
      label={
        <span className="text-sm text-primary font-medium">
          <FormattedMessage id="mt.zhuanchuzhanghao" />
        </span>
      }
      name="fromAccountId"
      placeholder={intl.formatMessage({ id: 'mt.xuanzezhuanchuzhanghao' })}
      allowClear={false}
      initialValue={searchFrom}
      fieldProps={{
        open,
        onDropdownVisibleChange: (visible) => setOpen(visible),
        suffixIcon: (
          <>
            <SelectSuffixIcon opacity={0.5} />
            <div className="bg-gray-250 h-3 w-[1px] mr-3"></div>
            <div className="text-primary text-sm py-3 !font-dingpro-medium">
              {formatNum(availableMoney, { precision: fromAccountInfo?.currencyDecimal || DEFAULT_CURRENCY_DECIMAL })} USD
            </div>
          </>
        ),
        showSearch: false,
        listHeight: 300,
        onChange: (value) => {
          form.validateFields(['money'])
        },
        optionRender: (option) => {
          const item = option?.data || {}

          return (
            <div
              onClick={() => {
                setOpen(false)
              }}
              className={classNames(
                'cursor-pointer rounded-lg border border-[#e2e8f0] dark:border-[#2b333d] pb-[6px] pt-[11px] hover:bg-[#f8fafc] dark:hover:bg-[#222830]',
                {
                  'bg-[#f8fafc] dark:bg-[#222830]': item.id === fromAccountId
                }
              )}
            >
              <div className="flex w-full py-2 ml-[10px]">{item.label}</div>
            </div>
          )
        },
        // 回填到选择框的 Option 的属性值，默认是 Option 的子元素
        optionLabelProp: 'label'
      }}
      rules={[
        {
          required: true,
          validator(rule, value, callback) {
            setTimeout(() => {
              form.validateFields(['toAccountId'])
            }, 300)
            if (!fromAccountId) {
              return Promise.reject(intl.formatMessage({ id: 'mt.xuanzezhuanchuzhanghao' }))
            }
            if (toAccountId === fromAccountId) {
              return Promise.reject(intl.formatMessage({ id: 'mt.zhuanruzhanchuzhanghaobunengxiangtong' }))
            }
            return Promise.resolve()
          }
        }
      ]}
      options={accountList.map((item) => {
        const synopsis = getAccountSynopsisByLng(item.synopsis)
        return {
          ...item,
          value: item.id,
          label: (
            <div className="flex justify-between w-full">
              {synopsis?.tag && (
                <div className="flex px-1">
                  <div className="flex items-center justify-center rounded bg-[#14171a] text-white dark:bg-[#2f3844] dark:text-[#f8fafc] text-xs font-medium py-[2px] px-2 mr-[6px]">
                    {synopsis?.tag}
                  </div>
                </div>
              )}
              <div className="flex-1 text-sm font-bold text-primary truncate">
                {synopsis.name || item.name} / {item?.id}
              </div>
            </div>
          )
        }
      })}
    />
  )
}
