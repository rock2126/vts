import { test } from 'node:test'
import assert from 'node:assert/strict'
import { createRequire } from 'node:module'
const require = createRequire(import.meta.url)
const { React, renderer, mount, label, press, field, storage } = require('./native-harness.cjs')
const { Runtime } = require('../src/context.ts')
const { api, VtsApi, decode } = require('../src/api.ts')
const { contract, canOpen, availableFunds, priceFromAmount } = require('../src/trading.ts')
const { Wallet } = require('../src/Wallet.tsx')
const { Portfolio } = require('../src/Portfolio.tsx')
const { Auth } = require('../src/Auth.tsx')
const { tick } = require('../src/socket.ts')
const id = '9223372036854775806',
    other = '9223372036854775805'
const session = {
    user_id: '10',
    access_token: 'fixture',
    refresh_token: 'fixture-r',
    token_type: 'Bearer',
    expiresAt: Date.now() + 3600000,
}
const cfg = {
    CLIENT_ID_H5: 'fixture-client',
    CLIENT_SECRET_H5: 'fixture-value',
    ws: 'wss://example.invalid',
    REGISTER_MODULE: true,
}
const account = { id, money: 500, margin: 50, isolatedMargin: 20, name: 'Fixture' }
function setup(handler) {
    const calls = []
    api.config = cfg
    api.session = session
    api.onSession = () => {}
    global.fetch = async (url, opts = {}) => {
        const u = new URL(url),
            body = opts.body ? JSON.parse(opts.body) : undefined
        calls.push({ path: u.pathname, query: Object.fromEntries(u.searchParams), body, method: opts.method })
        const data = await handler(u.pathname, body, u.searchParams)
        return new Response(JSON.stringify(data), { status: 200 })
    }
    return calls
}
async function screen(Component, name, params = {}, extra = {}) {
    const navigation = []
    const runtime = {
        screen: { name, params },
        account,
        profile: { accountList: [account], userInfo: { email: 'fixture@example.invalid' } },
        session,
        config: cfg,
        locale: 'zh-CN',
        go: (n, p) => navigation.push([n, p]),
        home: (n) => navigation.push([n]),
        back() {},
        refresh: async () => ({}),
        ...extra,
    }
    const view = await mount(
        React.createElement(Runtime.Provider, { value: runtime }, React.createElement(Component))
    )
    return { view, navigation, close: () => renderer.act(async () => view.unmount()) }
}
test('preserve unquoted long IDs, decimal prices and quote group', () => {
    assert.deepEqual(decode('{"id":9223372036854775806,"price":1.25}'), { id, price: 1.25 })
    assert.equal(tick('123,1.25,1,1.28,3,FX-EURUSD,EURUSD,' + id).group, id)
})
test('apply trade permissions, session clock and holiday', () => {
    const symbol = {
        symbolConf: {
            tradeTimeConf: JSON.stringify({ MONDAY: { timeZone: 'UTC', price: [{ start: 60, end: 120 }] } }),
        },
    }
    const enabled = { enableTrade: true, isTrade: true }
    const date = new Date('2026-11-30T01:45:00Z')
    assert.equal(contract(symbol).tradeTimeConf[0].price.join(','), '60,120')
    assert.equal(canOpen(enabled, symbol, true, false, date), true)
    assert.equal(canOpen(enabled, symbol, true, true, date), false)
    assert.equal(canOpen({ ...enabled, isTrade: false }, symbol, true, false, date), false)
    assert.equal(availableFunds(account, -25), 405)
    assert.equal(availableFunds(account, 25), 430)
    assert.equal(priceFromAmount('50', 100, '2', 10, 1, true, 2), '102.50')
})
test('one refresh for concurrent requests, sign-out invalidates an in-flight refresh', async () => {
    let release,
        refreshes = 0
    const client = new VtsApi()
    client.config = cfg
    client.session = { ...session, expiresAt: 1 }
    setup(async (path) => {
        if (path.endsWith('/token')) {
            refreshes++
            await new Promise((ok) => {
                release = ok
            })
            return { ...session, access_token: 'fixture-new', expires_in: 300 }
        }
        return { code: 200, data: [] }
    })
    const a = client.ready(),
        b = client.ready()
    await client.save(null)
    release()
    await Promise.all([assert.rejects(a), assert.rejects(b)])
    assert.equal(refreshes, 1)
    assert.equal(client.session, null)
})
test('native registration method follows global configuration unless group supplied', async () => {
    const calls = setup((path) => ({ code: 200, data: path.endsWith('countryList') ? [] : 'PHONE' }))
    const { view, close } = await screen(Auth, 'login', {}, { session: null })
    try {
        assert.ok(view.root.findAllByType('TextInput').some((n) => n.props.accessibilityLabel === '手机号码'))
        assert.ok(calls.some((r) => r.path.endsWith('/param/trade.recharge')))
    } finally {
        await close()
    }
})
test('reopen pending chain deposit before creating any order', async () => {
    const calls = setup((path) => ({
        code: 200,
        data: path.endsWith('getOrderDetail') ? { id: other, address: 'fixture-address' } : {},
    }))
    const { view, navigation, close } = await screen(Wallet, 'deposit/process', {
        method: { channelId: '8', paymentType: 'CHAIN' },
    })
    try {
        await press(view, '继续')
        assert.equal(navigation[0][0], 'deposit/wait')
        assert.equal(navigation[0][1].id, other)
        assert.equal(calls.filter((r) => r.method === 'POST').length, 0)
        assert.equal(calls[0].query.tradeAccountId, id)
    } finally {
        await close()
    }
})
test('create one OTC deposit after query and confirmation', async () => {
    const calls = setup((path) => ({ code: 200, data: path.endsWith('/create') ? { id: other } : null }))
    const { view, navigation, close } = await screen(Wallet, 'deposit/process', {
        method: { channelId: '8', paymentType: 'OTC', singleAmountMin: 1, singleAmountMax: 100 },
    })
    try {
        await field(view, '金额', '1.0000001')
        await press(view, '继续')
        assert.equal(calls.length, 0)
        await field(view, '金额', '2.34')
        await press(view, '继续')
        assert.equal(navigation[0][0], 'deposit/otc')
        assert.deepEqual(calls.find((c) => c.method === 'POST').body, {
            tradeAccountId: id,
            channelId: '8',
            baseOrderAmount: '2.34',
        })
    } finally {
        await close()
    }
})
test('partial close reverses side and preserves position and account IDs', async () => {
    const calls = setup(() => ({ code: 200, data: {} })),
        row = { id: other, symbol: 'EURUSD', orderVolume: '1', buySell: 'BUY' }
    const { view, close } = await screen(Portfolio, 'position/action', { row, kind: '持仓' })
    try {
        await field(view, '手数', '0.25')
        const buttons = view.root.findAllByType('Pressable').filter((n) => label(n) === '平仓')
        await renderer.act(async () => {
            await buttons.at(-1).props.onPress()
        })
        assert.deepEqual(calls.find((r) => r.path.endsWith('createOrder')).body, {
            executeOrderId: other,
            tradeAccountId: id,
            symbol: 'EURUSD',
            buySell: 'SELL',
            type: 'MARKET_ORDER',
            orderVolume: '0.25',
        })
    } finally {
        await close()
    }
})
test('network loss after a financial POST never resubmits', async () => {
    let hits = 0
    setup(() => {
        hits++
        throw Error('disconnected')
    })
    await assert.rejects(
        api.post('/api/trade-payment/paymentClient/withdrawl/create', { tradeAccountId: id }),
        /尚未确认/
    )
    assert.equal(hits, 1)
    storage.clear()
})

