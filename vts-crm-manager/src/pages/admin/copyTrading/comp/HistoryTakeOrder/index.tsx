import { useRef } from 'react'

import StandardTable, { Instance, IStandardTableProps } from '@/components/Admin/StandardTable'
import { tradeSocialHistoryLeadOrder } from '@/services/api/tradeSocial/lead'

export default ({
  id,
  active,
  columns,
  renderOptionColumn,
  ...props
}: {
  id?: string
  active?: boolean
} & IStandardTableProps<TradeSocialLead.TradeSocialHistoryLeadOrderItem, TradeSocialLead.TradeSocialLeadOrderParams>) => {
  const instanceRef = useRef<Instance>()

  return (
    <StandardTable
      columns={columns}
      renderOptionColumn={renderOptionColumn}
      params={{
        leadId: id
      }}
      // ghost
      action={{
        query: (params) => tradeSocialHistoryLeadOrder(params)
      }}
      getInstance={(instance) => (instanceRef.current = instance)}
      {...props}
    />
  )
}
