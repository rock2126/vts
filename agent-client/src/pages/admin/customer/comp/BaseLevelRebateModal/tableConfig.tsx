import Iconfont from '@/components/Base/Iconfont'
import { SOURCE_CURRENCY } from '@/constants'
import { getEnum } from '@/constants/enum'
import { formatNum } from '@/utils'
import { ProColumns } from '@ant-design/pro-components'
import { FormattedMessage, useIntl } from '@umijs/max'
import { InputNumber } from 'antd'

export const getColumns = ({ customerType }: { customerType?: Agent.UserType }): ProColumns<Agent.RebateConfigInfo>[] => {
  const intl = useIntl()
  return [
    {
      title: intl.formatMessage({ id: 'a.xuhao' }),
      dataIndex: 'sortIndex',
      align: 'left',
      width: 60,
      readonly: true
    },
    {
      title: intl.formatMessage({ id: 'a.zhanghuzu' }),
      dataIndex: 'accountGroupName',
      align: 'center',
      width: 88,
      className: '!px-0',
      readonly: true
    },
    {
      title: intl.formatMessage({ id: 'a.jiaoyipinzhong' }),
      dataIndex: 'symbol',
      align: 'center',
      width: 88,
      className: '!px-0',
      readonly: true
    },
    {
      title: intl.formatMessage({ id: 'a.leixing' }),
      dataIndex: 'rebateType',
      align: 'center',
      width: 100,
      className: '!px-0',
      render: (text, record) => {
        return getEnum().Enum.RebateType[(text as string) || '']?.text
      },
      renderFormItem: (_, { defaultRender }) => {
        // @ts-ignore
        const value = _.entity.rebateType
        return <FormattedMessage id={getEnum().Enum.RebateType[value as string]?.text} />
      },
      readonly: true
    },
    {
      title: intl.formatMessage({ id: 'a.tongjizhouqi' }),
      dataIndex: 'statisticPeriod',
      align: 'center',
      width: 80,
      className: '!px-0',
      render: (text, record) => {
        return getEnum().Enum.StatisticPeriod[(text as string) || '']?.text
      },
      renderFormItem: (_, { defaultRender }) => {
        // @ts-ignore
        const value = _.entity.statisticPeriod
        return <FormattedMessage id={getEnum().Enum.StatisticPeriod[value as string]?.text} />
      },
      readonly: true
    },
    {
      title: intl.formatMessage({ id: 'a.zhi' }),
      align: 'right',
      dataIndex: 'rebateValue',
      width: 80,
      render: (text, record) => {
        return (
          <span className="text-primary">
            {formatNum(record.rebateValue)}&nbsp;
            {record?.rebateType === 'FIXED_AMOUNT' ? SOURCE_CURRENCY : '%'}
          </span>
        )
      },
      renderFormItem(schema, config, form, action) {
        console.log(config)
        return (
          <InputNumber
            className="w-full"
            style={{ width: '100%' }}
            min={0}
            suffix={config.record?.rebateType === 'FIXED_AMOUNT' ? SOURCE_CURRENCY : '%'}
            placeholder={intl.formatMessage({ id: 'a.zhi' })}
          />
        )
      }
      // className: '!px-0'
    },
    ...(customerType === 'AGENT'
      ? ([
          {
            title: intl.formatMessage({ id: 'common.op' }),
            valueType: 'option',
            align: 'right',
            width: 80,
            render: (text, record, _, action) => (
              <div
                className="flex flex-row items-center justify-end "
                onClick={() => {
                  console.log(action)
                  action?.startEditable?.(record?.id || '')
                }}
              >
                <Iconfont name="fangdian" size={24} />
                <span> {intl.formatMessage({ id: 'common.edit' })}</span>
              </div>
            )
          }
        ] as ProColumns<Agent.RebateConfigInfo>[])
      : [])
  ]
}
