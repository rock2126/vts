// Node >= 20. With the client dependencies installed, add jsdom@26 to NODE_PATH if needed.
// Run from vts-client: node --test tests/tradingview-lifecycle.test.cjs
const assert = require('node:assert/strict')
const { readFileSync } = require('node:fs')
const { join } = require('node:path')
const { test, before, after } = require('node:test')
const ts = require('typescript')
const { JSDOM } = require('jsdom')
const dom = new JSDOM('', { url: 'https://chart.test/' })
const { window } = dom
Object.assign(globalThis, { window, document: window.document, location: window.location, IS_REACT_ACT_ENVIRONMENT: true })
const React = require('react')
const { act } = React.act ? React : require('react-dom/test-utils')
const { createRoot } = require('react-dom/client')
const { observable, runInAction } = require('mobx')
let Widget
before(async () => {
  Widget = (await import('../src/libs/charting_library/charting_library.esm.js')).widget
})
after(() => window.close())

// Execute the checked-out TSX, options and store. No Umi runtime or remote datafeed.
function load(file, mocks, name = 'default') {
  const { outputText } = ts.transpileModule(readFileSync(join(__dirname, '../src', file), 'utf8'), {
    fileName: file,
    compilerOptions: {
      target: ts.ScriptTarget.ES2020, module: ts.ModuleKind.CommonJS, experimentalDecorators: true,
      esModuleInterop: true, jsx: ts.JsxEmit.ReactJSX
    }
  })
  const exports = {}
  const resolve = id => Object.hasOwn(mocks, id) ? mocks[id] : require(id)
  new Function('require', 'exports', outputText)(resolve, exports)
  return exports[name]
}

function mount(t, { connected = true, strict = false, symbol = 'A', crm = false, history } = {}) {
  const src = crm ? '../../vts-crm-manager/src/' : ''
  const component = src + (crm ? 'components/Trade/comp/TradingView/TVChart/' : 'components/Web/Tradingview/')
  const widgets = [], changes = [], styles = []
  const host = document.createElement('div')
  if (connected) document.body.append(host)
  const trade = observable({ activeSymbolName: symbol, getActiveSymbolInfo() { return { symbol: this.activeSymbolName } } })
  const intl = observable({ locale: 'en' })
  const theme = observable({ mode: 'light', isDark: false })
  const noop = () => {}
  class Probe extends Widget {
    constructor(options) {
      super(options)
      this.options = options
      this.callbacks = []
      this.removals = 0
      widgets.push(this)
    }
    onChartReady(callback) {
      this.callbacks.push(callback) // Keep a copy to simulate a late delivery even after remove().
      super.onChartReady(callback)
    }
    remove() { this.removals++; super.remove() }
    resets = 0
    activeChart() {
      return {
        createStudy: noop,
        onIntervalChanged: () => ({ subscribe: noop }),
        getTimezoneApi: () => ({ onTimezoneChanged: () => ({ subscribe: noop }) }),
        resetData: () => this.resets++,
        setSymbol: (name, options) => {
          changes.push([name, this])
          this.dataReady = options.dataReady
        }
      }
    }
    async ready() { for (const callback of this.callbacks.splice(0)) await callback() }
  }
  const mocks = {
    '@/libs/charting_library': { widget: Probe },
    '@/utils': { isPCByWidth: () => true },
    '@/utils/request': {}, 'number-precision': { enableBoundaryChecking: noop }, dayjs: {},
    '../../../packages/kline-chart.mjs': { loadChartPage: history }, '@/context/mobxProvider': {},
    '@/utils/storage': { STORAGE_GET_TRADINGVIEW_RESOLUTION: () => '1' },
    '@/utils/cn': { cn: noop }, '@/context/envProvider': { useEnv: () => ({ isPc: true }) },
    '@/context/themeProvider': { useTheme: () => ({ theme }) }, '@/env': { getEnv: () => ({ name: 'test' }) },
    '@/constants/enum': { getTradingViewLng: () => intl.locale },
    '@/components/Base/BubbleSpinner': () => null, '@ant-design/use-emotion-css': { useEmotionCss: noop },
    '@ant-design/icons': { LoadingOutlined: () => null }, '@/utils/platformAsset': {},
    '@umijs/max': { useIntl: () => intl, useModel: () => ({}) }, ahooks: { usePrevious: noop }, 'react-device-detect': { isChrome: true },
    './constant': { ThemeConst: {}, STORAGE_GET_CHART_PROPS: noop, STORAGE_REMOVE_CHART_PROPS: noop },
    './customIndicators/ma': noop, './datafeed': class { disposed = 0; dispose() { this.disposed++ } },
    './theme': {},
    './widgetMethods': {
      setCSSCustomProperty: ({ tvWidget }) => styles.push(tvWidget),
      createWatermarkLogo: noop, applyOverrides: noop, setChartStyleProperties: noop
    }
  }
  const kline = load(src + 'mobx/kline.ts', mocks)
  mocks['@/mobx/kline'] = kline
  mocks['@/context/mobxProvider'].useStores = () => ({ trade, kline })
  mocks['@/context/mobxProvider'].stores = { trade, kline }
  mocks['./widgetMethods'].setSymbol = load(component + 'widgetMethods.ts', mocks, 'setSymbol')
  mocks['./widgetOpts'] = load(component + 'widgetOpts.tsx', mocks)
  const Chart = load(component + 'index.tsx', mocks)
  const root = createRoot(host), ref = React.createRef()
  const chart = React.createElement(Chart, crm ? {} : { ref })
  const unmount = () => act(() => root.unmount())
  t.after(() => { unmount(); host.remove() })
  act(() => root.render(strict ? React.createElement(React.StrictMode, null, chart) : chart))
  return { widgets, ref, kline, changes, styles, host, trade, theme, intl, unmount }
}

