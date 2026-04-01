import { useIntl, useLocation } from '@umijs/max'
import { TabBar } from 'antd-mobile'
import { observer } from 'mobx-react'
import { FC, useEffect } from 'react'

import Iconfont from '@/components/Base/Iconfont'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { TabbarActiveKey } from '@/mobx/global'
import { cn } from '@/utils/cn'
import { getPathname, push } from '@/utils/navigator'

type IProps = {
  /**激活tabbar的key */
  activeKey?: TabbarActiveKey
}

/**H5 tabbar底部导航 */
const TabBottomBar: FC<IProps> = ({ activeKey }) => {
  const { global } = useStores()
  const { tabBarActiveKey, setTabBarActiveKey } = global
  const intl = useIntl()
  const { pathname } = useLocation()
  const { setMode, theme } = useTheme()
  const { isDark } = theme

  const renderTabIcon = (name: string, active: boolean) => {
    return <Iconfont name={name} width={28} height={28} color={active ? 'var(--color-text-primary)' : '#BFBFBF'} key={name} />
  }

  // // 通过 useAppData() 获取 umi 的路由配置信息
  // const { routes } = useAppData()
  // const tabs = Object.values(routes).filter((item) => item.parentId === 'ant-design-pro-layout') as any[]

  const tabs = [
    {
      path: '/home',
      name: 'home',
      icon: (
        <Iconfont
          name="kehu"
          width={28}
          height={28}
          color={tabBarActiveKey === '/home' ? 'var(--color-text-primary)' : '#BFBFBF'}
          key="home"
        />
      )
    },
    {
      path: '/customer',
      name: 'm.customer',
      icon: (
        <Iconfont
          name="kehu"
          width={28}
          height={28}
          color={tabBarActiveKey === '/customer' ? 'var(--color-text-primary)' : '#BFBFBF'}
          key="customer"
        />
      )
    },
    {
      path: '/rebate',
      name: 'm.rebate',
      icon: (
        <Iconfont
          name="kehu"
          width={28}
          height={28}
          color={tabBarActiveKey === '/rebate' ? 'var(--color-text-primary)' : '#BFBFBF'}
          key="rebate"
        />
      )
    },
    {
      path: '/withdrawal',
      name: 'm.withdrawal',
      icon: (
        <Iconfont
          name="kehu"
          width={28}
          height={28}
          color={tabBarActiveKey === '/withdrawal' ? 'var(--color-text-primary)' : '#BFBFBF'}
          key="withdrawal"
        />
      )
    }
  ]

  // useEffect(() => {
  //   if (activeKey) {
  //     setTabBarActiveKey(activeKey)
  //   }
  // }, [activeKey])

  // const UserCenterPaths = ['/account', '/record', '/setting']

  useEffect(() => {
    // // 如果在pc个人中心手动切换响应式，则激活个人中心Tabbar
    // if (UserCenterPaths.some((item) => pathname.indexOf(item) !== -1)) {
    //   setTabBarActiveKey('/app/user-center')
    // }

    // 激活Tabbar
    // if (isMainTabbar(pathname)) {
    setTabBarActiveKey(getPathname(pathname) as TabbarActiveKey)
    // }
  }, [pathname])

  const { search } = useStores()

  return (
    <div className="bottom-0 z-[3] bg-primary fixed w-full border-t border-[var(--tabs-border-color)]">
      <TabBar
        activeKey={tabBarActiveKey}
        safeArea
        onChange={(key) => {
          console.log(key)
          search.setSearchParams({})
          push(getPathname(key))
        }}
        className=" rounded-t-[18px] bg-[#e3e9f0] py-2"
      >
        {tabs.map((item) => (
          // <TabBar.Item key={item.path}>
          // <Link to={item.path} key={item.path}>
          <TabBar.Item
            key={item.path}
            title={
              <div
                className={cn('text-sm leading-[22px] text-center py-[10px] rounded-full w-[88px]', {
                  'bg-black': tabBarActiveKey === item.path,
                  'text-white': tabBarActiveKey === item.path,
                  'font-bold': tabBarActiveKey === item.path
                })}
              >
                {intl.formatMessage({ id: `menu.${item?.name}` })}
              </div>
            }
          />
          // {/* </Link> */}
          // </TabBar.Item>
        ))}
      </TabBar>
    </div>
  )
}

export default observer(TabBottomBar)
