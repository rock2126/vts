import { stores } from '@/context/mobxProvider'
import { getEnv } from '@/env'
import { getSymbolIcon } from '@/utils/business'
import mitt from '@/utils/mitt'
import { STORAGE_GET_TRADINGVIEW_RESOLUTION } from '@/utils/storage'

import { type ChartCallbacks, ChartDatafeed } from '../../../../../../../packages/chart-datafeed.mjs'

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
