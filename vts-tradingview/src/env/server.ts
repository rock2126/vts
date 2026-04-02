// 编译时变量，参与打包到代码中，需要做SEO时需要用到的变量

import { IPlatformConfig } from '@/stores/global'
import { deleteEmptyProperty } from '@/utils/helpers'

// 开发环境配置，本地接口调试使用
const devConf = {
  ws: process.env.NEXT_PUBLIC_WS_URL
}

const conf = devConf

const ENV = deleteEmptyProperty({
  ...conf
}) as IPlatformConfig

export default ENV
