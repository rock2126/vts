import { request } from '@/utils/request'

// /trade-agent/agent/withdrawalRecord/queryMoney
export async function getWithdrawalRecordQueryMoney() {
  return request<API.Response<Agent.UserInfo>>('/api/trade-agent/agent/withdrawalRecord/queryMoney', {
    method: 'GET'
  })
}
// 提现设置
// /trade-agent/agent/withdrawalRecord/getSettingInfo
export async function getWithdrawalRecordGetSettingInfo() {
  return request<API.Response<Agent.SettingsInfo>>('/api/trade-agent/agent/withdrawalRecord/getSettingInfo', {
    method: 'GET'
  })
}

// 钱包流水分页
// /trade-agent/agent/withdrawalRecord/page
export async function getWithdrawalRecordPageList(params: API.PageParam & Agent.WithdrawalRecordPageListParams) {
  return request<API.Response<API.PageResult<Agent.WithdrawalRecordPageListItem>>>('/api/trade-agent/agent/withdrawalRecord/page', {
    method: 'GET',
    params
  })
}

// 提交提现
// /trade-agent/agent/withdrawalRecord/submitWithdrawal
export async function submitWithdrawal(params: Agent.SubmitWithdrawalParams) {
  return request<API.Response<Agent.ClientInfo>>('/api/trade-agent/agent/withdrawalRecord/submitWithdrawal', {
    method: 'POST',
    data: params
  })
}

// 提现交易账户列表
export async function getWithdrawalRecordTradeAccountList() {
  return request<API.Response<Agent.TradeAccountList[]>>('/api/trade-agent/agent/withdrawalRecord/tradeAccountList', {
    method: 'GET'
  })
}

// 返佣明细
// /trade-agent/agent/count/agentCommissionDetailsPage
export async function getAgentCommissionDetailsPageList(params: API.PageParam) {
  return request<API.Response<API.PageResult<Agent.AgentCommissionDetailsPageListItem>>>(
    '/api/trade-agent/agent/count/agentCommissionDetailsPage',
    {
      method: 'GET',
      params
    }
  )
}

// 合作伙伴等级/折线图统计/钱包余额统计
// /trade-agent/agent/count/countData
export async function getAgentCountData() {
  return request<API.Response<Agent.AgentCountData>>('/api/trade-agent/agent/count/countData', {
    method: 'GET'
  })
}

// 返佣折线图
// /trade-agent/agent/count/commissionCount
export async function getCommissionCount(params: Agent.CountParams) {
  return request<API.Response<Agent.CommissionCount[]>>('/api/trade-agent/agent/count/commissionCount', {
    method: 'GET',
    params
  })
}

// 邀请折线图
// /trade-agent/agent/count/invitesCount
export async function getInvitesCount(params: Agent.CountParams) {
  return request<API.Response<Agent.InvitesCount[]>>('/api/trade-agent/agent/count/invitesCount', {
    method: 'GET',
    params
  })
}

// 返佣统计
// /trade-agent/agent/commissionRecords/commissionRecordsCount
export async function getCommissionRecordsCount(params: API.PageParam & Agent.CommissionRecordsCountParams) {
  return request<API.Response<Agent.CommissionRecordsCount>>('/api/trade-agent/agent/commissionRecords/commissionRecordsCount', {
    method: 'GET',
    params
  })
}

// 代理商返佣记录
// /trade-agent/agent/commissionRecords/commissionRecordsPage
export async function getCommissionRecordsPageList(params: API.PageParam & Agent.CommissionRecordsPageListParams) {
  return request<API.Response<API.PageResult<Agent.CommissionRecordsPageListItem>>>(
    '/api/trade-agent/agent/commissionRecords/commissionRecordsPage',
    {
      method: 'GET',
      params
    }
  )
}

// 代理商数据统计
// /trade-agent/agent/users/agentDataCount
export async function getAgentDataCount(params: API.PageParam & Agent.AgentDataCountParams) {
  return request<API.Response<Agent.AgentDataCountListItem>>('/api/trade-agent/agent/users/agentDataCount', {
    method: 'GET',
    params
  })
}

// 添加备注
// /trade-agent/agent/users/addRemark
export async function addRemark(params: { id: string; remark?: string }) {
  return request<API.Response<any>>('/api/trade-agent/agent/users/addRemark', {
    method: 'POST',
    data: params
  })
}

