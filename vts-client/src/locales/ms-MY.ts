import common from './ms-MY/common'
import deposit from './ms-MY/deposit'
import economicCalendar from './en-US/economicCalendar'
import menu from './ms-MY/menu'
import mt from './ms-MY/mt'
import pwa from './ms-MY/pwa'
import webapp from './ms-MY/webapp.json'

export default { ...webapp, ...menu, ...pwa, ...common, ...mt, ...deposit, ...economicCalendar }
