import test from 'node:test'
import assert from 'node:assert/strict'

test('mobile widget resolves nested assets, paginates raw cursors and streams the selected interval', async () => {
  const messages = []
  let options
  globalThis.window = {}
  globalThis.location = new URL('http://127.0.0.1:12345/session/index.html')
  globalThis.VtsChart = { postMessage: raw => messages.push(JSON.parse(raw)) }
  globalThis.TradingView = {
    widget: class {
      constructor(config) { options = config }
      onChartReady(callback) { callback() }
    }
  }
  await import('../assets/chart/mobile.mjs')
  assert.equal(messages[0].type, 'init')
  window.startChart({ symbol: 'EURUSD', precision: 5, interval: '1D' })
  assert.equal(new URL(options.library_path, location.origin).pathname, '/session/library/')
  const feed = options.datafeed
  const symbol = { symbol: 'EURUSD' }
  let page
  feed.getBars(symbol, '1D', { firstDataRequest: true, to: 1700096400 }, bars => { page = bars }, assert.fail)
  const req = messages.at(-1)
  assert.equal(req.params.klineType, '1day')
  window.receivePage(req.id, {
    bars: ['1700010000000,1.25,1.30,1.20,1.23,1700006400000'],
    buckets: [{ start: 1700010000000, end: 1700096400000, chartTime: 1700006400000 }]
  })
  await new Promise(resolve => setImmediate(resolve))
  assert.equal(page[0].time, 1700006400000)
  const prices = []
  feed.subscribeBars(symbol, '1D', bar => prices.push(bar.close), 'day', () => {})
  window.chartTick(1700011000000, 1.234567)
  feed.unsubscribeBars('day')
  window.chartTick(1700012000000, 1.23458)
  assert.deepEqual(prices, [1.23457])
  feed.getBars(symbol, '1D', { firstDataRequest: false, to: 1700006400 }, bars => { page = bars }, assert.fail)
  const next = messages.at(-1)
  assert.equal(next.params.klineTime, 1700010000000)
  window.receivePage(next.id, { bars: [], buckets: [] })
  await new Promise(resolve => setImmediate(resolve))
  assert.deepEqual(page, [])
})
