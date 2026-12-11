import './index.less'

import {
  BookOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  CustomerServiceOutlined,
  EditOutlined,
  HistoryOutlined,
  MessageOutlined,
  PauseCircleOutlined,
  PlusOutlined,
  ReloadOutlined,
  RobotOutlined,
  SearchOutlined,
  TeamOutlined,
  UserAddOutlined,
  UserDeleteOutlined,
  UserOutlined
} from '@ant-design/icons'
import { useIntl } from '@umijs/max'
import { Alert, Avatar, Badge, Button, Card, Empty, Input, Modal, Select, Space, Switch, Tag, Tooltip, Typography } from 'antd'
import React, { useEffect, useMemo, useRef, useState } from 'react'

import { accessDenied, api, type Session } from '../../../../../../packages/im/client'
import { eventLabel, labels, statusLabel } from '../../../../../../packages/im/copy'
import { ThreadPane } from '../../../../../../packages/im/Thread'

type Faq = { brand: string; id?: string; language: string; question: string; answer: string; revision: number; published: boolean }
type Agent = { id: string; supervisor: boolean }

const SUPPORTED_LANGUAGES = ['en-US', 'zh-CN', 'zh-TW', 'ja-JP', 'vi-VN', 'th-TH', 'ms-MY', 'id-ID']

