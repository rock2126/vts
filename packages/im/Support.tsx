import React, { useEffect, useState } from '@/im/runtime'
import { api, guestKey, visitor, type Session } from './client'
import { labels, statusLabel, widgetLabels } from './copy'
import { ThreadPane } from './Thread'

type View = 'chat' | 'confirm-end' | 'rate-score' | 'rate-solved' | 'rate-thanks' | 'history'
type SolvedAnswer = 'yes' | 'no' | 'soon'

function RatingFace({ level, active }: { level: 1 | 2 | 3 | 4 | 5; active: boolean }) {
  const fill = active ? 'var(--color-brand-primary, #3253f6)' : '#d5dce2'
  const stroke = active ? '#1b222a' : '#2c3640'
  return (
    <svg viewBox="0 0 44 44" width="42" height="42" aria-hidden="true">
      <defs>
        <radialGradient id={`im-face-${level}-${active ? 'a' : 'i'}`} cx="38%" cy="32%" r="68%">
          <stop offset="0%" stopColor={active ? '#dcff8a' : '#f1f4f7'} />
          <stop offset="100%" stopColor={fill} />
        </radialGradient>
      </defs>
      <circle cx="22" cy="22" r="19" fill={`url(#im-face-${level}-${active ? 'a' : 'i'})`} />
      {level === 1 && (
        <>
          <path d="M12.5 16.5l5.5 2.5M31.5 16.5l-5.5 2.5" stroke={stroke} strokeWidth="2.1" strokeLinecap="round" />
          <circle cx="15.5" cy="20.5" r="1.8" fill={stroke} />
          <circle cx="28.5" cy="20.5" r="1.8" fill={stroke} />
          <path d="M15.5 30.5c2-3 11-3 13 0" fill="none" stroke={stroke} strokeWidth="2.2" strokeLinecap="round" />
        </>
      )}
      {level === 2 && (
        <>
          <circle cx="15.5" cy="19" r="2" fill={stroke} />
          <circle cx="28.5" cy="19" r="2" fill={stroke} />
          <path d="M15.5 30c2.2-2.6 10.8-2.6 13 0" fill="none" stroke={stroke} strokeWidth="2.2" strokeLinecap="round" />
        </>
      )}
      {level === 3 && (
        <>
          <ellipse cx="15.5" cy="18.5" rx="1.8" ry="2.6" fill={stroke} />
          <ellipse cx="28.5" cy="18.5" rx="1.8" ry="2.6" fill={stroke} />
          <line x1="15" y1="28.5" x2="29" y2="28.5" stroke={stroke} strokeWidth="2.2" strokeLinecap="round" />
        </>
      )}
      {level === 4 && (
        <>
          <ellipse cx="15.5" cy="18.5" rx="1.8" ry="2.6" fill={stroke} />
          <ellipse cx="28.5" cy="18.5" rx="1.8" ry="2.6" fill={stroke} />
          <path d="M15.5 27.5c2.2 2.8 10.8 2.8 13 0" fill="none" stroke={stroke} strokeWidth="2.2" strokeLinecap="round" />
        </>
      )}
      {level === 5 && (
        <>
          <ellipse cx="15.5" cy="17.5" rx="1.9" ry="3.2" fill={stroke} />
          <ellipse cx="28.5" cy="17.5" rx="1.9" ry="3.2" fill={stroke} />
          <path d="M13.5 25.5c1.5 6.2 15.5 6.2 17 0Z" fill="#ffffff" stroke={stroke} strokeWidth="1.8" strokeLinejoin="round" />
        </>
      )}
    </svg>
  )
}

