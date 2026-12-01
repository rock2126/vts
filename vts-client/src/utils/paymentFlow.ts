export const paymentMethodId = (method: Wallet.fundsMethodPageListItem) => String(method.channelId ?? method.id)

export const paymentNetworkName = (method: Wallet.fundsMethodPageListItem) => {
  if (String(method.channelNoValue) === '195') return 'Tron (TRC20)'
  if (String(method.channelNoValue) === '60') return 'Ethereum (ERC20)'
  return method.channelRevealName || method.channelNo || ''
}

export const paymentGroups = (methods: Wallet.fundsMethodPageListItem[], crypto: boolean) => {
  const groups = new Map<string, Wallet.fundsMethodPageListItem[]>()
  methods
    .filter((method) => method.paymentType === (crypto ? 'CHAIN' : 'OTC'))
    .forEach((method) => {
      const key = crypto ? method.symbol || paymentMethodId(method) : paymentMethodId(method)
      groups.set(key, [...(groups.get(key) || []), method])
    })
  return Array.from(groups.values())
}

export const validDepositAmount = (value: unknown) => /^\d+(\.\d{1,6})?$/.test(String(value ?? '')) && Number(value) > 0

export const acceptsDepositAmount = (method: Wallet.fundsMethodPageListItem, value: unknown) =>
  validDepositAmount(value) &&
  Number(method.singleAmountMin) >= 0 &&
  Number(method.singleAmountMax) > 0 &&
  Number(value) >= Number(method.singleAmountMin) &&
  Number(value) <= Number(method.singleAmountMax)

export const depositRecordAmount = (item: { requestedBaseAmount?: unknown; baseOrderAmount?: unknown }) => {
  const value = item.requestedBaseAmount ?? item.baseOrderAmount
  return value !== null && value !== undefined && Number.isFinite(Number(value)) && Number(value) >= 0 ? value : null
}
