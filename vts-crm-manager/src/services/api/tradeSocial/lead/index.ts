import { request } from '@/utils/request'

// /trade-social/socialApi/admin/current_lead_order
// 带单人 - 当前仓位
export async function tradeSocialCurrentLeadOrder(params: TradeSocialLead.TradeSocialLeadOrderParams) {
  return request<API.Response<TradeSocialLead.TradeSocialCurrentLeadOrderItem>>('/api/trade-social/socialApi/admin/current_lead_order', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/admin/history_lead_order
// 带单人 - 历史仓位
export async function tradeSocialHistoryLeadOrder(params: TradeSocialLead.TradeSocialLeadOrderParams) {
  return request<API.Response<TradeSocialLead.TradeSocialHistoryLeadOrderItem>>('/api/trade-social/socialApi/admin/history_lead_order', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/admin/lead_profit_sharing
// 带单人 - 分润比例
export async function tradeSocialLeadProfitSharing(params: TradeSocialLead.TradeSocialLeadOrderParams) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadProfitSharingItem>>('/api/trade-social/socialApi/admin/lead_profit_sharing', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/admin/lead_profit_sharing_detail
// 带单人 - 分润详情
export async function tradeSocialLeadProfitSharingDetail(
  params: TradeSocialLead.TradeSocialLeadOrderParams & {
    date?: string
  }
) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadProfitSharingDetailItem>>(
    '/api/trade-social/socialApi/admin/lead_profit_sharing_detail',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/admin/statistics
// 带单人 - 带单表现
export async function tradeSocialStatistics(params: { id: string; startDatetime: string; endDatetime: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadStatisticsItem>>('/api/trade-social/socialApi/admin/statistics', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/admin/profit_statistics
// 带单人 - 累计盈亏
export async function tradeSocialProfitStatistics(params: { id: string; startDatetime: string; endDatetime: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadProfitStatisticsItem>>('/api/trade-social/socialApi/admin/profit_statistics', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/admin/symbol_statistics
// 带单人 - 交易偏好
export async function tradeSocialSymbolStatistics(params: { id: string; startDatetime: string; endDatetime: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadSymbolStatisticsItem[]>>(
    '/api/trade-social/socialApi/admin/symbol_statistics',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/admin/lead_info
// 带单人 - 详情
export async function tradeSocialLeadInfo(params: { leadId: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadInfoItem>>('/api/trade-social/socialApi/admin/lead_info', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/admin/list_leads
// 带单人 - 其他账户
export async function tradeSocialListLeads(params: { leadId: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadListItem>>('/api/trade-social/socialApi/admin/list_leads', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/key_metrics
// 带单人 - 关键指标（夏普比率/恢复系数/收益波动率/最大回撤/分期收益率）
export async function tradeSocialLeadKeyMetrics(params: { leadId: string | number }) {
  return request<API.Response<TradeSocialLead.LeadKeyMetricsItem>>('/api/trade-social/socialApi/lead/key_metrics', {
    method: 'GET',
    params
  })
}
