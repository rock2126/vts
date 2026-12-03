import { currentToken, request } from '@/im/runtime'

export type Session = {
  id: string
  kind: string
  customer: string
  peer: string | null
  state: string
  agent: string | null
  version: number
  seq: number
  language: string
  reason: string | null
  updatedAt: number
}
export type Attachment = { name: string; mediaType: string; size: number }
export const attachmentLimit = 5 * 1024 * 1024
export type Message = { seq: number; author: string; kind: string; body: string; createdAt: number; attachment?: Attachment | null }
export type Thread = { session: Session; messages: Message[]; readSeq: number; otherReadSeq: number }
export type Scope = 'guest' | 'user' | 'desk'
export const guestKey = 'vts.im.guest.v1'

export async function api<T>(scope: Scope, path: string, method = 'GET', data?: unknown): Promise<T> {
  const guest = sessionStorage.getItem(guestKey)
  const res = await request('/api/im-manager/' + scope + '/' + path, {
    method,
    data,
    needToken: scope !== 'guest',
    skipErrorHandler: true,
    headers: {
      'Content-Type': data instanceof FormData ? 'multipart/form-data' : 'application/json',
      ...(guest && (scope === 'guest' || path === 'claim-guest') ? { 'X-Im-Guest': guest } : {})
    }
  })
  if (!res?.success) {
    const message = res?.msg || res?.errorInfo?.msg || res?.message || 'NETWORK_ERROR'
    throw Object.assign(new Error(message), { status: Number(res?.errorInfo?.code ?? res?.code) })
  }
  return res.data as T
}

let issuing: Promise<void> | undefined
export async function visitor() {
  if (sessionStorage.getItem(guestKey)) return
  if (!issuing)
    issuing = api<string>('guest', 'token', 'POST')
      .then((value) => {
        sessionStorage.setItem(guestKey, value)
      })
      .finally(() => {
        issuing = undefined
      })
  await issuing
}

export function requestId() {
  return Array.from(crypto.getRandomValues(new Uint8Array(16)), (byte) => byte.toString(16).padStart(2, '0')).join('')
}

export function accessDenied(error: unknown) {
  return [401, 403, 404].includes(Number((error as { status?: number })?.status))
}

export async function fetchAttachment(scope: Scope, path: string, signal?: AbortSignal) {
  const headers = new Headers({ 'Blade-Requested-With': 'BladeHttpRequest' })
  if (scope === 'guest') headers.set('X-Im-Guest', sessionStorage.getItem(guestKey) || '')
  else headers.set('Blade-Auth', 'Bearer ' + (await currentToken()))
  const response = await fetch('/api/im-manager/' + scope + '/' + path, { headers, signal, cache: 'no-store' })
  if (!response.ok) throw new Error('HTTP ' + response.status)
  return response.blob()
}
