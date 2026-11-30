import type { FormInstance } from 'antd'
import { useEffect, useRef } from 'react'

import { isOwnedDepositAccountId, resolveDepositAccountId } from '@/utils/depositAccount'

export default function useDepositAccount(
  form: FormInstance,
  requestedId: string | null,
  currentId: unknown,
  accounts: readonly User.AccountItem[]
) {
  const previousRequestedId = useRef(requestedId)
  const initialId = resolveDepositAccountId(requestedId, currentId, accounts)

  useEffect(() => {
    const routeChanged = previousRequestedId.current !== requestedId
    previousRequestedId.current = requestedId
    const selectedId = form.getFieldValue('toAccountId')
    if (!routeChanged && isOwnedDepositAccountId(selectedId, accounts)) return
    if (selectedId !== initialId) form.setFieldValue('toAccountId', initialId)
  }, [accounts, form, initialId, requestedId])

  return initialId
}
