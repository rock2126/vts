import { request } from '@/utils/request'

// 带单项目 - 列表
export async function getTradeSocialProjectPage(params?: TradeSocialProject.TradeSocialPageParams) {
  return request<API.Response<API.PageResult<TradeSocialProject.TradeSocialPageItem>>>('/api/trade-social/socialApi/admin/page', {
    method: 'GET',
    params
    // transformBigInt: true // 处理大数
  })
}

// 带单申请 - 审核
export async function tradeSocialSymbolAudit(body: TradeSocialProject.TradeSocialSymbolAuditParams) {
  return request<API.Response>('/api/trade-social/socialApi/admin/audit', {
    method: 'POST',
    data: body
  })
}

// 带单项目 - 设置
export async function tradeSocialSettings(body: TradeSocialProject.TradeSocialSettingsParams) {
  return request<API.Response>('/api/trade-social/socialApi/admin/settings', {
    method: 'POST',
    data: body
  })
}

// 带单项目 - 启用
// /trade-social/socialApi/admin/open
export async function tradeSocialOpen(query: { leadId: string }) {
  return request<API.Response>('/api/trade-social/socialApi/admin/open?leadId=' + query.leadId, {
    method: 'POST',
    data: {}
  })
}

// 带单项目 - 禁用/启用
// /trade-social/socialApi/admin/edit_enabled_switch
export async function tradeSocialEnabled(query: { leadId: string; enabledFlag: number }) {
  return request<API.Response>(
    '/api/trade-social/socialApi/admin/edit_enabled_switch?leadId=' + query.leadId + '&enabledFlag=' + query.enabledFlag,
    {
      method: 'POST',
      data: {}
    }
  )
}
