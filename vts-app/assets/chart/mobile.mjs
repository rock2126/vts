import { ChartDatafeed } from './chart-datafeed.mjs'
import { applyQuote, loadChartPage } from './kline-chart.mjs'

const send = message => VtsChart.postMessage(JSON.stringify(message))
let sequence = 0
let currentChart
const pending = new Map()

function request(params, chart) {
  return new Promise((resolve, reject) => {
    const id = ++sequence
    const timer = setTimeout(() => pending.get(id)?.finish(null), 30000)
    pending.set(id, { chart, finish(data) {
      clearTimeout(timer)
      pending.delete(id)
      data ? resolve({ data }) : reject(new Error('history'))
    } })
    send({ type: 'history', id, params, chart })
  })
}

window.receivePage = (id, data) => pending.get(id)?.finish(data)
const actions = new Set(['insertIndicator', 'chartProperties', 'scalesProperties', 'drawingToolbarAction',
  'paneObjectTree', 'undo', 'redo', 'chartReset', 'lineHide', 'lineToggleLock', 'showCountdown'])
const drawings = new Set(['trend_line', 'horizontal_line', 'vertical_line', 'parallel_channel', 'fib_retracement',
  'rectangle', 'text', 'ray', 'arrow', 'cursor'])
const styles = new Set([0, 1, 2, 3, 9, 12])
const periods = new Set(['1', '5', '15', '30', '60', '240', '1D', '1W', '1M'])

function palette(dark) {
  const foreground = dark ? '#edf2f8' : '#141c26'
  const background = dark ? '#11161d' : '#ffffff'
  const grid = dark ? '#26303c' : '#edf0f4'
  const rising = dark ? '#58adff' : '#1976d2'
  const falling = dark ? '#ff737c' : '#d23644'
  const overrides = {
    'paneProperties.backgroundType': 'solid',
    'paneProperties.background': background,
    'paneProperties.vertGridProperties.color': grid,
    'paneProperties.horzGridProperties.color': grid,
    'scalesProperties.textColor': foreground,
    'mainSeriesProperties.candleStyle.upColor': rising,
    'mainSeriesProperties.candleStyle.downColor': falling,
    'mainSeriesProperties.candleStyle.borderUpColor': rising,
    'mainSeriesProperties.candleStyle.borderDownColor': falling,
    'mainSeriesProperties.candleStyle.wickUpColor': rising,
    'mainSeriesProperties.candleStyle.wickDownColor': falling,
  }
  return { overrides, rising, background }
}

