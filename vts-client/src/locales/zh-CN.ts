import common from './zh-CN/common'
import deposit from './zh-CN/deposit'
import economicCalendar from './zh-CN/economicCalendar'
import menu from './zh-CN/menu'
import mt from './zh-CN/mt'
import pwa from './zh-CN/pwa'
import webapp from './zh-CN/webapp.json'

export default {
  // app和h5公用的翻译文件
  ...webapp,
  ...menu,
  ...pwa,
  ...common,
  ...mt,
  ...deposit,
  ...economicCalendar
}
