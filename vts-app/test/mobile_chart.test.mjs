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

let run = 0
async function terminal() {
  const messages = [], widgets = []
  globalThis.window = {}
  globalThis.location = new URL('http://127.0.0.1:12345/session/index.html')
  globalThis.VtsChart = { postMessage: raw => messages.push(JSON.parse(raw)) }
  globalThis.TradingView = {
    widget: class {
      constructor(config) {
        this.config = config
        this.period = config.interval
        this.calls = []
        this.events = {}
        widgets.push(this)
      }
      onChartReady(callback) { callback() }
      activeChart() { return this }
      subscribe(key, handler) { this.events[key] = handler }
      resolution() { return this.period }
      setResolution(value) { this.period = value; return Promise.resolve(true) }
      dataReady(cb) { this.drawn = cb; return false }
      selectLineTool(draw) { this.calls.push(draw) }
      executeActionById(action) { this.calls.push(action) }
      setChartType(style, cb) { this.style = style; cb() }
      chartType() { return this.style ?? 1 }
      save(cb) { cb({ label: this.config.symbol }) }
      async changeTheme(value) { this.theme = value }
      applyOverrides(overrides) { this.overrides = overrides }
      remove() { this.removed = true }
    }
  }
  await import('../assets/chart/mobile.mjs?case=' + ++run)
  return { messages, widgets }
}
const response = { bars: ['1700010000000,5,7,3,6,1700010000000'], buckets: [] }
const loaded = () => new Promise(resolve => setImmediate(resolve))

test('dataReady controls handoff, and a late response cannot paint or save over a new symbol', async () => {
  const { messages, widgets } = await terminal()
  window.startChart({ symbol: 'AAPL', precision: 2, interval: '15', chart: 8 })
  const old = widgets[0]
  const request = {firstDataRequest:true, to:1700096400}
  old.config.datafeed.getBars({symbol:'AAPL'}, '15', request, () => {}, assert.fail)
  const stale = messages.at(-1)
  window.startChart({symbol:'NVDA',precision:2,interval:'5',chart:9})
  const next = widgets[1]
  assert.equal(old.removed, true)
  assert.equal(next.config.disabled_features.includes('display_market_status'), true)
  window.receivePage(stale.id, response)
  let close
  next.config.datafeed.getBars({symbol:'NVDA'}, '5', request, bars => {close=bars[0].close}, assert.fail)
  window.receivePage(messages.at(-1).id, response)
  await loaded()
  assert.equal(close, 6)
  assert.equal(messages.some(m => m.type === 'loaded'), false)
  next.drawn()
  assert.deepEqual(messages.at(-1), {type:'loaded',resolution:'5',chart:9})
  let ticks = 0
  next.config.datafeed.subscribeBars({symbol:'NVDA'},'5',()=>ticks++,'5',()=>{})
  window.chartTick(1700010001000, 6.04, 8)
  assert.equal(ticks,0)
  window.chartTick(1700010001000, 6.06, 9)
  assert.equal(ticks,1)
})

test('settings, drawings, chart styles and save use the embedded chart API and refuse unknown actions', async () => {
  const { messages, widgets } = await terminal()
  window.startChart({ symbol:'AAPL',precision:2,interval:'15',chart:7,dark:true,layout:{id:'layout'} })
  const [widget] = widgets
  assert.equal(widget.config.theme, 'dark')
  assert.deepEqual(widget.config.saved_data, {id:'layout'})
  for (const action of ['insertIndicator','chartProperties','undo','redo','paneObjectTree']) window.chartTool(action)
  window.chartTool('draw','horizontal_line')
  assert.deepEqual(widget.calls,['insertIndicator','chartProperties','undo','redo','paneObjectTree','horizontal_line'])
  widget.events.drawing_event('id','create')
  assert.equal(messages.at(-1).type, 'drawingEnded')
  window.chartTool('style',2)
  assert.deepEqual(messages.at(-1), {type:'style',style:2,chart:7})
  window.chartTool('draw', 'not-a-drawing')
  assert.equal(messages.at(-1).type,'toolError')
  window.chartTool('unknown')
  assert.equal(messages.at(-1).type,'toolError')
  await window.setPeriod('1D')
  await window.setPeriod('private')
  window.chartTool('save')
  assert.deepEqual(messages.at(-1),{type:'save',resolution:'1D',manual:true,layout:{label:'AAPL'},chart:7})
  window.startChart({symbol:'NVDA',precision:2,interval:'1',chart:8})
  assert.equal(widgets[1].config.saved_data,undefined)
})

test('out-of-order resolution requests cannot turn the toolbar back to an older interval', async () => {
  const { messages, widgets } = await terminal()
  window.startChart({symbol:'EURUSD',precision:5,interval:'15',chart:1})
  const chart = widgets[0]
  const deferred = []
  chart.setResolution = period => new Promise(resolve => deferred.push(() => resolve(true)))
  const initial = window.setPeriod('5')
  const latest = window.setPeriod('30')
  chart.period = '30'
  deferred[1]()
  await latest
  deferred[0]()
  await initial
  window.chartTool('save')
  assert.equal(messages.at(-1).resolution,'30')
})

test('theme changes keep saved drawings and restore the app palette without erasing same-theme settings', async () => {
  const { widgets } = await terminal()
  const opts = { symbol: 'AAPL', precision: 2, interval: '15', dark: true, layout: { id: 'my-drawing' } }
  window.startChart({ ...opts, chart: 1, layoutDark: false })
  const [widget] = widgets
  await loaded()
  assert.equal(widget.theme, 'dark')
  assert.equal(widget.overrides['paneProperties.background'], '#11161d')
  assert.equal(widget.overrides['mainSeriesProperties.candleStyle.upColor'], '#58adff')
  await window.chartTool('theme', false)
  assert.equal(widget.theme, 'light')
  assert.equal(widget.overrides['mainSeriesProperties.candleStyle.upColor'], '#1976d2')
  assert.deepEqual(widget.config.saved_data, opts.layout)
  window.startChart({ ...opts, chart: 2, layoutDark: true })
  await loaded()
  assert.equal(widgets[1].overrides, undefined)
})
