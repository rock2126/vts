import { request } from '@/utils/request'

export async function getMarketNewsList(params?: MarketNews.QueryParams) {
  return request<API.Response<MarketNews.ListResponse>>('/api/trade-market/marketApi/public/news/list', {
    method: 'GET',
    params
  })
}

export async function getMarketNewsDetail(id: string, params?: { lang?: string }) {
  return request<API.Response<MarketNews.NewsItem>>(`/api/trade-market/marketApi/public/news/${encodeURIComponent(id)}`, {
    method: 'GET',
    params
  })
}
