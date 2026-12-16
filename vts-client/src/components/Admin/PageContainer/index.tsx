import { PageContainerProps } from '@ant-design/pro-components'
import { history, useIntl, useModel, useSelectedRoutes } from '@umijs/max'
import { TabBarExtraContent } from 'rc-tabs/lib/interface'
import { useEffect, useState } from 'react'

import { SUPPORTED_LANGUAGES } from '@/constants/enum'
import { useEnv } from '@/context/envProvider'
import { cn } from '@/utils/cn'
import { push } from '@/utils/navigator'

import Tabs, { ITabItem } from '../Tabs'

interface IProps {
  children: React.ReactNode
  contentStyle?: React.CSSProperties
  style?: React.CSSProperties
  /**页面背景颜色 */
  pageBgColorMode?: 'white' | 'gray'
  /**是否固定头部区域 */
  fixedHeader?: boolean
  /**自定义渲染头部区域 */
  renderHeader?: () => React.ReactNode
  /**返回按钮标题 */
  backTitle?: React.ReactNode
  /**左右间距使用百分百，不固定宽度 */
  fluidWidth?: boolean
  backUrl?: string
  backStyle?: React.CSSProperties
  tabList?: ITabItem[]
  tabActiveKey?: string
  /** 持久化 tab 當前值 */
  tabPersistence?: boolean
  tabBarExtraContent?: TabBarExtraContent
  onChangeTab?: (activeKey: string, activeLabel: string) => void
  headerWrapperStyle?: React.CSSProperties
}
export default function PageContainer({
  children,
  contentStyle,
  pageBgColorMode,
  fixedHeader = true,
  renderHeader,
  backTitle,
  fluidWidth,
  backUrl,
  backStyle,
  style = {},
  tabList = [],
  tabActiveKey,
  tabPersistence,
  tabBarExtraContent,
  onChangeTab,
  headerWrapperStyle
}: IProps & PageContainerProps) {
  const intl = useIntl()
  const { setPageBgColor } = useModel('global')
  const { isMobileOrIpad, isMobile } = useEnv()
  const routes = useSelectedRoutes()
  const [tabKey, setTabKey] = useState(tabList[0]?.key || '')

  const onSetTabKey = (tabKey: string) => {
    setTabKey(tabKey)

    if (tabPersistence) {
      // 配置到路由錨點中
      // push(`${backPath}#${tabKey}`)
      const { pathname, search } = history.location
      history.push(`${pathname}${search}#${tabKey}`)
    }
  }

  const lastRoute = routes
    .at(-1)
    ?.pathname?.split('/')
    .filter((v) => v)
    .filter((item) => !SUPPORTED_LANGUAGES.includes(item))

  const backPath = lastRoute
    ?.filter((v) => v)
    ?.slice(0, -1)
    .join('/')

  useEffect(() => {
    setPageBgColor(pageBgColorMode === 'white' ? 'var(--bg-primary)' : 'var(--bg-base-gray)')
  }, [pageBgColorMode])

  useEffect(() => {
    if (tabActiveKey) {
      setTabKey(tabActiveKey)
    }
  }, [tabActiveKey])

  const headerStyle: React.CSSProperties = {
    ...(tabList.length
      ? {
          height: 108,
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'flex-end'
        }
      : {}),
    ...headerWrapperStyle
  }

  return (
    <div className="vts-account-page" style={{ ...style }}>
      {/* 头部区域 */}
      {renderHeader && (
        <div
          style={{
            overflow: 'hidden',
            background: 'var(--bg-primary)',
            height: 70,
            borderBottom: '1px solid var(--divider-line-color)',
            ...headerStyle
            // paddingInline: '9.5%'
          }}
          className={cn('vts-account-page__header flex items-center justify-center', {
            'sticky top-[66px] z-[99]': fixedHeader
          })}
        >
          <div className={cn('xl:w-1300 w-1120 mx-4', !fluidWidth ? 'm-auto' : '')}>
            <div className="flex flex-col items-start">
              {renderHeader?.()}
              <Tabs
                tabList={tabList}
                activeKey={tabKey}
                tabBarGutter={57}
                tabBarStyle={{ paddingLeft: 0 }}
                onChangeTab={(activeKey, activeLabel) => {
                  onSetTabKey(activeKey)
                  onChangeTab?.(activeKey, activeLabel)
                }}
                tabBarExtraContent={tabBarExtraContent}
                marginBottom={0}
                // indicator={{ size: 64 }}
              />
            </div>
          </div>
        </div>
      )}

      {/* 返回按钮 */}
      {backTitle && backPath && (
        <div
          className={cn('pt-4 md:pt-7 pb-2 md:pb-0 flex items-center px-5 md:px-6 justify-center sticky top-[66px] z-10')}
          style={{ background: pageBgColorMode === 'white' ? 'var(--bg-primary)' : 'var(--bg-base-gray)', ...backStyle }}
        >
          <div className="flex items-center relative -left-2 xl:w-1300 w-1120 mx-0 md:mx-4">
            <button
              type="button"
              aria-label={intl.formatMessage({ id: 'common.back' })}
              className="w-9 h-9 rounded-full border-0 bg-transparent hover:bg-[#f1f5f9] dark:hover:bg-[#262c33] text-[#111827] dark:text-[#f8fafc] flex items-center justify-center cursor-pointer transition-colors shrink-0"
              onClick={() => {
                push(backUrl || `/${backPath}`)
              }}
            >
              <svg
                width="20"
                height="20"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
              >
                <path d="m15 18-6-6 6-6" />
              </svg>
            </button>
            <div className="text-[22px] font-bold ml-1 md:ml-2.5 w-full text-[#111827] dark:text-[#f8fafc]">{backTitle}</div>
          </div>
        </div>
      )}

      {/* 内容区域 */}
      <div style={contentStyle} className={cn('vts-account-page__content py-7 flex items-center justify-center', 'px-6')}>
        <div className="vts-account-page__content-inner w-1120 xl:w-1300 ">{children}</div>
      </div>
    </div>
  )
}