test('detached root never starts the iframe constructor', t => {
  const { widgets, kline } = mount(t, { connected: false })
  assert.equal(widgets.length, 0)
  assert.equal(kline.tvWidget, null)
})

test('initial symbol creates one widget, theme and locale each replace it once', t => {
  const { widgets, theme, intl, host } = mount(t)
  assert.equal(widgets.length, 1)
  act(() => runInAction(() => { theme.mode = 'dark'; theme.isDark = true }))
  act(() => runInAction(() => { intl.locale = 'fr' }))
  assert.deepEqual(widgets.map(w => [w.options.theme, w.options.locale]), [['light','en'], ['dark','en'], ['dark','fr']])
  assert.equal(host.querySelectorAll('iframe').length, 1)
})

test('reload before ready removes each previous iframe and disposes its feed once', t => {
  const { widgets, ref, host } = mount(t)
  act(() => { ref.current.reload(); ref.current.reload() })
  assert.deepEqual(widgets.map(w => w.removals), [1, 1, 0])
  assert.deepEqual(widgets.map(w => w.options.datafeed.disposed), [1, 1, 0])
  assert.equal(host.querySelectorAll('iframe').length, 1)
})

test('late ready and symbol callbacks cannot touch the replacement', async t => {
  const { widgets, ref, kline, changes, styles } = mount(t)
  act(() => ref.current.reload())
  await act(async () => { for (const old of widgets.slice(0, -1)) await old.ready() })
  assert.equal(kline.isChartLoading, true)
  assert.equal(changes.length + styles.length, 0)
  await act(() => widgets.at(-1).ready())
  assert.equal(kline.isChartLoading, false)
  assert.equal(styles[0], widgets.at(-1))
})

test('StrictMode replay, clean twice, unmount and retained reload are safe', async t => {
  const { widgets, ref, kline, unmount, styles } = mount(t, { strict: true })
  const api = ref.current
  assert.equal(widgets.filter(w => !w.removals).length, 1)
  act(() => { api.clean(); api.clean() })
  assert.equal(kline.tvWidget, null)
  unmount()
  const count = widgets.length
  act(() => api.reload())
  await act(async () => { for (const w of widgets) await w.ready() })
  assert.equal(widgets.length, count)
  assert.ok(widgets.every(w => w.removals === 1 && w.options.datafeed.disposed === 1))
  assert.equal(styles.length, 0)
})

test('late symbol initializes once and latest symbol wins while loading', async t => {
  const { widgets, trade, changes } = mount(t, { symbol: '' })
  assert.equal(widgets.length, 0)
  for (const name of ['A', 'B', 'C']) act(() => runInAction(() => { trade.activeSymbolName = name }))
  assert.equal(widgets.length, 1)
  await act(() => widgets[0].ready())
  assert.equal(changes.at(-1)?.[0], 'C')
  assert.equal(changes.at(-1)?.[1], widgets[0])
})

