import { Button, ButtonProps, GetRef } from 'antd'
import { forwardRef } from 'react'

import { cn } from '@/utils/cn'

/** A real, keyboard-accessible action with visible affordance in dense tables. */
const TableAction = forwardRef<GetRef<typeof Button>, ButtonProps>(function TableAction({ className, ...props }, ref) {
  return <Button ref={ref} type="link" size="small" className={cn('crm-table-action', className)} {...props} />
})

export default TableAction
