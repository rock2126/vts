import { gray, red, yellow } from '@/pages/webapp/theme/colors'
import { getIntl, getLocale as getMaxLocale } from '@umijs/max'

export enum Language {
  'en-US' = 'en-US', // 英语
  'zh-TW' = 'zh-TW', // 台湾繁体
  'zh-CN' = 'zh-CN', // 简体中文
  'vi-VN' = 'vi-VN', // 越南语
  'id-ID' = 'id-ID', // 印尼语
  'th-TH' = 'th-TH', // 泰语
  'ms-MY' = 'ms-MY', // 马来语
  'ja-JP' = 'ja-JP' // 日语
}
export const LanguageMap: Record<string, any> = {
  'en-US': {
    key: 'en-US',
    label: 'EN',
    name: 'English',
    icon: '🇺🇸',
    flagIcon: '/img/webapp/en_icon.png'
  },
  'vi-VN': {
    key: 'vi-VN',
    label: 'VN',
    name: 'Tiếng Việt',
    icon: '🇻🇳',
    flagIcon: '/img/webapp/vn_icon.png'
  },
  'zh-TW': {
    key: 'zh-TW',
    label: 'ZH',
    name: '繁體中文',
    icon: '🇹🇼',
    flagIcon: '/img/webapp/ft_icon.png'
  },
  'zh-CN': {
    key: 'zh-CN',
    label: 'CN',
    name: '简体中文',
    icon: '🇨🇳',
    flagIcon: '/img/webapp/cn_icon.png'
  },
  'id-ID': {
    key: 'id-ID',
    label: 'ID',
    name: 'Indonesia',
    icon: '🇮🇩',
    flagIcon: '/img/webapp/id_icon.png'
  },
  'th-TH': {
    key: 'th-TH',
    label: 'TH',
    name: 'ภาษาไทย',
    icon: '🇹🇭',
    flagIcon: '/img/webapp/th_icon.png'
  },
  'ms-MY': {
    key: 'ms-MY',
    label: 'MY',
    name: 'Melayu',
    icon: '🇲🇾',
    flagIcon: '/img/webapp/my_icon.png'
  },
  'ja-JP': {
    key: 'ja-JP',
    label: 'JP',
    name: '日本語',
    icon: '🇯🇵',
    flagIcon: '/img/webapp/jp_icon.png'
  }
}

export type ILanguage = 'en-US' | 'zh-TW' | 'zh-CN' | 'vi-VN' | 'id-ID' | 'th-TH' | 'ms-MY' | 'ja-JP'

export const SUPPORTED_LANGUAGES = ['zh-TW', 'zh-CN', 'en-US', 'vi-VN', 'id-ID', 'th-TH', 'ms-MY', 'ja-JP']

// 传给后台的值，转化一下
export const LanuageTransformMap: Record<ILanguage, string> = {
  'zh-TW': 'zh-TW',
  'zh-CN': 'zh-CN',
  'en-US': 'en-US',
  'vi-VN': 'vi-VN',
  'id-ID': 'id-ID',
  'th-TH': 'th-TH',
  'ms-MY': 'ms-MY',
  'ja-JP': 'ja-JP'
}

// 获取k线对应的语言
export const getTradingViewLng = () => {
  const langMap = {
    'zh-TW': 'zh_TW', // 中文繁体
    'zh-CN': 'zh', // 中文简体
    'en-US': 'en', // 英文
    'vi-VN': 'vi', // 越南语
    'id-ID': 'id_ID', // 印尼语
    'th-TH': 'th', // 泰语
    'ms-MY': 'ms_MY', // 马来语
    'ja-JP': 'ja' // 日语
  }

  return langMap[getMaxLocale() as ILanguage] || 'en'
}

export const getLocaleForBackend = () => LanuageTransformMap[getMaxLocale() as ILanguage]

// 转换星期文本
export type IWeekDay = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY'
export const transferWeekDay = (weekDay: IWeekDay) => {
  const text = {
    MONDAY: getIntl().formatMessage({ id: 'mt.xingqiyi' }),
    TUESDAY: getIntl().formatMessage({ id: 'mt.xingqier' }),
    WEDNESDAY: getIntl().formatMessage({ id: 'mt.xingqisan' }),
    THURSDAY: getIntl().formatMessage({ id: 'mt.xingqisi' }),
    FRIDAY: getIntl().formatMessage({ id: 'mt.xingqiwu' }),
    SATURDAY: getIntl().formatMessage({ id: 'mt.xingqiliu' }),
    SUNDAY: getIntl().formatMessage({ id: 'mt.xingqiri' })
  }[weekDay]

  return text
}

