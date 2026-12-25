import * as Sentry from '@sentry/react'
import { getLocale } from '@umijs/max'
import React from 'react'

import { STORAGE_GET_TOKEN, STORAGE_GET_USER_INFO } from './storage'

const SENSITIVE_KEY_PATTERN =
  /(authorization|cookie|blade-auth|token|password|passwd|secret|signature|api[-_]?key|credential|id[-_]?card|passport|bank[-_]?card|card[-_]?no|cvv|ssn|otp|totp)/i

const REDACTED = '[Filtered]'

const IGNORE_ERRORS: (string | RegExp)[] = [
  'ResizeObserver loop limit exceeded',
  'ResizeObserver loop completed with undelivered notifications.',
  'Non-Error promise rejection captured',
  'Script error.',
  /^AbortError\b/i,
  /^Network Error\b/i,
  /^Load failed\b/i,
  /^ChunkLoadError\b/i
]

function sanitizeValue(value: unknown, depth = 0): unknown {
  if (depth > 4 || value === null || value === undefined) return value
  if (Array.isArray(value)) {
    return value.map((item) => sanitizeValue(item, depth + 1))
  }
  if (typeof value === 'object') {
    const out: Record<string, unknown> = {}
    for (const [k, v] of Object.entries(value as Record<string, unknown>)) {
      out[k] = SENSITIVE_KEY_PATTERN.test(k) ? REDACTED : sanitizeValue(v, depth + 1)
    }
    return out
  }
  return value
}

function sanitizeQueryString(query: unknown): unknown {
  if (typeof query === 'string') {
    return query.replace(/([^=&?#]+)=([^&#]*)/g, (match, key) =>
      SENSITIVE_KEY_PATTERN.test(decodeURIComponent(key)) ? `${key}=${REDACTED}` : match
    )
  }
  return sanitizeValue(query)
}

function sanitizeEvent(event: Sentry.ErrorEvent): Sentry.ErrorEvent {
  if (event.request) {
    if (event.request.headers) {
      event.request.headers = sanitizeValue(event.request.headers) as Record<string, string>
    }
    if (event.request.query_string) {
      event.request.query_string = sanitizeQueryString(event.request.query_string) as any
    }
    if (event.request.data) {
      event.request.data = sanitizeValue(event.request.data)
    }
  }
  if (event.extra) {
    event.extra = sanitizeValue(event.extra) as Record<string, unknown>
  }
  if (event.breadcrumbs) {
    event.breadcrumbs = event.breadcrumbs.map((crumb) => ({
      ...crumb,
      data: crumb.data ? (sanitizeValue(crumb.data) as Record<string, unknown>) : crumb.data
    }))
  }
  return event
}

function parseSampleRate(raw: string | undefined, fallback: number): number {
  if (raw === undefined || raw === null || raw === '') return fallback
  const num = Number(raw)
  if (!Number.isFinite(num) || num < 0 || num > 1) return fallback
  return num
}

let initialized = false

export const initSentry = () => {
  if (initialized) return
  const dsn = process.env.SENTRY_DSN
  const environment = process.env.SENTRY_ENVIRONMENT || (process.env.NODE_ENV === 'production' ? 'production' : 'development')
  if (!dsn || (process.env.NODE_ENV === 'development' && environment !== 'local-debug')) {
    return
  }

  const release = process.env.SENTRY_RELEASE || process.env.COMMITHASH || undefined
  const tracesSampleRate = parseSampleRate(process.env.SENTRY_TRACES_SAMPLE_RATE, process.env.NODE_ENV === 'production' ? 0.1 : 0)

  Sentry.init({
    dsn,
    environment,
    release,
    sendDefaultPii: false,
    tracesSampleRate,
    // Session Replay is intentionally disabled by default for financial/KYC privacy.
    integrations: [Sentry.browserTracingIntegration()],
    ignoreErrors: IGNORE_ERRORS,
    beforeSend: (event) => sanitizeEvent(event)
  })

  if (process.env.COMMITHASH) {
    Sentry.setTag('commithash', process.env.COMMITHASH)
  }
  if (process.env.BRANCH) {
    Sentry.setTag('branch', process.env.BRANCH)
  }
  if (process.env.LASTCOMMITDATETIME) {
    Sentry.setTag('lastCommitDatetime', process.env.LASTCOMMITDATETIME)
  }
  initialized = true
}

// Only attach minimal non-PII troubleshooting context before capturing an error.
export const beforeCaptureSetUserInfo = (scope?: Sentry.Scope) => {
  const token = STORAGE_GET_TOKEN()
  const currentUser = STORAGE_GET_USER_INFO() as Record<string, any> | null

  const apply = (key: string, value: string | undefined) => {
    if (!value) return
    if (scope) {
      scope.setTag(key, value)
    } else {
      Sentry.setTag(key, value)
    }
  }

  apply('commithash', process.env.COMMITHASH)
  apply('branch', process.env.BRANCH)
  apply('pageLocale', getLocale())

  if (token && currentUser) {
    const rawUserId = currentUser?.user_id ?? currentUser?.userInfo?.id ?? currentUser?.id
    const tenantId = currentUser?.tenant_id ?? currentUser?.tenantId ?? currentUser?.userInfo?.tenantId
    if (rawUserId !== undefined && rawUserId !== null && rawUserId !== '') {
      const userId = String(rawUserId)
      if (scope) {
        scope.setUser({ id: userId })
      } else {
        Sentry.setUser({ id: userId })
      }
      apply('userId', userId)
    }
    if (tenantId !== undefined && tenantId !== null && tenantId !== '') {
      apply('tenantId', String(tenantId))
    }
  }
}

export const renderSentryFallback = ({ resetError }: { error: unknown; resetError: () => void }) =>
  React.createElement(
    'div',
    {
      style: {
        minHeight: '60vh',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        gap: 12,
        padding: 24,
        textAlign: 'center'
      }
    },
    React.createElement('h2', { style: { margin: 0, fontSize: 18, fontWeight: 600 } }, 'Something went wrong'),
    React.createElement(
      'p',
      { style: { margin: 0, color: '#666', fontSize: 14 } },
      'An unexpected display error occurred. Please retry or refresh the page.'
    ),
    React.createElement(
      'div',
      { style: { display: 'flex', gap: 12, marginTop: 8 } },
      React.createElement(
        'button',
        {
          type: 'button',
          onClick: resetError,
          style: {
            padding: '6px 16px',
            borderRadius: 6,
            border: '1px solid #d9d9d9',
            background: '#fff',
            cursor: 'pointer'
          }
        },
        'Retry'
      ),
      React.createElement(
        'button',
        {
          type: 'button',
          onClick: () => window.location.reload(),
          style: {
            padding: '6px 16px',
            borderRadius: 6,
            border: 'none',
            background: '#1677ff',
            color: '#fff',
            cursor: 'pointer'
          }
        },
        'Refresh'
      )
    )
  )

export { Sentry }
