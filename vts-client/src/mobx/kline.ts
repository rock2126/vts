// @ts-nocheck
import { isPCByWidth } from '@/utils'
import dayjs from 'dayjs'
import { action, makeAutoObservable, observable, runInAction, toJS } from 'mobx'
import NP from 'number-precision'

import { applyQuote, loadChartPage } from '../../../packages/kline-chart.mjs'

import { IChartingLibraryWidget } from '@/libs/charting_library'
import { request } from '@/utils/request'

import { stores } from '@/context/mobxProvider'
import { STORAGE_GET_TRADINGVIEW_RESOLUTION } from '@/utils/storage'
import { IQuoteItem } from './ws.types'

NP.enableBoundaryChecking(false)

const isDev = process.env.NODE_ENV === 'development'

function log(...args) {
  const timestamp = new Date().toISOString()
  if (isDev) {
    console.log(`[${timestamp}]`, ...args)
  }
}

class KlineStore {
  constructor() {
    makeAutoObservable(this)
  }
  tvWidget = null as IChartingLibraryWidget
  disposeDatafeed: (() => void) | null = null
  @observable bars = []
  @observable activeSymbolInfo = {
    symbolInfo: {}
  }
  @observable loading = true
  @observable switchSymbolLoading = false // 切换品种状态
  @observable lastbar = {} // 最后一条k线数据
  @observable datafeedBarCallbackObj = {} // 记录getbars回调的参数
  @observable lastBarTime = '' // 记录最后一次时间，用于作为请求k线的截止时间
  @observable isChartLoading = true // 图表是否加载中，直到完成
  @observable klineDataCacheMap = new Map<string, MarketSymbol.SymbolKlineOptimizeListItem>() // k线数据map
  @observable refreshKlineCount = 0 // 强制刷新k线计数器

  @action
  setRefreshKlineCount = () => {
    this.refreshKlineCount = this.refreshKlineCount + 1
  }

  @action
  setSwitchSymbolLoading = (flag: boolean) => {
    this.switchSymbolLoading = flag
  }

  @action
  setIsChartLoading = (flag: boolean) => {
    this.isChartLoading = flag
  }

  // 获取当前激活品种的kline缓存KEY
  getActiveSymbolCacheKey = () => {
    const resolution = STORAGE_GET_TRADINGVIEW_RESOLUTION() || '1'
    const cacheKey = `${stores.trade.activeSymbolName}-${resolution}`
    return cacheKey
  }

  // 获取当前激活品种的kline缓存数据
  getActiveSymbolKlineData = () => {
    const cacheKey = this.getActiveSymbolCacheKey()
    return this.klineDataCacheMap.get(cacheKey)
  }

  // 重置当前品种的k线历史数据缓存
  @action
  resetKlineCacheData = () => {
    const cacheKey = this.getActiveSymbolCacheKey()
    // 重置数据
    this.klineDataCacheMap.set(cacheKey, undefined)
  }

  // 强制刷新k线数据
  @action
  forceRefreshKlineData = () => {
    if (!isPCByWidth()) {
      // 重置数据
      this.resetKlineCacheData()
    }

    const current = this.tvWidget
    if (!current) return

    // @ts-ignore
    this.activeSymbolInfo.onResetCacheNeededCallback?.() // 重置缓存
    setTimeout(() => {
      if (this.tvWidget === current) current.activeChart().resetData() // 重置数据
    }, 100)
  }

  refreshKline = (resolution: string) => {
    // 每隔一分钟强制刷新k线数据，避免绘制错误，和后台数据同步校对一下
    const now = Date.now() / 1000
    const lastBarTime = this.lastbar.time / 1000
    const seconds = Math.round(now - lastBarTime)

    // 正好等于60s刷新一次
    if (resolution === '1' && seconds === 60) {
      const current = this.tvWidget
      setTimeout(() => {
        if (current && this.tvWidget === current) this.forceRefreshKlineData()
      }, 2000)
    }
  }

  @action
  updateKlineData(quotes: Map<string, IQuoteItem>) {
    const symbolInfo = this.activeSymbolInfo.symbolInfo
    if (symbolInfo && quotes.size) {
      const symbol = symbolInfo.name
      // const quoteSourceCode = symbolInfo.quoteSourceCode
      // const data = quotes.get(`${quoteSourceCode}/${symbol}`)
      const accountGroupId = symbolInfo.accountGroupId
      const data = quotes.get(`${accountGroupId}/${symbol}`)
      // 追加当前行情的最新一条跟页面显示的保持一致
      const klineList = [...toJS(data?.klineList || []), { id: data?.priceData?.id, price: data?.priceData?.buy }].filter(
        (item) => item.price
      )
      // 只更新当前激活的品种
      if (data && data.symbol === symbol && symbol === stores.trade.activeSymbolName) {
        const resolution = this.activeSymbolInfo.resolution
        const precision = symbolInfo.precision
        for (const rawItem of klineList) {
          // 兼容结构
          const item = {
            priceData: {
              buy: rawItem?.price,
              id: rawItem?.id
            }
          }
          // 通过ws更新k线数据
          const newLastBar = this.updateBar(item, { resolution, precision, symbolInfo })
          if (newLastBar) {
            // 实时更新k线数据，通过datefeed subscribeBars提供的onRealtimeCallback方法更新
            this.activeSymbolInfo.onRealtimeCallback?.(newLastBar)
            // 更新最后一条k线
            runInAction(() => {
              this.lastbar = newLastBar
            })

            // this.refreshKline(resolution)
          }
        }
      }
    }
  }

