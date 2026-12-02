type Sides = { buy?: unknown; sell?: unknown }
type DailyBar = { open?: unknown; high?: unknown; low?: unknown; close?: unknown }

function positive(value: unknown) {
  const price = Number(value)
  return Number.isFinite(price) && price > 0 ? price : undefined
}

export function quotePrices(live: Sides | undefined, snapshot: Sides | undefined, day: DailyBar | undefined, digits: number) {
  const bid = positive(live?.buy) ?? positive(snapshot?.buy)
  const ask = positive(live?.sell) ?? positive(snapshot?.sell)
  const open = positive(day?.open)
  const lastClose = positive(day?.close)
  const high = positive(day?.high)
  const low = positive(day?.low)
  const change = (price?: number) => (price !== undefined && open !== undefined ? (((price - open) / open) * 100).toFixed(2) : null)
  const format = (price?: number) => price?.toFixed(digits) ?? ''

  return {
    bid: format(bid),
    ask: format(ask),
    open: format(open),
    high: format(high && bid ? Math.max(high, bid) : high ?? bid),
    low: format(low && bid ? Math.min(low, bid) : low ?? bid),
    close: format(bid ?? lastClose),
    lastClose: format(lastClose),
    percent: change(bid),
    closePercent: change(lastClose),
    hasQuote: positive(live?.buy) !== undefined
  }
}

export function formatQuotePercent(value?: string | null) {
  return typeof value === 'string' ? (Number(value) > 0 ? '+' : '') + value + '%' : '--'
}

type TimedSides = Sides & { id?: unknown }
type ClosingSnapshot = TimedSides & { sessionStart?: unknown }

// 休市列表只采用同一笔 Tick 的双边价；回补快照仅在对应交易日内展示。
export function closingQuote(
  live: TimedSides | undefined,
  snapshot: TimedSides | undefined,
  recovered: ClosingSnapshot | undefined,
  sessionStart: unknown,
  digits: number
) {
  let latest: { bid: string; ask: string; time: number } | undefined
  const start = positive(sessionStart)
  for (const quote of [live, snapshot, start && positive(recovered?.sessionStart) === start ? recovered : undefined]) {
    const time = positive(quote?.id)
    const bid = positive(quote?.buy)
    const ask = positive(quote?.sell)
    if (!time || !bid || !ask || ask < bid || (start && time < start) || (latest && time <= latest.time)) continue
    latest = { bid: bid.toFixed(digits), ask: ask.toFixed(digits), time }
  }
  return latest
}
