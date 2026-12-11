import { CheckCircleOutlined, ClockCircleOutlined, CloseCircleOutlined, RightOutlined } from '@ant-design/icons'
import { ProColumns } from '@ant-design/pro-components'
import { FormattedMessage, getIntl } from '@umijs/max'
import { Tag, Tooltip } from 'antd'
import { useState } from 'react'

import { getEnum } from '@/constants/enum'
import { getAccountGroupPageList } from '@/services/api/tradeCore/accountGroup'

export const getColumns = (): {
  columns: ProColumns<TradeSocialProject.TradeSocialPageItem>[]
  modalInfo: any
  setModalInfo: (info: any) => void
} => {
  const [modalInfo, setModalInfo] = useState<any>(undefined)

  const columns: ProColumns<TradeSocialProject.TradeSocialPageItem>[] = [
    {
      title: <FormattedMessage id="mt.yonghuuid" />,
      dataIndex: 'leadId',
      hideInSearch: true,
      ellipsis: true,
      formItemProps: {
        label: ''
      },
      fixed: 'left',
      width: 185,
      fieldProps: {}
    },
    {
      title: <FormattedMessage id="mt.xiangmumingcheng" />,
      dataIndex: 'projectName',
      hideInSearch: true,
      ellipsis: true,
      copyable: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: ''
      },
      width: 170
    },
    {
      title: <FormattedMessage id="mt.shenhezhuangtai" />,
      dataIndex: 'auditStatus',
      valueEnum: getEnum().Enum.Status,
      hideInSearch: true,
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: ''
      },
      sorter: true,
      width: 145,
      renderText(_text, record) {
        const auditStatus = record.auditStatus
        const isPending = auditStatus === 0
        const isApproved = auditStatus === 1

        if (isPending) {
          return (
            <Tooltip title={<FormattedMessage id="mt.shenpi" />}>
              <Tag
                color="warning"
                icon={<ClockCircleOutlined />}
                onClick={() => setModalInfo(record)}
                style={{
                  cursor: 'pointer',
                  fontWeight: 600,
                  padding: '2px 10px',
                  borderRadius: 999,
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: 4
                }}
              >
                <FormattedMessage id="mt.daishenhe" />
                <RightOutlined style={{ fontSize: 10 }} />
              </Tag>
            </Tooltip>
          )
        }

        if (isApproved) {
          return (
            <Tag
              color="success"
              icon={<CheckCircleOutlined />}
              style={{
                padding: '2px 10px',
                borderRadius: 999,
                display: 'inline-flex',
                alignItems: 'center',
                gap: 4
              }}
            >
              <FormattedMessage id="mt.shenhetongguo" />
            </Tag>
          )
        }

        return (
          <Tooltip title={<FormattedMessage id="mt.shenpi" />}>
            <Tag
              color="error"
              icon={<CloseCircleOutlined />}
              onClick={() => setModalInfo(record)}
              style={{
                cursor: 'pointer',
                padding: '2px 10px',
                borderRadius: 999,
                display: 'inline-flex',
                alignItems: 'center',
                gap: 4
              }}
            >
              <FormattedMessage id="mt.shenheweitongguo" />
              <RightOutlined style={{ fontSize: 10 }} />
            </Tag>
          </Tooltip>
        )
      }
    },
    {
      title: <FormattedMessage id="mt.xiangmuzhuangtai" />,
      dataIndex: 'enabledFlag',
      hideInSearch: true,
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: ''
      },
      width: 100,
      renderText(_text, record) {
        return record.enabledFlag === 0 ? (
          <Tag color="blue" style={{ borderRadius: 999 }}>
            <FormattedMessage id="mt.qiyong" />
          </Tag>
        ) : (
          <Tag color="default" style={{ borderRadius: 999 }}>
            <FormattedMessage id="mt.jinyong" />
          </Tag>
        )
      }
    },
    {
      title: <FormattedMessage id="mt.jiaoyizhanghu" />,
      dataIndex: 'tradeAccountId',
      hideInSearch: true,
      ellipsis: true,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: ''
      },
      width: 140
    },
    {
      title: <FormattedMessage id="mt.jiaoyizhanghuzu" />,
      dataIndex: 'groupName',
      hideInSearch: true,
      ellipsis: true,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: ''
      },
      width: 150
    },
    {
      title: <FormattedMessage id="mt.gendanrenshu" />,
      dataIndex: 'followerNumber',
      hideInSearch: true,
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: ''
      },
      width: 100
    },
    {
      title: <FormattedMessage id="mt.fenrunbili" />,
      dataIndex: 'profitSharingRatio',
      hideInSearch: true,
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: ''
      },
      width: 100,
      renderText(val) {
        const num = Number(val)
        if (val === null || val === undefined || val === '' || Number.isNaN(num) || num < 0) return '--'
        return `${num}%`
      }
    },
    {
      title: <FormattedMessage id="mt.chuangjianshijian" />,
      dataIndex: 'createTime',
      hideInSearch: true,
      ellipsis: false,
      fieldProps: {
        placeholder: ''
      },
      formItemProps: {
        label: ''
      },
      width: 170
    },

    // 表单搜索项
    {
      dataIndex: 'groupName',
      filters: true,
      onFilter: true,
      valueType: 'select',
      hideInSearch: false,
      hideInTable: true,
      request: async () => {
        const res = await getAccountGroupPageList({ current: 1, size: 9999 })
        return (res.data?.records || [])
          .filter((item) => !item.isSimulate)
          .map((item) => ({ ...item, value: item.groupName, label: item.groupName }))
      },
      fieldProps: {
        placeholder: getIntl().formatMessage({ id: 'mt.xuanzezhanghuzu' })
      }
    },
    {
      dataIndex: 'openFlag',
      filters: true,
      onFilter: true,
      valueType: 'select',
      hideInSearch: false,
      hideInTable: true,
      valueEnum: getEnum().Enum.OpenFlag,
      fieldProps: {
        placeholder: getIntl().formatMessage({ id: 'mt.xiangmuzhuangtai' })
      }
    },
    {
      dataIndex: 'leadId',
      filters: true,
      onFilter: true,
      hideInSearch: false,
      hideInTable: true,
      fieldProps: {
        placeholder: getIntl().formatMessage({ id: 'mt.shurukehu' })
      }
    }
  ]

  return {
    columns,
    modalInfo,
    setModalInfo
  }
}
