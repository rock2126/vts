import { request } from '@/utils/request'

// 带单人-发现广场
export async function getTradeSocialLeadPlaza(params?: TradeSocialLead.LeadPlazaParams & API.PageParam) {
  return request<API.Response<API.PageResult<TradeSocialLead.LeadPlazaItem>>>('/api/trade-social/socialApi/lead/discovery', {
    method: 'GET',
    params
  })
}

// 带单人-新增
export async function addTraadeFollowLead(body: TradeSocialLead.LeadSaveParams) {
  return request<API.Response>('/api/trade-social/socialApi/lead/save', {
    method: 'POST',
    data: body
  })
}

// /trade-social/socialApi/lead/managements
// 带单人-带单管理
export async function getTradeSocialLeadManagements(params: { clientId: string | number } & API.PageParam) {
  return request<API.Response<API.PageResult<TradeSocialLead.LeadManagementsItem>>>('/api/trade-social/socialApi/lead/managements', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/settings
// 带单人 - 设置
export async function setTradeSocialLeadSettings(body: TradeSocialLead.LeadSettingsParams) {
  return request<API.Response>('/api/trade-social/socialApi/lead/settings', {
    method: 'POST',
    data: body
  })
}

// /trade-social/socialApi/lead/detail
// 带单人 - 详情
export async function getTradeSocialLeadDetail(params: { leadId: string | number }) {
  return request<API.Response<TradeSocialLead.LeadDetailItem>>('/api/trade-social/socialApi/lead/detail', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/statistics
// 带单人 - 带单表现
export async function tradeSocialStatistics(params: { leadId: string; startDatetime: string; endDatetime: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadStatisticsItem>>('/api/trade-social/socialApi/lead/statistics', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/profit_statistics
// 带单人 - 累计盈亏
export async function tradeSocialProfitStatistics(params: { leadId: string; startDatetime: string; endDatetime: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadProfitStatisticsItem>>('/api/trade-social/socialApi/lead/profit_statistics', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/symbol_statistics
// 带单人 - 交易偏好
export async function tradeSocialSymbolStatistics(params: { id: string; startDatetime: string; endDatetime: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadSymbolStatisticsItem[]>>(
    '/api/trade-social/socialApi/lead/symbol_statistics',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/lead/list_leads
// 带单人 - 其他账户
export async function tradeSocialListLeads(params: { leadId: string }) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadListItem>>('/api/trade-social/socialApi/lead/list_leads', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/lead_profit_sharing
// 带单人 - 分润
export async function tradeSocialLeadProfitSharing(params: { leadId: string; startDatetime: string; endDatetime: string } & API.PageParam) {
  return request<API.Response<API.PageResult<TradeSocialLead.TradeSocialLeadProfitSharingItem>>>(
    '/api/trade-social/socialApi/lead/lead_profit_sharing',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/lead/lead_profit_sharing_detail
// 带单人 - 分润详情
export async function tradeSocialLeadProfitSharingDetail(params: { leadId?: string; date?: string } & API.PageParam) {
  return request<API.Response<API.PageResult<TradeSocialLead.TradeSocialLeadProfitSharingDetailItem>>>(
    '/api/trade-social/socialApi/lead/lead_profit_sharing_detail',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/lead/close
// 带单人 - 结束带单
export async function tradeSocialLeadClose(params: { leadId: string }) {
  return request<API.Response>('/api/trade-social/socialApi/lead/close?leadId=' + params.leadId, {
    method: 'POST'
  })
}

// /trade-social/socialApi/lead/current_lead_order
// 带单人 - 当前带单
export async function tradeSocialCurrentLeadOrder(params: TradeSocialLead.TradeSocialLeadOrderParams) {
  return request<API.Response<TradeSocialLead.TradeSocialCurrentLeadOrderItem>>('/api/trade-social/socialApi/lead/current_lead_order', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/history_lead_order
// 带单人 - 历史带单
export async function tradeSocialHistoryLeadOrder(params: TradeSocialLead.TradeSocialLeadOrderParams) {
  return request<API.Response<TradeSocialLead.TradeSocialHistoryLeadOrderItem>>('/api/trade-social/socialApi/lead/history_lead_order', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/follow_user
// 带单人 - 跟单用户
export async function tradeSocialFollowUser(params: TradeSocialLead.TradeSocialLeadOrderParams) {
  return request<API.Response<TradeSocialLead.TradeSocialLeadFollowUserItem>>('/api/trade-social/socialApi/lead/follow_user', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/in_progress_bag
// 带单人 - 查询是否有持仓订单
export async function tradeSocialInProgressBag(params: { leadId: string }) {
  return request<API.Response<boolean>>('/api/trade-social/socialApi/lead/in_progress_bag', {
    method: 'GET',
    params
  })
}

// /trade-social/socialApi/lead/account_follow_status
// 带单人 - 查询是否已跟单
export async function tradeSocialAccountFollowStatus(params: { tradeAccountId: string }) {
  return request<API.Response<boolean>>('/api/trade-social/socialApi/lead/account_follow_status', {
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
