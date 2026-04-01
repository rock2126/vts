import { Outlet, useIntl, useLocation, useModel, useSearchParams } from '@umijs/max'
import { observer } from 'mobx-react'

import { useEnv } from '@/context/envProvider'
import { getEnv } from '@/env'
import TabBottomBar from '@/pages/webapp/components/TabBottomBar'
import { checkPageShowTime } from '@/utils/business'
import { message } from '@/utils/message'
import mitt from '@/utils/mitt'
import { STORAGE_SET_TOKEN, STORAGE_SET_USER_INFO } from '@/utils/storage'
import { useNetwork } from 'ahooks'
import { useEffect, useMemo } from 'react'
import { Helmet } from 'react-helmet'
import VConsole from 'vconsole'
import AddPwaAppModal from '../components/AddPwaAppModal'
import { isMainTabbar } from '../utils/navigator'

/**
 * webapp页面的布局-布局总入口
 * @returns
 */
function WebAppLayout() {
  const { isRNWebview } = useEnv()
  const { pathname } = useLocation()
  const { fetchUserInfo } = useModel('user')
  const networkState = useNetwork()
  const intl = useIntl()
  const isOnline = networkState.online
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token')
  const user_id = searchParams.get('user_id')

  if (process.env.NODE_ENV === 'development' || getEnv()?.DEBUG) {
    // https://github.com/Tencent/vConsole
    const vConsole = new VConsole()
  }

  const isMainTab = isMainTabbar(pathname)

  useEffect(() => {
    checkPageShowTime()

    if (!isOnline) {
      // @ts-ignore
      if (isRNWebview) return

      // 网络断开
      message.info(intl.formatMessage({ id: 'mt.duankailianjie' }))
    }
  }, [isOnline])

  function handleTouchStart(event: TouchEvent) {
    if (event.touches.length > 1) {
      event.preventDefault() // 禁止双指缩放
    }
    // if (event.target.tagName === 'IMG') {
    //   event.preventDefault()
    // }
  }

  function handleGestureStart(event: TouchEvent) {
    event.preventDefault() // 禁止双指放大手势
  }

  useEffect(() => {
    document.body.addEventListener('touchstart', handleTouchStart, { passive: false })
    document.body.addEventListener('gesturestart', handleGestureStart as EventListener)

    window.addEventListener('load', function () {
      // 在移动端 Safari 中，通过滚动来触发地址栏隐藏
      setTimeout(function () {
        window.scrollTo(0, 1) // 滚动一点让地址栏消失
      }, 0)
    })

    return () => {
      document.body.removeEventListener('touchstart', handleTouchStart)
      document.body.removeEventListener('gesturestart', handleGestureStart as EventListener)
    }
  }, [])

  // 全局设置token
  useEffect(() => {
    if (token && user_id) {
      STORAGE_SET_TOKEN(token)
      STORAGE_SET_USER_INFO({ user_id })

      // RN端设置token成功，触发一个事件
      mitt.emit('tokenChange', token)

      setTimeout(() => {
        // 获取用户信息
        fetchUserInfo()
      }, 100)
    }
  }, [token])

  const renderContent = useMemo(() => {
    return (
      <>
        <Outlet />
        <AddPwaAppModal />
        <Helmet>
          <meta
            name="viewport"
            content="width=device-width, initial-scale=1.0, minimum-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover"
          />
          <meta name="apple-mobile-web-app-capable" content="yes" />
          {/* QQ强制全屏 */}
          <meta name="fullscreen" content="yes" />
          {/* UC强制全屏 */}
          <meta name="x5-fullscreen" content="true" />
          {/* IE/Edge浏览器 */}
          {/* <meta name="msapplication-square70x70logo" content="img/icons/book-72.png" />
          <meta name="msapplication-square150x150logo" content="img/icons/book-144.png" />
          <meta name="msapplication-square310x310logo" content="img/icons/book-256.png" /> */}
          {/* ios适配 */}
          {/* <link rel="apple-touch-icon" href="/custom_icon.png" /> */}
          {/* 不同分辨率的适配： */}
          {/* <link rel="apple-touch-icon" href="touch-icon-iphone.png" />
          <link rel="apple-touch-icon" sizes="152x152" href="touch-icon-ipad.png" />
          <link rel="apple-touch-icon" sizes="180x180" href="touch-icon-iphone-retina.png" />
          <link rel="apple-touch-icon" sizes="167x167" href="touch-icon-ipad-retina.png" /> */}
          {/* apple-touch-startup-image：启动画面 */}
          {/* <link rel="apple-touch-startup-image" href="/launch.png" /> */}
        </Helmet>
      </>
    )
  }, [])

  const renderTabbar = useMemo(() => {
    return isMainTab && <TabBottomBar />
  }, [isMainTab])

  return (
    <>
      <div className="relative">{renderContent}</div>
      {renderTabbar}
    </>
  )
}
export default observer(WebAppLayout)
