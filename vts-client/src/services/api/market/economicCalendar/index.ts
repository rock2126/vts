import { request } from '@/utils/request'

// 查询财经日历事件列表
export async function getEconomicCalendarEvents(params?: EconomicCalendar.QueryEventsParams) {
  return request<API.Response<EconomicCalendar.ListResponse>>('/api/trade-market/marketApi/public/economic-calendar/events', {
    method: 'GET',
    params
  })
}

// 查询财经事件详情与历史实际 vs 预测数据
export async function getEconomicCalendarEventDetail(eventId: string, params?: EconomicCalendar.QueryDetailParams) {
  return request<API.Response<EconomicCalendar.EventDetail>>(
    `/api/trade-market/marketApi/public/economic-calendar/events/${encodeURIComponent(eventId)}/detail`,
    {
      method: 'GET',
      params
    }
  )
}

// 查询当前财经日历数据源适配器元信息
export async function getEconomicCalendarMeta() {
  return request<API.Response<Record<string, any>>>('/api/trade-market/marketApi/public/economic-calendar/meta', {
    method: 'GET'
  })
}
