// 不区分平台的配置变量

import { STORAGE_GET_REGISTER_CODE } from '@/utils/storage'

// 配置文件地址
export const CONFIG_URL = '/platform/config.js'

export const PLATFORM_LOGO = '/platform/img/pc-logo.svg?v=baygold-gold-1'
export const PLATFORM_LOGO_DARK = '/platform/img/pc-logo-dark.svg?v=baygold-gold-1'

export const getAppRegisterCode = () => {
  const code = STORAGE_GET_REGISTER_CODE()

  return code || 'STANDARD'
}
