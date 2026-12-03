import type { Row } from './api'
import { inContractSession } from '../../packages/trading-session.mjs'

function unpack(value: any) {
    if (typeof value !== 'string') return value
    try {
        return JSON.parse(value)
    } catch {
        return undefined
    }
}
export function contract(symbol: Row) {
    const conf = unpack(symbol.symbolConf) || {}
    const raw = unpack(conf.tradeTimeConf) || {}
    const minutes = (ranges: Row[] | number[] = []) =>
        ranges.flatMap((v) => (typeof v === 'number' ? [v] : [v.start, v.end]))
    const schedule = Array.isArray(raw)
        ? raw
        : Object.entries(raw).map(([weekDay, item]) => {
              const day = item as Row
              return {
                  weekDay,
                  timeZone: day.timeZone,
                  isAlone: day.isAlone,
                  trade: minutes(day.trade),
                  price: minutes(day.price),
              }
          })
    return { ...conf, tradeTimeConf: schedule, prepaymentConf: unpack(conf.prepaymentConf) || {} }
}
export function canOpen(account: Row, symbol: Row, buy: boolean, holiday: boolean, date = new Date()) {
    const c = contract(symbol)
    return (
        !!account.enableTrade &&
        !!account.isTrade &&
        symbol.status !== 'DISABLED' &&
        !holiday &&
        inContractSession(c.tradeTimeConf, 'trade', date) &&
        !['DISABLED', 'ONLY_CLOSE', buy ? 'ONLY_SELL' : 'ONLY_BUY'].includes(c.tradeLicense)
    )
}
export function availableFunds(account: Row, profit = 0) {
    const free = Number(account.money) - Number(account.margin || 0) - Number(account.isolatedMargin || 0)
    return Math.max(0, free + Math.min(0, Number(profit)))
}
export function priceFromAmount(
    amount: string,
    entry: number,
    volume: string,
    contractSize: number,
    conversion: number,
    up: boolean,
    digits: number
) {
    const delta = Number(amount) / (Number(volume) * contractSize * conversion)
    if (!Number.isFinite(delta) || delta <= 0 || !(entry > 0)) return undefined
    const target = entry + (up ? delta : -delta)
    return target > 0 ? target.toFixed(digits) : undefined
}
