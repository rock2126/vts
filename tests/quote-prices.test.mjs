import assert from 'node:assert/strict'
import test from 'node:test'
import { closingQuote, formatQuotePercent, quotePrices } from '../vts-client/src/utils/quotePrices.ts'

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

test('休市取交易日内最新一笔完整双边报价，保留实际买卖价差', () => {
  const broker = { sessionStart: 1000, id: 1900, buy: 463.62, sell: 463.84 }
  const cached = { id: 1700, buy: 462, sell: 463 }
  assert.deepEqual(closingQuote({ id: 2000, buy: 464 }, cached, broker, 1000, 2), { bid: '463.62', ask: '463.84', time: 1900 })
  assert.deepEqual(closingQuote({ id: 2001, buy: 464, sell: 464.22 }, cached, broker, 1000, 2), { bid: '464.00', ask: '464.22', time: 2001 })
  assert.equal(closingQuote(undefined, undefined, broker, '1000', 2)?.ask, '463.84')
  assert.equal(closingQuote(undefined, cached, broker, 3000, 2), undefined)
  assert.equal(closingQuote(undefined, undefined, broker, undefined, 2), undefined)
})
