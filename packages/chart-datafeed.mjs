const supportedResolutions = ['1', '5', '15', '30', '60', '240', '1D', '1W', '1M']
const intraday = supportedResolutions.slice(0, 6)

/** TradingView adapter shared by the web, CRM and embedded charts. */
export class ChartDatafeed {
  constructor({ locale, loadSymbol, resolution, symbols = [], events, setActiveSymbolInfo, removeActiveSymbol, getDataFeedBarCallback }) {
    this.localized = locale === 'zh_TW'
    this.loadSymbol = loadSymbol
    this.resolution = resolution
    this.symbols = symbols
    this.events = events
    this.setActiveSymbolInfo = setActiveSymbolInfo
    this.removeActiveSymbol = removeActiveSymbol
    this.getDataFeedBarCallback = getDataFeedBarCallback
    this.disposed = false
    this.resetHandlers = new Map()
  }

  defer(callback, value) {
    if (this.disposed) return
    setTimeout(() => {
      if (!this.disposed) callback(value)
    }, 0)
  }

  onReady(callback) {
    this.defer(callback, { supported_resolutions: [...supportedResolutions] })
  }

  async resolveSymbol(name, onResolved, onError) {
    if (this.disposed) return
    let info
    try {
      info = await this.loadSymbol(name)
      if (!info?.symbol) throw new Error('unknown_symbol')
    } catch {
      this.defer(onError, 'unknown_symbol')
      return
    }

    if (this.disposed) return
    const precision = info.symbolDecimal ?? 2
    const symbol = {
      ...info, name: info.symbol, ticker: info.symbol, precision, pricescale: 10 ** precision,
      description: this.localized ? info.remark || '' : info.symbol,
      exchange: info.exchange || '', listed_exchange: info.listed_exchange || info.exchange || '',
      format: 'price', minmov: 1, data_status: 'streaming',
      has_intraday: true, has_daily: true, has_weekly_and_monthly: true,
      supported_resolutions: [...supportedResolutions], intraday_multipliers: [...intraday],
      session: '0000-0000|0000-0000:1234567;1',
      timezone: /[DWMY]$/.test(this.resolution() || '') ? 'Etc/UTC' : 'Asia/Shanghai'
    }
    this.defer(onResolved, symbol)
  }

  searchSymbols(input, exchange, type, callback) {
    const matches = this.symbols.filter(item => item.name.includes(input || '')).map(item => ({
      symbol: item.name, full_name: item.name, ticker: item.name, type: item.type,
      description: this.localized ? item.description || item.name : item.name, exchange: this.localized ? item.exchange || '' : ''
    }))
    this.defer(callback, matches)
  }

  getBars(symbolInfo, resolution, period, onHistoryCallback, onErrorCallback) {
    if (this.disposed) return
    this.setActiveSymbolInfo({ symbolInfo, resolution })
    this.getDataFeedBarCallback({
      ...period, symbolInfo, resolution,
      onHistoryCallback: (...args) => { if (!this.disposed) onHistoryCallback(...args) },
      onErrorCallback: (...args) => { if (!this.disposed) onErrorCallback(...args) }
    })
  }

  subscribeBars(symbolInfo, resolution, onRealtimeCallback, subscriberUID, onResetCacheNeededCallback) {
    if (this.disposed) return
    this.unsubscribeBars(subscriberUID)
    this.setActiveSymbolInfo({ symbolInfo, resolution, onRealtimeCallback, subscriberUID, onResetCacheNeededCallback })
    const reset = () => onResetCacheNeededCallback()
    this.resetHandlers.set(subscriberUID, reset)
    this.events.on('symbol_change', reset)
  }

  unsubscribeBars(uid) {
    const reset = this.resetHandlers.get(uid)
    if (!reset) return
    this.events.off('symbol_change', reset)
    this.resetHandlers.delete(uid)
    this.removeActiveSymbol(uid)
  }

  dispose() {
    this.disposed = true
    for (const uid of this.resetHandlers.keys()) this.unsubscribeBars(uid)
  }
}