// 订单类型
export const ORDER_TYPE = {
  /**市价单 */
  MARKET_ORDER: 'MARKET_ORDER',
  /**限价买入单 */
  LIMIT_BUY_ORDER: 'LIMIT_BUY_ORDER',
  /**限价卖出单 */
  LIMIT_SELL_ORDER: 'LIMIT_SELL_ORDER',
  /**止损限价买入单 */
  STOP_LOSS_LIMIT_BUY_ORDER: 'STOP_LOSS_LIMIT_BUY_ORDER',
  /**止损限价卖出单 */
  STOP_LOSS_LIMIT_SELL_ORDER: 'STOP_LOSS_LIMIT_SELL_ORDER',
  /**止损市价买入单 */
  STOP_LOSS_MARKET_BUY_ORDER: 'STOP_LOSS_MARKET_BUY_ORDER',
  /**止损市价卖出单 */
  STOP_LOSS_MARKET_SELL_ORDER: 'STOP_LOSS_MARKET_SELL_ORDER',
  /**止损单 */
  STOP_LOSS_ORDER: 'STOP_LOSS_ORDER',
  /**止盈单 */
  TAKE_PROFIT_ORDER: 'TAKE_PROFIT_ORDER'
}

// 买卖交易方向
export const TRADE_BUY_SELL = {
  /**买方向 */
  BUY: 'BUY',
  /**买方向 */
  SELL: 'SELL'
}

export const Enums = {
  // 启用、禁用状态
  Status: {
    DISABLED: { key: 'common.enum.Status.DISABLED' },
    ENABLE: { key: 'common.enum.Status.ENABLE' }
  },
  // 认证状态
  ApproveStatus: {
    TODO: { key: 'common.enum.ApproveStatus.TODO' },
    CANCEL: { key: 'common.enum.ApproveStatus.CANCEL' },
    Disallow: { key: 'common.enum.ApproveStatus.FAIL' },
    SUCCESS: { key: 'common.enum.ApproveStatus.SUCCESS' }
  },
  // 证件类型
  IdentificationType: {
    ID_CARD: { key: 'common.enum.IdentificationType.ID_CARD' },
    PASSPORT: { key: 'common.enum.IdentificationType.PASSPORT' }
  },
  // 银行卡类型
  BankCardType: {
    DEBIT_CARD: { key: 'common.enum.BankCardType.DEBIT_CARD' },
    CREDIT_CARD: { key: 'common.enum.BankCardType.CREDIT_CARD' }
  },
  // 交易方向类型：只有两种 买、卖
  TradeBuySell: {
    BUY: { key: 'common.enum.TradeBuySell.BUY' },
    SELL: { key: 'common.enum.TradeBuySell.SELL' }
  },
  // 订单类型
  OrderType: {
    MARKET_ORDER: { value: 10, key: 'common.enum.OrderType.MARKET_ORDER' },
    STOP_LOSS_ORDER: { value: 20, key: 'common.enum.OrderType.STOP_LOSS_ORDER' },
    TAKE_PROFIT_ORDER: {
      value: 30,
      key: 'common.enum.OrderType.TAKE_PROFIT_ORDER'
    },
    LIMIT_BUY_ORDER: { value: 40, key: 'common.enum.OrderType.LIMIT_BUY_ORDER' },
    LIMIT_SELL_ORDER: { value: 50, key: 'common.enum.OrderType.LIMIT_SELL_ORDER' },
    STOP_LOSS_LIMIT_BUY_ORDER: {
      value: 60,
      key: 'common.enum.OrderType.STOP_LOSS_LIMIT_BUY_ORDER'
    },
    STOP_LOSS_LIMIT_SELL_ORDER: {
      value: 70,
      key: 'common.enum.OrderType.STOP_LOSS_LIMIT_SELL_ORDER'
    },
    STOP_LOSS_MARKET_BUY_ORDER: {
      value: 80,
      key: 'common.enum.OrderType.STOP_LOSS_MARKET_BUY_ORDER'
    },
    STOP_LOSS_MARKET_SELL_ORDER: {
      value: 90,
      key: 'common.enum.OrderType.STOP_LOSS_MARKET_BUY_ORDER'
    }
  },
  // 订单状态
  OrderStatus: {
    CANCEL: { key: 'common.enum.OrderStatus.CANCEL' },
    ENTRUST: { key: 'common.enum.OrderStatus.ENTRUST' },
    FAIL: { key: 'common.enum.OrderStatus.FAIL' },
    FINISH: { key: 'common.enum.OrderStatus.FINISH' }
  },
  // 订单成交方向
  OrderInOut: {
    IN: { key: 'common.enum.OrderInOut.IN' },
    OUT: { key: 'common.enum.OrderInOut.OUT' }
  },
  // 持仓单状态
  BGAStatus: {
    BAG: { key: 'common.enum.BGAStatus.BAG' },
    FINISH: { key: 'common.enum.BGAStatus.FINISH' }
  },
  // 保证金类型
  MarginType: {
    CROSS_MARGIN: { key: 'common.enum.MarginType.CROSS_MARGIN' },
    ISOLATED_MARGIN: { key: 'common.enum.MarginType.ISOLATED_MARGIN' }
  },
  // 客户管理-交易账号-结余-表格-类型
  CustomerBalanceRecordType: {
    DEPOSIT: { key: 'common.enum.BalanceType.DEPOSIT' },
    DEPOSIT_SIMULATE: { key: 'common.enum.BalanceType.DEPOSIT_SIMULATE' },
    WITHDRAWAL: { key: 'common.enum.BalanceType.WITHDRAWAL' },
    MARGIN: { key: 'common.enum.BalanceType.MARGIN' },
    PROFIT: { key: 'common.enum.BalanceType.PROFIT' },
    GIFT: { key: 'common.enum.BalanceType.GIFT' },
    BALANCE: { key: 'common.enum.BalanceType.BALANCE' },
    TRANSFER: { key: 'common.enum.BalanceType.TRANSFER' },
    ZERO: { key: 'common.enum.BalanceType.ZERO' },
    FOLLOW_PROFIT: { key: 'common.enum.BalanceType.FOLLOW_PROFIT' },
    HANDLING_FEES: { key: 'common.enum.BalanceType.HANDLING_FEES' },
    INTEREST_FEES: { key: 'common.enum.BalanceType.INTEREST_FEES' },
    BACK: { key: 'mt.tixiantuihui' }
  }
}

