import { useRef } from 'react'

import StandardTable, { Instance, IStandardTableProps } from '@/components/Admin/StandardTable'
import { tradeSocialCurrentFollowerOrder } from '@/services/api/tradeSocial/subscriber'

export default ({
  id,
  active,
  columns,
  renderOptionColumn,
  ...props
}: {
  id?: string
  active?: boolean
} & IStandardTableProps<TradeSocialFollower.TradeSocialFollowerOrderItem, TradeSocialFollower.TradeSocialFollowerOrderParams>) => {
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
        query: (params) => tradeSocialCurrentFollowerOrder(params)
      }}
      getInstance={(instance) => (instanceRef.current = instance)}
      {...props}
    />
  )
}
