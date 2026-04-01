import { useRef } from 'react'

import StandardTable, { Instance, IStandardTableProps } from '@/components/Admin/StandardTable'
import { tradeSocialCurrentLeadOrder } from '@/services/api/tradeSocial/lead'

export default ({
  id,
  active,
  columns,
  renderOptionColumn,
  ...props
}: {
  id?: string
  active?: boolean
} & IStandardTableProps<TradeSocialLead.TradeSocialCurrentLeadOrderItem, TradeSocialLead.TradeSocialLeadOrderParams>) => {
  const instanceRef = useRef<Instance>()
  return (
    <StandardTable
      columns={columns}
      renderOptionColumn={renderOptionColumn}
      // ghost
      params={{
        leadId: id
      }}
      action={{
        query: (params) => tradeSocialCurrentLeadOrder(params)
      }}
      getInstance={(instance) => (instanceRef.current = instance)}
      {...props}
    />
  )
}