  chartSeries = ''
  chartBuckets = []
  calendarRefreshAfter = 0

  @action
  updateBar = (socketData, { resolution, precision, symbolInfo }) => {
    const series = JSON.stringify([symbolInfo.symbol, resolution])
    if (series !== this.chartSeries) return
    const timestamp = Number(socketData?.priceData?.id)
    const last = this.lastbar?.series === series ? this.lastbar : {}
    if (this.chartBuckets.length && timestamp >= this.chartBuckets.at(-1).end) {
      if (Date.now() >= this.calendarRefreshAfter) {
        this.calendarRefreshAfter = Date.now() + 5000
        this.forceRefreshKlineData()
      }
      return
    }
    const bar = applyQuote(last, resolution, this.chartBuckets, timestamp, NP.round(socketData?.priceData?.buy, precision))
    if (bar) return { ...bar, series }
  }

  /**
   *通过http获取k线历史数据
   * @param symbolInfo 品种信息
   * @param resolution 分辨率
   * @param from 开始时间戳
   * @param to 结束时间戳
   * @param countBack
   * @param firstDataRequest 首次请求
   * @returns
   */
  getDataFeedBarCallback = async (obj) => {
    const { symbolInfo, resolution, firstDataRequest, to } = obj
    const owner = this.tvWidget
    this.datafeedBarCallbackObj = obj
    const end = firstDataRequest ? to : this.lastBarTime || to
    let page
    try {
      page = await loadChartPage(
        (params) => request('/api/trade-market/marketApi/kline/symbol/klineList', { params }),
        { symbol: symbolInfo.symbol, resolution, end, size: isPCByWidth() ? 500 : 200, first: firstDataRequest },
        (price) => NP.round(price, symbolInfo.precision),
        (time) => dayjs(time).format('YYYY-MM-DD HH:mm:ss')
      )
    } catch (error) {
      if (this.tvWidget !== owner) return
      obj.onErrorCallback(error instanceof Error ? error.message : 'Chart history unavailable')
      return
    } finally {
      runInAction(() => {
        if (this.tvWidget === owner) this.loading = false
      })
    }
    if (this.tvWidget !== owner) return
    if (this.activeSymbolInfo.symbolInfo?.symbol !== symbolInfo.symbol || this.activeSymbolInfo.resolution !== resolution) {
      obj.onHistoryCallback([], { noData: true })
      return
    }
    const { bars, series, buckets } = page
    const cursor = bars[0]?.klineTime / 1000
    runInAction(() => {
      if (firstDataRequest) {
        this.chartSeries = series
        this.chartBuckets = buckets
        this.calendarRefreshAfter = 0
      }
    })
    if (!bars.length || (!firstDataRequest && cursor === this.lastBarTime)) {
      obj.onHistoryCallback([], { noData: true })
      return
    }
    runInAction(() => {
      this.bars = bars
      this.lastBarTime = cursor
      if (firstDataRequest) this.lastbar = bars.at(-1)
    })
    obj.onHistoryCallback(bars, { noData: false })
  }

  // 记录tvWidget初始化实例
  @action
  setTvWidget = (tvWidget: IChartingLibraryWidget, disposeDatafeed: () => void) => {
    this.disposeDatafeed?.()
    this.disposeDatafeed = disposeDatafeed
    this.tvWidget = tvWidget
  }

  // 记录当前的symbol
  @action
  setActiveSymbolInfo = (data) => {
    this.activeSymbolInfo = {
      ...this.activeSymbolInfo,
      ...data
    }
  }

  @action
  removeActiveSymbol = (subscriberUID) => {
    if (this.activeSymbolInfo.subscriberUID === subscriberUID) {
      this.activeSymbolInfo = { symbolInfo: this.activeSymbolInfo.symbolInfo, resolution: this.activeSymbolInfo.resolution }
    }
  }

  // 重置实例
  @action
  destroyed = () => {
    // v28 remove() 会清除 ready 回调并移除 iframe，加载期间也必须释放。
    this.isChartLoading = false
    this.switchSymbolLoading = false
    if (this.tvWidget) {
      this.tvWidget.remove?.()
      // 重置tradingview实例，否则报错
      runInAction(() => {
        this.tvWidget = null
      })
    }

    // 重置变量，避免重置了k线，内存还占用
    runInAction(() => {
      this.bars = []
      this.activeSymbolInfo = {}
      this.lastbar = {}
      this.datafeedBarCallbackObj = {}
      this.lastBarTime = ''
    })

    this.disposeDatafeed?.()
    this.disposeDatafeed = null
  }
}

const klineStore = new KlineStore()
export default klineStore
