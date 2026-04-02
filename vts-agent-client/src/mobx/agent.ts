import { action, makeAutoObservable, observable } from 'mobx'

import {
  getInvitationList,
  getUserInfo,
  getWithdrawalRecordGetSettingInfo,
  getWithdrawalRecordTradeAccountList
} from '@/services/api/agent'
import { onLogout } from '@/utils/navigator'
import {
  STORAGE_GET_ACCOUNT_INFO,
  STORAGE_GET_TOKEN,
  STORAGE_GET_USER_INFO,
  STORAGE_SET_ACCOUNT_INFO,
  STORAGE_SET_USER_INFO
} from '@/utils/storage'

export class AgentStore {
  constructor() {
    makeAutoObservable(this)
    this.init()
  }
  @observable info: Agent.UsersInfo = {} as Agent.UsersInfo // 用户信息
  @observable userInfoInitialized = 0 // 用户信息是否初始化
  @observable accountList: Agent.TradeAccountList[] = [] // 账户列表
  @observable currentAccountInfo: Agent.TradeAccountList = {} as Agent.TradeAccountList // 当前切换的账户信息
  @observable agentCountData: Agent.AgentCountData = {} // 代理统计数据
  @observable agentLink: Agent.InvitationInfo[] = [] // 邀请链接列表
  @observable userLink: Agent.InvitationInfo[] = [] // 用户链接列表
  @observable settingsInfo: Agent.SettingsInfo = {} as Agent.SettingsInfo // 提现设置

  init = async () => {
    this.currentAccountInfo = await STORAGE_GET_ACCOUNT_INFO('currentAccountInfo')
  }

  @action
  fetchAccountList = async () => {
    const res = await getWithdrawalRecordTradeAccountList()
    if (res.success && res.data) {
      this.accountList = res.data
      // 设置默认账户
      this.setCurrentAccountInfo(res.data?.[0])
    }
  }

  @action
  fetchSettingsInfo = async () => {
    const res = await getWithdrawalRecordGetSettingInfo()
    if (res.success && res.data) {
      this.settingsInfo = res.data
    }
  }

  @action
  fetchLinkList = async () => {
    const res = await getInvitationList()
    if (res.success && res.data) {
      this.agentLink = res.data.filter((item) => item.userType === 'AGENT')

      this.userLink = res.data.filter((item) => item.userType === 'USER')
    }
  }

  @action
  fetchUserInfo = async (refresh = false) => {
    if (!STORAGE_GET_TOKEN()) {
      return undefined
    }

    try {
      // 查询客户信息
      const res = await getUserInfo()
      const localUserInfo = STORAGE_GET_USER_INFO() || {}

      const currentUser = {
        ...localUserInfo
      } as User.UserInfo

      if (res.success) {
        currentUser.agent = res.data as Agent.UsersInfo
      }

      this.info = currentUser.agent as Agent.UsersInfo

      // 更新本地的用户信息
      STORAGE_SET_USER_INFO(currentUser)

      // 记录最后一次更新时间
      this.userInfoInitialized = Date.now().valueOf()

      return currentUser
    } catch (error) {
      onLogout()
    }
    return undefined
  }

  // 设置当前切换的账户信息
  @action
  setCurrentAccountInfo = (info: Agent.TradeAccountList) => {
    this.currentAccountInfo = info

    // 缓存当前账号
    STORAGE_SET_ACCOUNT_INFO(info, `currentAccountInfo`)
  }

  @action
  setAgentCountData = (data: Agent.AgentCountData) => {
    this.agentCountData = data
  }

  // ========== 全局页面初始化执行 ================
}

const agent = new AgentStore()

export default agent
