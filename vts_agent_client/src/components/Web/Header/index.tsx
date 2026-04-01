import { Link, useAppData, useIntl, useLocation, useModel } from '@umijs/max'

import { useTheme } from '@/context/themeProvider'
import { gray } from '@/theme/theme.config'
import { cn } from '@/utils/cn'

import { useEnv } from '@/context/envProvider'
import { useLang } from '@/context/languageProvider'
import { replacePathnameLng } from '@/utils/navigator'
import Logo from '../../Admin/Header/Logo'
import { HeaderRightContent } from '../../Admin/HeaderRightContent'

export default function Header() {
  const { openTradeSidebar } = useModel('global')
  const { theme } = useTheme()
  const { isMobileOrIpad } = useEnv()
  const { isDark } = theme
  const logoProps = isDark
    ? {
        textColor: 'white',
        iconColor1: 'white',
        iconColor2: 'white'
      }
    : {}

  const intl = useIntl()
  const { lng } = useLang()

  function generateMenuItems(data: any[] = []): any[] {
    // 递归 routes，返回 antd <Menu> 所需的 items
    return data
      .filter((item) => !item.hideInMenu && item.name)
      .map((item) => {
        if (item.path.indexOf(':lng') > -1) {
          item.path = item.path?.replace(/:lng/, lng)
        } else {
          // 更新后替换当前路径
          item.path = replacePathnameLng(item.path, lng)
        }

        if (item.children) {
          return {
            label: <Link to={item.path}>{intl.formatMessage({ id: `menu.${item.name}` })}</Link>,
            key: item.path,
            layout: item?.layout,
            children: generateMenuItems(item.children)
          }
        }
        return {
          label: <Link to={item.path}>{intl.formatMessage({ id: `menu.${item.name}` })}</Link>,
          key: item.path,
          layout: item?.layout
        }
      })
  }

  // 通过 useAppData() 获取 umi 的路由配置信息
  const { routes } = useAppData()
  // 把路由转换成菜单数据
  const menuItems = generateMenuItems(Object.values(routes))

  const location = useLocation()
  const selectedKey = location.pathname

  const headerHeight = 99

  return (
    <>
      {/* <header className="h-[66px] z-[19] bg-transparent"></header> */}
      <header
        className={cn(
          `h-[${headerHeight}] fixed top-0 z-[100] w-full border-[rgba(5,5,5,0.06)] dark:border-[var(--divider-line-color)] bg-primary`
        )}
        style={{ background: isDark ? gray[675] : '#fff' }}
      >
        <div className={cn(`px-4 h-[${headerHeight}px] relative flex items-center`)}>
          <div className={cn('flex items-center', !openTradeSidebar ? 'w-[200px]' : 'w-[284px]')}>
            <div className="flex items-center">
              <a className="flex items-center m-h-[22px] h-full">
                <Logo {...logoProps} />
              </a>
            </div>
          </div>
          {/* {!isMobileOrIpad && (
            <Menu
              mode="horizontal"
              items={menuItems}
              // 如果你不想显示 logo，可以通过下面这些属性控制
              // 如果想完全移除，可使用 menuHeaderRender 或 headerTitleRender
              // 也可以传一个空函数进行覆盖
              style={{
                flex: 1,
                lineHeight: `${headerHeight}px`,
                height: `${headerHeight}px`
              }}
              selectedKeys={[selectedKey]}
            />
          )} */}
          <div className="flex items-center flex-1">
            <div className="h-full box-border flex-1">
              <div className="h-full">
                <div className="flex items-center justify-end h-full">
                  <HeaderRightContent theme={isDark ? 'white' : 'black'} isTrade />
                </div>
              </div>
            </div>
          </div>
        </div>
      </header>
    </>
  )
}
