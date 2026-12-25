import { CheckCircleFilled, CloseCircleFilled, InfoCircleFilled, LoadingOutlined, WarningFilled } from '@ant-design/icons'
import { message as antdMessage } from 'antd'
import { Toast } from 'antd-mobile'
import type { MessageInstance } from 'antd/es/message/interface'
import type { ArgsProps } from 'antd/lib/message'
import React from 'react'
import { isPCByWidth } from '.'

export type FeedbackType = 'info' | 'success' | 'warning' | 'error' | 'loading'

let boundMessageApi: MessageInstance | null = null

export const bindMessageApi = (api: MessageInstance | null) => {
  boundMessageApi = api
}

const getPcMessageApi = () => boundMessageApi || antdMessage

const getMobileIcon = (type: FeedbackType) => {
  const iconStyle: React.CSSProperties = { fontSize: 16, flexShrink: 0 }
  switch (type) {
    case 'success':
      return React.createElement(CheckCircleFilled, { style: { ...iconStyle, color: 'var(--color-green, #29BE95)' } })
    case 'warning':
      return React.createElement(WarningFilled, { style: { ...iconStyle, color: 'var(--color-brand-primary, #D4AF37)' } })
    case 'error':
      return React.createElement(CloseCircleFilled, { style: { ...iconStyle, color: 'var(--color-red, #F95050)' } })
    case 'loading':
      return React.createElement(LoadingOutlined, { spin: true, style: { ...iconStyle, color: 'var(--color-brand-primary, #D4AF37)' } })
    default:
      return React.createElement(InfoCircleFilled, { style: { ...iconStyle, color: 'var(--color-text-secondary, #6A7073)' } })
  }
}

const getPcIcon = (type: FeedbackType) => {
  const className = `vts-toast__icon vts-toast__icon--${type}`
  switch (type) {
    case 'success':
      return React.createElement(CheckCircleFilled, { className })
    case 'warning':
      return React.createElement(WarningFilled, { className })
    case 'error':
      return React.createElement(CloseCircleFilled, { className })
    case 'loading':
      return React.createElement(LoadingOutlined, { spin: true, className })
    default:
      return React.createElement(InfoCircleFilled, { className })
  }
}

const getDefaultDuration = (type: FeedbackType) => {
  if (type === 'loading') return 0
  if (type === 'error') return 3.6
  if (type === 'warning') return 3
  return 2.4
}

/**
 * 封装消息提示，兼容 PC 端主题卡片 Toast 与移动端 Toast
 */
export const showMessage = (config: ArgsProps) => {
  const type = (config.type as FeedbackType) || 'info'
  const api = getPcMessageApi()
  return api.open({
    ...config,
    type,
    icon: config.icon ?? getPcIcon(type),
    className: ['vts-toast', `vts-toast--${type}`, config.className].filter(Boolean).join(' ')
  })
}

const show = (type: FeedbackType, content: React.ReactNode, duration?: number, key?: string) => {
  if (!content) return
  const resolvedDuration = duration ?? getDefaultDuration(type)

  if (isPCByWidth()) {
    return showMessage({
      key,
      type,
      content,
      duration: resolvedDuration
    })
  }

  return Toast.show({
    position: type === 'loading' ? 'center' : 'top',
    duration: type === 'loading' ? 0 : resolvedDuration * 1000,
    maskClassName: `vts-mobile-toast vts-mobile-toast--${type}`,
    content: React.createElement(
      'div',
      { className: 'vts-mobile-toast__inner' },
      getMobileIcon(type),
      React.createElement('span', { className: 'vts-mobile-toast__text' }, content)
    )
  })
}

export const message = {
  info: (content: React.ReactNode, duration?: number, key?: string) => show('info', content, duration, key),
  success: (content: React.ReactNode, duration?: number, key?: string) => show('success', content, duration, key),
  warning: (content: React.ReactNode, duration?: number, key?: string) => show('warning', content, duration, key),
  error: (content: React.ReactNode, duration?: number, key?: string) => show('error', content, duration, key),
  loading: (content: React.ReactNode, duration?: number, key?: string) => show('loading', content, duration, key),
  destroy: (key?: string) => {
    if (isPCByWidth()) {
      getPcMessageApi().destroy(key)
    } else {
      Toast.clear()
    }
  }
}
