import { request } from '@/utils/request'

export async function getTradingSignalsList(params?: TradingSignal.QueryParams) {
  return request<API.Response<TradingSignal.ListResponse>>('/api/trade-market/marketApi/public/trading-signals/list', {
    method: 'GET',
    params
  })
}