test('normal entry logs in, loads owned accounts, selects a symbol and submits a market order through the native ticket', async () => {
    const { default: App } = require('../src/App.tsx')
    const previousGroup = process.env.EXPO_PUBLIC_VTS_GROUP
    process.env.EXPO_PUBLIC_VTS_GROUP = 'STANDARD'
    const oldWebSocket = global.WebSocket
    const sockets = []
    global.WebSocket = class {
        constructor() {
            sockets.push(this)
        }
        send() {}
        close() {}
    }
    const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']
    const tradeTimeConf = Object.fromEntries(
        days.map((day) => [day, { timeZone: 'UTC', price: [{ start: 0, end: 1440 }] }])
    )
    const calls = setup((path) => {
        if (path === '/platform/config.json') return cfg
        if (path.endsWith('/STANDARD')) return { code: 200, data: { registerWay: 'EMAIL' } }
        if (path.endsWith('countryList')) return { code: 200, data: [] }
        if (path.endsWith('/token')) return { ...session, expires_in: 900 }
        if (path.endsWith('/client/detail'))
            return {
                code: 200,
                data: {
                    accountList: [{ ...account, enableTrade: true, isTrade: true, enableConnect: true }],
                    userInfo: { email: 'fixture@example.invalid' },
                },
            }
        if (path.endsWith('tradeSymbolList'))
            return {
                code: 200,
                data: [
                    {
                        id: '100',
                        symbol: 'EURUSD',
                        classify: '30',
                        accountGroupId: '7',
                        symbolDecimal: 5,
                        symbolConf: { minTrade: 0.01, tradeStep: 0.01, tradeTimeConf },
                    },
                ],
            }
        if (path.endsWith('newOrderMargin')) return { code: 200, data: 20 }
        if (path.endsWith('symbolIsHoliday')) return { code: 200, data: { EURUSD: true } }
        return { code: 200, data: {} }
    })
    storage.clear()
    api.session = null
    const view = await mount(React.createElement(App))
    try {
        await field(view, '电子邮箱', 'fixture@example.invalid')
        await field(view, '密码', 'demo-only')
        await press(view, '登录')
        const token = calls.find((c) => c.path.endsWith('/token'))
        assert.equal(token.query.password, require('js-md5').md5('demo-only'))
        assert.equal(token.query.username, 'fixture@example.invalid')
        const tab = view.root
            .findAllByType('Text')
            .find((n) => n.props.accessibilityRole === 'tab' && n.children.includes('交易'))
        await renderer.act(async () => {
            tab.props.onPress()
        })
        assert.ok(view.root.findAllByType('TextInput').some((n) => n.props.accessibilityLabel === '手数'))
        assert.ok(calls.some((c) => c.path.endsWith('tradeSymbolList') && c.query.accountId === id))
        await renderer.act(async () => {
            const ws = sockets.at(-1)
            ws.onopen()
            ws.onmessage({
                data: JSON.stringify({
                    header: { msgId: 'symbol' },
                    body: Date.now() + ',1.1,0,1.2,0,source,EURUSD,7',
                }),
            })
            await new Promise((resolve) => setTimeout(resolve, 220))
        })
        await field(view, '手数', '0.10')
        await press(view, '提交订单')
        const orders = calls.filter((c) => c.path.endsWith('createOrder'))
        assert.equal(
            orders.length,
            1,
            view.root
                .findAllByType('Text')
                .flatMap((n) => n.children.filter((x) => typeof x === 'string'))
                .join(' ')
        )
        assert.equal(orders[0].body.tradeAccountId, id)
        assert.equal(orders[0].body.type, 'MARKET_ORDER')
        assert.equal(orders[0].body.orderVolume, '0.10')
        assert.equal(orders[0].body.buySell, 'BUY')
        assert.ok(calls.findIndex((c) => c.path.endsWith('newOrderMargin')) < calls.indexOf(orders[0]))
    } finally {
        global.WebSocket = oldWebSocket
        await renderer.act(async () => view.unmount())
        api.session = null
        storage.clear()
        if (previousGroup === undefined) delete process.env.EXPO_PUBLIC_VTS_GROUP
        else process.env.EXPO_PUBLIC_VTS_GROUP = previousGroup
    }
})
test('withdrawal uses actual channel, account and verified contact, order submitted only after review', async () => {
    const { md5 } = require('js-md5')
    const calls = setup(() => ({ code: 200, data: { id: other } }))
    const draft = {
        channelId: '42',
        tradeAccountId: id,
        baseOrderAmount: '8.25',
        address: 'fixture-destination',
    }
    const { view, navigation, close } = await screen(Wallet, 'withdraw/preview', {
        draft,
        method: { paymentType: 'CHAIN', symbol: 'USDT', baseCurrency: 'USD' },
        net: '8',
        fee: '0.25',
    })
    try {
        await field(view, '验证码', '123456')
        await field(view, '密码', 'demo-only')
        await press(view, '确认出金')
        assert.deepEqual(calls.find((c) => c.path.endsWith('withdrawl/create')).body, {
            ...draft,
            phoneCode: '123456',
            password: md5('demo-only'),
        })
        assert.equal(navigation[0][0], 'withdraw/wait')
    } finally {
        await close()
    }
})
test('identity verification persists base details and advances only on success', async () => {
    const { Profile } = require('../src/Profile.tsx')
    const calls = setup((path) => ({ code: 200, data: path.endsWith('countryList') ? [] : {} }))
    const { view, navigation, close } = await screen(
        Profile,
        'user-center/verify-msg',
        {},
        { profile: { country: 'SG' } }
    )
    try {
        await field(view, '姓', 'Demo')
        await field(view, '名', 'Fixture')
        await field(view, '证件号码', 'fixture-id')
        await press(view, '提交')
        assert.deepEqual(calls.find((c) => c.path.endsWith('baseAuth')).body, {
            country: 'SG',
            lastName: 'Demo',
            firstName: 'Fixture',
            identificationType: 'ID_CARD',
            identificationCode: 'fixture-id',
        })
        assert.equal(navigation[0][0], 'user-center/verify-document')
    } finally {
        await close()
    }
})
test('account transfer submits decimal and two owned accounts only after confirmation', async () => {
    const { Profile } = require('../src/Profile.tsx')
    const calls = setup(() => ({ code: 200, data: { records: [], total: 0 } }))
    const recipient = { ...account, id: other, name: 'Recipient' }
    const { view, navigation, close } = await screen(
        Profile,
        'account/transfer',
        {},
        { profile: { accountList: [account, recipient] } }
    )
    try {
        const candidates = view.root
            .findAllByType('Pressable')
            .filter((n) => label(n) === 'Recipient · ' + other)
        await renderer.act(async () => candidates.at(-1).props.onPress())
        await field(view, '金额', '12.34')
        await press(view, '确认划转')
        assert.deepEqual(calls.find((c) => c.path.endsWith('/transfer')).body, {
            fromAccountId: id,
            toAccountId: other,
            money: '12.34',
        })
        assert.equal(navigation[0][0], 'account/transfer/detail')
    } finally {
        await close()
    }
})
test('support retries reuse the message ID and retain the text when delivery is uncertain', async () => {
    const { Support } = require('../src/Support.tsx')
    const thread = { id: 'test-thread', customer: '10', kind: 'SUPPORT', state: 'AI', version: 1 }
    let sends = 0
    const calls = setup((path) => {
        if (path.endsWith('/messages') && ++sends === 1) throw Error('connection lost')
        if (path.endsWith('/sessions')) return { code: 200, data: thread }
        if (path.endsWith('/questions')) return { code: 200, data: [] }
        return { code: 200, data: { session: thread, messages: [], readSeq: 0, otherReadSeq: 0 } }
    })
    const { view, close } = await screen(Support, 'support')
    try {
        await field(view, '消息', 'fixture message')
        await press(view, '发送')
        await press(view, '发送')
        const sent = calls.filter((x) => x.path.endsWith('/messages'))
        assert.equal(sent.length, 2)
        assert.equal(sent[0].body.clientId, sent[1].body.clientId)
        assert.equal(sent[0].body.body, 'fixture message')
    } finally {
        await close()
    }
})
test('a face callback belonging to a different session never reaches the backend', async () => {
    const { Profile } = require('../src/Profile.tsx')
    const calls = setup(() => ({ code: 200, data: {} }))
    storage.set('vts.face.' + session.user_id, 'expected-receipt')
    const { view, close } = await screen(Profile, 'user-center/verify-status-face', {
        bizToken: 'unrelated-receipt',
    })
    try {
        assert.equal(calls.filter((c) => c.path.endsWith('updateFaceResult')).length, 0)
        assert.ok(
            view.root.findAllByType('Text').some((n) => n.children.includes('核身回执与当前账户不匹配'))
        )
    } finally {
        await close()
        storage.clear()
    }
})
test('advanced chart uses the configured site and native history and tick callbacks', async () => {
    const vm = require('node:vm')
    const { chartDocument } = require('../src/chartDocument.ts')
    const html = chartDocument('https://site.example', 'EURUSD', 5, 'zh-CN', 'VTS')
    const outgoing = []
    let options
    const scope = {
        window: { ReactNativeWebView: { postMessage: (v) => outgoing.push(JSON.parse(v)) } },
        setTimeout,
        TradingView: {
            widget: class {
                constructor(config) {
                    options = config
                }
                onChartReady() {}
            },
        },
    }
    vm.runInNewContext(html.match(/<script>([\s\S]*?)<\/script>/)[1] + ';start()', scope)
    assert.equal(options.library_path, 'https://site.example/tradingview/charting_library/')
    let history, tick
    options.datafeed.getBars(
        {},
        '5',
        { to: 1600000000, countBack: 60, firstDataRequest: true },
        (bars) => {
            history = bars
        },
        () => assert.fail()
    )
    assert.equal(outgoing[0].period, '5')
    assert.equal(outgoing[0].first, true)
    scope.window.receiveChartEvent({ type: 'history', id: outgoing[0].id, bars: [{ close: 1.2 }] })
    assert.equal(history[0].close, 1.2)
    options.datafeed.subscribeBars(
        {},
        '5',
        (bar) => {
            tick = bar.close
        },
        'stream'
    )
    scope.window.receiveChartEvent({ type: 'bar', uid: 'stream', bar: { close: 1.3 } })
    assert.equal(tick, 1.3)
    options.datafeed.unsubscribeBars('stream')
    scope.window.receiveChartEvent({ type: 'bar', uid: 'stream', bar: { close: 1.4 } })
    assert.equal(tick, 1.3)
})
