export const paymentMethodId = (method: Wallet.fundsMethodPageListItem) => String(method.channelId ?? method.id)

export const paymentNetworkName = (method: Wallet.fundsMethodPageListItem) => {
  if (String(method.channelNoValue) === '195') return 'Tron (TRC20)'
  if (String(method.channelNoValue) === '60') return 'Ethereum (ERC20)'
  return method.channelRevealName || method.channelNo || ''
}

const paymentLabels: Record<string, { fiat: string; crypto: string; bank: string }> = {
  'en-US': { fiat: 'Fiat', crypto: 'Crypto', bank: 'Bank Transfer' },
  'zh-CN': { fiat: '法币', crypto: '数字货币', bank: '银行转账' },
  'zh-TW': { fiat: '法幣', crypto: '數字貨幣', bank: '銀行轉帳' },
  'ja-JP': { fiat: '法定通貨', crypto: '暗号資産', bank: '銀行振込' },
  'id-ID': { fiat: 'Mata uang fiat', crypto: 'Kripto', bank: 'Transfer bank' },
  'ms-MY': { fiat: 'Mata wang fiat', crypto: 'Kripto', bank: 'Pindahan bank' },
  'th-TH': { fiat: 'เงินตรา', crypto: 'คริปโต', bank: 'โอนผ่านธนาคาร' },
  'vi-VN': { fiat: 'Tiền pháp định', crypto: 'Tiền mã hóa', bank: 'Chuyển khoản ngân hàng' }
}

export const paymentCategoryLabel = (type: string, locale = '') => {
  const labels = paymentLabels[locale] || paymentLabels['en-US']
  if (type === 'Fiat') return labels.fiat
  if (type === 'Crypto') return labels.crypto
  return type
}

export const paymentChannelLabel = (method?: { channelRevealName?: string; channelNo?: string; channelNoValue?: string }, locale = '') => {
  const rawName = (method?.channelRevealName || '').trim()
  const rawNo = (method?.channelNo || '').trim().toLowerCase()
  const rawVal = (method?.channelNoValue || '').trim().toLowerCase()
  const isBankWire = rawNo === 'bank_wire' || rawVal === 'bank_wire' || /^bank[\s_-]*wire(\s*transfer)?$/i.test(rawName)
  if (isBankWire) return (paymentLabels[locale] || paymentLabels['en-US']).bank
  return rawName || method?.channelNo || ''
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

export const validDepositAmount = (value: unknown) => {
  const raw = String(value ?? '')
  if (!/^\d+(\.\d+)?$/.test(raw) || !Number.isFinite(Number(raw)) || Number(raw) <= 0) return false
  // Database decimals include eight places; trailing zeros do not increase payment precision.
  return (raw.split('.')[1] || '').replace(/0+$/, '').length <= 6
}

export const acceptsDepositAmount = (method: Wallet.fundsMethodPageListItem, value: unknown) =>
  validDepositAmount(value) &&
  Number(method.singleAmountMin) >= 0 &&
  Number(method.singleAmountMax) > 0 &&
  Number(value) >= Number(method.singleAmountMin) &&
  Number(value) <= Number(method.singleAmountMax)

export const depositRecordAmount = (item: { baseOrderAmount?: unknown }) => {
  const value = item.baseOrderAmount
  return value !== null && value !== undefined && Number.isFinite(Number(value)) && Number(value) >= 0 ? value : null
}
