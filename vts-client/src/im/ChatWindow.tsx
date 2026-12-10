import React, { useState, useEffect } from 'react'
import { getLocale } from '@umijs/max'
import { STORAGE_GET_TOKEN, STORAGE_GET_USER_INFO } from '@/utils/storage'
import { Support } from '../../../packages/im/Support'
import { widgetLabels } from '../../../packages/im/copy'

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
  const [mounted, setMounted] = useState(false)
  useEffect(() => {
    const show = () => {
      setMounted(true)
      setOpen(true)
    }
    const hide = () => {
      setOpen(false)
      setMounted(false)
    }
    const esc = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setOpen(false)
    }
    window.addEventListener('im.open', show)
    window.addEventListener('im.logout', hide)
    window.addEventListener('keydown', esc)
    return () => {
      window.removeEventListener('im.open', show)
      window.removeEventListener('im.logout', hide)
      window.removeEventListener('keydown', esc)
    }
  }, [])
  if (!mounted) return null
  const w = widgetLabels(getLocale())
  return (
    <div className="im-floating-root" style={{ display: open ? 'flex' : 'none' }}>
      <div className="im-floating-card" role="dialog" aria-modal="false" aria-label={w.assistantTitle}>
        <ChatWindow onClose={() => setOpen(false)} />
      </div>
      <button type="button" className="im-fab" title={w.minimize} aria-label={w.minimize} onClick={() => setOpen(false)}>
        <svg
          viewBox="0 0 24 24"
          width="24"
          height="24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.4"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="m6 9 6 6 6-6" />
        </svg>
      </button>
    </div>
  )
}
