import React, { useEffect, useRef, useState } from 'react'
import { AppState } from 'react-native'
import * as SecureStore from 'expo-secure-store'
import * as Crypto from 'expo-crypto'
import { api, Row } from './api'
import { useApp } from './context'
import { Btn, Card, Choices, Field, Label, useAction, useLoad } from './ui'

const guestKey = 'vts.im.guest.v1'
let issuing: Promise<string> | undefined
async function visitor(): Promise<string> {
    const saved = await SecureStore.getItemAsync(guestKey)
    if (saved) return saved
    if (!issuing)
        issuing = api
            .post('/api/im-manager/guest/token', undefined, undefined, false)
            .then(async (r) => {
                if (!r) throw Error('无法建立访客会话')
                await SecureStore.setItemAsync(guestKey, r)
                return r
            })
            .finally(() => {
                issuing = undefined
            })
    return issuing!
}
export function Support() {
    const { session, locale } = useApp(),
        scope = session ? 'user' : 'guest',
        action = useAction()
    const [pane, setPane] = useState('会话'),
        [thread, setThread] = useState<Row>(),
        [draft, setDraft] = useState(''),
        [invite, setInvite] = useState(''),
        [code, setCode] = useState(''),
        [rev, setRev] = useState(0)
    const [past, setPast] = useState<Row[]>([]),
        [more, setMore] = useState(false)
    const pending = useRef<{ id: string; body: string; thread: string } | undefined>(undefined)
    async function call(path: string, method = 'GET', body?: Row, params?: Row) {
        const guest =
            scope === 'guest'
                ? await visitor()
                : path === 'claim-guest'
                ? await SecureStore.getItemAsync(guestKey)
                : null
        return (
            await api.raw(
                '/api/im-manager/' + scope + '/' + path,
                method,
                body,
                params,
                !!session,
                guest ? { 'X-Im-Guest': guest } : {}
            )
        ).data
    }
    const start = useLoad(async () => {
        let active
        try {
            active = await call('sessions', 'POST', { language: locale })
        } catch (e) {
            if (scope !== 'guest' || (e as Error).message !== 'GUEST_EXPIRED') throw e
            await SecureStore.deleteItemAsync(guestKey)
            active = await call('sessions', 'POST', { language: locale })
        }
        return { active, questions: await call('questions', 'GET', undefined, { language: locale }) }
    }, scope + locale)
    useEffect(() => {
        if (start.data?.active) setThread(start.data.active)
    }, [start.data])
    const [log, setLog] = useState<Row[]>([]),
        [seen, setSeen] = useState(0),
        [syncError, setSyncError] = useState('')
    const cursor = useRef(0),
        id = thread?.id
    useEffect(() => {
        cursor.current = 0
        setLog([])
        setDraft('')
        setSeen(0)
        setSyncError('')
        pending.current = undefined
    }, [id])
    useEffect(() => {
        if (!id || pane !== '会话') return
        let live = true,
            timer: ReturnType<typeof setTimeout>
        async function poll() {
            try {
                if (AppState.currentState === 'background') return
                let batch: Row
                do {
                    batch = await call('sessions/' + id, 'GET', undefined, { after: cursor.current })
                    if (!live) return
                    const rows = batch.messages || []
                    if (rows.length) {
                        cursor.current = rows[rows.length - 1].seq
                        setLog((prev) => prev.concat(rows))
                    }
                    setThread(batch.session)
                    setSeen(Number(batch.otherReadSeq))
                    setSyncError('')
                } while (batch.messages?.length === 100)
                if (Number(batch.readSeq) < cursor.current && AppState.currentState === 'active')
                    await call('sessions/' + id + '/read', 'PUT', { seq: cursor.current })
            } catch (e) {
                if (live) setSyncError((e as Error).message)
            } finally {
                if (live) timer = setTimeout(poll, 2500)
            }
        }
        void poll()
        return () => {
            live = false
            clearTimeout(timer)
        }
    }, [id, pane, rev])
    async function history(append = false) {
        const tail = append ? past.at(-1) : null
        const rows = await call(
            'sessions',
            'GET',
            undefined,
            tail ? { before: tail.updatedAt, cursor: tail.id } : {}
        )
        setPast(append ? [...past, ...rows] : rows)
        setMore(rows.length === 50)
        setPane('历史会话')
    }
    function send(body: string) {
        void action.run(async () => {
            if (!id || !body.trim()) return
            if (!pending.current || pending.current.body !== body || pending.current.thread !== id)
                pending.current = { id: Crypto.randomUUID().replace(/-/g, ''), body, thread: id }
            await call('sessions/' + id + '/messages', 'POST', { clientId: pending.current.id, body })
            pending.current = undefined
            setDraft('')
            setRev((v) => v + 1)
        })
    }
    async function change(actionName: string) {
        setThread(
            await call('sessions/' + id + '/actions', 'POST', {
                action: actionName,
                version: thread!.version,
            })
        )
        setRev((v) => v + 1)
    }
    return (
        <>
            <Label big>在线客服</Label>
            <Choices
                items={['会话', '历史会话']}
                value={pane}
                onChange={(v) => (v === '历史会话' ? action.run(() => history()) : setPane(v))}
            />
            {start.status}
            {action.status}
            {pane === '历史会话' ? (
                <>
                    <Btn
                        title="新会话"
                        onPress={() =>
                            action.run(async () => {
                                setThread(await call('sessions', 'POST', { language: locale }))
                                setPane('会话')
                            })
                        }
                    />
                    {past.map((r) => (
                        <Btn
                            key={r.id}
                            title={r.state + ' · ' + new Date(Number(r.updatedAt)).toLocaleString()}
                            onPress={() => {
                                setThread(r)
                                setPane('会话')
                            }}
                        />
                    ))}
                    {more && <Btn title="更多" onPress={() => action.run(() => history(true))} />}
                    {session && (
                        <Card>
                            <Btn
                                title="生成邀请码"
                                onPress={() =>
                                    action.run(async () => setInvite(await call('invites', 'POST')))
                                }
                            />
                            {invite && <Label>{invite}</Label>}
                            <Field label="邀请码" value={code} onChange={setCode} />
                            <Btn
                                title="添加联系人"
                                disabled={!code.trim() || action.busy}
                                onPress={() =>
                                    action.run(async () => {
                                        setThread(
                                            await call('contacts', 'POST', {
                                                code: code.trim(),
                                                language: locale,
                                            })
                                        )
                                        setPane('会话')
                                    })
                                }
                            />
                            <Btn
                                title="关联访客会话"
                                onPress={() =>
                                    action.run(async () => {
                                        if (!(await SecureStore.getItemAsync(guestKey)))
                                            throw Error('暂无访客会话')
                                        await call('claim-guest', 'POST')
                                        await SecureStore.deleteItemAsync(guestKey)
                                        await history()
                                    })
                                }
                            />
                        </Card>
                    )}
                </>
            ) : (
                thread && (
                    <>
                        <Card>
                            <Label>{thread.state}</Label>
                            {thread.state === 'AI' && (
                                <Btn title="转人工" onPress={() => action.run(() => change('handoff'))} />
                            )}
                            {thread.kind === 'SUPPORT' && thread.state !== 'CLOSED' && (
                                <Btn title="结束会话" onPress={() => action.run(() => change('close'))} />
                            )}
                        </Card>
                        {syncError && <Label>{syncError}</Label>}
                        {log.map((r) => (
                            <Card key={r.seq}>
                                <Label muted>
                                    {r.kind + ' · ' + new Date(Number(r.createdAt)).toLocaleTimeString()}
                                </Label>
                                <Label>{r.body}</Label>
                                {r.author === start.data?.active?.customer && (
                                    <Label muted>{Number(r.seq) <= seen ? '已读' : '已发送'}</Label>
                                )}
                            </Card>
                        ))}
                        {!log.length &&
                            thread.state === 'AI' &&
                            start.data?.questions?.map((q: string) => (
                                <Btn key={q} title={q} onPress={() => send(q)} />
                            ))}
                        {thread.state !== 'CLOSED' && (
                            <Card>
                                <Field
                                    label="消息"
                                    value={draft}
                                    onChange={(v) => setDraft(v.slice(0, 4000))}
                                />
                                <Btn
                                    title="发送"
                                    primary
                                    disabled={action.busy || !draft.trim()}
                                    onPress={() => send(draft)}
                                />
                            </Card>
                        )}
                        {thread.kind === 'DIRECT' &&
                            [true, false].map((b) => (
                                <Btn
                                    key={String(b)}
                                    title={b ? '屏蔽' : '取消屏蔽'}
                                    onPress={() =>
                                        action.run(async () => {
                                            await call('sessions/' + id + '/block', 'POST', { blocked: b })
                                        })
                                    }
                                />
                            ))}
                    </>
                )
            )}
        </>
    )
}
