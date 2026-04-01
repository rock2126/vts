import { DEFAULT_REGISTER_WAY, WEB_HOME_PAGE } from '@/constants'
import serverConf from '@/env/server'
import { getRegisterWay } from '@/services/api/common'
import { getMyMessageList } from '@/services/api/message'
import { STORAGE_SET_PLATFORM_CONFIG } from '@/utils/storage'
import { getIntl } from '@umijs/max'
import { message } from 'antd'
import { action, makeAutoObservable, observable, reaction, runInAction } from 'mobx'
import PLATFORM_DEFAULT_CONFIG from '../../public/platform/config.json'

export type TabbarActiveKey = '/app/quote' | '/app/trade' | '/app/position' | '/app/user-center'

export type DeviceType = 'PC' | 'MOBILE'

export type IPlatformConfig = Partial<typeof PLATFORM_DEFAULT_CONFIG> & {
  // 客户端ID
  CLIENT_ID: string
  // 秘钥
  CLIENT_SECRET: string
}

export class GlobalStore {
  constructor() {
    makeAutoObservable(this)

    reaction(
      () => this.verifyCodeDown,
      (down) => {
        if (down >= 0) {
          this.verifyCodeDownTimer = setTimeout(() => {
            this.countDownVerifyCode(down)
          }, 1000)
          return () => {
            if (this.verifyCodeDownTimer) {
              clearTimeout(this.verifyCodeDownTimer as NodeJS.Timeout)
              this.verifyCodeDownTimer = null
            }
          }
        } else {
          if (this.verifyCodeDownTimer) {
            clearTimeout(this.verifyCodeDownTimer as NodeJS.Timeout)
            this.verifyCodeDownTimer = null
          }
        }
      }
    )
  }
  @observable registerWay: API.RegisterWay = DEFAULT_REGISTER_WAY // 注册方式: EMAIL | PHONE
  @observable messageList = [] as Message.MessageItem[] // 消息列表
  @observable messageCurrent = 1 // 消息列表页码
  @observable messageTotalCount = 1 // 总页码
  @observable unReadCount = 0 // 未读消息数量
  @observable tabBarActiveKey: string = WEB_HOME_PAGE
  @observable lastDeviceType: DeviceType = 'PC' // 设置最后一次切换pc、mobile端设备类型
  @observable lastPcJumpPathname = '' // 记录最后一次PC端跳转的路径-方便响应式变化恢复到之前的地址
  @observable lastMobileJumpPathname = '' // 记录最后一次Mobile端跳转的路径-方便响应式变化恢复到之前的地址
  @observable pageIsFocused = true // 页面是否处于激活状态，进入页面默认是true，离开页面变为false
  @observable sheetModalOpen = true // 记录SheetModal是否打开
  @observable verifyCodeDown = -1 // 验证码倒计时
  @observable verifyCodeDownTimer = null as NodeJS.Timeout | null // 验证码倒计时定时器
  @observable env = {} as IPlatformConfig // 平台配置

  @observable lastUpdateTime = 0 // 最后一次更新时间(时间戳)

  setLastUpdateTime = (lastUpdateTime: number) => {
    this.lastUpdateTime = lastUpdateTime
  }

  // 获取平台配置
  getPlatformConfig = async (onError: () => void) => {
    const config = await fetch(location.origin + `/platform/config.json?t=${Date.now()}`).then(async (res) => {
      try {
        return await res.json()
      } catch (error) {
        onError()
        return {
          error: true
        }
      }
    })

    if (config.error) return

    // 缓存配置到本地
    STORAGE_SET_PLATFORM_CONFIG(config)

    this.setPlatformConfig(config)

    return config
  }

  // 设置平台配置
  setPlatformConfig = (conf: any) => {
    runInAction(() => {
      this.env = {
        ...serverConf,
        ...conf
      }
    })
  }

  @action
  countDownVerifyCode = async (down: number) => {
    this.verifyCodeDown = down - 1
  }

  // 设置页面是否处于激活状态
  @action
  setPageIsFocused = (isFocused: boolean) => {
    this.pageIsFocused = isFocused
  }

  @action
  setSheetModalOpen = (open: boolean) => {
    this.sheetModalOpen = open
  }

  // 设置H5底部tabbar激活项
  @action
  setTabBarActiveKey = (tabBarActiveKey: TabbarActiveKey) => {
    this.tabBarActiveKey = tabBarActiveKey
  }

  // 设置最后一次PC端跳转的路径
  @action
  setLastPcJumpPathname = (pathname: string) => {
    this.lastPcJumpPathname = pathname
  }

  // 设置最后一次Mobile端跳转的路径
  @action
  setLastMobileJumpPathname = (pathname: string) => {
    this.lastMobileJumpPathname = pathname
  }

  // 设置最后一次切换pc、mobile端设备类型
  @action
  setLastDeviceType = (lastDeviceType: DeviceType) => {
    this.lastDeviceType = lastDeviceType
  }

  // 获取该应用支持的注册方式，目前只支持一种，不支持同时切换手机、邮箱注册
  getRegisterWay = async () => {
    const res = await getRegisterWay()
    runInAction(() => {
      if (res.data) {
        this.registerWay = res.data as API.RegisterWay
      }
    })
  }

  // 获取消息列表
  @action
  getMessageList = async (isRefresh = false) => {
    const hasMore = !isRefresh && this.messageCurrent <= this.messageTotalCount
    if (hasMore) {
      this.messageCurrent += 1
    } else {
      this.messageCurrent = 1
    }

    const res = await getMyMessageList({ size: 10, current: this.messageCurrent })
    const list = (res.data?.records || []) as Message.MessageItem[]

    runInAction(() => {
      this.messageTotalCount = Number(res?.data?.pages)
      if (hasMore) {
        this.messageList = this.messageList.concat(list)
      } else {
        this.messageList = list
      }
    })
  }

  // ========== 全局页面初始化执行 ================

  init = () => {
    this.getPlatformConfig(() => {
      message.info(getIntl().formatMessage({ id: 'common.huanjinpeizhiyichang' }))
    })

    this.getRegisterWay()
  }
}

const global = new GlobalStore()

export default global
