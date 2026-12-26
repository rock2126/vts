// @ts-nocheck
import dayjs from 'dayjs'
import { Base64 } from 'js-base64'
import { action, configure, makeAutoObservable, makeObservable, observable, runInAction, toJS } from 'mobx'
import NP from 'number-precision'
import { IChartingLibraryWidget } from 'public/static/charting_library/charting_library'
import ReconnectingWebSocket from 'reconnecting-websocket'

import { getEnv } from '@/env'
import request from '@/utils/request'
import { arrayBufferToBase64, base64ToFloat32, base64ToInt, intToBin, stringToBin } from '@/utils/tools'

import { applyQuote, loadChartPage } from '../../../packages/kline-chart.mjs'

NP.enableBoundaryChecking(false)

const isDev = process.env.NODE_ENV === 'development'

function log(...args) {
  const timestamp = new Date().toISOString()
  if (isDev) {
    console.log(`[${timestamp}]`, ...args)
  }
}

export type IQuotePriceItem = {
  /**卖交易量 */
  sellSize: number
  /**买 */
  buy: number
  /**卖 */
  sell: number
  /**这个是时间戳13位 */
  id: number
  /*买交易量 */
  buySize: number
}
export type IQuoteItem = {
  /**品种名称（后台创建品种，自定义填写的品种名称，唯一）通过账户组订阅的品种行情才会有symbol */
  symbol: string
  /**账户组id */
  accountGroupId?: string
  /**价格数据 */
  priceData: IQuotePriceItem
  /**行情源代码+行情源品种 例如huobi-btcusdt */
  quoteSource: string
  /**前端计算的 卖价 上一口报价和下一口报价对比 */
  bidDiff?: number
  /**前端计算的 买价 上一口报价和下一口报价对比 */
  askDiff?: number
  /**k线原始数据 */
  klineList?: Array<Omit<IKlinePriceItem, 'symbol'>>
}

// k线图原始数据
export type IKlinePriceItem = {
  /**品种名称 */
  symbol: string
  /**价格 买盘卖价（低价） 没有点差的价格 */
  price: number
  /**13位时间戳 */
  id: number
}

export type IDepthPriceItem = {
  amount: number
  price: number
}
export type IDepth = {
  /**品种名称（后台创建品种，自定义填写的品种名称，唯一）通过账户组订阅的品种行情才会有symbol */
  symbol: string
  /**行情源代码+行情源品种 例如huobi-btcusdt */
  quoteSource: string
  asks: IDepthPriceItem[]
  bids: IDepthPriceItem[]
  /**13位时间戳 */
  ts?: number
  /**账户组id */
  accountGroupId?: string
}

enum MessageType {
  /**行情 */
  symbol = 'symbol',
  /**深度报价 */
  depth = 'depth',
  /**行情 */
  trade = 'trade',
  /**消息 */
  notice = 'notice'
}
type IMessage = {
  header: {
    flowId: number
    /**消息类型 */
    msgId: MessageType
    tenantId: string
    /**用户ID */
    userId: string
  }
  body: any
}

// 消息推送模版
export type MessagePopupInfo = {
  messageLogId: number
  /**消息级别 eg. WARN */
  grade: string
  isAll: string
  /**标题 */
  title: string
  type: string
  /**用户id */
  userId: number
  /**内容 */
  content: string
}

class WsStore {
  constructor() {
    makeAutoObservable(this)
  }
  heartbeatInterval: any = null
  heartbeatTimeout = 20000 // 心跳间隔，单位毫秒
  socket: any = null
  tvWidget = null as IChartingLibraryWidget
  @observable socketState = 0
  @observable bars = []
  @observable activeSymbolInfo = {
    symbolInfo: {}
  }
  @observable loading = true
  @observable lastbar = {} // 最后一条k线数据
  @observable wsHistory = [] // ws获取历史记录
  @observable datafeedBarCallbackObj = {} // 记录getbars回调的参数
  @observable lastBarTime = '' // 记录最后一次时间，用于作为请求k线的截止时间

