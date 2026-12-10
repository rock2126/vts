import React, { useEffect, useRef, useState } from '@/im/runtime'
import { accessDenied, api, attachmentLimit, requestId, type Scope, type Session, type Thread, type Message } from './client'
import { attachmentLabels, labels, statusLabel, eventLabel, widgetLabels } from './copy'
import { VoicePreview, VoiceRecorder } from './VoiceRecorder'
import { AttachmentView } from './Attachment'
import './im.css'

function BotAvatar() {
  return (
    <span className="im-avatar" aria-hidden="true">
      <svg viewBox="0 0 40 40" width="36" height="36">
        <circle cx="20" cy="20" r="19" fill="#baf640" />
        <circle cx="20" cy="21" r="14.5" fill="#f3f5f7" />
        <rect x="10" y="13.5" width="20" height="12.5" rx="6.2" fill="#14191e" />
        <path d="M13.8 19.8c1-1.6 3-1.6 4 0" fill="none" stroke="#baf640" strokeWidth="1.9" strokeLinecap="round" />
        <path d="M22.2 19.8c1-1.6 3-1.6 4 0" fill="none" stroke="#baf640" strokeWidth="1.9" strokeLinecap="round" />
        <path d="M16.5 28.5c2 1.2 5 1.2 7 0" fill="none" stroke="#9aa7b2" strokeWidth="1.5" strokeLinecap="round" />
      </svg>
    </span>
  )
}

