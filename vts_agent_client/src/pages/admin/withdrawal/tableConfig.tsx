// eslint-disable-next-line simple-import-sort/imports
import { DEFAULT_CURRENCY_DECIMAL } from '@/constants'
import { addAllOptionToEnum, getEnum } from '@/constants/enum'
import { formatTime } from '@/utils'
import { ProColumns } from '@ant-design/pro-components'
import { FormattedMessage, getIntl } from '@umijs/max'
import dayjs from 'dayjs'

export const getColumns = (): ProColumns<Agent.WithdrawalRecordPageListItem>[] => {
  return [
    {
      title: <FormattedMessage id="a.shijian" />,
      dataIndex: 'withdrawalTime',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 120,
      renderText: (text, record, index, action) => {
        return record.withdrawalTime ? formatTime(record.withdrawalTime) : '--'
      }
    },

    {
      title: <FormattedMessage id="a.qianbaoyue" />, // 与 antd 中基本相同，但是支持通过传入一个方法
      dataIndex: 'remainingBalance',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        precision: DEFAULT_CURRENCY_DECIMAL,
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 80
    },
    {
      title: <FormattedMessage id="a.zhuanrujiaoyizhanghu" />,
      dataIndex: 'tradeAccountId',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 80
    },
    {
      title: <FormattedMessage id="a.jine" />,
      dataIndex: 'amount',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        precision: DEFAULT_CURRENCY_DECIMAL,
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 80
    },
    {
      title: <FormattedMessage id="a.leixing" />,
      dataIndex: 'transactionType',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      renderText: (text, record, index, action) => {
        return (
          <span className={text === 'IN' ? 'text-green' : text === 'OUT' ? 'text-red' : ''}>
            {getEnum().Enum.TransactionType[text]?.text}
          </span>
        )
      },
      width: 80
    },
    {
      title: <FormattedMessage id="a.zhuangtai" />,
      dataIndex: 'status',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      align: 'right',
      renderText: (text, record, index, action) => {
        return (
          <span className={text === 'SUCCESS' ? 'text-green' : text === 'WAIT' ? 'text-yellow' : text === 'REJECT' ? 'text-red' : ''}>
            {getEnum().Enum.WithdrawalStatus[text]?.text}
          </span>
        )
      },
      width: 80
    },

    // 表单搜索项
    {
      dataIndex: 'dateRangeNoTime',
      filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
      onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
      valueType: 'dateRange', // 值的类型,会生成不同的渲染器
      hideInSearch: false,
      hideInTable: true,
      search: {
        transform: (value) => {
          return { openTime: dayjs(value[0]).format('YYYY-MM-DD'), orderTime: dayjs(value[1]).format('YYYY-MM-DD') }
        }
      },
      fieldProps: {
        style: { width: 240 },
        placeholder: [getIntl().formatMessage({ id: 'common.startDate' }), getIntl().formatMessage({ id: 'common.endDate' })]
      },
      colSize: 1.1
    },
    {
      dataIndex: 'userUid',
      filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
      onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
      hideInSearch: false,
      hideInTable: true,
      fieldProps: {
        placeholder: getIntl().formatMessage({ id: 'a.kehuuid' })
      }
    },
    {
      dataIndex: 'status',
      filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
      onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
      hideInSearch: false,
      hideInTable: true,
      valueType: 'select',
      valueEnum: addAllOptionToEnum(getEnum().Enum.WithdrawalStatus),
      fieldProps: {
        defaultValue: 'ALLALL',
        placeholder: getIntl().formatMessage({ id: 'a.zhuangtai' })
      }
      // colSize: 0.9
    },
    {
      dataIndex: 'transactionType',
      filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
      onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
      hideInSearch: false,
      hideInTable: true,
      valueType: 'select',
      valueEnum: addAllOptionToEnum(getEnum().Enum.TransactionType),
      fieldProps: {
        defaultValue: 'ALLALL',
        placeholder: getIntl().formatMessage({ id: 'a.leixing' })
      }
      // colSize: 0.9
    }
    // {
    //   dataIndex: 'status',
    //   filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
    //   onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
    //   hideInSearch: false,
    //   hideInTable: true,
    //   fieldProps: {
    //     placeholder: getIntl().formatMessage({ id: 'a.zhuangtai' })
    //   }
    // }
  ]
}
