import qs from 'qs'

import { getPathname, push } from '@/utils/navigator'

export const MAIN_PAGES = ['/home', '/customer', '/rebate', '/withdrawal']

/**
 *移动端跳转
 * @param path 要跳转的页面
 * @param query 页面参数
 */
export const navigateTo = (path: string, query?: any) => {
  const hasQuery = query && Object.keys(query).length > 0
  const { redirect, ...searchParams } = qs.parse(location.search, { ignoreQueryPrefix: true })

  // 如果存在redirect参数，则跳转到redirect参数指定的页面
  if (redirect) {
    push(`${redirect}?${qs.stringify(searchParams)}`)
    return
  }

  push(hasQuery ? `${path}?${qs.stringify(query)}` : path)
}

// 跳转首页
export const goHome = () => navigateTo('/app/quote')

// 是否是主页面
export const isMainTabbar = (pathname: string) => MAIN_PAGES.includes(getPathname(pathname))
