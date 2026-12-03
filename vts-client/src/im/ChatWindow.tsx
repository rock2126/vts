import React, { useState, useEffect } from 'react'
import { getLocale } from '@umijs/max'
import { STORAGE_GET_TOKEN, STORAGE_GET_USER_INFO } from '@/utils/storage'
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
