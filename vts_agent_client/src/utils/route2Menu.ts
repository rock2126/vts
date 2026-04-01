// utils/routeToMenu.ts
import type { MenuDataItem } from '@ant-design/pro-layout'

// 假设你的路由类型是这样 (根据实际项目调整)
interface RouteItem {
  path?: string
  name?: string
  icon?: string
  routes?: RouteItem[]
  hideInMenu?: boolean
  [key: string]: any // 其他自定义字段
}

/**
 * 递归将 umi 路由配置转成 SiderMenu 可用的 menuData
 */
export function routeToMenuData(routes: RouteItem[] = []): MenuDataItem[] {
  return routes
    .filter((route) => {
      // 在这里可以自定义过滤逻辑，比如 hideInMenu 就不渲染
      // 同时要保证有 name 才会显示在菜单
      return !route.hideInMenu && route.name
    })
    .map((route) => {
      const { path, name, icon, routes: childRoutes } = route
      const menuItem: MenuDataItem = {
        path: path || '/',
        name,
        icon // 如果有 icon 配置，可以在这里直接放字符串，也可以后续再做映射
      }

      if (childRoutes && childRoutes.length > 0) {
        menuItem.children = routeToMenuData(childRoutes)
      }
      return menuItem
    })
}
