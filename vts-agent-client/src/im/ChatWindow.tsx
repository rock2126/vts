import React, { useState, useEffect } from 'react'
import { getLocale } from '@umijs/max'
import { STORAGE_GET_TOKEN, STORAGE_GET_USER_INFO } from '@/utils/storage'
import ReconnectingWebSocket from 'reconnecting-websocket'
import { getEnv } from '@/env'
import { Support } from '../../../packages/im/Support'

function account() {
  if (!STORAGE_GET_TOKEN()) return ''
  const user = STORAGE_GET_USER_INFO()
  return String(user?.tenant_id || '') + '/' + String(user?.user_id || '')
}
export function ChatWindow({ onClose }: { onClose: () => void }) {
  const [key, setKey] = useState(account)
  useEffect(() => {
    const update = () => setKey(account())
    const timer = setInterval(update, 500)
    window.addEventListener('storage', update)
    window.addEventListener('im.logout', onClose)
    return () => {
      clearInterval(timer)
      window.removeEventListener('storage', update)
      window.removeEventListener('im.logout', onClose)
    }
  }, [onClose])
  useEffect(() => {
    const url = getEnv().ws,
      token = STORAGE_GET_TOKEN()
    if (!key || !url || !token) return
    const socket = new ReconnectingWebSocket(url, ['WebSocket', token], { maxEnqueuedMessages: 0 })
    const update = () => {
      window.dispatchEvent(new Event('im.updated'))
    }
    socket.addEventListener('open', update)
    socket.addEventListener('message', (event) => {
      try {
        const frame = JSON.parse(event.data)
        if (frame.header?.msgId === 'p2p' && frame.body?.extData?.event === 'im.updated') update()
      } catch {
        /* Unrelated WebSocket frames can be ignored. */
      }
    })
    const heartbeat = setInterval(() => {
      if (socket.readyState !== WebSocket.OPEN) return
      const info = STORAGE_GET_USER_INFO()
      socket.send(
        JSON.stringify({
          header: { tenantId: info?.tenant_id, userId: info?.user_id, msgId: 'heartbeat', flowId: String(Date.now()) },
          body: {}
        })
      )
    }, 20000)
    return () => {
      clearInterval(heartbeat)
      socket.close()
    }
  }, [key])
  return <Support key={key} locale={getLocale()} scope={key ? 'user' : 'guest'} onClose={onClose} />
}
export function SupportOverlay() {
  const [open, setOpen] = useState(false)
  useEffect(() => {
    const show = () => setOpen(true)
    const esc = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setOpen(false)
    }
    window.addEventListener('im.open', show)
    window.addEventListener('keydown', esc)
    return () => {
      window.removeEventListener('im.open', show)
      window.removeEventListener('keydown', esc)
    }
  }, [])
  return open ? (
    <div
      className="im-overlay"
      role="dialog"
      aria-modal="true"
      onClick={(e) => {
        if (e.target === e.currentTarget) setOpen(false)
      }}
    >
      <ChatWindow onClose={() => setOpen(false)} />
    </div>
  ) : null
}
