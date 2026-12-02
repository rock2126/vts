type InjectParams = {
  symbolInfo?: Partial<import('../src/stores/global').ISymbolInfo>
  /**品种名称 */
  symbolName: string
  /**行情源品种 */
  quoteSourceSymbol: string
  /**行情源代码 */
  quoteSourceCode: string
  /**账户组id */
  accountGroupId: string
  /**登录token */
  token: string
  /**客户端授权 */
  authorization: string
  /**Tradingview语言 */
  locale: string
  /**k线柱红涨绿跌 */
  colorType: number
  /**base接口地址 */
  baseUrl: string
  /**ws接口地址 */
  wsUrl: string
  /**sux/lyn 通过rn外部传入的平台唯一标识 */
  platform: string
  /**k线水印LOGO地址 */
  watermarkLogoUrl: string
  /**开启vconsole模式调试 */
  debug: boolean
}

interface Window {
  /**从外部注入的参数 */
  injectParams: InjectParams
}
