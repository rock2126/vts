import React from 'react'
import { history } from '@umijs/max'
import { ChatWindow } from '@/im/ChatWindow'
import { goHome } from '@/utils/navigator'

export default function SupportPage() {
  const close = () => {
    if (window.history.length > 1) history.back()
    else goHome()
  }
  return (
    <div className="im-page">
      <ChatWindow onClose={close} />
    </div>
  )
}