function formatSessionTime(ms: number, locale: string): string {
  const d = new Date(Number(ms))
  if (Number.isNaN(d.getTime())) return ''
  const now = new Date()
  const sameDay = d.getFullYear() === now.getFullYear() && d.getMonth() === now.getMonth() && d.getDate() === now.getDate()
  if (sameDay) {
    return d.toLocaleTimeString(locale, { hour: '2-digit', minute: '2-digit', hour12: false })
  }
  const mm = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  const hh = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${mm}-${dd} ${hh}:${min}`
}

function getStateTagColor(state: string): string {
  switch (state) {
    case 'WAITING':
      return 'warning'
    case 'HUMAN':
      return 'success'
    case 'AI':
      return 'processing'
    case 'CLOSED':
    default:
      return 'default'
  }
}

export default function ImDesk() {
  const locale = useIntl().locale
  const zh = locale.startsWith('zh')
  const t = labels(locale)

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
  const [sessionKeyword, setSessionKeyword] = useState('')
  const [faqKeyword, setFaqKeyword] = useState('')
  const [faqLangFilter, setFaqLangFilter] = useState<string>('ALL')
  const [expandedFaqIds, setExpandedFaqIds] = useState<Record<string, boolean>>({})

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
    let live = true
    let running = false
    let failures = 0
    let timer: ReturnType<typeof setTimeout>

    async function load() {
      clearTimeout(timer)
      if (!live || running || document.visibilityState === 'hidden') return
      running = true
      try {
        if (tab === 'faq') {
          const rows = await api<Faq[]>('desk', 'faq')
          if (live) setFaqs(rows)
        } else {
          let batch: Session[] = []
          let all: Session[] = []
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

  async function saveFaq() {
    if (!editor || saving || !editor.question.trim() || !editor.answer.trim()) return
    setSaving(true)
    setErr('')
    try {
      await api('desk', 'faq', 'POST', {
        ...editor,
        question: editor.question.trim(),
        answer: editor.answer.trim()
      })
      setEditor(undefined)
      setRefresh((x) => x + 1)
    } catch (e) {
      setErr((e as Error).message)
    } finally {
      setSaving(false)
    }
  }

  const tabItems = useMemo(() => {
    const list: Array<{ key: string; label: string; icon: React.ReactNode }> = [
      { key: 'waiting', label: zh ? '待接待' : 'Waiting', icon: <ClockCircleOutlined /> },
      { key: 'mine', label: zh ? '我的会话' : 'My conversations', icon: <MessageOutlined /> }
    ]
    if (agent?.supervisor) {
      list.push({ key: 'active', label: zh ? '全部进行中' : 'All active', icon: <TeamOutlined /> })
    }
    list.push(
      { key: 'history', label: t.history, icon: <HistoryOutlined /> },
      { key: 'faq', label: zh ? '知识库' : 'Knowledge', icon: <BookOutlined /> }
    )
    return list
  }, [agent?.supervisor, t.history, zh])

  const filteredSessions = useMemo(() => {
    const kw = sessionKeyword.trim().toLowerCase()
    if (!kw) return items
    return items.filter((s) => {
      const displayName = s.customer.startsWith('g:') ? t.guest : s.customer.slice(2)
      const stateText = statusLabel(s.state, t)
      return (
        displayName.toLowerCase().includes(kw) ||
        s.customer.toLowerCase().includes(kw) ||
        stateText.toLowerCase().includes(kw) ||
        (s.reason || '').toLowerCase().includes(kw)
      )
    })
  }, [items, sessionKeyword, t])

  const filteredFaqs = useMemo(() => {
    const kw = faqKeyword.trim().toLowerCase()
    return faqs.filter((f) => {
      if (faqLangFilter !== 'ALL' && f.language !== faqLangFilter) return false
      if (!kw) return true
      return f.question.toLowerCase().includes(kw) || f.answer.toLowerCase().includes(kw) || f.brand.toLowerCase().includes(kw)
    })
  }, [faqs, faqKeyword, faqLangFilter])

  const switchTab = (nextTab: string) => {
    if (nextTab === tab) return
    setTab(nextTab)
    setSelected(undefined)
    setPage(1)
    setItems([])
    setSessionKeyword('')
    setErr('')
  }

  const getCustomerDisplayName = (customer: string) => (customer.startsWith('g:') ? t.guest : customer.slice(2))

  return (
    <main className="im-desk crm-im-desk">
      {/* Unified CRM Workbench Header */}
      <div className="crm-im-header">
        <div className="crm-im-header-top">
          <div className="crm-im-title-wrap">
            <span className="crm-im-title-icon">
              <CustomerServiceOutlined />
            </span>
            <div>
              <h2 className="crm-im-title">{zh ? '客服工作台' : 'Support Desk'}</h2>
              <p className="crm-im-subtitle">
                {zh ? '统一接待客户咨询、协同转交会话并管理 AI 知识库' : 'Handle customer conversations, transfers, and AI knowledge base'}
              </p>
            </div>
          </div>

          <Space size={10} wrap>
            {agent && (
              <Tag color={agent.supervisor ? 'blue' : 'green'} className="crm-im-role-tag">
                {agent.supervisor ? (zh ? '主管坐席' : 'Supervisor') : zh ? '在线坐席' : 'Agent'} · {agent.id.replace(/^[^:]+:/, '')}
              </Tag>
            )}
            <Button
              icon={<ReloadOutlined />}
              onClick={() => {
                setRefresh((x) => x + 1)
                setErr('')
              }}
            >
              {zh ? '刷新' : 'Refresh'}
            </Button>
          </Space>
        </div>

        <nav className="crm-im-tabs" role="tablist" aria-label={zh ? '工作台分区' : 'Desk sections'}>
          {tabItems.map((item) => {
            const active = item.key === tab
            const showCount = active && item.key !== 'faq' && items.length > 0
            return (
              <button
                key={item.key}
                type="button"
                role="tab"
                aria-selected={active}
                className={`crm-im-tab ${active ? 'is-active' : ''}`}
                onClick={() => switchTab(item.key)}
              >
                <span className="crm-im-tab-icon">{item.icon}</span>
                <span>{item.label}</span>
                {showCount && (
                  <Badge count={items.length} overflowCount={99} size="small" color={item.key === 'waiting' ? '#fa8c16' : '#1677ff'} />
                )}
              </button>
            )
          })}
        </nav>
      </div>

      {err && (
        <Alert
          type="error"
          showIcon
          className="crm-im-alert"
          message={err}
          action={
            <Button
              size="small"
              danger
              onClick={() => {
                setRefresh((x) => x + 1)
                setErr('')
              }}
            >
              {t.retry}
            </Button>
          }
        />
      )}

      {tab === 'faq' ? (
        <div className="crm-im-faq-layout">
          {agent?.supervisor && (
            <Card
              className="crm-im-card"
              title={
                <Space size={8}>
                  <RobotOutlined className="crm-im-card-icon" />
                  <span>{zh ? '品牌 AI 接待设置' : 'Brand AI Routing Settings'}</span>
                  {enabled !== undefined && (
                    <Tag color={enabled ? 'success' : 'warning'} style={{ marginInlineStart: 4 }}>
                      {enabled ? (zh ? 'AI 自动接待已启用' : 'AI Enabled') : zh ? 'AI 自动接待已暂停' : 'AI Paused'}
                    </Tag>
                  )}
                </Space>
              }
            >
              <div className="crm-im-routing-grid">
                <div className="crm-im-field">
                  <span className="crm-im-field-label">{zh ? '品牌标识' : 'Brand'}</span>
                  <Input
                    maxLength={32}
                    value={brand}
                    onChange={(e) => setBrand(e.target.value)}
                    placeholder="default"
                    style={{ width: 220 }}
                  />
                </div>

                <div className="crm-im-field">
                  <span className="crm-im-field-label">{zh ? 'AI 自动接待状态' : 'AI Reception'}</span>
                  <Button
                    type={enabled ? 'default' : 'primary'}
                    danger={Boolean(enabled)}
                    icon={enabled ? <PauseCircleOutlined /> : <CheckCircleOutlined />}
                    loading={saving}
                    disabled={enabled === undefined || !brand.trim()}
                    onClick={() =>
                      setting(async () => {
                        await api('desk', 'brand', 'POST', { brand, enabled: !enabled })
                        setEnabled(await api<boolean>('desk', 'brand?brand=' + encodeURIComponent(brand)))
                      })
                    }
                  >
                    {enabled ? (zh ? '暂停 AI 接待' : 'Pause AI') : zh ? '启用 AI 接待' : 'Enable AI'}
                  </Button>
                </div>

                {brand !== 'default' && (
                  <div className="crm-im-field crm-im-field-wide">
                    <span className="crm-im-field-label">{zh ? '品牌专属坐席队列' : 'Brand Agent Queue'}</span>
                    <Space.Compact style={{ width: '100%', maxWidth: 460 }}>
                      <Input
                        value={member}
                        placeholder={zh ? '输入坐席用户 ID' : 'Enter agent user ID'}
                        onChange={(e) => setMember(e.target.value)}
                      />
                      <Button
                        type="primary"
                        icon={<UserAddOutlined />}
                        disabled={saving || !member.trim()}
                        onClick={() =>
                          setting(async () => {
                            await api('desk', 'queue', 'POST', { brand, userId: member.trim(), grant: true })
                            setMember('')
                          })
                        }
                      >
                        {zh ? '加入队列' : 'Add'}
                      </Button>
                      <Button
                        danger
                        icon={<UserDeleteOutlined />}
                        disabled={saving || !member.trim()}
                        onClick={() =>
                          setting(async () => {
                            await api('desk', 'queue', 'POST', { brand, userId: member.trim(), grant: false })
                            setMember('')
                          })
                        }
                      >
                        {zh ? '移出队列' : 'Remove'}
                      </Button>
                    </Space.Compact>
                  </div>
                )}
              </div>
            </Card>
          )}

          <Card
            className="crm-im-card"
            title={
              <Space size={8}>
                <BookOutlined className="crm-im-card-icon" />
                <span>{zh ? '知识库问答管理' : 'Knowledge Base Q&A'}</span>
                <Tag color="blue">{filteredFaqs.length}</Tag>
              </Space>
            }
            extra={
              <Space size={10} wrap>
                <Input
                  allowClear
                  prefix={<SearchOutlined style={{ color: '#94a3b8' }} />}
                  placeholder={zh ? '搜索问题或答案关键词' : 'Search questions or answers'}
                  value={faqKeyword}
                  onChange={(e) => setFaqKeyword(e.target.value)}
                  style={{ width: 220 }}
                />
                <Select
                  value={faqLangFilter}
                  onChange={setFaqLangFilter}
                  style={{ width: 124 }}
                  options={[
                    { value: 'ALL', label: zh ? '全部语言' : 'All languages' },
                    ...SUPPORTED_LANGUAGES.map((l) => ({ value: l, label: l }))
                  ]}
                />
                {agent?.supervisor && (
                  <Button
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={() => setEditor({ brand, language: locale, question: '', answer: '', revision: 0, published: true })}
                  >
                    {zh ? '添加问答' : 'New Q&A'}
                  </Button>
                )}
              </Space>
            }
          >
            {filteredFaqs.length === 0 ? (
              <div className="crm-im-empty-block">
                <Empty
                  image={Empty.PRESENTED_IMAGE_SIMPLE}
                  description={zh ? '暂无知识库问答，点击右上角「添加问答」快速创建' : 'No knowledge entries yet'}
                />
              </div>
            ) : (
              <div className="crm-im-faq-list">
                {filteredFaqs.map((f, idx) => {
                  const rowKey = f.id || `${f.brand}-${f.language}-${idx}`
                  const expanded = Boolean(expandedFaqIds[rowKey])
                  return (
                    <div key={rowKey} className="crm-im-faq-item">
                      <div
                        className="crm-im-faq-item-head"
                        onClick={() => setExpandedFaqIds((prev) => ({ ...prev, [rowKey]: !prev[rowKey] }))}
                      >
                        <div className="crm-im-faq-item-main">
                          <div className="crm-im-faq-question">{f.question}</div>
                          <Space size={6} wrap>
                            <Tag>{f.brand}</Tag>
                            <Tag color="geekblue">{f.language}</Tag>
                            <Tag color={f.published ? 'success' : 'default'}>
                              {f.published ? (zh ? '已发布' : 'Published') : zh ? '未发布' : 'Draft'}
                            </Tag>
                          </Space>
                        </div>

                        {agent?.supervisor && (
                          <Button
                            size="small"
                            icon={<EditOutlined />}
                            onClick={(e) => {
                              e.stopPropagation()
                              setEditor({ ...f })
                            }}
                          >
                            {zh ? '编辑' : 'Edit'}
                          </Button>
                        )}
                      </div>

                      <div className={`crm-im-faq-answer ${expanded ? 'is-expanded' : ''}`}>{f.answer}</div>
                    </div>
                  )
                })}
              </div>
            )}
          </Card>

          <Modal
            open={Boolean(editor)}
            title={editor?.id ? (zh ? '编辑知识库问答' : 'Edit Q&A') : zh ? '添加知识库问答' : 'New Q&A'}
            okText={zh ? '保存' : 'Save'}
            cancelText={t.close}
            confirmLoading={saving}
            okButtonProps={{ disabled: !editor?.question.trim() || !editor?.answer.trim() }}
            onOk={saveFaq}
            onCancel={() => setEditor(undefined)}
            destroyOnClose
            width={620}
          >
            {editor && (
              <div className="crm-im-modal-form">
                <div className="crm-im-modal-row">
                  <div className="crm-im-modal-field">
                    <label>{zh ? '品牌' : 'Brand'}</label>
                    <Input maxLength={32} value={editor.brand} onChange={(e) => setEditor({ ...editor, brand: e.target.value })} />
                  </div>
                  <div className="crm-im-modal-field">
                    <label>{zh ? '语言' : 'Language'}</label>
                    <Select
                      value={editor.language}
                      style={{ width: '100%' }}
                      onChange={(val) => setEditor({ ...editor, language: val })}
                      options={SUPPORTED_LANGUAGES.map((l) => ({ value: l, label: l }))}
                    />
                  </div>
                </div>

                <div className="crm-im-modal-field">
                  <label>{zh ? '常见问题' : 'Question'}</label>
                  <Input
                    maxLength={255}
                    placeholder={zh ? '请输入客户常见提问' : 'Enter customer question'}
                    value={editor.question}
                    onChange={(e) => setEditor({ ...editor, question: e.target.value })}
                  />
                </div>

                <div className="crm-im-modal-field">
                  <label>{zh ? '核准答案' : 'Approved answer'}</label>
                  <Input.TextArea
                    rows={5}
                    maxLength={4000}
                    showCount
                    placeholder={zh ? '请输入核准后的标准回复内容' : 'Enter approved response'}
                    value={editor.answer}
                    onChange={(e) => setEditor({ ...editor, answer: e.target.value })}
                  />
                </div>

                <div className="crm-im-modal-switch">
                  <span>{zh ? '立即发布到 AI 知识库' : 'Publish to AI knowledge base'}</span>
                  <Switch checked={editor.published} onChange={(checked) => setEditor({ ...editor, published: checked })} />
                </div>
              </div>
            )}
          </Modal>
        </div>
      ) : (
        <div className="crm-im-workspace">
          {/* Left Session List */}
          <aside className="crm-im-sidebar">
            <div className="crm-im-sidebar-top">
              <Input
                allowClear
                prefix={<SearchOutlined style={{ color: '#94a3b8' }} />}
                placeholder={zh ? '搜索客户 ID、访客或状态...' : 'Search customer ID, guest, status...'}
                value={sessionKeyword}
                onChange={(e) => setSessionKeyword(e.target.value)}
              />
              <div className="crm-im-sidebar-meta">
                <span>{zh ? `共 ${filteredSessions.length} 个会话` : `${filteredSessions.length} conversations`}</span>
              </div>
            </div>

            <div className="crm-im-session-list">
              {!filteredSessions.length ? (
                <div className="crm-im-empty-list">
                  <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description={zh ? '暂无会话' : 'No conversations'} />
                </div>
              ) : (
                filteredSessions.map((s) => {
                  const isActive = selected?.id === s.id
                  const isGuest = s.customer.startsWith('g:')
                  const displayName = getCustomerDisplayName(s.customer)
                  return (
                    <button
                      type="button"
                      key={s.id}
                      className={`crm-im-session-item ${isActive ? 'is-active' : ''}`}
                      onClick={() => choose(s)}
                    >
                      <Avatar size={36} icon={<UserOutlined />} className={`crm-im-session-avatar ${isGuest ? 'is-guest' : 'is-user'}`} />
                      <div className="crm-im-session-body">
                        <div className="crm-im-session-top">
                          <Tooltip title={displayName} mouseEnterDelay={0.6}>
                            <span className="crm-im-session-name">{displayName}</span>
                          </Tooltip>
                          <span className="crm-im-session-time">{formatSessionTime(s.updatedAt, locale)}</span>
                        </div>
                        <div className="crm-im-session-bottom">
                          <Tag color={getStateTagColor(s.state)} className="crm-im-state-tag">
                            {statusLabel(s.state, t)}
                          </Tag>
                          {s.reason && eventLabel(s.reason, t) !== statusLabel(s.state, t) && (
                            <span className="crm-im-session-reason">{eventLabel(s.reason, t)}</span>
                          )}
                          {s.language && <span className="crm-im-session-lang">{s.language}</span>}
                        </div>
                      </div>
                    </button>
                  )
                })
              )}

              {more && (
                <div className="crm-im-load-more">
                  <Button size="small" onClick={() => setPage((n) => n + 1)}>
                    {t.more}
                  </Button>
                </div>
              )}
            </div>
          </aside>

          {/* Right Conversation Pane */}
          <section className="crm-im-chat-panel">
            {selected && agent ? (
              <>
                <div className="crm-im-chat-header">
                  <div className="crm-im-chat-customer">
                    <Avatar
                      size={36}
                      icon={<UserOutlined />}
                      className={`crm-im-session-avatar ${selected.customer.startsWith('g:') ? 'is-guest' : 'is-user'}`}
                    />
                    <div className="crm-im-chat-customer-info">
                      <div className="crm-im-chat-customer-title">
                        <Typography.Text strong copyable={{ text: getCustomerDisplayName(selected.customer) }}>
                          {getCustomerDisplayName(selected.customer)}
                        </Typography.Text>
                        <Tag color={getStateTagColor(selected.state)}>{statusLabel(selected.state, t)}</Tag>
                        {selected.language && <Tag>{selected.language}</Tag>}
                      </div>
                      {selected.reason && (
                        <div className="crm-im-chat-routing">
                          {zh ? '接待记录' : 'Routing'}：{eventLabel(selected.reason, t)} ({selected.reason})
                        </div>
                      )}
                    </div>
                  </div>
                </div>

                <div className="crm-im-thread-wrap">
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
              </>
            ) : (
              <div className="crm-im-empty-chat">
                <div className="crm-im-empty-chat-icon">
                  <MessageOutlined />
                </div>
                <div className="crm-im-empty-chat-title">{zh ? '选择左侧会话查看消息' : 'Select a conversation'}</div>
                <div className="crm-im-empty-chat-desc">
                  {zh
                    ? '点击待接待会话可立即接单回复，点击会话记录可查阅完整沟通历史'
                    : 'Pick a waiting conversation to claim and reply, or browse history for past logs'}
                </div>
              </div>
            )}
          </section>
        </div>
      )}
    </main>
  )
}
