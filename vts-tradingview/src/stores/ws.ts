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
  /**数据源code+数据源品种 例如huobi-btcusdt */
  dataSource: string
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
  /**数据源code+数据源品种 例如huobi-btcusdt */
  dataSource: string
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

    const dataSourceSymbol = searchParams.get('dataSourceSymbol')
    const symbolName = searchParams.get('symbolName') || ENV?.injectParams?.symbolName
    const dataSourceCode = searchParams.get('dataSourceCode') || ENV?.injectParams?.dataSourceCode
    const accountGroupId = searchParams.get('accountGroupId') || ENV?.injectParams?.accountGroupId

    this.socket.addEventListener('open', () => {
      const topicNoAccount = `/000000/symbol/${dataSourceCode}/${symbolName}`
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
    // 报价数据格式：id,buy,buySize,sell,sellSize,dataSource,symbol,accountGroupId
    // 使用账户组订阅数据格式
    // { "header": { "msgId": "symbol" }, "body": "1735636763941,94044.6,0,94047.325,0,mt5-BTCUSD,BTC,1826081893542576129" }
    // 没有使用账户组订阅数据格式，最后两个为0占位。比如管理端数据源列表不能使用账户组订阅
    // { "header": { "msgId": "symbol" }, "body": "1735636763941,94044.6,0,94047.325,0,mt5-BTCUSD,0,0" }
    const quoteItem = {} as IQuoteItem
    if (body && typeof body === 'string') {
      const [id, buy, buySize, sell, sellSize, dataSource, symbol, accountGroupId] = body.split(',')
      const [dataSourceCode, dataSourceSymbol] = String(dataSource || '').split('-')
      quoteItem.symbol = symbol === '0' ? dataSourceSymbol : symbol // 兼容没有使用账户组订阅情况
      quoteItem.dataSource = dataSource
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
        const dataSourceSymbol = symbolInfo.dataSourceSymbol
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

  // 更新最后一条k线段
  @action
  updateBar = (socketData, currentSymbol) => {
    let newLastBar
    const precision = currentSymbol.precision
    const lastBar = this.lastbar
    if (!lastBar) return
    let resolution = currentSymbol.resolution

    const refreshResolution = ['1'].includes(resolution) // 1/5/15分钟k线以当前时间为基准(服务器推送的时间会有几秒不等延迟)，其他以服务器时间为基准
    // const serverTime = refreshResolution ? Date.now() / 1000 : socketData?.priceData?.id / 1000 // 服务器返回的时间戳
    const serverTime = socketData?.priceData?.id / 1000 // 服务器返回的时间戳

    let rounded = serverTime
    const bid = socketData?.priceData?.buy // 买盘卖价，低价，没有点差的价格

    if (!resolution) return

    if (!isNaN(resolution) || resolution.includes('D')) {
      if (resolution.includes('D')) {
        resolution = 1440
      }
      const coeff = resolution * 60
      rounded = Math.floor(serverTime / coeff) * coeff // 确保时间戳被正确舍入到对应的时间段
    } else if (resolution.includes('W')) {
      rounded =
        dayjs(serverTime * 1000)
          .day(0) // 将时间舍入到该周的开始（星期天的凌晨 12 点）
          .hour(0)
          .minute(0)
          .second(0)
          .millisecond(0)
          .valueOf() / 1000
    } else if (resolution.includes('M')) {
      rounded =
        dayjs(serverTime * 1000)
          .date(1) // 将时间舍入到该月的第一天的凌晨 12 点
          .hour(0)
          .minute(0)
          .second(0)
          .millisecond(0)
          .valueOf() / 1000
    }
    const lastBarSec = lastBar.time / 1000

    if (rounded > lastBarSec) {
      const currentTime = rounded * 1000
      const currentOpenPrice = NP.round(bid, precision) // 当前行情价格作为开盘价格
      const lastBarOpenPrice = NP.round(lastBar.close, precision) // 上一根k线的收盘价格作为开盘价格

      let open = 0
      if (resolution === '1') {
        // 1分钟K线 11:30收盘 13:30开盘 这种间隔大于1分钟的 则当前画的这根k线开盘价取这一刻的价格
        // 如果是连续的则当前画的这根k线开盘价取上一根k线的收盘价
        open = Math.abs(currentTime - lastBar.time) / 1000 === 60 ? lastBarOpenPrice : currentOpenPrice
      } else {
        open = NP.round(lastBar.open, precision)
      }
      newLastBar = {
        time: currentTime,
        open: currentOpenPrice, // 使用当前行情价格作为开盘价
        high: NP.round(bid, precision),
        low: NP.round(bid, precision),
        close: NP.round(bid, precision)
      }

      // log('新建k线', newLastBar)
    } else {
      newLastBar = {
        time: lastBar.time,
        open: lastBar.open,
        high: NP.round(Math.max(lastBar.high, bid), precision),
        low: NP.round(Math.min(lastBar.low, bid), precision),
        close: NP.round(bid, precision)
      }
      // log('更新k线', newLastBar)
    }
    return newLastBar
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
    console.log('symbolInfo', symbolInfo)
    try {
      if (!to) {
        return this.bars
      }
      const url = ENV.isApp ? ENV.baseUrl : ''
      const res = await request
        .get(`${url}/api/trade-market/marketApi/kline/symbol/klineList`, {
          params: {
            symbol: symbolInfo.symbol, // 品种
            first: firstDataRequest, // 标识是否首次请求
            current: 1,
            size: document.documentElement.clientWidth >= 1200 ? 500 : 200, // 条数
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
      const list = res?.data || []
      if (list?.length) {
        const bars = list
          .map((item) => {
            // 时间,开,高,低,收
            const [klineTime, open, high, low, close] = (item || '').split(',')
            const timeStamp = Number(klineTime)
            return {
              open: NP.round(open, precision),
              close: NP.round(close, precision),
              high: NP.round(high, precision),
              low: NP.round(low, precision),
              // volume: NP.round(vol, precision),
              time: resolution.includes('M') ? timeStamp + 8 * 60 * 60 * 1000 : timeStamp,
              mytime: dayjs(timeStamp).format('YYYY-MM-DD HH:mm:ss')
            }
          })
          .reverse() // 反转数据，按时间从大到小排序
        runInAction(() => {
          this.bars = bars
        })
        return bars
      } else {
        return []
      }
    } catch (err) {
      console.log(err)
      // 请求加载出问题返回上一次有数据的
      return this.bars || []
    }
  }
  // datafeed getBars回调处理
  // 首次加载/切换分辨率/左右移动时间轴触发，http方式获取k线柱历史数据
  @action
  getDataFeedBarCallback = (obj = {}) => {
    const ENV = getEnv()
    const { symbolInfo, resolution, firstDataRequest, from, to, countBack } = obj
    this.datafeedBarCallbackObj = obj

    // 首次请求
    if (firstDataRequest) {
      this.getHttpHistoryBars(symbolInfo, resolution, from, to, countBack, firstDataRequest).then((bars) => {
        if (bars?.length) {
          this.datafeedBarCallbackObj.onHistoryCallback(bars, { noData: false })
          runInAction(() => {
            const lastbar = bars.at(-1) // 最后一个数据
            // this.lastBarTime = bars[0]?.time / 1000 - 8 * 60 * 60 // 记录最后一次时间，用于作为请求k线的截止时间
            this.lastBarTime = bars[0]?.time / 1000
            this.lastbar = lastbar
          })
        } else {
          this.datafeedBarCallbackObj.onHistoryCallback(bars, { noData: true })
        }
      })
    } else {
      this.getHttpHistoryBars(symbolInfo, resolution, from, this.lastBarTime, countBack, firstDataRequest).then((bars) => {
        if (bars?.length) {
          // if (this.lastBarTime === bars[0]?.time / 1000 - 8 * 60 * 60) {
          if (this.lastBarTime === bars[0]?.time / 1000) {
            this.datafeedBarCallbackObj.onHistoryCallback([], { noData: true })
          } else if (bars.length) {
            this.datafeedBarCallbackObj.onHistoryCallback(bars, { noData: false })
          }
          runInAction(() => {
            // this.lastBarTime = bars[0]?.time / 1000 - 8 * 60 * 60 // 记录最后一次时间，用于作为请求k线的截止时间
            this.lastBarTime = bars[0]?.time / 1000
          })
        } else {
          this.datafeedBarCallbackObj.onHistoryCallback(bars, { noData: true })
        }
      })
    }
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

  // 取消订阅，暂不处理
  removeActiveSymbol = (subscriberUID) => {
    if (this.activeSymbolInfo.subscriberUID === subscriberUID) {
    }
  }
}

const wsStore = new WsStore()
export default wsStore
