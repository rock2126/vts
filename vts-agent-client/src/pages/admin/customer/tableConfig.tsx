// eslint-disable-next-line simple-import-sort/imports
import { DEFAULT_CURRENCY_DECIMAL, SOURCE_CURRENCY } from '@/constants'
import { getEnum } from '@/constants/enum'
import { formatNum, formatTime } from '@/utils'
import { push } from '@/utils/navigator'
import { ProColumns } from '@ant-design/pro-components'
import { FormattedMessage, getIntl } from '@umijs/max'
import dayjs from 'dayjs'

export const getColumns = ({
  onEdit,
  onCheck
}: {
  onEdit: (record: Agent.UsersInfo) => void
  onCheck: (record: Agent.UsersInfo) => void
}): ProColumns<Agent.UsersInfo>[] => {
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
      // render: (text, record, index, action) => {
      //   return (
      //     <div className="flex flex-row items-center justify-center">
      //       {/* {record.hasChildren ? (
      //         <>
      //           {expandedRowKeys.includes(record.id) ? (
      //             <MinusCircleOutlined onClick={() => onExpand(record.id)} />
      //           ) : (
      //             <PlusCircleOutlined onClick={() => onExpand(record.id)} />
      //           )}
      //         </>
      //       ) : null} */}
      //       {text}
      //     </div>
      //   )
      // },
      width: 200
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
      title: <FormattedMessage id="a.kehuleixing" />,
      dataIndex: 'userType',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      renderText: (text, record, index, action) => {
        return getEnum().Enum.UserType[text]?.text
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 120
    },
    {
      title: <FormattedMessage id="mt.shoujihao" />,
      dataIndex: 'phone',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      renderText: (text, record, index, action) => {
        return `${record.phoneAreaCode}${record.phone}`
      },
      width: 200
    },
    {
      title: <FormattedMessage id="common.dianziyouxiang" />,
      dataIndex: 'email',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      width: 200
    },
    {
      title: <FormattedMessage id="a.kaihushijian" />,
      dataIndex: 'createTime',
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
        return text ? formatTime(text) : '--'
      }
    },

    // {
    //   title: <FormattedMessage id="a.bangdingshijian" />,
    //   dataIndex: 'bindTime',
    //   hideInSearch: true, // 在 table的查询表单 中隐藏
    //   ellipsis: false,
    //   fieldProps: {
    //     placeholder: ''
    //   },
    //   formItemProps: {
    //     label: '' // 去掉form label
    //   },
    //   width: 180,
    //   renderText: (text, record, index, action) => {
    //     return text ? formatTime(text) : '--'
    //   }
    // },

    {
      title: <FormattedMessage id="a.mingxiakehushu" />,
      dataIndex: 'numberOfCustomers',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 120
    },

    {
      title: <FormattedMessage id="a.zongrujin" />,
      dataIndex: 'totalDeposit',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        precision: DEFAULT_CURRENCY_DECIMAL,
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 200
    },

    {
      title: <FormattedMessage id="a.zongchujin" />,
      dataIndex: 'totalWithdrawal',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        precision: DEFAULT_CURRENCY_DECIMAL,
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 200
    },

    {
      title: <FormattedMessage id="a.jingrujin" />,
      dataIndex: 'netDeposit',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        precision: DEFAULT_CURRENCY_DECIMAL,
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 200
    },

    {
      title: <FormattedMessage id="a.jiaoyishoushu" />,
      dataIndex: 'tradeVolume',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 120
    },

    {
      title: <FormattedMessage id="a.yishixianyingkui" />,
      dataIndex: 'realizedProfitLoss',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        precision: DEFAULT_CURRENCY_DECIMAL,
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      width: 120
    },

    {
      title: <FormattedMessage id="a.chanshengyongjin" />,
      dataIndex: 'generateCommission',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      render: (text, record, _, action) => {
        return (
          <div className=" text-green">
            {text && Number(text) > 0 ? `+ ${formatNum(text, { precision: DEFAULT_CURRENCY_DECIMAL })}` : '--'}
          </div>
        )
      },
      width: 120
    },

    {
      title: <FormattedMessage id="a.huodeyongjin" />,
      dataIndex: 'earnCommission',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      render: (text, record, _, action) => {
        return (
          <div className=" text-green">
            {text && Number(text) > 0 ? `+ ${formatNum(text, { precision: DEFAULT_CURRENCY_DECIMAL })}` : '--'}
          </div>
        )
      },
      width: 120
    },
    {
      title: <FormattedMessage id="a.mingxiakehuleijichanshengyongjin" />,
      dataIndex: 'accumulatedCommission',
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
            {text && Number(text) > 0 ? `+ ${formatNum(text, { precision: DEFAULT_CURRENCY_DECIMAL })}` : '--'}
          </div>
        )
      },
      width: 120
    },
    {
      title: <FormattedMessage id="a.jiaoyishouxufei" />,
      dataIndex: 'handlingFee',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        precision: DEFAULT_CURRENCY_DECIMAL,
        placeholder: ''
      },
      formItemProps: {
        label: '' // 去掉form label
      },
      align: 'center',
      render: (text, record, _, action) => {
        return (
          <div className=" text-green">
            {' '}
            {text && Number(text) > 0 ? `+ ${formatNum(text, { precision: DEFAULT_CURRENCY_DECIMAL })}` : '--'}
          </div>
        )
      },
      width: 120
    },
    {
      title: <FormattedMessage id="a.fanyongqianbaoyue" />,
      dataIndex: 'walletBalance',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        precision: DEFAULT_CURRENCY_DECIMAL,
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
      width: 150
    },
    {
      title: <FormattedMessage id="a.weijiesuanfanyongyue" />,
      dataIndex: 'unsettledRebateBalance',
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
            {text ? `+ ${formatNum(text, { precision: DEFAULT_CURRENCY_DECIMAL })} ${SOURCE_CURRENCY}` : '--'}
          </div>
        )
      },
      width: 150
    },
    {
      title: <FormattedMessage id="a.beizhu" />,
      dataIndex: 'remark',
      hideInSearch: true, // 在 table的查询表单 中隐藏
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      align: 'center',
      formItemProps: {
        label: '' // 去掉form label
      },
      render: (text, record, _, action) => (
        <div
          onClick={() => {
            onEdit(record)
          }}
          className="cursor-pointer"
        >
          {/* {record?.remark ? (
            record?.remark
          ) : ( */}
          <div className="flex flex-row items-center justify-center  ">
            {record?.remark || (
              <span className="text-green">
                <FormattedMessage id="common.add" />
              </span>
            )}
          </div>
          {/* )} */}
        </div>
      ),
      width: 200
    },
    {
      title: <FormattedMessage id="common.op" />,
      valueType: 'option',
      align: 'right',
      width: 200,
      render: (text, record, _, action) => (
        <div className="flex flex-row items-center justify-end gap-2">
          <div className="text-green" onClick={() => push(`/rebate?userUid=${record.userUid}`)}>
            <FormattedMessage id="a.fanyongmingxi" />
          </div>
          <div className="text-green" onClick={() => onCheck(record)}>
            <FormattedMessage id="a.fanyongbiaozhun" />
          </div>
        </div>
      )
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
          return { startTime: dayjs(value[0]).format('YYYY-MM-DD'), endTime: dayjs(value[1]).format('YYYY-MM-DD') }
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
    }
  ]
}