test('old 100 ms refresh and dataReady timers cannot affect the next widget', async t => {
  const { widgets, ref, kline } = mount(t)
  const first = widgets.at(-1)
  await act(() => first.ready())
  const pending = []
  const realTimer = global.setTimeout
  t.mock.method(global, 'setTimeout', (fn, delay, ...args) => {
    if (delay !== 100) return realTimer(fn, delay, ...args)
    pending.push(fn)
  })
  act(() => { kline.forceRefreshKlineData(); first.dataReady() })
  assert.equal(pending.length, 2)
  act(() => { ref.current.reload(); kline.setSwitchSymbolLoading(true) })
  act(() => pending.forEach(fn => fn()))
  assert.equal(widgets.at(-1).resets, 0)
  assert.equal(kline.switchSymbolLoading, true)
})

test('ordinary unmount while loading releases widget, feed and loading flags', t => {
  const { widgets, kline, unmount } = mount(t)
  unmount()
  assert.equal(kline.tvWidget, null)
  assert.equal(kline.isChartLoading, false)
  assert.equal(kline.switchSymbolLoading, false)
  assert.equal(widgets.at(-1).removals, 1)
  assert.equal(widgets.at(-1).options.datafeed.disposed, 1)
})

test('connected reloads still deliver the real innerWindowLoad event to the current widget', async t => {
  const { ref, host, kline, widgets, styles } = mount(t)
  act(() => { ref.current.reload(); ref.current.reload() })
  const frame = host.querySelector('iframe').contentWindow
  let finished = 0
  frame.widgetReady = callback => callback()
  frame.initializationFinished = () => { finished++ }
  await act(async () => {
    frame.dispatchEvent(new frame.Event('innerWindowLoad'))
    await Promise.resolve()
  })
  assert.equal(finished, 1)
  assert.equal(styles.length, 1)
  assert.equal(styles[0], widgets.at(-1))
  assert.equal(kline.isChartLoading, false)
})

test('a pending symbol change cannot swallow the latest selection', async t => {
  const { widgets, trade, changes } = mount(t)
  const widget = widgets[0]
  await act(() => widget.ready())
  widget.onChartReady = callback => callback()
  t.mock.timers.enable({ apis: ['setTimeout'] })
  act(() => runInAction(() => { trade.activeSymbolName = 'B' }))
  act(() => runInAction(() => { trade.activeSymbolName = 'C' }))
  act(() => { widget.dataReady(); t.mock.timers.tick(100) })
  assert.equal(changes.at(-1)[0], 'C')
  assert.equal(widgets.length, 1)
})

test('CRM unmount before ready releases the iframe and ignores queued callbacks', async t => {
  const { widgets, kline, unmount, styles } = mount(t, { crm: true })
  unmount()
  await act(() => widgets[0].ready())
  assert.equal(widgets[0].removals, 1)
  assert.equal(kline.tvWidget, null)
  assert.equal(styles.length, 0)
})

for (const crm of [false, true]) {
  test((crm ? 'CRM' : 'client') + ' ignores a late history page for a replaced widget with the same symbol', async t => {
    const page = Promise.withResolvers()
    const { kline, unmount } = mount(t, { crm, history: () => page.promise })
    const args = { symbolInfo: { symbol: 'A' }, resolution: '1' }
    const calls = []
    const pending = kline.getDataFeedBarCallback({
      ...args, firstDataRequest: true, onHistoryCallback: () => calls.push('history'), onErrorCallback: () => calls.push('error')
    })
    unmount()
    kline.setTvWidget({}, () => {})
    kline.setActiveSymbolInfo(args)
    page.resolve({ bars: [{ klineTime: 1000 }], series: 1, buckets: [] })
    await pending
    assert.deepEqual(calls, [])
    assert.equal(kline.bars.length, 0)
  })
}

test('a delayed attachment initializes once and unmount cancels the observer', async t => {
  const late = mount(t, { connected: false })
  const gone = mount(t, { connected: false })
  gone.unmount()
  await act(async () => { document.body.append(late.host, gone.host) })
  assert.equal(late.widgets.length, 1)
  assert.equal(gone.widgets.length, 0)
})

test('CRM latest selection wins and old refresh timers are harmless', async t => {
  const { widgets, trade, changes, kline, unmount } = mount(t, { crm: true })
  const widget = widgets[0]
  for (const name of ['B', 'C']) act(() => runInAction(() => { trade.activeSymbolName = name }))
  await act(() => widget.ready())
  assert.deepEqual(changes.map(([name]) => name), ['C'])
  t.mock.timers.enable({ apis: ['setTimeout'] })
  kline.forceRefreshKlineData()
  const previous = widget.resets
  unmount()
  t.mock.timers.tick(100)
  assert.equal(widget.resets, previous)
})

