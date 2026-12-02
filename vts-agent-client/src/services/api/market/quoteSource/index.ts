import qs from 'qs'

import { request } from '@/utils/request'

// 行情源-全部
export async function getQuoteSourceAll() {
  return request<API.Response<QuoteSource.QuoteSourceItem>>('/api/trade-market/marketApi/quoteSource/list', {
    method: 'GET'
  })
}

// 数据源产品-分页
export async function getQuoteSourceList(params?: API.PageParam & { quoteSourceCode?: string; symbol?: string }) {
  return request<API.Response<API.PageResult<QuoteSource.SymbolListItem>>>('/api/trade-market/marketApi/symbol/symbolList', {
    method: 'GET',
    params
  })
}

// 行情源-启用/禁用
export async function switchQuoteSourceStatus(body: QuoteSource.SwitchQuoteSourceStatusParams) {
  return request<API.Response>(`/api/trade-market/marketApi/quoteSource/status?${qs.stringify(body)}`, {
    method: 'POST'
  })
}
