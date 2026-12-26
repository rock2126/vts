import assert from 'node:assert/strict'
import { EventEmitter } from 'node:events'
import test from 'node:test'
import { ChartDatafeed } from '../packages/chart-datafeed.mjs'

function feed(events, loadSymbol = name => ({ symbol: name, symbolDecimal: 0 })) {
  return new ChartDatafeed({
    events, loadSymbol, resolution: () => '1D', setActiveSymbolInfo() {}, removeActiveSymbol() {}, getDataFeedBarCallback() {}
  })
}

test('替换、取消或销毁订阅只清理所属图表的回调', () => {
  const events = new EventEmitter()
  const first = feed(events)
  const second = feed(events)
  const calls = []
  const subscribe = (chart, id, label) => chart.subscribeBars({}, '1', () => {}, id, () => calls.push(label))
  subscribe(first, '1', 'old')
  subscribe(first, '1', 'new')
  subscribe(second, '1', 'another chart')
  events.emit('symbol_change')
  first.unsubscribeBars('1')
  first.dispose()
  events.emit('symbol_change')
  second.dispose()
  assert.deepEqual(calls, ['new', 'another chart', 'another chart'])
  assert.equal(events.listenerCount('symbol_change'), 0)
})

test('整数品种保留零位精度，无法解析品种时调用错误回调', async () => {
  const chart = feed(new EventEmitter())
  const info = await new Promise((resolve, reject) => chart.resolveSymbol('INDEX', resolve, reject))
  assert.equal(info.pricescale, 1)
  const missing = feed(new EventEmitter(), () => undefined)
  const error = await new Promise((resolve, reject) => missing.resolveSymbol('missing', reject, resolve))
  assert.equal(error, 'unknown_symbol')
})

test('对象树使用品种的上市市场，缺失时回退到图表市场', async () => {
  for (const [exchange, listed, expected] of [['VTS', undefined, 'VTS'], ['VTS', 'NASDAQ', 'NASDAQ'], [undefined, undefined, '']]) {
    const chart = feed(new EventEmitter(), symbol => ({ symbol, exchange, listed_exchange: listed }))
    const info = await new Promise((resolve, reject) => chart.resolveSymbol('AAPL', resolve, reject))
    assert.equal(info.listed_exchange, expected)
  }
})

test('disposed feeds ignore pending results, timers and late subscriptions', async () => {
  const events = new EventEmitter()
  const { promise, resolve } = Promise.withResolvers()
  const chart = feed(events, () => promise)
  const calls = []
  const record = () => calls.push('unexpected')
  chart.onReady(record)
  chart.searchSymbols('', '', '', record)
  const pending = chart.resolveSymbol('A', record, record)
  chart.getDataFeedBarCallback = ({ onHistoryCallback }) => promise.then(onHistoryCallback)
  chart.getBars({}, '1', {}, record, record)
  chart.dispose()
  chart.subscribeBars({}, '1', record, 'late', record)
  resolve({ symbol: 'A' })
  await pending
  await new Promise(done => setTimeout(done, 0))
  assert.deepEqual(calls, [])
  assert.equal(events.listenerCount('symbol_change'), 0)
})
