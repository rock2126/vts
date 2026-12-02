import qs from 'qs'

import { stores } from '@/context/mobxProvider'
import { request } from '@/utils/request'

// 行情源-全部
export async function getQuoteSourceAll() {
  return request<API.Response<QuoteSource.QuoteSourceItem>>('/api/trade-market/marketApi/quoteSource/list', {
    method: 'GET'
  })
}

// 行情源产品symbol-分页
export async function getQuoteSourceSymbolList(params?: API.PageParam & { quoteSourceCode: any; symbol?: string }) {
  const quoteSourceCode = params?.quoteSourceCode
  if (!quoteSourceCode) return
  // 获取行情源的高开低收信息
  getSymbolTicker({ quoteSourceCode })

  return request<API.Response<API.PageResult<QuoteSource.SymbolListItem>>>('/api/trade-market/marketApi/symbol/symbolList', {
    method: 'GET',
    params
  }).then((res) => {
    if (res.success) {
      // 按需订阅品种行情
      const symbolList: any = res.data?.records || []

      stores.ws.batchSubscribeSymbol({
        list: symbolList.map((item: any) => ({ quoteSourceCode: item.quoteSourceCode, symbol: item.symbol }))
      })
    }
    return res
  })
}

// 行情源-启用/禁用
export async function switchQuoteSourceStatus(body: QuoteSource.SwitchQuoteSourceStatusParams) {
  return request<API.Response>(`/api/trade-market/marketApi/quoteSource/status?${qs.stringify(body)}`, {
    method: 'POST'
  })
}

// 查询行情源行情高开低收信息
export async function getSymbolTicker(params: { quoteSourceCode: any }) {
  return request<API.Response<any>>(`/api/trade-market/marketApi/public/symbol/newTicker/${params.quoteSourceCode}`, {
    method: 'GET'
  }).then((res) => {
    if (res.success) {
      const data: any = res.data || ''
      const result: any = {}
      Object.keys(data).forEach((key) => {
        try {
          result[key] = JSON.parse(data[key])
        } catch (error) {}
      })
      stores.trade.setSymbolTicker(result)
    }
    return res
  })
}