export function ThreadPane({
  initial,
  scope,
  locale,
  identity,
  onChange,
  onStartNew,
  questions = [],
  deskId,
  supervisor = false
}: {
  initial: Session
  scope: Scope
  locale: string
  identity: string
  onChange: (s: Session) => void
  onStartNew?: () => void
  questions?: string[]
  deskId?: string
  supervisor?: boolean
}) {
  const t = labels(locale)
  const w = widgetLabels(locale)
  const tools = attachmentLabels(locale)
  const [recording, setRecording] = useState(false)
  const [file, setFile] = useState<File>()
  const [emojiOpen, setEmojiOpen] = useState(false)
  const textarea = useRef<HTMLTextAreaElement>(null)
  const imagePicker = useRef<HTMLInputElement>(null)
  const filePicker = useRef<HTMLInputElement>(null)
  const [session, setSession] = useState(initial)
  const [messages, setMessages] = useState<Message[]>([])
  const [denied, setDenied] = useState(false)
  const [seen, setSeen] = useState(0)
  const [draft, setDraft] = useState('')
  const [target, setTarget] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [refresh, setRefresh] = useState(0)
  const pending = useRef<{ body: string; id: string; file?: File }>()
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
          setFile(undefined)
          setEmojiOpen(false)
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
  function selectFile(selected?: File) {
    if (!selected) return
    if (!selected.size || selected.size > attachmentLimit) {
      setError(selected.size ? tools.limit : tools.empty)
      return
    }
    setError('')
    setFile(selected)
    setEmojiOpen(false)
  }
  function insertEmoji(emoji: string) {
    const input = textarea.current
    if (!input) return
    const start = input.selectionStart
    const value = draft.slice(0, start) + emoji + draft.slice(input.selectionEnd)
    if (value.length > 4000) return
    setDraft(value)
    setEmojiOpen(false)
    requestAnimationFrame(() => {
      input.focus()
      input.setSelectionRange(start + emoji.length, start + emoji.length)
    })
  }
  function send(body = draft, attachment = file) {
    if (recording || (!body.trim() && !attachment)) return
    void run(async () => {
      if (!pending.current || pending.current.body !== body || pending.current.file !== attachment)
        pending.current = { id: requestId(), body, file: attachment }
      if (attachment) {
        const data = new FormData()
        data.append('clientId', pending.current.id)
        data.append('body', body)
        data.append('file', attachment)
        await api(scope, prefix + '/attachments', 'POST', data)
      } else await api(scope, prefix + '/messages', 'POST', { clientId: pending.current.id, body })
      setFile(undefined)
      setEmojiOpen(false)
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
    .filter(
      (m) =>
        m.kind === 'SYSTEM' &&
        ['ATTACHMENT_REVIEW', 'USER_REQUEST', 'NO_KNOWLEDGE', 'AI_UNAVAILABLE', 'AI_BUSY', 'AI_DISABLED'].includes(m.body)
    )
    .slice(-1)[0]
  const recap = lastHandoff
    ? messages.filter((m) => Number(m.seq) < Number(lastHandoff.seq) && (m.kind === 'USER' || m.kind === 'AI')).slice(-3)
    : []

  const startTimeMs = messages.length ? Number(messages[0].createdAt) : Number(session.updatedAt) || Date.now()
  const formatTime = (ms: number) => new Date(ms).toLocaleTimeString(locale, { hour: '2-digit', minute: '2-digit', hour12: false })
  const showWelcome = !isDesk && session.kind === 'SUPPORT'

  const automaticQueueReasons = new Set(['NO_KNOWLEDGE', 'AI_UNAVAILABLE', 'AI_DISABLED', 'AI_BUSY', 'ATTACHMENT_REVIEW'])
  const canClaim = session.state === 'WAITING' && Boolean(session.reason && !automaticQueueReasons.has(session.reason))

  return (
    <section className="im-thread">
      {isDesk ? (
        <header className="im-bar">
          <strong>{statusLabel(session.state, t)}</strong>
          {session.agent && session.state === 'HUMAN' && <small>{session.agent.slice(2)}</small>}
          {canClaim && (
            <button disabled={busy} onClick={() => action('claim')}>
              {chinese ? '接单' : 'Claim'}
            </button>
          )}
        </header>
      ) : (
        session.state !== 'CLOSED' && (
          <header className="im-bar im-bar-compact">
            <span className="im-status-dot" data-state={session.state} />
            <strong>{statusLabel(session.state, t)}</strong>
            {session.state === 'AI' && (
              <button type="button" className="im-pill-btn" disabled={busy} onClick={() => action('handoff')}>
                {t.human}
              </button>
            )}
          </header>
        )
      )}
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
              <strong>{m.kind === 'AI' ? t.AI : chinese ? '用户' : 'User'}</strong> · {(m.body || m.attachment?.name || '').slice(0, 180)}
            </p>
          ))}
        </details>
      )}
      <div className="im-log" role="log" aria-live="polite">
        {!isDesk && (
          <div className="im-chat-divider">
            <span>
              {w.startedAt}
              {formatTime(startTimeMs)}
            </span>
          </div>
        )}
        {showWelcome && (
          <div className="im-msg-row">
            <BotAvatar />
            <article>
              <div>{w.welcome}</div>
              <small>
                {w.botName} · {formatTime(startTimeMs)}
              </small>
            </article>
          </div>
        )}
        {isDesk && !messages.length && <p>{t.empty}</p>}
        {messages.map((m) => {
          if (m.kind === 'SYSTEM') {
            return (
              <p className="im-event" key={m.seq}>
                {eventLabel(m.body, t)}
              </p>
            )
          }
          const mine = m.author === identity
          const sender = mine
            ? t.me
            : m.kind === 'AI'
            ? isDesk
              ? t.AI
              : w.botName
            : m.kind === 'AGENT'
            ? t.HUMAN
            : m.author.startsWith('g:')
            ? t.guest
            : m.author.slice(2)
          const msgTime = formatTime(Number(m.createdAt))
          const bodyNode = (
            <article className={mine ? 'im-mine' : ''} key={m.seq}>
              {isDesk && (
                <small>
                  {sender} · {msgTime}
                </small>
              )}
              <div>
                {m.body}
                {/* Blade can serialize a missing attachment as an empty object. */}
                {typeof m.attachment?.mediaType === 'string' && m.attachment.mediaType.length > 0 && (
                  <AttachmentView
                    received={!mine}
                    scope={scope}
                    locale={locale}
                    path={prefix + '/attachments/' + m.seq}
                    file={m.attachment}
                  />
                )}
              </div>
              {!isDesk ? (
                <small className="im-meta">
                  {sender} · {msgTime}
                  {mine ? ` · ${seen >= Number(m.seq) ? t.read : t.saved}` : ''}
                </small>
              ) : (
                mine && <small>{seen >= Number(m.seq) ? t.read : t.saved}</small>
              )}
            </article>
          )
          if (!isDesk && !mine) {
            return (
              <div className="im-msg-row" key={m.seq}>
                <BotAvatar />
                {bodyNode}
              </div>
            )
          }
          return bodyNode
        })}
        {!messages.length && !file && session.state === 'AI' && questions.length > 0 && (
          <div className="im-quick-questions">
            {questions.map((q) => (
              <button type="button" disabled={busy} key={q} onClick={() => send(q)}>
                {q}
              </button>
            ))}
          </div>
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
      {writable && (
        <form
          className="im-compose"
          onSubmit={(e) => {
            e.preventDefault()
            send()
          }}
        >
          <div className="im-attach-tools">
            <input
              hidden
              type="file"
              accept="image/*"
              ref={imagePicker}
              onChange={(e) => {
                selectFile(e.target.files?.[0])
                e.target.value = ''
              }}
            />
            <input
              hidden
              type="file"
              ref={filePicker}
              onChange={(e) => {
                selectFile(e.target.files?.[0])
                e.target.value = ''
              }}
            />
            <button type="button" disabled={busy || recording} onClick={() => imagePicker.current?.click()}>
              {tools.image}
            </button>
            <button type="button" disabled={busy || recording} onClick={() => filePicker.current?.click()}>
              {tools.file}
            </button>
            <button
              type="button"
              disabled={busy}
              aria-expanded={emojiOpen}
              onMouseDown={(e) => e.preventDefault()}
              onClick={() => setEmojiOpen(!emojiOpen)}
            >
              {tools.emoji}
            </button>
            <VoiceRecorder locale={locale} busy={busy} onActive={setRecording} onError={setError} onFile={selectFile} />
            <small>{tools.limit}</small>
          </div>
          {emojiOpen && (
            <div className="im-emoji" role="group" aria-label={tools.emoji}>
              {['😀', '😊', '😂', '🥰', '🤔', '😅', '😢', '🙋', '👍', '👎', '👌', '🙏', '👏', '🎉', '❤️', '✅'].map((emoji) => (
                <button key={emoji} type="button" onMouseDown={(e) => e.preventDefault()} onClick={() => insertEmoji(emoji)}>
                  {emoji}
                </button>
              ))}
            </div>
          )}
          {file && (
            <div className="im-selected">
              {file.type.startsWith('audio/') && <VoicePreview file={file} />}
              <span>
                {file.name} · {Math.ceil(file.size / 1024)} KB
              </span>
              <button type="button" disabled={busy} onClick={() => setFile(undefined)}>
                {tools.remove}
              </button>
            </div>
          )}
          <div className="im-input-row">
            <textarea
              ref={textarea}
              rows={2}
              value={draft}
              disabled={busy}
              maxLength={4000}
              aria-label={t.input}
              placeholder={t.input}
              onKeyDown={(e) => {
                if (e.key === 'Enter' && !e.shiftKey && !e.nativeEvent.isComposing) {
                  e.preventDefault()
                  send()
                }
              }}
              onChange={(e) => setDraft(e.target.value)}
            />
            <button type="submit" className="im-send-btn" disabled={busy || recording || (!draft.trim() && !file)}>
              {t.send}
            </button>
          </div>
        </form>
      )}
      {!isDesk && session.kind === 'SUPPORT' && session.state === 'CLOSED' && (
        <div className="im-ended-bar">
          <p>{w.endedNotice}</p>
          {onStartNew && (
            <button type="button" className="im-btn-secondary" disabled={busy} onClick={onStartNew}>
              {w.startNewChat}
            </button>
          )}
        </div>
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
