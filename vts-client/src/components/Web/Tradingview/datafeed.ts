import { ChartDatafeed, type ChartCallbacks } from '../../../../../packages/chart-datafeed.mjs'
import { getEnv } from '@/env'
import mitt from '@/utils/mitt'
import { STORAGE_GET_TRADINGVIEW_RESOLUTION } from '@/utils/storage'
import { stores } from '@/context/mobxProvider'
import { getSymbolIcon } from '@/utils/business'

function loadSymbol() {
  const info = stores.trade.getActiveSymbolInfo()
  if (!info?.symbol) return
  const { symbol, alias, symbolGroupId, quoteSourceCode, quoteSourceSymbol, accountGroupId, symbolDecimal, classify, imgUrl, remark } = info
  return {
    symbol,
    alias,
    symbolGroupId,
    quoteSourceCode,
    quoteSourceSymbol,
    accountGroupId,
    symbolDecimal,
    classify,
    imgUrl: getSymbolIcon(imgUrl),
    remark,
    exchange: getEnv().name
  }
}

export default class DataFeedBase extends ChartDatafeed {
  constructor(props: ChartCallbacks) {
    super({ ...props, loadSymbol, events: mitt, resolution: STORAGE_GET_TRADINGVIEW_RESOLUTION })
  }
}
