// @ts-nocheck
import { isPCByWidth } from '@/utils'
import dayjs from 'dayjs'
import { action, makeAutoObservable, observable, runInAction, toJS } from 'mobx'
import NP from 'number-precision'

import { applyQuote } from '../../../packages/kline-chart.mjs'

import { IChartingLibraryWidget } from '@/libs/charting_library'
import mitt from '@/utils/mitt'
import { request } from '@/utils/request'

import { stores } from '@/context/mobxProvider'
import { getEnv } from '@/env'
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

    if (!this.tvWidget) return

    // @ts-ignore
    this.activeSymbolInfo.onResetCacheNeededCallback?.() // 重置缓存
    setTimeout(() => {
      this.tvWidget.activeChart().resetData() // 重置数据
    }, 100)
  }

  refreshKline = (resolution: string) => {
    // 每隔一分钟强制刷新k线数据，避免绘制错误，和后台数据同步校对一下
    const now = Date.now() / 1000
    const lastBarTime = this.lastbar.time / 1000
    const seconds = Math.round(now - lastBarTime)

    // 正好等于60s刷新一次
    if (resolution === '1' && seconds === 60) {
      // 强制刷新
      setTimeout(() => {
        this.forceRefreshKlineData()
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
  getHttpHistoryBars = async (symbolInfo, resolution, from, to, countBack, firstDataRequest) => {
    const ENV = getEnv()
    const precision = symbolInfo.precision
    const klineType =
      {
        1: '1min',
        5: '5min',
        15: '15min',
        30: '30min',
        60: '60min',
        240: '4hour',
        '1D': '1day',
        '1W': '1week',
        '1M': '1mon',
        '1Y': '1year'
      }[resolution] || '1min'

    // const symbolName = [
    //   ...stringToBin(symbolInfo.name, 12),
    //   ...intToBin(resolutionToMin),
    //   ...intToBin(300), // 请求返回多少个数据
    //   ...intToBin(0),
    //   ...intToBin(to + 8 * 60 * 60)
    // ]
    // const b = Base64.btoa(
    //   quoteUtil.stringToBin(symbolInfo.mtName || symbolInfo.name, 12) + // 品种
    //     quoteUtil.intToBin(resolutionToMin) + // K线周期
    //     quoteUtil.intToBin(countBack) + // 请求返回多少个数据
    //     quoteUtil.timeToBin(to + 8 * 60 * 60) +
    //     quoteUtil.timeToBin(0)
    // )
    try {
      if (!to) {
        return this.bars
      }
      // const cacheData = this.getActiveSymbolKlineData()
      // if (cacheData && firstDataRequest) {
      //   return cacheData
      // }
      const res = await request('/api/trade-market/marketApi/kline/symbol/klineList', {
        params: {
          symbol: symbolInfo.symbol, // 品种
          chart: true,
          first: firstDataRequest, // 标识是否首次请求
          current: 1,
          size: isPCByWidth() ? 500 : 200, // 条数
          klineType, // 时间类型
          // klineTime: to + 8 * 60 * 60 // 查询截止时间之前的k线数据
          klineTime: to * 1000 // 数据库存的都是零时区的，查询参数也必须是零时区
        }
      })
        .catch((e) => e)
        .finally(() => {
          runInAction(() => {
            this.loading = false
          })
        })
      const series = JSON.stringify([symbolInfo.symbol, resolution])
      if (
        firstDataRequest &&
        res?.data &&
        symbolInfo.symbol === this.activeSymbolInfo.symbolInfo?.symbol &&
        resolution === this.activeSymbolInfo.resolution
      ) {
        runInAction(() => {
          this.chartSeries = series
          this.chartBuckets = res.data.buckets
          this.calendarRefreshAfter = 0
        })
      }
      const list = res?.data?.bars || []
      if (list?.length) {
        const bars = list
          .map((item) => {
            // 时间,开,高,低,收
            const [klineTime, open, high, low, close, chartTime] = (item || '').split(',')
            const timeStamp = Number(klineTime)
            return {
              open: NP.round(open, precision),
              close: NP.round(close, precision),
              high: NP.round(high, precision),
              low: NP.round(low, precision),
              // volume: NP.round(vol, precision),
              time: Number(chartTime),
              klineTime: timeStamp,
              series,
              mytime: dayjs(timeStamp).format('YYYY-MM-DD HH:mm:ss')
            }
          })
          .reverse() // 反转数据，按时间从大到小排序
        runInAction(() => {
          this.bars = bars
        })

        // console.log('bars', bars)

        return bars
      } else {
        return []
      }
    } catch (err) {
      console.log(err)
      return []
    }
  }
  // datafeed getBars回调处理
  // 首次加载/切换分辨率/左右移动时间轴触发，http方式获取k线柱历史数据
  @action
  getDataFeedBarCallback = (obj = {}) => {
    const ENV = getEnv()
    const { symbolInfo, resolution, firstDataRequest, from, to, countBack } = obj

    runInAction(() => {
      this.datafeedBarCallbackObj = obj
    })

    const end = firstDataRequest ? to : this.lastBarTime
    this.getHttpHistoryBars(symbolInfo, resolution, from, end, countBack, firstDataRequest).then((bars) => {
      if (this.activeSymbolInfo.symbolInfo?.symbol !== symbolInfo.symbol || this.activeSymbolInfo.resolution !== resolution) {
        obj.onHistoryCallback([], { noData: true })
        return
      }
      const cursor = bars?.[0]?.klineTime / 1000
      if (!bars?.length || (!firstDataRequest && cursor === this.lastBarTime)) {
        obj.onHistoryCallback([], { noData: true })
        return
      }
      runInAction(() => {
        this.lastBarTime = cursor
        if (firstDataRequest) this.lastbar = bars.at(-1)
      })
      obj.onHistoryCallback(bars, { noData: false })
    })
  }

  // 记录tvWidget初始化实例
  @action
  setTvWidget = (tvWidget: IChartingLibraryWidget) => {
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

  // 取消订阅，暂不处理
  removeActiveSymbol = (subscriberUID) => {
    if (this.activeSymbolInfo.subscriberUID === subscriberUID) {
    }
  }

  // 重置实例
  @action
  destroyed = () => {
    // 等待图表加载完成再关闭,否则销毁实例会导致之前未加载完成的实例报错
    if (this.isChartLoading) {
      console.log('⏳ 图表仍在加载中，延迟销毁')
      return
    }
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

    // 取消事件订阅
    mitt.off('symbol_change')
  }
}

const klineStore = new KlineStore()
export default klineStore
