// eslint-disable-next-line simple-import-sort/imports
import { DEFAULT_CURRENCY_DECIMAL, SOURCE_CURRENCY } from '@/constants'
import { addAllOptionToEnum, getEnum } from '@/constants/enum'
import { formatNum, formatTime } from '@/utils'
import { ProColumns } from '@ant-design/pro-components'
import { FormattedMessage, getIntl } from '@umijs/max'
import dayjs from 'dayjs'

export const getColumns = (): ProColumns<Agent.CommissionRecordsPageListItem>[] => {
  return [
    {
      title: <FormattedMessage id="a.xingming" />, // 与 antd 中基本相同，但是支持通过传入一个方法
      dataIndex: 'userName',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      fixed: 'left',
      width: 140
    },
    {
      title: <FormattedMessage id="a.kehuuid" />,
      dataIndex: 'userUid',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 120
    },
    {
      title: <FormattedMessage id="a.dingdanhao" />,
      dataIndex: 'orderNo',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 120
    },
    {
      title: <FormattedMessage id="a.jiaoyizhanghu" />,
      dataIndex: 'tradeAccountId',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      align: 'center',
      width: 120
    },
    {
      title: <FormattedMessage id="a.jiaoyipinzhong" />,
      dataIndex: 'symbol',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      align: 'center',
      width: 120
    },

    {
      title: <FormattedMessage id="a.jiaoyifangxiang" />,
      dataIndex: 'tradeDirection',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      renderText: (text, record, index, action) => {
        return <span className={text === 'BUY' ? 'text-green' : 'text-red'}>{getEnum().Enum.TradeBuySell[text]?.text}</span>
      },
      align: 'center',
      width: 120
    },

    {
      title: <FormattedMessage id="a.jiaoyishoushu" />,
      dataIndex: 'tradeVolume',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      align: 'center',
      width: 120
    },

    {
      title: <FormattedMessage id="a.yishixianyingkui" />,
      dataIndex: 'realizedProfitLoss',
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
          <span className={Number(text) > 0 ? 'text-green' : 'text-red'}>
            {formatNum(text, { precision: DEFAULT_CURRENCY_DECIMAL })} {SOURCE_CURRENCY}
          </span>
        )
      },
      align: 'center',
      width: 120
    },

    {
      title: <FormattedMessage id="a.huodefanyongkehu" />,
      dataIndex: 'rebateCustomer',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      align: 'center',
      width: 140
    },

    {
      title: <FormattedMessage id="a.fanyongyongjin" />,
      dataIndex: 'rebateCommission',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      align: 'center',
      render: (text, record, _, action) => {
        return (
          <div className=" text-green">
            {text && Number(text) > 0 ? `+ ${formatNum(text, { precision: DEFAULT_CURRENCY_DECIMAL })} ${SOURCE_CURRENCY}` : '--'}
          </div>
        )
      },
      width: 120
    },

    {
      title: <FormattedMessage id="a.jianglileixing" />,
      dataIndex: 'levelMode',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      renderText: (text, record, index, action) => {
        return getEnum().Enum.LevelMode[text]?.text
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 140
    },

    {
      title: <FormattedMessage id="a.jianglifangshi" />,
      dataIndex: 'rebateType',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      renderText: (text, record, index, action) => {
        return getEnum().Enum.RebateType[text]?.text
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 140
    },

    {
      title: <FormattedMessage id="a.kaicangshijian" />,
      dataIndex: 'openTime',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 180,
      renderText: (text, record, index, action) => {
        return record.openTime ? formatTime(record.openTime) : '--'
      }
    },
    {
      title: <FormattedMessage id="a.pincangshijian" />,
      dataIndex: 'closeTime',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 180,
      renderText: (text, record, index, action) => {
        return record.closeTime ? formatTime(record.closeTime) : '--'
      }
    },
    {
      title: <FormattedMessage id="a.jiesuanshijian" />,
      dataIndex: 'settlementTime',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 180,
      renderText: (text, record, index, action) => {
        return record.settlementTime ? formatTime(record.settlementTime) : '--'
      }
    },

    {
      title: <FormattedMessage id="a.jiesuanzhuangtai" />,
      dataIndex: 'settlementStatus',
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
        return <span className={text === 'SETTLED' ? 'text-green' : ''}>{getEnum().Enum.SettlementStatus[text]?.text}</span>
      },
      width: 120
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
        style: { width: 140 },
        placeholder: getIntl().formatMessage({ id: 'a.kehuuid' })
      },
      colSize: 0.9
    },
    {
      dataIndex: 'userName',
      filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
      onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
      hideInSearch: false,
      hideInTable: true,
      fieldProps: {
        placeholder: getIntl().formatMessage({ id: 'a.xingming' })
      },
      colSize: 0.9
    },
    {
      dataIndex: 'symbol',
      filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
      onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
      hideInSearch: false,
      hideInTable: true,
      fieldProps: {
        placeholder: getIntl().formatMessage({ id: 'a.jiaoyipinzhong' })
      },
      colSize: 0.9
    },
    {
      dataIndex: 'levelMode',
      filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
      onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
      hideInSearch: false,
      hideInTable: true,
      valueType: 'select',
      valueEnum: addAllOptionToEnum(getEnum().Enum.LevelMode),
      fieldProps: {
        defaultValue: 'ALLALL',
        placeholder: getIntl().formatMessage({ id: 'a.jianglileixing' })
      }
      // colSize: 0.9
    },
    {
      dataIndex: 'rebateType',
      filters: true, // 表头的筛选菜单项，当值为 true 时，自动使用 valueEnum 生成
      onFilter: true, //筛选表单，为 true 时使用 ProTable 自带的，为 false 时关闭本地筛选
      hideInSearch: false,
      hideInTable: true,
      valueType: 'select',
      valueEnum: addAllOptionToEnum(getEnum().Enum.RebateType),
      fieldProps: {
        defaultValue: 'ALLALL',
        placeholder: getIntl().formatMessage({ id: 'a.jianglifangshi' })
      }
      // colSize: 0.9
    }
  ]
}