// Each view owns all of its cursors, subscriptions and callback IDs. The WebView
// stays mounted across symbol changes, but late pages cannot enter the new chart.
window.startChart = ({ symbol, precision, interval, dark = false, chart = 0, layout, layoutDark }) => {
  currentChart?.dispose()
  const series = new Map()
  const subscribers = new Map()
  let current = interval
  let active = true
  let ready = false
  let latestTick
  let saveTimer
  let api
  let requestVersion = 0
  let pendingPeriod
  const post = message => { if (active) send({ ...message, chart }) }
  const round = n => Number(n.toFixed(precision))
  // Feeding the history callback does not imply that the iframe has drawn
  // its series. Wait for the public chart API, then cross a paint boundary.
  function reveal(resolution, state) {
    if (!ready || !active || resolution !== current || !state?.last || state.revealing) return
    state.revealing = true
    const paint = () => {
      state.revealing = false
      if (!active || current !== resolution || series.get(resolution) !== state) return
      if (api?.resolution && api.resolution() !== resolution) return
      post({ type: 'loaded', resolution })
    }
    const drawn = () => {
      if (typeof requestAnimationFrame === 'function') requestAnimationFrame(() => requestAnimationFrame(paint))
      else paint()
    }
    if (api?.dataReady) api.dataReady(drawn)
    else drawn()
  }

  const feed = new ChartDatafeed({
    locale: 'zh',
    loadSymbol: name => name === symbol || name === 'VTS:' + symbol
      ? { symbol, symbolDecimal: precision, exchange: 'VTS' } : null,
    resolution: () => current,
    events: { on() {}, off() {} },
    setActiveSymbolInfo(info) {
      if (info.onRealtimeCallback) {
        subscribers.set(info.subscriberUID, info)
        if (latestTick) queueMicrotask(() => {
          if (active && subscribers.has(info.subscriberUID)) tick(...latestTick, info)
        })
      }
    },
    removeActiveSymbol: uid => subscribers.delete(uid),
    async getDataFeedBarCallback({ symbolInfo, resolution, firstDataRequest, to, onHistoryCallback, onErrorCallback }) {
      if (!active || (symbolInfo?.symbol && symbolInfo.symbol !== symbol)) {
        return onHistoryCallback([], { noData: true })
      }
      if (firstDataRequest) {
        series.set(resolution, {})
        post({ type: 'loading', resolution })
      }
      const state = series.get(resolution) || {}
      const end = firstDataRequest ? to : state.cursor ?? to
      try {
        const page = await loadChartPage(params => request(params, chart), {
          symbol, resolution, end, size: 200, first: firstDataRequest
        }, round, String)
        if (!active || series.get(resolution) !== state) return onHistoryCallback([], { noData: true })
        const bars = page.bars.filter(bar => bar.klineTime < end * 1000)
        if (firstDataRequest) {
          state.buckets = page.buckets
          state.last = bars[bars.length - 1]
        }
        if (bars.length) state.cursor = bars[0].klineTime / 1000
        onHistoryCallback(bars, { noData: !bars.length })
        if (firstDataRequest && current === resolution) {
          if (!bars.length) post({ type: 'empty', resolution })
          else reveal(resolution, state)
        }
      } catch {
        if (!active || series.get(resolution) !== state) return
        onErrorCallback('History unavailable')
        if (current === resolution && series.get(resolution) === state) post({ type: firstDataRequest ? 'error' : 'pageError', resolution })
      }
    }
  })
  const { overrides, background, rising } = palette(dark)
  globalThis.document?.body?.style?.setProperty('background', background)
  const widget = new TradingView.widget({
    container: 'chart', library_path: new URL('./library/', location.href).href, datafeed: feed,
    symbol, interval, autosize: true, locale: 'zh', timezone: 'Asia/Shanghai', theme: dark ? 'dark' : 'light',
    ...(layout && { saved_data: layout }),
    auto_save_delay: 1,
    loading_screen: { backgroundColor: background, foregroundColor: rising },
    overrides,
    disabled_features: ['display_market_status', 'header_widget', 'header_symbol_search', 'symbol_search_hot_key', 'header_compare',
      'header_saveload', 'header_screenshot', 'header_fullscreen_button', 'use_localstorage_for_settings',
      'create_volume_indicator_by_default', 'timeframes_toolbar', 'show_symbol_logo_in_legend',
      'show_symbol_logos', 'show_exchange_logos'],
    enabled_features: ['iframe_loading_same_origin', 'hide_left_toolbar_by_default'],
  })

  function save(manual = false) {
    if (!active || !ready || !widget.save || pendingPeriod) return
    const resolution = current
    widget.save(state => {
      if (current === resolution) post({ type: 'save', layout: state, resolution, manual })
    })
  }

  function changed() {
    clearTimeout(saveTimer)
    saveTimer = setTimeout(() => save(), 350)
  }

  function tick(timestamp, buy, only) {
    if (!active || !Number.isFinite(buy) || buy <= 0 || !Number.isSafeInteger(timestamp)) return
    if (latestTick && timestamp < latestTick[0]) return
    latestTick = [timestamp, buy]
    for (const { resolution, onRealtimeCallback } of only ? [only] : subscribers.values()) {
      const state = series.get(resolution)
      if (!state?.buckets || resolution !== current) continue
      const calendar = state.buckets
      if (calendar.length && timestamp >= calendar[calendar.length - 1].end) {
        if (!state.reloading) {
          state.reloading = true
          window.reloadBars?.()
        }
        continue
      }
      const bar = applyQuote(state.last || {}, resolution, calendar, timestamp, round(buy))
      if (!bar) continue
      state.last = bar
      onRealtimeCallback(bar)
    }
  }

  currentChart = {
    dispose() {
      active = false
      clearTimeout(saveTimer)
      for (const page of pending.values()) if (page.chart === chart) page.finish(null)
      subscribers.clear()
      feed.dispose?.()
      widget.remove?.()
    }
  }
  window.chartTick = (timestamp, buy, owner = chart) => { if (owner === chart) tick(timestamp, buy) }
  window.setPeriod = undefined
  window.reloadBars = undefined
  window.chartTool = undefined
  widget.onChartReady(() => {
    if (!active) return
    ready = true
    api = widget.activeChart?.()
    // TradingView can restore the palette embedded in a saved chart. Keep
    // chart-specific styling unless the app has actually switched theme.
    let themeRequest = 0
    async function changeTheme(value) {
      const version = ++themeRequest
      const colors = palette(value)
      globalThis.document?.body?.style?.setProperty('background', colors.background)
      try {
        await widget.changeTheme(value ? 'dark' : 'light')
        if (active && version === themeRequest) widget.applyOverrides(colors.overrides)
      } catch {
        if (active && version === themeRequest) post({ type: 'toolError' })
      }
    }
    if (layout && typeof layoutDark === 'boolean' && layoutDark !== dark) changeTheme(dark)
    const style = () => post({ type: 'style', style: api?.chartType?.() })
    window.setPeriod = async period => {
      if (!active || !periods.has(period)) return
      if (current === period && api?.resolution?.() === period && !pendingPeriod) {
        reveal(period, series.get(period))
        return
      }
      const version = ++requestVersion
      current = pendingPeriod = period
      try {
        const applied = await api.setResolution(period)
        if (!active || version !== requestVersion) return
        pendingPeriod = undefined
        if (applied === false && api.resolution?.() !== period) {
          post({ type: 'error', resolution: period })
          return
        }
        reveal(period, series.get(period))
        changed()
      } catch {
        if (active && version === requestVersion) {
          pendingPeriod = undefined
          post({ type: 'error', resolution: period })
        }
      }
    }
    window.reloadBars = () => {
      for (const info of subscribers.values()) info.onResetCacheNeededCallback()
      api.resetData()
    }
    window.chartTool = (name, value) => {
      try {
        if (actions.has(name)) api.executeActionById(name)
        else if (name === 'draw' && drawings.has(value)) widget.selectLineTool(value)
        else if (name === 'style' && styles.has(value)) api.setChartType(value, () => { style(); changed() })
        else if (name === 'save') save(true)
        else if (name === 'theme' && typeof value === 'boolean') return changeTheme(value)
        else post({ type: 'toolError' })
      } catch {
        post({ type: 'toolError' })
      }
    }
    for (const event of ['onAutoSaveNeeded', 'study_event']) widget.subscribe?.(event, changed)
    widget.subscribe?.('drawing_event', (_, event) => {
      if (event === 'create') post({ type: 'drawingEnded' })
      if (event !== 'click') changed()
    })
    widget.subscribe?.('onSelectedLineToolChanged', () => {
      if (widget.selectedLineTool?.() === 'cursor') post({ type: 'drawingEnded' })
    })
    api?.onChartTypeChanged?.().subscribe(null, () => { style(); changed() })
    api?.onIntervalChanged?.().subscribe(null, resolution => {
      if (pendingPeriod || !periods.has(resolution) || (api.resolution && api.resolution() !== resolution)) return
      current = resolution
      post({ type: 'interval', resolution })
      changed()
    })
    style()
    if (layout && api?.resolution && api.resolution() !== interval) window.setPeriod(interval)
    else reveal(current, series.get(current))
    post({ type: 'ready', resolution: current })
  })
}
send({ type: 'init' })
