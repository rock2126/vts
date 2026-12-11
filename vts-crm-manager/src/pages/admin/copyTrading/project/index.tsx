/* eslint-disable simple-import-sort/imports */
import { AuditOutlined } from '@ant-design/icons'
import { FormattedMessage, getIntl, useIntl } from '@umijs/max'
import { Alert, Button, Popconfirm, Space, message } from 'antd'
import { useRef, useState } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import StandardTable, { Instance } from '@/components/Admin/StandardTable'
import { getTradeSocialProjectPage, tradeSocialEnabled } from '@/services/api/tradeSocial/project'
import { push } from '@/utils/navigator'

import ApproveModalForm from './comp/ApproveModalForm'
import { getColumns } from './tableConfig'

export default function List() {
  const intl = useIntl()
  const zh = intl.locale.startsWith('zh')
  const { columns, modalInfo, setModalInfo } = getColumns()
  const [pendingItems, setPendingItems] = useState<TradeSocialProject.TradeSocialPageItem[]>([])
  const [onlyPending, setOnlyPending] = useState(false)
  const onlyPendingRef = useRef(false)

  const instanceRef = useRef<Instance>()
  // 刷新列表
  const reload = () => {
    instanceRef.current?.action?.reload()
  }

  return (
    <PageContainer pageBgColorMode="gray">
      <ApproveModalForm
        open={modalInfo}
        info={modalInfo}
        close={() => {
          setModalInfo(undefined)
          reload()
        }}
      />

      {pendingItems.length > 0 && (
        <Alert
          type="warning"
          showIcon
          style={{ marginBottom: 14, borderRadius: 8 }}
          message={
            zh
              ? `当前有 ${pendingItems.length} 个带单项目待审核，请及时处理`
              : `${pendingItems.length} copy trading project(s) awaiting review`
          }
          action={
            <Space size={8}>
              <Button
                size="small"
                onClick={() => {
                  const next = !onlyPendingRef.current
                  onlyPendingRef.current = next
                  setOnlyPending(next)
                  reload()
                }}
              >
                {onlyPending ? (zh ? '查看全部' : 'Show all') : zh ? '仅看待审核' : 'Pending only'}
              </Button>
              <Button size="small" type="primary" icon={<AuditOutlined />} onClick={() => setModalInfo(pendingItems[0])}>
                {zh ? '立即审核' : 'Review now'}
              </Button>
            </Space>
          }
        />
      )}

      <StandardTable
        columns={columns}
        showOptionColumn
        opColumnWidth={230}
        renderOptionColumn={(record) => {
          const isPending = record.auditStatus === 0
          return (
            <div className="flex items-center justify-end gap-2">
              {isPending && (
                <Button
                  type="primary"
                  size="small"
                  icon={<AuditOutlined />}
                  style={{ background: '#fa8c16', borderColor: '#fa8c16' }}
                  onClick={() => setModalInfo(record)}
                >
                  <FormattedMessage id="mt.shenpi" />
                </Button>
              )}
              <a
                className="!text-primary font-medium text-sm cursor-pointer"
                onClick={() => {
                  push(`/copy-trading/project/edit/${record.leadId}#Setting`)
                }}
              >
                <FormattedMessage id="mt.bianji" />
              </a>
              <a
                className="!text-primary font-medium text-sm cursor-pointer"
                onClick={() => {
                  push(`/copy-trading/project/edit/${record.leadId}`)
                }}
              >
                <FormattedMessage id="mt.xiangqing" />
              </a>
              {!isPending && (
                <Popconfirm
                  title={
                    <FormattedMessage
                      id="mt.querenma"
                      values={{
                        desc:
                          record.enabledFlag === 0
                            ? getIntl().formatMessage({ id: 'mt.jinyong' })
                            : getIntl().formatMessage({ id: 'mt.qiyong' })
                      }}
                    />
                  }
                  onConfirm={() => {
                    tradeSocialEnabled({ leadId: record.leadId as string, enabledFlag: record.enabledFlag === 0 ? 1 : 0 })
                      .then((res) => {
                        res.success && reload()
                      })
                      .catch(() => {
                        message.info(getIntl().formatMessage({ id: 'mt.shibai' }))
                      })
                  }}
                >
                  <a className="!text-primary font-medium text-sm cursor-pointer">
                    {record.enabledFlag === 1 ? <FormattedMessage id="mt.qiyong" /> : <FormattedMessage id="mt.jinyong" />}
                  </a>
                </Popconfirm>
              )}
            </div>
          )
        }}
        action={{
          query: async (params) => {
            const res = await getTradeSocialProjectPage(params)
            if (res?.success && res?.data?.records) {
              const records = res.data.records
              const pending = records.filter((item) => item.auditStatus === 0)
              setPendingItems(pending)
              // 待审核项目优先置顶，便于打开页面一眼看到
              const sorted = [...records].sort((a, b) => {
                const aPending = a.auditStatus === 0 ? 0 : 1
                const bPending = b.auditStatus === 0 ? 0 : 1
                return aPending - bPending
              })
              return {
                ...res,
                data: {
                  ...res.data,
                  records: onlyPendingRef.current ? sorted.filter((item) => item.auditStatus === 0) : sorted,
                  total: onlyPendingRef.current ? pending.length : res.data.total
                }
              }
            }
            return res
          }
        }}
        getInstance={(instance) => (instanceRef.current = instance)}
      />
    </PageContainer>
  )
}
