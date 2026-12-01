import test from 'node:test'
import assert from 'node:assert/strict'
import { applyQuote } from '../packages/kline-chart.mjs'

test('周六最后一笔仍在本周，周日零点另开一根周线', () => {
  const start = Date.parse('2026-11-21T16:00Z')
  const week = 7 * 86400000
  const buckets = [0, 1].map(i => ({
    start: start + i * week, end: start + (i + 1) * week, chartTime: Date.UTC(2026, 10, 22) + i * week
  }))
  const prev = applyQuote({}, '1W', buckets, start, 90)
  const saturday = applyQuote(prev, '1W', buckets, Date.parse('2026-11-28T15:59:59.999Z'), 99)
  assert.equal(saturday.time, prev.time)
  assert.equal(saturday.open, 90)
  const sunday = applyQuote(saturday, '1W', buckets, start + week, 100)
  assert.equal(sunday.time, Date.UTC(2026, 10, 29))
  assert.equal(sunday.klineTime, start + week)
})

test('月线使用交易日历返回的原始起点和显示日期', () => {
  const start = Date.parse('2026-11-30T22:00Z')
  const buckets = [{ start, end: Date.parse('2026-12-31T22:00Z'), chartTime: Date.UTC(2026, 11, 1) }]
  const last = { klineTime: start, time: buckets[0].chartTime, open: 100, high: 110, low: 95, close: 98 }
  const wireBuckets = buckets.map(b => ({ start: String(b.start), end: String(b.end), chartTime: String(b.chartTime) }))
  const bar = applyQuote(last, '1M', wireBuckets, start + 1000, 101)
  assert.equal(bar.time, last.time)
  assert.equal(bar.open, 100)
})

test('跨分钟迟到报价不修改新柱，同分钟乱序只扩展高低价', () => {
  const bar = applyQuote({}, '1', [], 62000, 100)
  assert.equal(applyQuote(bar, '1', [], 59999, 150), undefined)
  const late = applyQuote(bar, '1', [], 61000, 99)
  assert.equal(late.close, 100)
  assert.equal(late.low, 99)
  assert.equal(late.open, 99)
})
