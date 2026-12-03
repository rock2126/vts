import { getEnv } from '@/env'
import stores from '@/stores'
import mitt from '@/utils/mitt'
import request from '@/utils/request'
import { STORAGE_GET_TRADINGVIEW_RESOLUTION } from '@/utils/storage'

import { type ChartCallbacks, ChartDatafeed } from '../../../../packages/chart-datafeed.mjs'
import { symbolInfoArr } from './constant'

async function loadSymbol(name: string) {
  const env = getEnv()
  if (env.isApp) return { ...env.injectParams?.symbolInfo, ...stores.global.symbolInfo }
  const response = await request.get('/api/trade-core/coreApi/symbols/symbol/detail', { params: { symbol: name } })
  return response.data
}

export default class DataFeedBase extends ChartDatafeed {
  constructor(props: ChartCallbacks) {
    super({ ...props, symbols: symbolInfoArr, loadSymbol, events: mitt, resolution: STORAGE_GET_TRADINGVIEW_RESOLUTION })
  }
}
