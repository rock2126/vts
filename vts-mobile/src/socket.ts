import { useEffect, useRef, useState } from 'react'
import { AppState } from 'react-native'
import { api, decode, localPreview, origin, Row } from './api'

type Receive = (kind: string, body: any) => void
type Listener = { topics: string[]; receive: Receive; live: (value: boolean) => void }

class FeedConnection {
    private listeners = new Set<Listener>()
    private subscribed = new Set<string>()
    private ws?: WebSocket
    private online = false
    private retry?: ReturnType<typeof setTimeout>
    private beat?: ReturnType<typeof setInterval>
    private failures = 0
    private sequence = Date.now()
    private appState?: ReturnType<typeof AppState.addEventListener>
    constructor(private uid: string, private token: string) {}
    add(listener: Listener) {
        this.listeners.add(listener)
        if (this.listeners.size === 1) {
            this.appState = AppState.addEventListener('change', (state) => {
                this.stop()
                if (state === 'active') this.connect()
            })
            this.connect()
        } else if (this.online) {
            this.sync()
            listener.live(true)
            listener.receive('open', {})
        }
        return () => {
            this.listeners.delete(listener)
            if (this.listeners.size) this.sync()
            else {
                this.appState?.remove()
                this.stop()
                connections.delete(this.token)
            }
        }
    }
    private send(msgId: string, body: Row) {
        this.ws?.send(
            JSON.stringify({
                header: { tenantId: '000000', userId: this.uid, msgId, flowId: ++this.sequence },
                body,
            })
        )
    }
    private sync() {
        if (!this.online) return
        const next = new Set([...this.listeners].flatMap((listener) => listener.topics))
        const removed = [...this.subscribed].filter((t) => !next.has(t))
        const added = [...next].filter((t) => !this.subscribed.has(t))
        if (removed.length) this.send('subscribe', { topic: removed.join(','), cancel: true })
        if (added.length) this.send('subscribe', { topic: added.join(','), cancel: false })
        this.subscribed = next
    }
    private stop() {
        clearTimeout(this.retry)
        clearInterval(this.beat)
        const ws = this.ws
        this.ws = undefined
        if (ws) {
            ws.onclose = null
            ws.onmessage = null
            ws.close()
        }
        this.online = false
        this.subscribed.clear()
        this.listeners.forEach((l) => l.live(false))
    }
    private connect() {
        if (!this.listeners.size || AppState.currentState === 'background') return
        const url = new URL(process.env.EXPO_PUBLIC_VTS_WS || api.config.ws, origin)
        if ((__DEV__ || localPreview) && ['127.0.0.1', 'localhost'].includes(url.hostname))
            url.hostname = new URL(origin).hostname
        if (url.protocol === 'https:') url.protocol = 'wss:'
        if (
            url.protocol !== 'wss:' &&
            !(
                url.protocol === 'ws:' &&
                (__DEV__ || (localPreview && ['10.0.2.2', '127.0.0.1'].includes(url.hostname)))
            )
        )
            return
        const ws = new WebSocket(url.href, ['WebSocket', this.token])
        this.ws = ws
        ws.onopen = () => {
            if (this.ws !== ws) return
            this.online = true
            this.failures = 0
            this.sync()
            this.listeners.forEach((l) => {
                l.live(true)
                l.receive('open', {})
            })
            this.beat = setInterval(() => {
                if (ws.readyState === 1) this.send('heartbeat', {})
            }, 15000)
        }
        ws.onmessage = (e) => {
            if (this.ws !== ws) return
            let event: Row
            try {
                event = decode(String(e.data))
            } catch {
                return
            }
            if (event.header?.msgId) this.listeners.forEach((l) => l.receive(event.header.msgId, event.body))
        }
        ws.onerror = () => ws.close()
        ws.onclose = () => {
            if (this.ws !== ws) return
            this.ws = undefined
            this.stop()
            this.retry = setTimeout(
                () => this.connect(),
                Math.min(30000, 1000 * 2 ** Math.min(5, this.failures++))
            )
        }
    }
}
const connections = new Map<string, FeedConnection>()
export function useFeed(topics: string, receive: Receive) {
    const [live, setLive] = useState(false)
    const receiver = useRef(receive)
    receiver.current = receive
    const token = api.session?.access_token,
        uid = api.session?.user_id
    useEffect(() => {
        setLive(false)
        if (!token || !uid || !topics) return
        const connection = connections.get(token) ?? new FeedConnection(uid, token)
        connections.set(token, connection)
        return connection.add({
            topics: topics.split(','),
            receive: (kind, body) => receiver.current(kind, body),
            live: setLive,
        })
    }, [topics, token, uid])
    return live
}
export function tick(body: any): Row | undefined {
    if (typeof body === 'string') {
        const [id, buy, , sell, , source, symbol, group] = body.split(',')
        if (!symbol || !group || !(Number(buy) > 0) || !(Number(sell) > 0)) return
        return { id, buy, sell, symbol, group, source }
    }
    if (body?.priceData) return { ...body.priceData, symbol: body.symbol, group: body.accountGroupId }
}
