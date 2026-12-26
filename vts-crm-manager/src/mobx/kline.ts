// @ts-nocheck
import dayjs from 'dayjs'
import { action, makeAutoObservable, observable, runInAction, toJS } from 'mobx'
import NP from 'number-precision'

import { IChartingLibraryWidget } from '@/libs/charting_library'
import { request } from '@/utils/request'

import { applyQuote, loadChartPage } from '../../../packages/kline-chart.mjs'
import { IQuoteItem } from './ws'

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
  heartbeatInterval: any = null
  heartbeatTimeout = 20000 // 心跳间隔，单位毫秒
  socket: any = null
  tvWidget = null as IChartingLibraryWidget
  @observable socketState = 0
  disposeDatafeed: (() => void) | null = null
  @observable bars = []
  @observable activeSymbolInfo = {
    symbolInfo: {}
  }
  @observable loading = true
  @observable lastbar = {} // 最后一条k线数据
  @observable datafeedBarCallbackObj = {} // 记录getbars回调的参数
  @observable lastBarTime = '' // 记录最后一次时间，用于作为请求k线的截止时间
  @observable isChartLoading = true // 图表是否加载中，直到完成
  @observable switchSymbolLoading = false // 切换品种状态

  @action
  setSwitchSymbolLoading = (flag: boolean) => {
    this.switchSymbolLoading = flag
  }

  @action
  setIsChartLoading = (flag: boolean) => {
    this.isChartLoading = flag
  }

  // 强制刷新k线数据
  @action
  forceRefreshKlineData = () => {
    const current = this.tvWidget
    if (!current) return

    // @ts-ignore
    this.activeSymbolInfo.onResetCacheNeededCallback?.() // 重置缓存
    setTimeout(() => {
      if (current === this.tvWidget) current.activeChart().resetData() // 重置数据
    }, 100)
  }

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
      // console.log("klineList", JSON.stringify(klineList))
      if (data && data.symbol === symbol) {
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
            this.lastbar = newLastBar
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
        { symbol: symbolInfo.symbol, resolution, end, size: 500, first: firstDataRequest },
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
    this.isChartLoading = false
    this.switchSymbolLoading = false
    if (this.tvWidget) {
      this.tvWidget.remove?.()
      // 重置tradingview实例，否则报错
      runInAction(() => {
        this.tvWidget = null as any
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
    window.tvWidget = null

    this.disposeDatafeed?.()
    this.disposeDatafeed = null
  }
}

const klineStore = new KlineStore()
export default klineStore
