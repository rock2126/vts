import assert from 'node:assert/strict'
import test from 'node:test'
import {
  closedMarket,
  closingQuote,
  formatQuotePercent,
  latestDaily,
  orderQuoteIssue,
  quotePrices
} from '../vts-client/src/utils/quotePrices.ts'

const bar = { open: '350.50', high: 354, low: 348, close: '351.04' }

test('休市日线保留收盘涨幅，不生成买卖报价', () => {
  const q = quotePrices(undefined, undefined, bar, 2)
  assert.deepEqual([q.bid, q.ask, q.percent, q.low, q.close, q.hasQuote], ['', '', null, '348.00', '351.04', false])
  assert.equal(formatQuotePercent(q.closePercent), '+0.15%')
  assert.equal(formatQuotePercent(q.percent), '--')
})

test('优先展示有效推送，缺失的一侧可以使用账户组快照', () => {
  const q = quotePrices({ buy: '350.50', sell: '0.00' }, { buy: 350, sell: 351 }, bar, 2)
  assert.deepEqual([q.bid, q.ask, q.hasQuote, formatQuotePercent(q.percent)], ['350.50', '351.00', true, '0.00%'])
})

test('缺失开盘价与无效价格不能生成涨跌幅', () => {
  const q = quotePrices({ sell: Infinity, buy: -10 }, { buy: '0.00' }, {}, 2)
  assert.deepEqual([q.bid, q.ask, q.open, q.close, q.percent, q.closePercent], ['', '', '', '', null, null])
  assert.equal(quotePrices({ buy: 4 }, undefined, undefined, 0).percent, null)
})

test('休市取最后一笔完整双边报价，保留实际买卖价差', () => {
  const broker = { sessionStart: 1000, id: 1900, buy: 463.62, sell: 463.84 }
  const cached = { id: 1700, buy: 462, sell: 463 }
  assert.deepEqual(closingQuote({ id: 2000, buy: 464 }, cached, broker, 1000, 2), { bid: '463.62', ask: '463.84', time: 1900 })
  assert.deepEqual(closingQuote({ id: 2001, buy: 464, sell: 464.22 }, cached, broker, 1000, 2), {
    bid: '464.00',
    ask: '464.22',
    time: 2001
  })
  assert.equal(closingQuote(undefined, undefined, broker, '1000', 2)?.ask, '463.84')
  assert.equal(closingQuote(undefined, cached, broker, 3000, 2)?.time, 1900)
  assert.equal(closingQuote(undefined, undefined, broker, undefined, 2)?.time, 1900)
})

test('日线回补后仍取账户组末笔报价及实际点差，日涨跌和高低价独立计算', () => {
  const prior = Date.parse('2026-12-16T20:59:00Z')
  const start = Date.parse('2026-12-16T22:00:00Z')
  const now = Date.parse('2026-12-18T03:45:00Z')
  const candle = {
    time: start,
    open: '100.00',
    close: '103.00',
    high: '104.00',
    low: '99'
  }
  const result = closedMarket(
    { id: prior + 100, buy: 120 },
    { id: String(prior), buy: '120', sell: '120.02' },
    { id: prior - 5000, sessionStart: start - 86400000, buy: 88, sell: 89 },
    candle,
    2,
    now
  )
  assert.deepEqual(result.pair, {
    bid: '120.00',
    ask: '120.02',
    time: prior
  })
  assert.deepEqual([result.close, result.percent, result.spread, result.low, result.high], ['103.00', '3.00', 2, '99.00', '104.00'])
  assert.equal(latestDaily({}, candle), candle)
  assert.equal(latestDaily({ ...bar, time: prior }, candle), candle)
})

test('休市只显示经过校验的一笔报价，未配对、时间异常和错误回补不参与展示', () => {
  const day = { ...bar, time: 1000 }
  const good = { id: 1950, buy: '1.25000', sell: '1.25018' }
  const status = closedMarket({ id: 1990, buy: 100 }, good, undefined, day, 5, 2000)
  assert.equal(status.spread, 18)
  assert.equal(status.pair.time, 1950)
  for (const invalid of [
    { ...good, id: 2100 },
    { ...good, id: 0 },
    { ...good, id: 1.8 },
    { ...good, sell: 1 },
    { ...good, buy: true }
  ]) {
    const view = closedMarket(invalid, undefined, { ...good, sessionStart: 950 }, day, 5, 2000)
    assert.equal(view.pair, undefined)
    assert.equal(view.close, '351.04000')
    assert.equal(view.spread, undefined)
  }
  assert.equal(closedMarket(undefined, good, undefined, undefined, 2, 2000).pair.time, 1950)
  assert.equal(closingQuote(undefined, undefined, { ...good, sessionStart: 1000, id: 90002000 }, 1000, 5, 90003000), undefined)
})

test('跨过收盘或开盘时刻重新检查实时行情，不能使用昨日末笔报价新下单', () => {
  const now = Date.parse('2026-12-18T14:30:00Z')
  const pair = { id: now, buy: 326.35, sell: 326.47 }
  assert.equal(orderQuoteIssue(true, pair, now), null)
  assert.equal(orderQuoteIssue(false, pair, now), 'mt.xiushizhong')
  assert.equal(orderQuoteIssue(true, undefined, now), 'mt.zanwuhangqing')
  assert.equal(orderQuoteIssue(true, pair, now + 15000), 'mt.zanwuhangqing')
  assert.equal(orderQuoteIssue(true, pair, now + 2999, 3), null)
  assert.equal(orderQuoteIssue(true, pair, now + 3000, 3), 'mt.zanwuhangqing')
  assert.equal(orderQuoteIssue(true, pair, now + 15001, 60), 'mt.zanwuhangqing')
  assert.equal(orderQuoteIssue(true, pair, now, 0), 'mt.zanwuhangqing')
  assert.equal(orderQuoteIssue(true, pair, now - 5001), 'mt.zanwuhangqing')
  assert.equal(orderQuoteIssue(true, { ...pair, sell: 0 }, now), 'mt.zanwuhangqing')
})
