type Sides = { buy?: unknown; sell?: unknown }
type DailyBar = { time?: unknown; open?: unknown; high?: unknown; low?: unknown; close?: unknown }

function positive(value: unknown) {
  if (typeof value !== 'number' && typeof value !== 'string') return undefined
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

export function latestDaily<T extends DailyBar, U extends DailyBar>(current: T | undefined, cached: U | undefined) {
  const time = positive(current?.time)
  const baseline = positive(cached?.time)
  if (time && (!baseline || time >= baseline)) return current
  return cached ?? current
}

function validTick(q: TimedSides | undefined, now: number) {
  const time = positive(q?.id)
  const bid = positive(q?.buy)
  const ask = positive(q?.sell)
  if (!time || !Number.isSafeInteger(time) || time > now || !bid || !ask || ask < bid) return undefined
  return { bid, ask, time }
}

export function quoteLifetimeMs(delay?: number) {
  if (delay === undefined || delay === null) return 15000
  const seconds = Number(delay)
  return Number.isSafeInteger(seconds) && seconds > 0 ? Math.min(seconds, 15) * 1000 : 0
}

// Only the live account-group feed can authorize a new order. Match the app's
// 15-second freshness window and allow up to 5 seconds of client clock skew.
export function orderQuoteIssue(open: boolean, live: TimedSides | undefined, now = Date.now(), delay?: number) {
  if (!open) return 'mt.xiushizhong'
  const pair = validTick(live, now + 5000)
  const lifetime = quoteLifetimeMs(delay)
  if (!pair || !lifetime || now - pair.time >= lifetime) return 'mt.zanwuhangqing'
  return null
}

// 休市只展示末笔有效双边价。日线可由历史 K 线独立回补，不能用它的起点
// 淘汰更早的真实报价。回补报价仍须属于自身标记的交易日（含夏令时切换）。
export function closingQuote(
  live: TimedSides | undefined,
  snapshot: TimedSides | undefined,
  recovered: ClosingSnapshot | undefined,
  sessionStart: unknown,
  digits: number,
  now = Date.now()
) {
  const start = positive(sessionStart)
  let latest: ReturnType<typeof validTick>
  for (const q of [live, snapshot, recovered]) {
    const pair = validTick(q, now)
    if (!pair || (latest && pair.time <= latest.time)) continue
    if (q === recovered) {
      const session = positive(recovered?.sessionStart)
      if (!session || !Number.isSafeInteger(session) || pair.time < session || pair.time >= session + 25 * 3600000) continue
      if (start && pair.time >= start && session < start) continue
    }
    latest = pair
  }
  return latest && { bid: latest.bid.toFixed(digits), ask: latest.ask.toFixed(digits), time: latest.time }
}

// 仅作休市展示。点差来自同一笔报价，日涨跌和高低价独立取日线，
// 不把末笔报价作为下单、持仓估值或当日 K 线的实时输入。
export function closedMarket(
  live: TimedSides | undefined,
  snapshot: TimedSides | undefined,
  recovered: ClosingSnapshot | undefined,
  day: DailyBar | undefined,
  digits: number,
  now = Date.now()
) {
  const pair = closingQuote(live, snapshot, recovered, day?.time, digits, now)
  const bar = quotePrices(undefined, undefined, day, digits)
  const points = (value: string) => Number(value.replace('.', ''))
  const spread = pair && Number.isSafeInteger(points(pair.ask)) ? points(pair.ask) - points(pair.bid) : undefined
  return { pair, spread, close: bar.lastClose, percent: bar.closePercent, high: bar.high, low: bar.low }
}
