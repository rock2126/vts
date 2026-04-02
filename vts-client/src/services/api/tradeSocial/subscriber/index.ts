import { request } from '@/utils/request'

// 跟单管理 - 进行中
export async function getTradeSocialFollowerManagementInProgress(params?: TradeSocialFollower.ManagementParams & API.PageParam) {
  return request<API.Response<API.PageResult<TradeSocialFollower.ManagementInProgressItem>>>(
    '/api/trade-social/socialApi/follower/management/in_progress',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/follower/management/end
// 跟单管理 - 已结束
export async function getTradeSocialFollowerManagementEnd(params?: TradeSocialFollower.ManagementParams & API.PageParam) {
  return request<API.Response<API.PageResult<TradeSocialFollower.ManagementEndItem>>>(
    '/api/trade-social/socialApi/follower/management/end',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/follower/management/history
// 跟单管理 - 历史仓位
export async function getTradeSocialFollowerManagementHistory(params?: { followerId?: string | number } & API.PageParam) {
  return request<API.Response<API.PageResult<TradeSocialFollower.ManagementHistoryItem>>>(
    '/api/trade-social/socialApi/follower/management/history',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/follower/save
// 跟单人 - 申请跟单 （设置）
export async function postTradeSocialFollowerSave(data: TradeSocialFollower.SaveParams) {
  return request<API.Response>('/api/trade-social/socialApi/follower/save', {
    method: 'POST',
    data
  })
}

// /trade-social/socialApi/follower/history_follower_order
// 跟单人 - 历史跟单
export async function getTradeSocialFollowerHistoryFollowerOrder(
  params?: { followerId?: string | number; leadId?: string | number } & API.PageParam
) {
  return request<API.Response<API.PageResult<TradeSocialFollower.HistoryFollowerOrderItem>>>(
    '/api/trade-social/socialApi/follower/history_follower_order',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/follower/current_follower_order
// 跟单人 - 当前跟单
export async function getTradeSocialFollowerCurrentFollowerOrder(
  params?: { followerId?: string | number; leadId?: string | number } & API.PageParam
) {
  return request<API.Response<API.PageResult<TradeSocialFollower.CurrentFollowerOrderItem>>>(
    '/api/trade-social/socialApi/follower/current_follower_order',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/follower/close
// 跟单人 - 结束跟单
export async function postTradeSocialFollowerClose(data: { followerId: string }) {
  return request<API.Response>('/api/trade-social/socialApi/follower/close?followerId=' + data.followerId, {
    method: 'GET'
  })
}

// /trade-social/socialApi/follower/detail
// 带单人 - 详情
export async function getTradeSocialFollowerDetail(params: { followerId: string | number }) {
  return request<API.Response<TradeSocialFollower.FollowDetailItem>>('/api/trade-social/socialApi/follower/detail', {
    method: 'GET',
    params
  })
}