export function Support({ locale, scope, onClose }: { locale: string; scope: 'user' | 'guest'; onClose: () => void }) {
  const t = labels(locale)
  const w = widgetLabels(locale)
  const [active, setActive] = useState<Session>()
  const [identity, setIdentity] = useState('')
  const [history, setHistory] = useState<Session[]>([])
  const [view, setView] = useState<View>('chat')
  const [more, setMore] = useState(false)
  const [questions, setQuestions] = useState<string[]>([])
  const [error, setError] = useState('')
  const [code, setCode] = useState('')
  const [invite, setInvite] = useState('')
  const [busy, setBusy] = useState(false)
  const [attempt, setAttempt] = useState(0)
  const [rating, setRating] = useState<1 | 2 | 3 | 4 | 5 | 0>(0)
  const [solved, setSolved] = useState<SolvedAnswer | ''>('')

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

  function loadHistory(append = false) {
    void run(async () => {
      const last = append ? history[history.length - 1] : undefined
      const next = await api<Session[]>(scope, 'sessions' + (last ? '?before=' + last.updatedAt + '&cursor=' + last.id : ''))
      setHistory(append ? history.concat(next) : next)
      setMore(next.length === 50)
      setView('history')
    })
  }

  function startNewChat() {
    void run(async () => {
      if (active && active.kind === 'SUPPORT' && active.state !== 'CLOSED') {
        try {
          await api<Session>(scope, 'sessions/' + active.id + '/actions', 'POST', {
            action: 'close',
            version: active.version,
            target: ''
          })
        } catch {
          // If already closed concurrently, proceed to open a new session.
        }
      }
      const next = await api<Session>(scope, 'sessions', 'POST', { language: locale })
      setActive(next)
      setIdentity(next.customer)
      setRating(0)
      setSolved('')
      setView('chat')
    })
  }

  function confirmEndChat() {
    if (!active) {
      setView('chat')
      return
    }
    void run(async () => {
      const closed = await api<Session>(scope, 'sessions/' + active.id + '/actions', 'POST', {
        action: 'close',
        version: active.version,
        target: ''
      })
      setActive(closed)
      setView('chat')
      onClose()
    })
  }

  function submitRating(answer: SolvedAnswer) {
    setSolved(answer)
    try {
      if (active?.id) {
        localStorage.setItem(
          'vts.im.rating.' + active.id,
          JSON.stringify({ score: rating, solved: answer, at: Date.now() })
        )
      }
    } catch {
      // Ignore storage errors in private browsing mode.
    }
    setView('rate-thanks')
  }

  function handleHeaderClose() {
    if (view !== 'chat') {
      setView('chat')
      return
    }
    if (active && active.kind === 'SUPPORT' && active.state !== 'CLOSED') {
      setView('confirm-end')
      return
    }
    onClose()
  }

  return (
    <section className="im-shell" aria-label={t.title}>
      {view === 'chat' && (
        <header className="im-title">
          <h2>{t.title}</h2>
          <div className="im-title-actions">
            <button type="button" className="im-icon-btn" title={t.history} aria-label={t.history} onClick={() => loadHistory()}>
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                <circle cx="12" cy="12" r="9" />
                <path d="M12 7v5l3 2" />
              </svg>
            </button>
            <button
              type="button"
              className="im-icon-btn"
              title={w.rateChat}
              aria-label={w.rateChat}
              onClick={() => {
                setRating(0)
                setSolved('')
                setView('rate-score')
              }}
            >
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                <path d="M7 10v11" />
                <path d="M15 5.88 14 10h5.83a2 2 0 0 1 1.92 2.56l-2.33 8A2 2 0 0 1 17.5 22H4a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2h2.76a2 2 0 0 0 1.79-1.11L12 2a3.13 3.13 0 0 1 3 3.88Z" />
              </svg>
            </button>
            <button type="button" className="im-icon-btn" title={w.endChatTitle} aria-label={w.endChatTitle} onClick={handleHeaderClose}>
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round">
                <path d="M18 6 6 18M6 6l12 12" />
              </svg>
            </button>
          </div>
        </header>
      )}

      {view === 'confirm-end' && (
        <header className="im-title im-title-center">
          <h2>{w.endChatTitle}</h2>
        </header>
      )}

      {(view === 'rate-score' || view === 'rate-solved' || view === 'rate-thanks') && (
        <header className="im-title im-title-center">
          {view !== 'rate-thanks' && (
            <button
              type="button"
              className="im-icon-btn im-back-btn"
              aria-label={t.back}
              onClick={() => setView(view === 'rate-solved' ? 'rate-score' : 'chat')}
            >
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M19 12H5M12 19l-7-7 7-7" />
              </svg>
            </button>
          )}
          <h2>{w.rateTitle}</h2>
        </header>
      )}

      {view === 'history' && (
        <header className="im-title im-title-center">
          <button type="button" className="im-icon-btn im-back-btn" aria-label={t.back} onClick={() => setView('chat')}>
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M19 12H5M12 19l-7-7 7-7" />
            </svg>
          </button>
          <h2>{t.history}</h2>
        </header>
      )}

      {error && (
        <div role="alert" className="im-error">
          {t.error} {error}{' '}
          <button
            type="button"
            onClick={() => {
              setError('')
              setAttempt((n) => n + 1)
            }}
          >
            {t.retry}
          </button>
        </div>
      )}

      {view === 'confirm-end' && (
        <div className="im-panel-center">
          <div className="im-circle-icon im-circle-muted" aria-hidden="true">
            <svg viewBox="0 0 48 48" width="48" height="48" fill="none">
              <circle cx="24" cy="24" r="21" stroke="#6c7d8c" strokeWidth="3.2" />
              <path d="M17 17l14 14M31 17 17 31" stroke="#6c7d8c" strokeWidth="3.4" strokeLinecap="round" />
            </svg>
          </div>
          <h3>{w.endChatPrompt}</h3>
          <p className="im-panel-desc">{w.endChatDesc}</p>
          <div className="im-panel-actions">
            <button type="button" className="im-btn-secondary" disabled={busy} onClick={() => setView('chat')}>
              {w.continueChat}
            </button>
            <button type="button" className="im-btn-primary" disabled={busy} onClick={confirmEndChat}>
              {w.endChatTitle}
            </button>
          </div>
        </div>
      )}

      {view === 'rate-score' && (
        <div className="im-panel-center">
          <p className="im-rate-prompt">{w.ratePrompt}</p>
          <div className="im-rate-faces" role="radiogroup" aria-label={w.ratePrompt}>
            {([1, 2, 3, 4, 5] as const).map((level) => (
              <button
                key={level}
                type="button"
                role="radio"
                aria-checked={rating === level}
                aria-label={`${level}/5`}
                className={rating === level ? 'im-face-btn active' : 'im-face-btn'}
                onClick={() => setRating(level)}
              >
                <RatingFace level={level} active={rating === level} />
              </button>
            ))}
          </div>
          <button
            type="button"
            className={rating ? 'im-btn-primary im-rate-next' : 'im-btn-outline im-rate-next'}
            disabled={!rating}
            onClick={() => setView('rate-solved')}
          >
            {w.nextPage}
          </button>
        </div>
      )}

      {view === 'rate-solved' && (
        <div className="im-panel-solved">
          <p className="im-solved-title">{w.solvedPrompt}</p>
          <div className="im-radio-list" role="radiogroup" aria-label={w.solvedPrompt}>
            {(
              [
                ['yes', w.solvedYes],
                ['no', w.solvedNo],
                ['soon', w.solvedSoon]
              ] as const
            ).map(([value, text]) => (
              <button
                key={value}
                type="button"
                role="radio"
                aria-checked={solved === value}
                className={solved === value ? 'im-radio-row active' : 'im-radio-row'}
                onClick={() => submitRating(value)}
              >
                <span className="im-radio-dot" aria-hidden="true" />
                <span>{text}</span>
              </button>
            ))}
          </div>
        </div>
      )}

      {view === 'rate-thanks' && (
        <div className="im-panel-center">
          <div className="im-circle-icon im-circle-success" aria-hidden="true">
            <svg viewBox="0 0 48 48" width="48" height="48" fill="none">
              <circle cx="24" cy="24" r="21" stroke="#22c55e" strokeWidth="3.2" />
              <path d="M15.5 24.5 21 30l12-12" stroke="#22c55e" strokeWidth="3.4" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
          </div>
          <h3>{w.thanksTitle}</h3>
          <p className="im-panel-desc">{w.thanksDesc}</p>
          <div className="im-panel-actions">
            <button type="button" className="im-btn-secondary" disabled={busy} onClick={() => setView('chat')}>
              {w.returnChat}
            </button>
            <button type="button" className="im-btn-primary" disabled={busy} onClick={startNewChat}>
              {w.startNewChat}
            </button>
          </div>
        </div>
      )}

      {view === 'history' && (
        <div className="im-history">
          <button type="button" className="im-btn-primary im-history-new" disabled={busy} onClick={startNewChat}>
            {w.startNewChat}
          </button>
          {history.map((s) => (
            <button
              type="button"
              className="im-row"
              key={s.id}
              onClick={() => {
                setActive(s)
                setView('chat')
              }}
            >
              <span>
                {statusLabel(s.state, t)} {s.kind === 'DIRECT' && (s.customer === identity ? s.peer : s.customer)?.slice(2)}
              </span>
              <small>{new Date(Number(s.updatedAt)).toLocaleString(locale)}</small>
            </button>
          ))}
          {more && (
            <button type="button" className="im-btn-secondary" onClick={() => loadHistory(true)}>
              {t.more}
            </button>
          )}
          {scope === 'user' && (
            <fieldset>
              <legend>{t.contacts}</legend>
              <button type="button" disabled={busy} onClick={() => run(async () => setInvite(await api<string>('user', 'invites', 'POST')))}>
                {t.invite}
              </button>
              {invite && <input aria-label={t.code} readOnly value={invite} onFocus={(e) => e.target.select()} />}
              <form
                onSubmit={(e) => {
                  e.preventDefault()
                  void run(async () => {
                    setActive(await api<Session>('user', 'contacts', 'POST', { code: code.trim(), language: locale }))
                    setCode('')
                    setView('chat')
                  })
                }}
              >
                <input aria-label={t.code} placeholder={t.code} value={code} onChange={(e) => setCode(e.target.value)} />
                <button type="submit" disabled={busy || !code.trim()}>
                  {t.accept}
                </button>
              </form>
              {sessionStorage.getItem(guestKey) && (
                <button
                  type="button"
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
      )}

      {view === 'chat' &&
        (active ? (
          <ThreadPane
            key={active.id}
            initial={active}
            scope={scope}
            identity={identity}
            locale={locale}
            questions={questions}
            onChange={(updated) => setActive(updated)}
            onStartNew={startNewChat}
          />
        ) : (
          <div className="im-loading" role="status">
            …
          </div>
        ))}
    </section>
  )
}