// 返佣标准查询
// /trade-agent/agent/users/rebateStandardsQuery
export async function getRebateStandardsQuery(params: Agent.RebateStandardsQueryParams) {
  return request<API.Response<Agent.LevelConfig>>('/api/trade-agent/agent/users/rebateStandardsQuery', {
    method: 'GET',
    params
  })
}

// 代理商账号交易品种及配置-集合-更新
// /trade-agent/agent/users/agentRebateConfigUpdate
export async function getAgentRebateConfigUpdate(params: Agent.AgentRebateConfigUpdateParams) {
  return request<API.Response<any>>('/api/trade-agent/agent/users/agentRebateConfigUpdate', {
    method: 'POST',
    data: params
  })
}

// 查询用户信息
// /trade-agent/agent/users/getUserInfo
export async function getUserInfo() {
  return request<API.Response<Agent.UsersInfo>>('/api/trade-agent/agent/users/getUserInfo', {
    method: 'GET'
  })
}

// 子用户列表查询
// /trade-agent/agent/users/subUserList
export async function getSubUserList(params: Agent.SubUserListParams) {
  return request<API.Response<Agent.UsersInfo[]>>('/api/trade-agent/agent/users/subUserList', {
    method: 'GET',
    params
  })
}

// 名下客户列表
// /trade-agent/agent/users/userPage
export async function getUserPageList(params: API.PageParam & Agent.UserPageListParams) {
  return request<API.Response<API.PageResult<Agent.UsersInfo>>>('/api/trade-agent/agent/users/userPage', {
    method: 'GET',
    params
  })
}

// 代理商注册
// /trade-agent/agent/user/agentReg
export async function agentReg(params: Agent.AgentRegParams) {
  return request<API.Response<any>>('/api/trade-agent/agent/user/agentReg', {
    method: 'POST',
    data: params,
    needToken: false
  })
}

// 用户注册
// /trade-agent/agent/user/userReg
export async function userReg(params: Agent.UserRegParams) {
  return request<API.Response<any>>('/api/trade-agent/agent/user/userReg', {
    method: 'POST',
    data: params,
    needToken: false
  })
}

// 修改密码
// /trade-agent/agent/user/modifyPwd
export async function modifyPwd(params: Agent.ModifyPwdParams) {
  return request<API.Response<any>>('/api/trade-agent/agent/user/modifyPwd', {
    method: 'POST',
    data: params,
    needToken: false
  })
}

// 发送验证码
// /trade-agent/agent/user/sendCheckCode
export async function sendCheckCode(params: Agent.SendCheckCodeParams) {
  return request<API.Response<any>>('/api/trade-agent/agent/user/sendCheckCode', {
    method: 'POST',
    data: params,
    needToken: false
  })
}

// 邀請鏈接
// /trade-agent/agent/inviation/invitationList
export async function getInvitationList() {
  return request<API.Response<Agent.InvitationInfo[]>>('/api/trade-agent/agent/inviation/invitationList', {
    method: 'GET'
  })
}

/************************* mock  */

// 资金变更记录-分页
export async function getRebateRecordsPageList(
  params: API.PageParam & Agent.RebatePageListParams
): Promise<API.Response<API.PageResult<Agent.RebatePageListItem>>> {
  // 模拟数据
  const mockData: API.PageResult<Agent.RebatePageListItem> = {
    total: 100,
    records: Array(10)
      .fill(0)
      .map((_, index) => ({
        id: `${index + 1}`,
        amount: Math.floor(Math.random() * 10000) / 100,
        type: ['固定金額', '點差百分百', '盈虧百分百'][Math.floor(Math.random() * 3)],
        createTime: new Date(Date.now() - Math.floor(Math.random() * 30) * 24 * 60 * 60 * 1000).toISOString(),
        remark: `交易记录 ${index + 1}`
      })),
    current: params.current || 1,
    size: params.size || 10,
    pages: 0
  }

  // 返回模拟数据
  return Promise.resolve({
    code: 200,
    data: mockData,
    success: true,
    message: 'success',
    msg: 'success'
  })

  //   return request<API.Response<API.PageResult<Agent.RebatePageListItem>>>('/api/trade-core/coreApi/account/moneyRecords', {
  //     method: 'GET',
  //     params
  //   }).then((res) => {
  //     return res
  //   })
}