// 业务枚举
export const getEnum = () => {
  const intl = getIntl()

  //  ============= 业务枚举值 ================
  // 使用text形式命名，方便表格 valueEnum 消费
  const Enum = {
    // 启用、禁用状态
    Status: {
      DISABLED: { text: intl.formatMessage({ id: 'common.jinyong' }) },
      ENABLE: { text: intl.formatMessage({ id: 'common.qiyong' }) }
    },
    // 认证状态
    ApproveStatus: {
      TODO: { text: intl.formatMessage({ id: 'mt.daishenhe' }), color: yellow['560'] },
      CANCEL: { text: intl.formatMessage({ id: 'mt.quxiao' }), color: gray['900'] },
      Disallow: { text: intl.formatMessage({ id: 'mt.shenheshibai' }), color: red['600'] },
      SUCCESS: { text: intl.formatMessage({ id: 'mt.yirenzheng' }), color: gray['900'] }
    },
    // 证件类型
    IdentificationType: {
      ID_CARD: { text: intl.formatMessage({ id: 'mt.shenfenzheng' }) },
      PASSPORT: { text: intl.formatMessage({ id: 'mt.huzhao' }) }
    },
    // 银行卡类型
    BankCardType: {
      DEBIT_CARD: { text: intl.formatMessage({ id: 'mt.chuxuka' }) },
      CREDIT_CARD: { text: intl.formatMessage({ id: 'mt.xingyongka' }) }
    },
    // 交易方向类型：只有两种 买、卖
    TradeBuySell: {
      BUY: { text: intl.formatMessage({ id: 'mt.mairu' }) },
      SELL: { text: intl.formatMessage({ id: 'mt.maichu' }) }
    },
    // 订单类型
    OrderType: {
      MARKET_ORDER: { text: intl.formatMessage({ id: 'mt.shijia' }), value: 10 },
      STOP_LOSS_ORDER: { text: intl.formatMessage({ id: 'mt.zhisundan' }), value: 20 },
      TAKE_PROFIT_ORDER: { text: intl.formatMessage({ id: 'mt.zhiyingdan' }), value: 30 },
      LIMIT_BUY_ORDER: { text: intl.formatMessage({ id: 'mt.xianjiamairudan' }), value: 40 },
      LIMIT_SELL_ORDER: { text: intl.formatMessage({ id: 'mt.xianjiamaichudan' }), value: 50 },
      STOP_LOSS_LIMIT_BUY_ORDER: { text: intl.formatMessage({ id: 'mt.zhiyunxianjiamairudan' }), value: 60 },
      STOP_LOSS_LIMIT_SELL_ORDER: { text: intl.formatMessage({ id: 'mt.zhiyunxianjiamaichudan' }), value: 70 },
      STOP_LOSS_MARKET_BUY_ORDER: { text: intl.formatMessage({ id: 'mt.zhiyunshijiamairudan' }), value: 80 },
      STOP_LOSS_MARKET_SELL_ORDER: { text: intl.formatMessage({ id: 'mt.zhiyunshijiamaichudan' }), value: 90 }
    },
    // 订单状态
    OrderStatus: {
      CANCEL: { text: intl.formatMessage({ id: 'mt.yicexiao' }) },
      ENTRUST: { text: intl.formatMessage({ id: 'mt.weituozhong' }) },
      FAIL: { text: intl.formatMessage({ id: 'mt.shibai' }) },
      FINISH: { text: intl.formatMessage({ id: 'mt.yichengjiao' }) }
    },
    // 订单成交方向
    OrderInOut: {
      IN: { text: intl.formatMessage({ id: 'mt.jiancang' }) },
      OUT: { text: intl.formatMessage({ id: 'mt.pingcang' }) }
    },
    // 持仓单状态
    BGAStatus: {
      BAG: { text: intl.formatMessage({ id: 'mt.chicangzhong' }) },
      FINISH: { text: intl.formatMessage({ id: 'mt.yiwancheng' }) }
    },
    // 保证金类型
    MarginType: {
      CROSS_MARGIN: { text: intl.formatMessage({ id: 'mt.quancang' }) },
      ISOLATED_MARGIN: { text: intl.formatMessage({ id: 'mt.zhucang' }) }
    },
    // 客户管理-交易账号-结余-表格-类型
    CustomerBalanceRecordType: {
      DEPOSIT: { text: intl.formatMessage({ id: 'common.chongzhi' }) },
      DEPOSIT_SIMULATE: { text: intl.formatMessage({ id: 'common.monichongzhi' }) },
      WITHDRAWAL: { text: intl.formatMessage({ id: 'mt.tixian' }) },
      MARGIN: { text: intl.formatMessage({ id: 'mt.baozhengjin' }) },
      PROFIT: { text: intl.formatMessage({ id: 'mt.yingkui' }) },
      // GIFT: { text: intl.formatMessage({ id: 'mt.zengjin' }) },
      BALANCE: { text: intl.formatMessage({ id: 'mt.jieyu' }) },
      TRANSFER: { text: intl.formatMessage({ id: 'common.zhuanzhang' }) },
      // ZERO: { text: intl.formatMessage({ id: 'mt.guiling' }) },
      // FOLLOW_PROFIT: { text: intl.formatMessage({ id: 'common.gendanfenrun' }) },
      HANDLING_FEES: { text: intl.formatMessage({ id: 'mt.shouxufei' }) },
      INTEREST_FEES: { text: intl.formatMessage({ id: 'mt.kucunfei' }) },
      FEE: { text: intl.formatMessage({ id: 'mt.shouxufei' }) },
      ACTIVITY: { text: intl.formatMessage({ id: 'mt.shouchonghuodong' }) }
      // BACK: { text: intl.formatMessage({ id: 'mt.tixiantuihui' }) }
    },
    // 可用预付款
    UsableAdvanceCharge: {
      NOT_PROFIT_LOSS: { text: intl.formatMessage({ id: 'mt.bujisuanweishixiandyinglikuyun' }) },
      PROFIT_LOSS: { text: intl.formatMessage({ id: 'mt.jisuanweishixiandyinglikuyun' }) }
    }, // 出金订单状态
    PaymentWithdrawalOrderStatus: {
      SUCCESS: { text: intl.formatMessage({ id: 'mt.shenhetongguo' }) },
      RECEIPT: { text: intl.formatMessage({ id: 'mt.yidaozhang' }) },
      WAIT: { text: intl.formatMessage({ id: 'mt.zhuanzhangzhong' }) },
      REJECT: { text: intl.formatMessage({ id: 'mt.jujue' }) },
      FAIL: { text: intl.formatMessage({ id: 'mt.shibai' }) }
    }
  }
  //  ============= 业务枚举值 ================
  // // 使用text形式命名，方便表格 valueEnum 消费
  // const Enum = Object.keys(Enums).reduce((acc, key) => {
  //   acc[key] = Object.keys(Enums[key]).reduce((innerAcc, innerKey) => {
  //     innerAcc[innerKey] = {
  //       ...Enums[key][innerKey],
  //       text: Enums[key][innerKey].key ? intl.formatMessage({ id: Enums[key][innerKey].key }) : undefined
  //     }
  //     return innerAcc
  //   }, {})
  //   return acc
  // }, {})

  //  ============= 枚举对象转options数组选项 ================
  const enumToOptions = (enumKey: keyof typeof Enum, valueKey?: string) => {
    const options: Array<{ value: any; label: string }> = []
    const enumObj = Enum[enumKey] as any

    Object.keys(enumObj).forEach((key) => {
      options.push({
        value: valueKey ? enumObj[key][valueKey] : key,
        label: enumObj[key].text
      })
    })

    return options
  }

  type RetType = {
    Enum: Record<keyof typeof Enum, { [key: string]: { text: string; color?: string } }>
    enumToOptions: (enumKey: keyof typeof Enum, valueKey?: string) => Array<{ value: any; label: string }>
  }

  const ret: RetType = {
    Enum,
    enumToOptions
  }

  return ret
}
