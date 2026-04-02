import { action, makeAutoObservable, observable, reaction, runInAction } from 'mobx'

import { STORAGE_SET_PLATFORM_CONFIG } from '@/utils/storage'

import PLATFORM_DEFAULT_CONFIG from '../../public/platform/config.json'

export type IPlatformConfig = typeof PLATFORM_DEFAULT_CONFIG & {
  isApp: boolean
  /**外部传递过来的vconsole模式调试 */
  debug: boolean
  /**外部传递过来的品种信息 */
  symbolInfo: ISymbolInfo
  /**RN端webview注入的参数 */
  injectParams: InjectParams
  /**用户token */
  token: string
  /**客户端授权 */
  authorization: string
}

export type ISymbolInfo = {
  /**品种名称 */
  symbol: string
  /**品种别名 */
  alias: string
  /**品种组ID */
  symbolGroupId: string
  /**数据源code*/
  dataSourceCode: string
  /**数据源Symbol */
  dataSourceSymbol: string
  /**账户组id */
  accountGroupId: string
  /**品种小数位 */
  symbolDecimal: string
  /**品种分类编号 10加密货币 20大宗商品 30外汇 40指数 50股票 */
  classify: string
  /**图标 */
  imgUrl: string
  /**备注 */
  remark: string
}

export class GlobalStore {
  constructor() {
    makeAutoObservable(this)
  }
  @observable platformConfig = {} as IPlatformConfig // 平台配置
  @observable symbolInfo = {} as ISymbolInfo // resolve品种信息

  // 获取平台配置
  getPlatformConfig = async () => {
    const config = await fetch(location.origin + '/platform/config.json')
      .then((res) => res.json())
      .then((data) => data)

    // 缓存配置到本地
    STORAGE_SET_PLATFORM_CONFIG(config)

    this.setPlatformConfig(config)

    return config
  }

  // 设置平台配置
  setPlatformConfig = (conf: any) => {
    runInAction(() => {
      this.platformConfig = conf
    })
  }

  // 设置品种信息
  setSymbolInfo = (info: ISymbolInfo) => {
    runInAction(() => {
      this.symbolInfo = info
    })
  }
}

const global = new GlobalStore()

export default global
