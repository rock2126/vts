import { IPlatformConfig } from '@/stores/global'
import { getInjectParams } from '@/utils/getInjectParams'
import { STORAGE_GET_PLATFORM_CONFIG } from '@/utils/storage'

import serverConf from './server'

export const getEnv = () => {
  const injectParams = getInjectParams()
  // 客户端环境变量-通过请求public/platform/config.json动态获取的配置
  const clientConf = STORAGE_GET_PLATFORM_CONFIG() || {}

  // 获取浏览器地址栏参数
  const searchParams = new URLSearchParams(window.location.search)

  const env = {
    ...clientConf,
    // 优先使用构建时传入的变量覆盖
    ...serverConf,
    // @ts-ignore
    ws: injectParams.wsUrl || clientConf.ws,
    // @ts-ignore
    baseUrl: injectParams.baseUrl,
    // @ts-ignore
    platform: injectParams.platform || clientConf.platform,
    isApp: process.env.APP_MODE === '1', // 这个模式打的包运行在内嵌APP中
    token: injectParams?.token || searchParams.get('token'),
    authorization: injectParams?.authorization || searchParams.get('authorization'),
    injectParams
  }
  return env as IPlatformConfig
}
