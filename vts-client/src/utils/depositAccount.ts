type DepositAccount = { id: unknown; isSimulate?: boolean }

const MAX_LONG_ID = '9223372036854775807'

// Keep large IDs as strings; never strip masking characters or round an unsafe number.
export function normalizeDepositAccountId(value: unknown): string | undefined {
  const id = typeof value === 'string' ? value : typeof value === 'number' && Number.isSafeInteger(value) ? String(value) : undefined
  if (!id || !/^[1-9]\d{0,18}$/.test(id)) return undefined
  if (id.length === MAX_LONG_ID.length && id > MAX_LONG_ID) return undefined
  return id
}

export function isOwnedDepositAccountId(value: unknown, accounts: readonly DepositAccount[]): boolean {
  const id = normalizeDepositAccountId(value)
  return !!id && accounts.some((account) => !account.isSimulate && normalizeDepositAccountId(account.id) === id)
}

export function resolveDepositAccountId(requestedId: unknown, currentId: unknown, accounts: readonly DepositAccount[]): string | undefined {
  // An explicit invalid route must prompt selection rather than silently choosing another account.
  const candidate = requestedId !== null && requestedId !== undefined ? requestedId : currentId
  return isOwnedDepositAccountId(candidate, accounts) ? normalizeDepositAccountId(candidate) : undefined
}
