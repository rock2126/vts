import React, { useEffect, useState } from '@/im/runtime'
import { api, guestKey, visitor, type Session } from './client'
import { labels, statusLabel } from './copy'
import { ThreadPane } from './Thread'

export function Support({ locale, scope, onClose }: { locale: string; scope: 'user' | 'guest'; onClose: () => void }) {
  const t = labels(locale)
  const [active, setActive] = useState<Session>()
  const [identity, setIdentity] = useState('')
  const [history, setHistory] = useState<Session[]>([])
  const [list, setList] = useState(false)
  const [more, setMore] = useState(false)
  const [questions, setQuestions] = useState<string[]>([])
  const [error, setError] = useState('')
  const [code, setCode] = useState('')
  const [invite, setInvite] = useState('')
  const [busy, setBusy] = useState(false)
  const [attempt, setAttempt] = useState(0)
  useEffect(() => {
    let live = true
    async function start() {
      if (scope === 'guest') await visitor()
      let s: Session
      try {
        s = await api<Session>(scope, 'sessions', 'POST', { language: locale })
      } catch (e) {
        if (scope !== 'guest' || (e as Error).message !== 'GUEST_EXPIRED') throw e
        sessionStorage.removeItem(guestKey)
        await visitor()
        s = await api<Session>('guest', 'sessions', 'POST', { language: locale })
      }
      if (!live) return
      setActive(s)
      setIdentity(s.customer)
      const q = await api<string[]>(scope, 'questions?language=' + encodeURIComponent(s.language || locale))
      if (live) setQuestions(q)
    }
    start().catch((e) => {
      if (live) setError(e.message)
    })
    return () => {
      live = false
    }
  }, [scope, locale, attempt])
  async function run(fn: () => Promise<void>) {
    if (busy) return
    setBusy(true)
    setError('')
    try {
      await fn()
    } catch (e) {
      setError((e as Error).message)
    } finally {
      setBusy(false)
    }
  }
  function load(append = false) {
    void run(async () => {
      const last = append ? history[history.length - 1] : undefined
      const next = await api<Session[]>(scope, 'sessions' + (last ? '?before=' + last.updatedAt + '&cursor=' + last.id : ''))
      setHistory(append ? history.concat(next) : next)
      setMore(next.length === 50)
      setList(true)
    })
  }
  return (
    <section className="im-shell" aria-label={t.title}>
      <header className="im-title">
        <h2>{t.title}</h2>
        <button onClick={() => load()}>{t.history}</button>
        <button onClick={onClose} aria-label={t.close}>
          ×
        </button>
      </header>
      {error && (
        <div role="alert" className="im-error">
          {t.error} {error}{' '}
          <button
            onClick={() => {
              setError('')
              setAttempt((n) => n + 1)
            }}
          >
            {t.retry}
          </button>
        </div>
      )}
      {list ? (
        <div className="im-history">
          <button
            disabled={busy}
            onClick={() =>
              run(async () => {
                setActive(await api<Session>(scope, 'sessions', 'POST', { language: locale }))
                setList(false)
              })
            }
          >
            {t.new}
          </button>
          {history.map((s) => (
            <button
              className="im-row"
              key={s.id}
              onClick={() => {
                setActive(s)
                setList(false)
              }}
            >
              {statusLabel(s.state, t)} {s.kind === 'DIRECT' && (s.customer === identity ? s.peer : s.customer)?.slice(2)}{' '}
              <small>{new Date(Number(s.updatedAt)).toLocaleString(locale)}</small>
            </button>
          ))}
          {more && <button onClick={() => load(true)}>{t.more}</button>}
          {scope === 'user' && (
            <fieldset>
              <legend>{t.contacts}</legend>
              <button disabled={busy} onClick={() => run(async () => setInvite(await api<string>('user', 'invites', 'POST')))}>
                {t.invite}
              </button>
              {invite && <input aria-label={t.code} readOnly value={invite} onFocus={(e) => e.target.select()} />}
              <form
                onSubmit={(e) => {
                  e.preventDefault()
                  void run(async () => {
                    setActive(await api<Session>('user', 'contacts', 'POST', { code: code.trim(), language: locale }))
                    setCode('')
                    setList(false)
                  })
                }}
              >
                <input aria-label={t.code} placeholder={t.code} value={code} onChange={(e) => setCode(e.target.value)} />
                <button disabled={busy || !code.trim()}>{t.accept}</button>
              </form>
              {sessionStorage.getItem(guestKey) && (
                <button
                  disabled={busy}
                  onClick={() =>
                    run(async () => {
                      await api('user', 'claim-guest', 'POST')
                      sessionStorage.removeItem(guestKey)
                      setHistory(await api<Session[]>('user', 'sessions'))
                    })
                  }
                >
                  {t.link}
                </button>
              )}
            </fieldset>
          )}
        </div>
      ) : active ? (
        <ThreadPane
          key={active.id}
          initial={active}
          scope={scope}
          identity={identity}
          locale={locale}
          questions={questions}
          onChange={() => {}}
        />
      ) : (
        <p role="status">…</p>
      )}
    </section>
  )
}