function embeddedChart(t) {
  const src = '../../vts-tradingview/src/'
  const ws = load(src + 'stores/ws.ts', {
    dayjs: {}, 'js-base64': {}, 'number-precision': { enableBoundaryChecking() {} },
    'reconnecting-websocket': {}, '@/env': {}, '@/utils/request': {}, '@/utils/tools': {},
    '../../../packages/kline-chart.mjs': {}
  })
  const events = []
  const widgets = []
  let resolveTheme
  const theme = new Promise(resolve => { resolveTheme = resolve })
  class Chart {
    constructor() { widgets.push(this) }
    onChartReady(fn) { this.ready = fn }
    activeChart() { return this }
    onIntervalChanged() { return { subscribe: (_, fn) => { this.interval = fn } } }
    getTimezoneApi() { return this }
    onTimezoneChanged() { return { subscribe() {} } }
    setTimezone() {}
    createStudy() {}
    changeTheme() { return theme }
    resetData() { events.push('reset') }
    setSymbol(symbol) { events.push(symbol) }
    remove() { events.push('remove') }
  }
  const router = { query: { theme: 'dark' } }
  const Component = load(src + 'components/Tradingview/index.tsx', {
    'public/static/charting_library/charting_library.esm.js': { widget: Chart },
    '@/context/mobxProvider': { useStores: () => ({ ws }) },
    './constant': { ThemeConst: {}, STORAGE_GET_CHART_PROPS() {}, STORAGE_REMOVE_CHART_PROPS() {} },
    './widgetMethods': { setCSSCustomProperty() {}, setChartStyleProperties: () => events.push('style'), applyOverrides() {} },
    './widgetOpts': () => ({ datafeed: { dispose: () => events.push('dispose') } }),
    '@/context/configProvider': { useConfig: () => ({}) }, 'next/router': { useRouter: () => router },
    vconsole: class {}, '@/utils/getInjectParams': { getInjectParams: () => ({}) },
    '@/utils/mitt': { emit() {} }, 'react-device-detect': {}, '@/stores': { ws, global: { setSymbolInfo() {} } },
    '@/utils/storage': { STORAGE_SET_TRADINGVIEW_RESOLUTION() {} }
  })
  const host = document.body.appendChild(document.createElement('div'))
  const root = createRoot(host)
  const render = () => act(() => root.render(React.createElement(Component, { query: router.query })))
  render()
  const close = () => { act(() => root.unmount()); host.remove() }
  t.after(close)
  return { ws, widgets, resolveTheme, events, close, replace() { router.query = { theme: 'light' }; render() } }
}

test('embedded chart discards work queued before a router change', async t => {
  t.mock.timers.enable({ apis: ['setTimeout'] })
  const { ws, widgets, resolveTheme, events, replace } = embeddedChart(t)
  let ready
  act(() => { ready = widgets[0].ready() })
  widgets[0].interval('1')
  ws.forceRefreshKlineData()
  replace()
  resolveTheme()
  await ready
  act(() => t.mock.timers.tick(140))
  assert.equal(ws.tvWidget, widgets[1])
  assert.deepEqual(events, ['remove', 'dispose'])
  act(() => { ready = widgets[1].ready() })
  await ready
  ws.forceRefreshKlineData()
  act(() => t.mock.timers.tick(140))
  assert.deepEqual(events.slice(2), ['style', 'reset'])
})

test('embedded chart releases both references on unmount', t => {
  const { ws, close } = embeddedChart(t)
  close()
  assert.equal(ws.tvWidget, null)
  assert.equal(window.tvWidget, undefined)
})

test('embedded RN symbol messages target only the latest selection on the original chart', t => {
  const previous = process.env.APP_MODE
  t.after(() => {
    if (previous === undefined) delete process.env.APP_MODE
    else process.env.APP_MODE = previous
  })
  process.env.APP_MODE = '1'
  t.mock.timers.enable({ apis: ['setTimeout'] })
  const { widgets, events, replace } = embeddedChart(t)
  const send = symbol => window.dispatchEvent(new window.MessageEvent('message', {
    data: JSON.stringify({ type: 'changeSymbol', payload: { symbol } })
  }))
  const callbacks = []
  widgets[0].onChartReady = fn => callbacks.push(fn)
  send('A')
  t.mock.timers.tick(100)
  send('B')
  send('C')
  t.mock.timers.tick(100)
  callbacks.forEach(fn => fn())
  assert.deepEqual(events, ['reset', 'C'])
  send('D')
  replace()
  widgets[1].onChartReady = fn => fn()
  act(() => t.mock.timers.tick(100))
  assert.deepEqual(events, ['reset', 'C', 'remove', 'dispose'])
})
