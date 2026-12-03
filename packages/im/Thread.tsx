import React, { useEffect, useRef, useState } from '@/im/runtime'
import { accessDenied, api, requestId, type Scope, type Session, type Thread, type Message } from './client'
import { labels, statusLabel, eventLabel } from './copy'
import './im.css'

export function ThreadPane({
  initial,
  scope,
  locale,
  identity,
  onChange,
  questions = [],
  deskId,
  supervisor = false
}: {
  initial: Session
  scope: Scope
  locale: string
  identity: string
  onChange: (s: Session) => void
  questions?: string[]
  deskId?: string
  supervisor?: boolean
}) {
  const t = labels(locale)
  const [session, setSession] = useState(initial)
  const [messages, setMessages] = useState<Message[]>([])
  const [denied, setDenied] = useState(false)
  const [seen, setSeen] = useState(0)
  const [draft, setDraft] = useState('')
  const [target, setTarget] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [refresh, setRefresh] = useState(0)
  const pending = useRef<{ body: string; id: string }>()
  const cursor = useRef(0)
  const end = useRef<HTMLDivElement>(null)
  const notify = useRef(onChange)
  notify.current = onChange
  const prefix = 'sessions/' + initial.id
  const isDesk = scope === 'desk',
    ownDesk = session.agent === deskId
  const writable = session.state !== 'CLOSED' && (!isDesk || (session.state === 'HUMAN' && ownDesk))
  useEffect(() => {
    let cancelled = false,
      running = false,
      timer: ReturnType<typeof setTimeout>
    let failures = 0
    async function sync() {
      if (cancelled || running) return
      clearTimeout(timer)
      if (document.visibilityState === 'hidden') return
      running = true
      try {
        let data: Thread
        do {
          data = await api<Thread>(scope, prefix + '?after=' + cursor.current)
          if (cancelled) return
          setDenied(false)
          if (data.messages.length) {
            cursor.current = data.messages[data.messages.length - 1].seq
            const batch = data.messages
            setMessages((old) => old.concat(batch))
          }
          setSession(data.session)
          setSeen(Number(data.otherReadSeq))
          notify.current(data.session)
        } while (data.messages.length === 100)
        if (document.visibilityState === 'visible' && Number(data.readSeq) < cursor.current)
          await api(scope, prefix + '/read', 'PUT', { seq: cursor.current })
        failures = 0
      } catch (e) {
        if (cancelled) return
        failures = Math.min(failures + 1, 4)
        if (accessDenied(e)) {
          setDenied(true)
          setMessages([])
          setDraft('')
          pending.current = undefined
          cursor.current = 0
        }
        setError(String((e as Error).message))
      } finally {
        running = false
        if (!cancelled && document.visibilityState === 'visible') timer = setTimeout(sync, 2500 * 2 ** failures + Math.random() * 300)
      }
    }
    sync()
    window.addEventListener('im.updated', sync)
    window.addEventListener('online', sync)
    document.addEventListener('visibilitychange', sync)
    return () => {
      cancelled = true
      clearTimeout(timer)
      window.removeEventListener('im.updated', sync)
      window.removeEventListener('online', sync)
      document.removeEventListener('visibilitychange', sync)
    }
  }, [prefix, scope, refresh])
  useEffect(() => {
    end.current?.scrollIntoView({ block: 'nearest' })
  }, [messages.length])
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
      setRefresh((n) => n + 1)
    }
  }
  function send(body = draft) {
    if (!body.trim()) return
    void run(async () => {
      if (pending.current?.body !== body) pending.current = { id: requestId(), body }
      await api(scope, prefix + '/messages', 'POST', { clientId: pending.current!.id, body })
      pending.current = undefined
      setDraft('')
    })
  }
  function action(name: string) {
    void run(async () => {
      const s = await api<Session>(scope, prefix + '/actions', 'POST', { action: name, version: session.version, target })
      setSession(s)
      notify.current(s)
    })
  }
  if (denied)
    return (
      <div role="alert" className="im-error">
        {error} <button onClick={() => setRefresh((n) => n + 1)}>{t.retry}</button>
      </div>
    )
  const chinese = locale.startsWith('zh')
  const lastHandoff = messages
    .filter((m) => m.kind === 'SYSTEM' && ['USER_REQUEST', 'NO_KNOWLEDGE', 'AI_UNAVAILABLE', 'AI_BUSY', 'AI_DISABLED'].includes(m.body))
    .slice(-1)[0]
  const recap = lastHandoff
    ? messages.filter((m) => Number(m.seq) < Number(lastHandoff.seq) && (m.kind === 'USER' || m.kind === 'AI')).slice(-3)
    : []

  return (
    <section className="im-thread">
      <header className="im-bar">
        <strong>{statusLabel(session.state, t)}</strong>
        {session.agent && session.state === 'HUMAN' && <small>{session.agent.slice(2)}</small>}
        {!isDesk && session.state === 'AI' && (
          <button disabled={busy} onClick={() => action('handoff')}>
            {t.human}
          </button>
        )}
        {!isDesk && session.kind === 'SUPPORT' && session.state !== 'CLOSED' && (
          <button disabled={busy} onClick={() => action('close')}>
            {t.end}
          </button>
        )}
        {isDesk && (session.state === 'WAITING' || (supervisor && session.state === 'AI')) && (
          <button disabled={busy} onClick={() => action('claim')}>
            {chinese ? '接单' : 'Claim'}
          </button>
        )}
      </header>
      {isDesk && session.state === 'HUMAN' && (ownDesk || supervisor) && (
        <div className="im-tools">
          <button disabled={busy} onClick={() => action('queue')}>
            {chinese ? '重新排队' : 'Requeue'}
          </button>
          <button disabled={busy} onClick={() => action('ai')}>
            {chinese ? '转回 AI' : 'Resume AI'}
          </button>
          <input value={target} onChange={(e) => setTarget(e.target.value)} placeholder={chinese ? '坐席用户 ID' : 'Agent user ID'} />
          <button disabled={busy || !target.trim()} onClick={() => action('transfer')}>
            {chinese ? '转交' : 'Transfer'}
          </button>
          <button disabled={busy} onClick={() => action('close')}>
            {t.end}
          </button>
        </div>
      )}
      {isDesk && recap.length > 0 && (
        <details className="im-recap">
          <summary>{chinese ? '转人工前的对话' : 'Before handoff'}</summary>
          {recap.map((m) => (
            <p key={m.seq}>
              <strong>{m.kind === 'AI' ? t.AI : chinese ? '用户' : 'User'}</strong> · {m.body.slice(0, 180)}
            </p>
          ))}
        </details>
      )}
      <div className="im-log" role="log" aria-live="polite">
        {!messages.length && <p>{t.empty}</p>}
        {messages.map((m) =>
          m.kind === 'SYSTEM' ? (
            <p className="im-event" key={m.seq}>
              {eventLabel(m.body, t)}
            </p>
          ) : (
            <article className={m.author === identity ? 'im-mine' : ''} key={m.seq}>
              <small>
                {m.author === identity
                  ? t.me
                  : m.kind === 'AI'
                  ? t.AI
                  : m.kind === 'AGENT'
                  ? t.HUMAN
                  : m.author.startsWith('g:')
                  ? t.guest
                  : m.author.slice(2)}{' '}
                · {new Date(Number(m.createdAt)).toLocaleTimeString(locale, { hour: '2-digit', minute: '2-digit' })}
              </small>
              <div>{m.body}</div>
              {m.author === identity && <small>{seen >= Number(m.seq) ? t.read : t.saved}</small>}
            </article>
          )
        )}
        <div ref={end} />
      </div>
      {error && (
        <div role="alert" className="im-error">
          {t.error} {error}{' '}
          <button
            onClick={() => {
              setError('')
              setRefresh((n) => n + 1)
            }}
          >
            {t.retry}
          </button>
        </div>
      )}
      {!messages.length && session.state === 'AI' && (
        <div className="im-tools">
          {questions.map((q) => (
            <button disabled={busy} key={q} onClick={() => send(q)}>
              {q}
            </button>
          ))}
        </div>
      )}
      {writable && (
        <form
          className="im-compose"
          onSubmit={(e) => {
            e.preventDefault()
            send()
          }}
        >
          <textarea
            value={draft}
            disabled={busy}
            maxLength={4000}
            aria-label={t.input}
            placeholder={t.input}
            onChange={(e) => setDraft(e.target.value)}
          />
          <button disabled={busy || !draft.trim()}>{t.send}</button>
        </form>
      )}
      {session.kind === 'DIRECT' && (
        <div className="im-tools">
          {[true, false].map((blocked) => (
            <button
              key={String(blocked)}
              disabled={busy}
              onClick={() =>
                run(async () => {
                  await api('user', prefix + '/block', 'POST', { blocked })
                })
              }
            >
              {blocked ? t.block : t.unblock}
            </button>
          ))}
        </div>
      )}
    </section>
  )
}