  @action
  async connect() {
    const searchParams = new URLSearchParams(location.search)
    const token = searchParams.get('token')
    const ENV = getEnv()
    const wsUrl = ENV.ws

    if (!wsUrl) {
      console.log('wsUrl不存在')
      return
    }

    // 游客身份传visitor
    this.socket = new ReconnectingWebSocket(wsUrl, ['WebSocket', token ? token : 'visitor'], {
      minReconnectionDelay: 1,
      connectionTimeout: 3000, // 重连时间
      maxEnqueuedMessages: 0, // 不缓存发送失败的指令
      maxRetries: 10000 // 最大重连次数
      // debug: process.env.NODE_ENV === 'development' // 测试环境打开调试
    })

    const quoteSourceSymbol = searchParams.get('quoteSourceSymbol')
    const symbolName = searchParams.get('symbolName') || ENV?.injectParams?.symbolName
    const quoteSourceCode = searchParams.get('quoteSourceCode') || ENV?.injectParams?.quoteSourceCode
    const accountGroupId = searchParams.get('accountGroupId') || ENV?.injectParams?.accountGroupId

    this.socket.addEventListener('open', () => {
      const topicNoAccount = `/000000/symbol/${quoteSourceCode}/${symbolName}`
      const topicAccount = `/000000/symbol/${symbolName}/${accountGroupId}`
      // 如果有账户id，订阅该账户组下的行情，此时行情会加上点差
      const topic = accountGroupId ? topicAccount : topicNoAccount

      // 订阅行情
      this.send({
        topic
      })
      this.startHeartbeat()
      this.socketState = 1
    })
    this.socket.addEventListener('message', (d: any) => {
      // console.log(d)
      const res = JSON.parse(d.data)
      // app 模式不需要处理
      if (!ENV.isApp) {
        this.message(res)
      }
    })
    this.socket.addEventListener('close', (e) => {
      console.log('socket close', e)
    })
    this.socket.addEventListener('error', () => {
      // this.stopHeartbeat()
    })
  }
  // 开始心跳
  startHeartbeat() {
    this.heartbeatInterval = setInterval(() => {
      this.send({}, { msgId: 'heartbeat' })
    }, this.heartbeatTimeout)
  }

  // 停止心跳
  stopHeartbeat() {
    if (this.heartbeatInterval) {
      clearInterval(this.heartbeatInterval)
      this.heartbeatInterval = null
    }
  }
  @action
  send(cmd = {}, header = {}) {
    // 发送socket指令
    // console.log('发送', cmd)
    this.socket.send(
      JSON.stringify({
        // 游客身份userId传123456789
        header: { tenantId: '000000', userId: '123456789', msgId: 'subscribe', flowId: 1717144942217, ...header },
        body: {
          cancel: false,
          ...cmd
        }
      })
    )
  }

  // 解析行情body数据
  parseQuoteBodyData = (body: string) => {
    // 报价数据格式：id,buy,buySize,sell,sellSize,quoteSource,symbol,accountGroupId
    // 使用账户组订阅数据格式
    // { "header": { "msgId": "symbol" }, "body": "1735636763941,94044.6,0,94047.325,0,mt5-BTCUSD,BTC,1826081893542576129" }
    // 没有使用账户组订阅数据格式，最后两个为0占位。比如管理端行情源列表不能使用账户组订阅
    // { "header": { "msgId": "symbol" }, "body": "1735636763941,94044.6,0,94047.325,0,mt5-BTCUSD,0,0" }
    const quoteItem = {} as IQuoteItem
    if (body && typeof body === 'string') {
      const [id, buy, buySize, sell, sellSize, quoteSource, symbol, accountGroupId] = body.split(',')
      const [quoteSourceCode, quoteSourceSymbol] = String(quoteSource || '').split('-')
      quoteItem.symbol = symbol === '0' ? quoteSourceSymbol : symbol // 兼容没有使用账户组订阅情况
      quoteItem.quoteSource = quoteSource
      quoteItem.accountGroupId = accountGroupId
      quoteItem.priceData = {
        sellSize: Number(sellSize || 0),
        buy: Number(buy || 0),
        sell: Number(sell || 0),
        id: Number(id || 0),
        buySize: Number(buySize || 0)
      }
    }
    return quoteItem
  }

