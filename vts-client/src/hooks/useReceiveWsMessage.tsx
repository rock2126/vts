import { MessagePopupInfo } from '@/mobx/ws.types'
import MessageStore from '@/pages/webapp/pages/UserCenter/Message/MessageStore'
import { isPCByWidth } from '@/utils'
import mitt from '@/utils/mitt'
import { getPathname } from '@/utils/navigator'
import { notifyWsOrderMessage } from '@/utils/tradeNotification'
import { useCallback, useEffect } from 'react'

// 监听ws消息
export default function useReceiveWsMessage() {
  const handleWsMessagePopup = useCallback((info: any) => {
    const messagePopupInfo = info as MessagePopupInfo
    if (!messagePopupInfo?.title) return

    // 刷新消息未读数量（即使当前订单已在 REST 返回时弹出过提示，未读数仍需同步）
    MessageStore.getUnreadMessageCount()

    if (isPCByWidth()) {
      if (location.pathname.indexOf('/trade') === -1) return
      notifyWsOrderMessage(messagePopupInfo)
      return
    }

    // 移动端仅在这些入口页面提示消息
    const paths = ['/app/quote', '/app/trade', '/app/position', '/app/quote/kline', '/app/user-center']
    const pathname = getPathname(location.pathname)
    if (!paths.includes(pathname)) return

    notifyWsOrderMessage(messagePopupInfo)
  }, [])

  useEffect(() => {
    mitt.on('ws-message-popup', handleWsMessagePopup)
    return () => {
      mitt.off('ws-message-popup', handleWsMessagePopup)
    }
  }, [handleWsMessagePopup])
}
