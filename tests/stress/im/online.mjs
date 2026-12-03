// Fixture-only driver. The launcher supplies loopback endpoints and an ephemeral signing key.
import assert from 'node:assert/strict'
import { createHmac } from 'node:crypto'
import { performance } from 'node:perf_hooks'
import { setTimeout as delay } from 'node:timers/promises'

const count = 1000
const duration = 120_000
const roots = process.env.IM_TEST_PORTS.split(',').map((port) => 'http://127.0.0.1:' + Number(port))
const wsUrl = 'ws://127.0.0.1:' + Number(process.env.IM_TEST_WS_PORT) + '/websocketServer'
const samples = { read: [], write: [], agentWrite: [], receipt: [], retry: [] }
const failures = new Map()
let calls = 0,
  reporting = false,
  online = 0,
  minOnline = count
function token(id, staff = false) {
  const claims = {
    tenant_id: '000000',
    user_id: String(id),
    role_id: staff ? '912341' : '7',
    account: 'fixture-' + id,
    client_id: 'im-fixture',
    dept_id: '1',
    detail: { imPrincipal: 'user' },
    exp: Math.floor(Date.now() / 1000) + 1800
  }
  const data = [{ alg: 'HS512', typ: 'JWT' }, claims].map((x) => Buffer.from(JSON.stringify(x)).toString('base64url')).join('.')
  return data + '.' + createHmac('sha512', process.env.IM_TEST_KEY).update(data).digest('base64url')
}
async function api(jwt, path, body, category, method) {
  const start = performance.now()
  const res = await fetch(roots[calls++ % roots.length] + path, {
    method: method || (body === undefined ? 'GET' : 'POST'),
    signal: AbortSignal.timeout(15000),
    headers: { 'Blade-Auth': 'Bearer ' + jwt, 'Blade-Requested-With': 'BladeHttpRequest', 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body)
  })
  const result = await res.json()
  if (!res.ok || !result.success) throw Error('HTTP ' + res.status + ' / ' + result.code + ' / ' + result.msg)
  if (category && reporting) samples[category].push(performance.now() - start)
  return result.data
}
async function mapLimit(items, limit, fn) {
  let i = 0
  await Promise.all(
    Array.from({ length: limit }, async () => {
      while (i < items.length) {
        const n = i++
        await fn(items[n], n)
      }
    })
  )
}
const users = Array.from({ length: count }, (_, i) => ({
  id: 3000000 + i,
  jwt: token(3000000 + i),
  staff: i % 2 ? token(4000000 + (i % 50), true) : null,
  seq: 0,
  seen: new Map(),
  sentAt: [],
  pending: false,
  pushes: 0,
  writes: 0
}))
const question = 'How do I speak to a person?'
let stopAt = 0
function observe(promise) {
  return promise.catch((e) => {
    const key = e.message
    failures.set(key, (failures.get(key) || 0) + 1)
  })
}
async function sync(u) {
  if (u.pending) return
  u.pending = true
  try {
    let page
    do {
      page = await api(u.jwt, u.path + '?after=' + u.seq, undefined, 'read')
      for (const m of page.messages) {
        const seq = Number(m.seq)
        assert.equal(seq, u.seq + 1)
        if (m.kind === 'USER' && u.staff) assert.ok(m.body.startsWith('Question for ' + u.id + ' / '))
        if (m.kind === 'AGENT') assert.ok(m.body.startsWith('Reply to ' + u.id + ' / '))
        if (m.kind === 'AI' || m.kind === 'AGENT') {
          const started = u.sentAt.shift()
          assert.ok(started !== undefined)
          replyLatency[m.kind].push(performance.now() - started)
        }
        u.seen.set(seq, m.kind)
        u.seq = seq
      }
    } while (page.messages.length === 100)
    if (u.seq > Number(page.readSeq)) await api(u.jwt, u.path + '/read', { seq: u.seq }, 'receipt', 'PUT')
  } finally {
    u.pending = false
  }
}
async function connect(u) {
  const ws = new WebSocket(wsUrl, ['WebSocket', u.jwt])
  u.ws = ws
  await new Promise((resolve, reject) => {
    const timeout = setTimeout(() => reject(Error('WS open timeout')), 15000)
    ws.onopen = () => {
      clearTimeout(timeout)
      online++
      resolve()
    }
    ws.onerror = () => {
      clearTimeout(timeout)
      reject(Error('WS handshake failed'))
    }
  })
  ws.onclose = () => {
    online--
    if (reporting) minOnline = Math.min(minOnline, online)
  }
  ws.onmessage = (e) => {
    const data = JSON.parse(e.data)
    if (data.header?.msgId === 'p2p' && data.body?.extData?.event === 'im.updated') {
      u.pushes++
      if (reporting) void observe(sync(u))
    }
  }
}
async function write(u, index, round) {
  const body = { clientId: 'load-' + round, body: u.staff ? 'Question for ' + u.id + ' / ' + round : question }
  u.sentAt.push(performance.now())
  const m = await api(u.jwt, u.path + '/messages', body, 'write')
  // Even and odd indices exercise retries in both FAQ and human conversations.
  if (index % 20 < 2) assert.equal((await api(u.jwt, u.path + '/messages', body, 'retry')).seq, m.seq)
  if (u.staff)
    await api(
      u.staff,
      u.path.replace('/user/', '/desk/') + '/messages',
      { clientId: 'reply-' + round, body: 'Reply to ' + u.id + ' / ' + round },
      'agentWrite'
    )
  u.writes++
}
const pending = []
const replyLatency = { AI: [], AGENT: [] }
try {
  await mapLimit(users, 20, async (u, i) => {
    const session = await api(u.jwt, '/user/sessions', { language: 'en-US' })
    u.path = '/user/sessions/' + session.id
    if (u.staff) {
      const queued = await api(u.jwt, u.path + '/actions', { action: 'handoff', version: session.version })
      await api(u.staff, u.path.replace('/user/', '/desk/') + '/actions', { action: 'claim', version: queued.version })
    }
    await connect(u)
  })
  assert.equal(online, count)
  console.log('All 1000 authenticated WebSocket connections open')
  users.forEach((u) => (u.pushes = 0))
  reporting = true
  const start = performance.now()
  stopAt = start + duration
  // Independent, staggered schedules keep the write arrival rate independent of response time.
  for (const [i, u] of users.entries()) {
    pending.push(
      (async () => {
        for (let at = start + (2500 * i) / count; at < stopAt; at += 2500) {
          await delay(Math.max(0, at - performance.now()))
          if (performance.now() >= stopAt) break
          await observe(sync(u))
        }
      })()
    )
    pending.push(
      (async () => {
        for (let r = 0; r < 4; r++) {
          await delay(Math.max(0, start + 30000 * (r + i / count) - performance.now()))
          await observe(write(u, i, r))
        }
      })()
    )
  }
  const heartbeat = setInterval(
    () =>
      users.forEach((u) => {
        if (u.ws.readyState === 1) u.ws.send(JSON.stringify({ header: { msgId: 'heartbeat', flowId: String(Date.now()) }, body: {} }))
      }),
    20000
  )
  try {
    await Promise.all(pending)
  } finally {
    clearInterval(heartbeat)
  }
  const elapsed = (performance.now() - start) / 1000
  reporting = false
  const stats = Object.fromEntries(
    Object.entries(samples).map(([k, v]) => {
      v.sort((a, b) => a - b)
      return [
        k,
        { successful: v.length, perSecond: +(v.length / elapsed).toFixed(1), p95Ms: +(v[Math.ceil(0.95 * v.length) - 1] || 0).toFixed(1) }
      ]
    })
  )
  console.log(
    JSON.stringify(
      {
        windowSeconds: +elapsed.toFixed(2),
        minOnline,
        onlineAfter: online,
        usersReceivingPush: users.filter((u) => u.pushes > 0).length,
        failures: Object.fromEntries(failures),
        stats
      },
      null,
      2
    )
  )
  // Allow the final model response to reach the transcript before comparing each sequence.
  await mapLimit(users, 24, async (u) => {
    const expected = u.staff ? 10 : 8
    for (let attempt = 0; attempt < 20 && u.seq < expected; attempt++) {
      await sync(u)
      if (u.seq < expected) await delay(500)
    }
    assert.equal(u.writes, 4)
    assert.equal(u.seq, expected)
    assert.equal([...u.seen.values()].filter((v) => v === 'USER').length, 4)
    assert.equal([...u.seen.values()].filter((v) => v === (u.staff ? 'AGENT' : 'AI')).length, 4)
    assert.ok(u.pushes > 0)
  })
  for (const [kind, values] of Object.entries(replyLatency)) {
    values.sort((a, b) => a - b)
    console.log(kind + ' replies visible: ' + values.length + ', P95 ' + values[Math.ceil(0.95 * values.length) - 1].toFixed(1) + ' ms')
  }
  assert.equal(failures.size, 0)
  assert.equal(minOnline, count)
  assert.equal(online, count)
} finally {
  reporting = false
  for (const u of users) u.ws?.close()
}