  // 处理ws消息
  @action
  message(res: IMessage) {
    const header = res?.header || {}
    const messageId = header.msgId
    const data = res?.body || {}

    if (messageId === MessageType.symbol) {
      const symbolInfo = this.activeSymbolInfo.symbolInfo
      const quoteBody = this.parseQuoteBodyData(data)
      if (symbolInfo) {
        const symbol = symbolInfo.name // 自定义名称
        const quoteSourceSymbol = symbolInfo.quoteSourceSymbol
        if (quoteBody?.symbol === symbol) {
          const resolution = this.activeSymbolInfo.resolution
          const precision = symbolInfo.precision
          // 通过ws更新k线数据
          const newLastBar = this.updateBar(quoteBody, { resolution, precision, symbolInfo })
          if (newLastBar) {
            // 实时更新k线数据，通过datefeed subscribeBars提供的onRealtimeCallback方法更新
            this.activeSymbolInfo.onRealtimeCallback?.(newLastBar)
            runInAction(() => {
              // 更新最后一条k线
              this.lastbar = newLastBar
            })

            this.refreshKline(resolution)
          }
        }
      }
    }
  }

  // 通过 react-native 传递过来的ws数据更新k线
  syncUpdateRNKlineData(quote: IQuoteItem) {
    const symbolInfo = this.activeSymbolInfo.symbolInfo
    const symbol = symbolInfo?.name
    // 追加当前行情的最新一条跟页面显示的保持一致
    const klineList = [...(quote?.klineList || []), { id: quote?.priceData?.id, price: quote?.priceData?.buy }].filter((item) => item.price)
    const resolution = this.activeSymbolInfo.resolution
    const precision = symbolInfo.precision

    const update = (item: IQuoteItem) => {
      // 通过ws更新k线数据
      const newLastBar = this.updateBar(item, { resolution, precision, symbolInfo })
      if (newLastBar) {
        // 实时更新k线数据，通过datefeed subscribeBars提供的onRealtimeCallback方法更新
        this.activeSymbolInfo.onRealtimeCallback?.(newLastBar)

        runInAction(() => {
          // 更新最后一条k线
          this.lastbar = newLastBar
        })

        // this.refreshKline(resolution)
      }
    }

    if (symbolInfo && quote?.symbol === symbol) {
      if (Array.isArray(klineList) && klineList.length) {
        for (const rawItem of klineList) {
          // 兼容结构
          const item = {
            priceData: {
              buy: rawItem?.price,
              id: rawItem?.id
            }
          }
          update(item)
        }
      } else {
        update(quote)
      }
    }
  }

  // 强制刷新k线数据
  forceRefreshKlineData = () => {
    const widget = this.tvWidget
    if (!widget) return
    // @ts-ignore
    this.activeSymbolInfo.onResetCacheNeededCallback?.() // 重置缓存
    setTimeout(() => {
      if (this.tvWidget === widget) widget.activeChart().resetData() // 重置数据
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
    this.datafeedBarCallbackObj = obj
    const end = firstDataRequest ? to : this.lastBarTime || to
    const env = getEnv()
    const base = env.isApp ? env.baseUrl : ''
    let page
    try {
      page = await loadChartPage(
        (params) => request.get(`${base}/api/trade-market/marketApi/kline/symbol/klineList`, { params }),
        {
          symbol: symbolInfo.symbol,
          resolution,
          end,
          size: document.documentElement.clientWidth >= 1200 ? 500 : 200,
          first: firstDataRequest
        },
        (price) => NP.round(price, symbolInfo.precision),
        (time) => dayjs(time).format('YYYY-MM-DD HH:mm:ss')
      )
    } catch (error) {
      obj.onErrorCallback(error instanceof Error ? error.message : 'Chart history unavailable')
      return
    } finally {
      runInAction(() => {
        this.loading = false
      })
    }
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
  setTvWidget = (tvWidget) => {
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
}

const wsStore = new WsStore()
export default wsStore
