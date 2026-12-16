import { ChartDatafeed } from './chart-datafeed.mjs'
import { applyQuote, loadChartPage } from './kline-chart.mjs'

const send = message => VtsChart.postMessage(JSON.stringify(message))
const pending = new Map()
let sequence = 0
function request(params) {
  return new Promise((resolve, reject) => {
    const id = ++sequence
    const timer = setTimeout(() => {
      pending.delete(id)
      reject(new Error('timeout'))
    }, 30000)
    pending.set(id, data => {
      clearTimeout(timer)
      pending.delete(id)
      data ? resolve({ data }) : reject(new Error('history'))
    })
    send({ type: 'history', id, params })
  })
}

window.receivePage = (id, data) => pending.get(id)?.(data)

window.startChart = ({ symbol, precision, interval }) => {
  const series = new Map()
  const subscribers = new Map()
  let current = interval
  const round = n => Number(n.toFixed(precision))
  const feed = new ChartDatafeed({
    locale: 'zh',
    loadSymbol: () => ({ symbol, symbolDecimal: precision, exchange: 'VTS' }),
    resolution: () => current,
    events: { on() {}, off() {} },
    setActiveSymbolInfo(info) {
      if (info.onRealtimeCallback) subscribers.set(info.subscriberUID, info)
    },
    removeActiveSymbol: uid => subscribers.delete(uid),
    async getDataFeedBarCallback({ resolution, firstDataRequest, to, onHistoryCallback, onErrorCallback }) {
      if (firstDataRequest) {
        current = resolution
        series.set(resolution, {})
        send({ type: 'loading', resolution })
      }
      const state = series.get(resolution) || {}
      const end = firstDataRequest ? to : state.cursor ?? to
      try {
        const page = await loadChartPage(request, {
          symbol, resolution, end, size: 200, first: firstDataRequest
        }, round, String)
        if (series.get(resolution) !== state) return onHistoryCallback([], { noData: true })
        const bars = page.bars.filter(bar => bar.klineTime < end * 1000)
        if (firstDataRequest) {
          state.buckets = page.buckets
          state.last = bars[bars.length - 1]
          if (current === resolution) send({ type: bars.length ? 'loaded' : 'empty', resolution })
        }
        if (bars.length) state.cursor = bars[0].klineTime / 1000
        onHistoryCallback(bars, { noData: !bars.length })
      } catch {
        onErrorCallback('History unavailable')
        if (current === resolution && series.get(resolution) === state) send({ type: 'error', resolution })
      }
    }
  })
  const widget = new TradingView.widget({
    container: 'chart', library_path: './library/', datafeed: feed,
    symbol, interval, autosize: true, locale: 'zh', timezone: 'Asia/Shanghai',
    disabled_features: ['header_symbol_search', 'symbol_search_hot_key', 'header_compare',
      'header_saveload', 'header_screenshot', 'header_fullscreen_button', 'use_localstorage_for_settings',
      'create_volume_indicator_by_default', 'timeframes_toolbar'],
    enabled_features: ['iframe_loading_same_origin', 'hide_left_toolbar_by_default'],
    favorites: { intervals: ['1', '5', '15', '60', '1D'] }
  })
  widget.onChartReady(() => {
    window.setPeriod = period => widget.activeChart().setResolution(period)
    window.reloadBars = () => {
      for (const info of subscribers.values()) info.onResetCacheNeededCallback()
      widget.activeChart().resetData()
    }
    send({ type: 'ready' })
  })
  window.chartTick = (timestamp, buy) => {
    for (const { resolution, onRealtimeCallback } of subscribers.values()) {
      const state = series.get(resolution)
      if (!state?.buckets) continue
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
}
send({ type: 'init' })
