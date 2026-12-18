import type { IQuoteItem } from '../mobx/ws.types'

type Fields = Record<string, unknown>
function fields(value: unknown): Fields | undefined {
  return value && typeof value === 'object' && !Array.isArray(value) ? (value as Fields) : undefined
}

function identifier(value: unknown) {
  if (typeof value === 'number' && !Number.isSafeInteger(value)) return undefined
  if (typeof value !== 'string' && typeof value !== 'number') return undefined
  return /^[1-9]\d*$/.test(String(value)) ? String(value) : undefined
}

export function sameAccount(expected: unknown, supplied: unknown) {
  const id = identifier(expected)
  return id !== undefined && id === identifier(supplied)
}

export function matchesAccountRows(accountId: unknown, rows: unknown) {
  return (
    identifier(accountId) !== undefined &&
    Array.isArray(rows) &&
    rows.every((row) => {
      const record = fields(row)
      if (!record || !sameAccount(accountId, record.accountId ?? record.tradeAccountId)) return false
      return record.tradeAccountId === undefined || record.tradeAccountId === null || sameAccount(accountId, record.tradeAccountId)
    })
  )
}

// A delayed message from the previous account must not overwrite the current
// balance or clear a complete position snapshot with a partial response.
export function matchesTradeEvent(accountId: unknown, body: unknown) {
  const data = fields(body)
  if (!data || !sameAccount(accountId, data.accountId)) return false
  if (data.type === 'ACCOUNT') {
    const account = fields(data.account)
    return !!account && (account.id === undefined || sameAccount(accountId, account.id))
  }
  if (data.type === 'TRADING') return true
  const rows = data.type === 'MARKET_ORDER' ? data.bagOrderList : data.type === 'LIMIT_ORDER' ? data.limiteOrderList : undefined
  return matchesAccountRows(accountId, rows)
}

export function priceForOrder(item: IQuoteItem | undefined, group: unknown, symbol: string) {
  if (!item || item.disconnected || item.symbol !== symbol || !sameAccount(group, item.accountGroupId)) return undefined
  return item.priceData
}

function positive(value: unknown) {
  if (typeof value !== 'string' && typeof value !== 'number') return 0
  const n = Number(value)
  return n > 0 && Number.isFinite(n) ? n : 0
}

// Both wire formats describe one two-sided price. Never patch a missing
// side with a price from another tick or coerce a large group id to a number.
export function parseQuoteFrame(body: unknown, now = Date.now()): IQuoteItem | undefined {
  const parts = typeof body === 'string' ? body.split(',') : undefined
  const data = fields(body)
  const price = fields(data?.priceData)
  const id = positive(parts?.[0] ?? price?.id)
  const buy = positive(parts?.[1] ?? price?.buy)
  const sell = positive(parts?.[3] ?? price?.sell)
  if (!Number.isSafeInteger(id) || id <= 0 || id > now + 5000 || !buy || sell < buy) return undefined

  const source = parts?.[5] ?? data?.quoteSource
  const quoteSource = typeof source === 'string' ? source : ''
  const rawGroup = parts?.[7] ?? data?.accountGroupId
  const group = identifier(rawGroup)
  const rawSymbol = parts?.[6] ?? data?.symbol
  const separator = quoteSource.indexOf('-')
  const symbol = !group && rawSymbol === '0' && separator > 0 ? quoteSource.slice(separator + 1) : rawSymbol
  if (typeof symbol !== 'string' || !symbol.trim() || symbol === '0') return undefined
  if (!group && (String(rawGroup) !== '0' || separator <= 0)) return undefined
  const key = group ?? quoteSource.slice(0, separator)
  return {
    symbol,
    accountGroupId: group ?? '0',
    quoteSource,
    quoteKey: `${key}/${symbol}`,
    priceData: { id, buy, sell, buySize: positive(parts?.[2] ?? price?.buySize), sellSize: positive(parts?.[4] ?? price?.sellSize) }
  }
}

// Keep every accepted tick in arrival order within its own contract. Sending a
// timestamp-only change matters for freshness, session closes and new bars.
export function collectQuotes(quotes: Map<string, IQuoteItem>, frames: readonly unknown[], now = Date.now()) {
  const changes = new Map<string, IQuoteItem>()
  for (const frame of frames) {
    const item = parseQuoteFrame(frame, now)
    const key = item?.quoteKey
    if (!item || !key) continue
    const prev = quotes.get(key)?.priceData
    const { id, buy, sell } = item.priceData
    if (prev) {
      if (prev.id > id || (prev.id === id && prev.buy === buy && prev.sell === sell)) continue
      item.bidDiff = buy - prev.buy
      item.askDiff = sell - prev.sell
    }
    const previous = changes.get(key)
    const klineList = previous?.klineList ?? []
    // KlineStore appends the final point from priceData.
    if (previous) klineList.push({ id: previous.priceData.id, price: previous.priceData.buy })
    quotes.set(key, item)
    changes.set(key, { ...item, klineList })
  }
  return changes
}
