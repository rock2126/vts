import { bindMessageApi } from '@/utils/message'
import { bindNotificationApi } from '@/utils/tradeNotification'
import { message, notification } from 'antd'
import type { NotificationInstance } from 'antd/es/notification/interface'
import { createContext, useContext, useEffect } from 'react'

interface IProps {
  children: JSX.Element
}

type ProviderType = {
  api: NotificationInstance
}

const Context = createContext<ProviderType>({} as ProviderType)

export const NotificationProvider = ({ children }: IProps) => {
  const [notificationApi, notificationContextHolder] = notification.useNotification({
    placement: 'bottomRight',
    bottom: 28,
    maxCount: 3,
    stack: { threshold: 3 }
  })
  const [messageApi, messageContextHolder] = message.useMessage({
    top: 82,
    maxCount: 3
  })

  useEffect(() => {
    bindNotificationApi(notificationApi)
    bindMessageApi(messageApi)
    return () => {
      bindNotificationApi(null)
      bindMessageApi(null)
    }
  }, [notificationApi, messageApi])

  return (
    <Context.Provider value={{ api: notificationApi }}>
      <>
        {children}
        {notificationContextHolder}
        {messageContextHolder}
      </>
    </Context.Provider>
  )
}

export const useNotification = () => useContext(Context)
