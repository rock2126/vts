import { useIntl } from '@umijs/max'
import React, { useEffect, useRef, useState } from 'react'

import { accessDenied, api, type Session } from '../../../../../../packages/im/client'
import { eventLabel, labels, statusLabel } from '../../../../../../packages/im/copy'
import { ThreadPane } from '../../../../../../packages/im/Thread'

type Faq = { brand: string; id?: string; language: string; question: string; answer: string; revision: number; published: boolean }
type Agent = { id: string; supervisor: boolean }
export default function ImDesk() {
  const locale = useIntl().locale,
    zh = locale.startsWith('zh'),
    t = labels(locale)
  const [tab, setTab] = useState('waiting')
  const [agent, setAgent] = useState<Agent>()
  const [items, setItems] = useState<Session[]>([])
  const [selected, setSelected] = useState<Session>()
  const [err, setErr] = useState('')
  const [page, setPage] = useState(1)
  const [more, setMore] = useState(false)
  const [refresh, setRefresh] = useState(0)
  const [faqs, setFaqs] = useState<Faq[]>([])
  const [editor, setEditor] = useState<Faq>()
  const [saving, setSaving] = useState(false)
  const [brand, setBrand] = useState('default')
  const [enabled, setEnabled] = useState<boolean>()
  const [member, setMember] = useState('')
  useEffect(() => {
    let live = true
    setEnabled(undefined)
    if (agent?.supervisor && tab === 'faq')
      api<boolean>('desk', 'brand?brand=' + encodeURIComponent(brand))
        .then((v) => {
          if (live) setEnabled(v)
        })
        .catch((e) => {
          if (live) setErr(e.message)
        })
    return () => {
      live = false
    }
  }, [brand, tab, agent?.supervisor])
  async function setting(fn: () => Promise<void>) {
    setSaving(true)
    setErr('')
    try {
      await fn()
    } catch (e) {
      setErr((e as Error).message)
    } finally {
      setSaving(false)
    }
  }
  const lastState = useRef('')
  useEffect(() => {
    let live = true
    let timer: ReturnType<typeof setTimeout>
    const check = async () => {
      clearTimeout(timer)
      if (document.visibilityState === 'hidden') return
      try {
        const a = await api<Agent>('desk', 'me')
        if (live) {
          setAgent(a)
          if (!a.supervisor) setEditor(undefined)
        }
      } catch (e) {
        if (live) handleLoadError(e)
      } finally {
        if (live && document.visibilityState === 'visible') timer = setTimeout(check, 30_000)
      }
    }
    check()
    document.addEventListener('visibilitychange', check)
    return () => {
      live = false
      clearTimeout(timer)
      document.removeEventListener('visibilitychange', check)
    }
  }, [refresh])
  function handleLoadError(e: unknown) {
    if (accessDenied(e)) {
      setItems([])
      setSelected(undefined)
      setAgent(undefined)
      setFaqs([])
      setEditor(undefined)
      setMore(false)
    }
    setErr((e as Error).message)
  }
  useEffect(() => {
    let live = true,
      running = false,
      failures = 0,
      timer: ReturnType<typeof setTimeout>
    async function load() {
      clearTimeout(timer)
      if (!live || running || document.visibilityState === 'hidden') return
      running = true
      try {
        if (tab === 'faq') {
          const rows = await api<Faq[]>('desk', 'faq')
          if (live) setFaqs(rows)
        } else {
          let batch: Session[] = [],
            all: Session[] = []
          for (let i = 0; i < page; i++) {
            const last = all[all.length - 1]
            batch = await api<Session[]>('desk', 'sessions?tab=' + tab + (last ? '&before=' + last.updatedAt + '&cursor=' + last.id : ''))
            all = all.concat(batch)
            if (batch.length < 50 || !live) break
          }
          if (live) {
            setItems(all)
            setMore(batch.length === 50)
          }
        }
        failures = 0
      } catch (e) {
        failures = Math.min(failures + 1, 3)
        if (live) handleLoadError(e)
      } finally {
        running = false
        if (live && document.visibilityState === 'visible')
          timer = setTimeout(load, (tab === 'faq' ? 15000 : 4000) * 2 ** failures + Math.random() * 400)
      }
    }
    load()
    document.addEventListener('visibilitychange', load)
    return () => {
      live = false
      clearTimeout(timer)
      document.removeEventListener('visibilitychange', load)
    }
  }, [tab, page, refresh])
  function choose(s: Session) {
    setSelected(s)
    lastState.current = s.state + s.version
  }
  async function save(e: React.FormEvent) {
    e.preventDefault()
    if (!editor || saving) return
    setSaving(true)
    try {
      await api('desk', 'faq', 'POST', editor)
      setEditor(undefined)
      setRefresh((x) => x + 1)
    } catch (e) {
      setErr((e as Error).message)
    } finally {
      setSaving(false)
    }
  }
  const tabs: Record<string, string> = {
    waiting: zh ? '待接待' : 'Waiting',
    mine: zh ? '我的会话' : 'My conversations',
    history: t.history,
    faq: zh ? '知识库' : 'Knowledge'
  }
  if (agent?.supervisor) tabs.active = zh ? '全部进行中' : 'All active'
  return (
    <main className="im-desk">
      <h2>{zh ? '客服工作台' : 'Support desk'}</h2>
      <nav className="im-tools">
        {Object.entries(tabs).map(([key, title]) => (
          <button
            type="button"
            aria-pressed={key === tab}
            key={key}
            disabled={key === tab}
            onClick={() => {
              setTab(key)
              setSelected(undefined)
              setPage(1)
              setItems([])
              setErr('')
            }}
          >
            {title}
          </button>
        ))}
      </nav>
      {err && (
        <p role="alert">
          {err}{' '}
          <button
            type="button"
            onClick={() => {
              setRefresh((x) => x + 1)
              setErr('')
            }}
          >
            {t.retry}
          </button>
        </p>
      )}
      {tab === 'faq' ? (
        <section className="im-knowledge">
          {agent?.supervisor && (
            <fieldset className="im-tools">
              <legend>{zh ? '品牌接待设置' : 'Brand routing'}</legend>
              <label>
                {zh ? '品牌' : 'Brand'} <input maxLength={32} value={brand} onChange={(e) => setBrand(e.target.value)} />
              </label>
              <button
                type="button"
                disabled={saving || enabled === undefined || !brand}
                onClick={() =>
                  setting(async () => {
                    await api('desk', 'brand', 'POST', { brand, enabled: !enabled })
                    setEnabled(await api<boolean>('desk', 'brand?brand=' + encodeURIComponent(brand)))
                  })
                }
              >
                {enabled ? (zh ? '暂停 AI 接待' : 'Pause AI') : zh ? '启用 AI 接待' : 'Enable AI'}
              </button>
              {brand !== 'default' && (
                <>
                  <input value={member} placeholder={zh ? '坐席用户 ID' : 'Agent user ID'} onChange={(e) => setMember(e.target.value)} />
                  {[true, false].map((grant) => (
                    <button
                      type="button"
                      key={String(grant)}
                      disabled={saving || !member.trim()}
                      onClick={() =>
                        setting(async () => {
                          await api('desk', 'queue', 'POST', { brand, userId: member.trim(), grant })
                          setMember('')
                        })
                      }
                    >
                      {grant ? (zh ? '加入队列' : 'Add to queue') : zh ? '移出队列' : 'Remove from queue'}
                    </button>
                  ))}
                </>
              )}
            </fieldset>
          )}
          {agent?.supervisor && (
            <button
              type="button"
              onClick={() => setEditor({ brand, language: locale, question: '', answer: '', revision: 0, published: true })}
            >
              {zh ? '添加问答' : 'New answer'}
            </button>
          )}
          {faqs.map((f) => (
            <details key={f.id}>
              <summary>
                {f.brand} · {f.language} · {f.question} {!f.published && (zh ? '（未发布）' : '(unpublished)')}
              </summary>
              <p>{f.answer}</p>
              {agent?.supervisor && (
                <button type="button" onClick={() => setEditor({ ...f })}>
                  {zh ? '编辑' : 'Edit'}
                </button>
              )}
            </details>
          ))}
          {editor && (
            <form className="im-knowledge" onSubmit={save}>
              <label>
                {zh ? '语言' : 'Language'}{' '}
                <select value={editor.language} onChange={(e) => setEditor({ ...editor, language: e.target.value })}>
                  {['en-US', 'zh-CN', 'zh-TW', 'ja-JP', 'vi-VN', 'th-TH', 'ms-MY', 'id-ID'].map((l) => (
                    <option key={l}>{l}</option>
                  ))}
                </select>
              </label>
              <input
                required
                maxLength={255}
                placeholder={zh ? '问题' : 'Question'}
                value={editor.question}
                onChange={(e) => setEditor({ ...editor, question: e.target.value })}
              />
              <textarea
                required
                maxLength={4000}
                placeholder={zh ? '核准答案' : 'Approved answer'}
                value={editor.answer}
                onChange={(e) => setEditor({ ...editor, answer: e.target.value })}
              />
              <label>
                <input type="checkbox" checked={editor.published} onChange={(e) => setEditor({ ...editor, published: e.target.checked })} />{' '}
                {zh ? '发布' : 'Published'}
              </label>
              <button type="submit" disabled={saving}>
                {zh ? '保存' : 'Save'}
              </button>
              <button type="button" onClick={() => setEditor(undefined)}>
                {t.close}
              </button>
            </form>
          )}
        </section>
      ) : (
        <div className="im-workspace">
          <aside className="im-list">
            {!items.length && <p>{zh ? '暂无会话' : 'No conversations'}</p>}
            {items.map((s) => (
              <button type="button" className="im-row" key={s.id} onClick={() => choose(s)}>
                <span>
                  {s.customer.startsWith('g:') ? t.guest : s.customer.slice(2)} · {statusLabel(s.state, t)}
                </span>
                <small>{new Date(Number(s.updatedAt)).toLocaleTimeString(locale)}</small>
              </button>
            ))}
            {more && (
              <button type="button" onClick={() => setPage((n) => n + 1)}>
                {t.more}
              </button>
            )}
          </aside>
          {selected && agent ? (
            <div style={{ display: 'flex', flexDirection: 'column', minHeight: 0 }}>
              {selected.reason && (
                <small>
                  {zh ? '接待记录' : 'Routing'} · {eventLabel(selected.reason, t)} ({selected.reason})
                </small>
              )}
              <ThreadPane
                key={selected.id}
                initial={selected}
                scope="desk"
                identity={agent.id}
                deskId={agent.id}
                supervisor={agent.supervisor}
                locale={locale}
                onChange={(s) => {
                  if (lastState.current !== s.state + s.version) {
                    choose(s)
                    setRefresh((n) => n + 1)
                  }
                }}
              />
            </div>
          ) : (
            <p>{zh ? '选择会话查看消息' : 'Select a conversation'}</p>
          )}
        </div>
      )}
    </main>
  )
}
