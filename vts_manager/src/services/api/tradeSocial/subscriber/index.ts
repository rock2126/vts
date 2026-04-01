// /trade-social/socialApi/admin/current_follower_order

import { request } from '@/utils/request'

// 跟单 - 当前跟单
export async function tradeSocialCurrentFollowerOrder(params: TradeSocialFollower.TradeSocialFollowerOrderParams) {
  return request<API.Response<TradeSocialFollower.TradeSocialFollowerOrderItem>>(
    '/api/trade-social/socialApi/admin/current_follower_order',
    {
      method: 'GET',
      params
    }
  )
}
// /trade-social/socialApi/follower/current_follower_order
// 跟单人 api - 当前跟单
export async function tradeSocialFollowerCurrentFollowerOrder(params: TradeSocialFollower.TradeSocialFollowerOrderParams) {
  return request<API.Response<TradeSocialFollower.TradeSocialFollowerOrderItem>>(
    '/api/trade-social/socialApi/follower/current_follower_order',
    {
      method: 'GET',
      params
    }
  )
}

// /trade-social/socialApi/admin/history_follower_order
// 跟单人 api - 历史跟单
export async function tradeSocialFollowerHistoryFollowerOrder(params: TradeSocialFollower.TradeSocialFollowerOrderParams) {
  return request<API.Response<TradeSocialFollower.TradeSocialFollowerOrderItem>>(
    '/api/trade-social/socialApi/admin/history_follower_order',
    {
      method: 'GET',
      params
    }
  )
}
