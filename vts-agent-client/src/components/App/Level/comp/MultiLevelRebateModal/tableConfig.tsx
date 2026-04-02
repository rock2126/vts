import { getEnum } from '@/constants/enum'
import { formatNum } from '@/utils'
import { ProColumns } from '@ant-design/pro-components'
import { useIntl } from '@umijs/max'

export const getColumns = (): ProColumns<Agent.RebateConfigInfo>[] => {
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
      readonly: true
    },
    {
      title: intl.formatMessage({ id: 'a.zhi' }),
      align: 'right',
      dataIndex: 'rebateValue',
      width: 80,
      render: (text, record) => {
        return formatNum(record.rebateValue)
      }
      // className: '!px-0'
    }
    // {
    //   title: intl.formatMessage({ id: 'common.op' }),
    //   valueType: 'option',
    //   align: 'right',
    //   width: 80,
    //   render: (text, record, _, action) => (
    //     <div
    //       className="flex flex-row items-center justify-end "
    //       onClick={() => {
    //         action?.startEditable?.(record?.key)
    //       }}
    //     >
    //       <Iconfont name="fangdian" size={24} />
    //       <span> {intl.formatMessage({ id: 'common.edit' })}</span>
    //     </div>
    //   )
    // }
  ]
}
