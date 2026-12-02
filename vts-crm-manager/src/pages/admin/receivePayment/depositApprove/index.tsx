import { AuditOutlined } from '@ant-design/icons'
import { FormattedMessage, useIntl } from '@umijs/max'
import { useRef } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import StandardTable, { Instance } from '@/components/Admin/StandardTable'
import TableAction from '@/components/Admin/TableAction'
import { getDepositOrderReviewListPage } from '@/services/api/receivePayment/depositApprove'

import ModalForm from './ModalForm'
import { getColumns } from './tableConfig'

export default function List() {
  const intl = useIntl()
  const modalRef = useRef<any>(null)
  const instanceRef = useRef<Instance>()

  // 刷新列表
  const reload = () => {
    instanceRef.current?.action?.reload()
  }

  return (
    <PageContainer pageBgColorMode="gray">
      <StandardTable
        columns={getColumns()}
        showOptionColumn
        renderOptionColumn={(record) => {
          return (
            <div className="flex items-center justify-end gap-5">
              <TableAction
                icon={<AuditOutlined aria-hidden />}
                onClick={() => {
                  modalRef.current?.show(record)
                }}
              >
                <FormattedMessage id="mt.shenhe" />
              </TableAction>
            </div>
          )
        }}
        // ghost
        action={{
          query: (params) => getDepositOrderReviewListPage(params)
        }}
        getInstance={(instance) => (instanceRef.current = instance)}
      />
      <ModalForm ref={modalRef} reload={reload} />
    </PageContainer>
  )
}
