import React, { useEffect, useRef, useState } from 'react'
import { accounts, api, orders, Row } from './api'
import { useApp } from './context'
import { Btn, Card, Choices, confirmAction, Details, Field, Label, useAction, useLoad } from './ui'
import { Records } from './Records'
import { usePrefs } from './preferences'
import { useFeed } from './socket'

const tradeFields = {
    id: '订单号',
    symbol: '品种',
    type: '订单类型',
    buySell: '方向',
    status: '状态',
    orderVolume: '手数',
    tradingVolume: '成交量',
    startPrice: '开仓价',
    closePrice: '平仓价',
    tradePrice: '成交价',
    limitPrice: '挂单价',
    takeProfit: '止盈',
    stopLoss: '止损',
    profit: '盈亏',
    handlingFees: '手续费',
    interestFees: '库存费',
    orderMargin: '保证金',
    createTime: '创建时间',
    finishTime: '完成时间',
}
const moneyFields = {
    id: '流水号',
    type: '类型',
    money: '金额',
    amount: '金额',
    balance: '余额',
    createTime: '创建时间',
}
const pendingTypes =
    'LIMIT_BUY_ORDER,LIMIT_SELL_ORDER,STOP_LOSS_LIMIT_BUY_ORDER,STOP_LOSS_LIMIT_SELL_ORDER,STOP_LOSS_MARKET_BUY_ORDER,STOP_LOSS_MARKET_SELL_ORDER'
const positive = (x: string) => /^\d+(\.\d+)?$/.test(x) && Number(x) > 0
function PositionAction({ row, kind }: { row: Row; kind: string }) {
    const { account, home } = useApp(),
        action = useAction(),
        { prefs } = usePrefs()
    const [mode, setMode] = useState(kind === '持仓' ? '平仓' : '修改挂单'),
        [volume, setVolume] = useState(String(row.orderVolume ?? '')),
        [limit, setLimit] = useState(String(row.limitPrice ?? ''))
    const [gain, setGain] = useState(String(row.takeProfit || '')),
        [loss, setLoss] = useState(String(row.stopLoss || '')),
        [amount, setAmount] = useState('')
    async function submit() {
        let endpoint: string, body: Row, params: Row | undefined
        const protective = { takeProfit: gain || 0, stopLoss: loss || 0 }
        if ((gain && !positive(gain)) || (loss && !positive(loss))) throw Error('止盈止损价格无效')
        if (mode === '平仓') {
            if (!positive(volume) || Number(volume) > Number(row.orderVolume)) throw Error('平仓手数无效')
            endpoint = 'createOrder'
            body = {
                executeOrderId: row.id,
                tradeAccountId: account.id,
                symbol: row.symbol,
                buySell: row.buySell === 'BUY' ? 'SELL' : 'BUY',
                type: 'MARKET_ORDER',
                orderVolume: volume,
            }
        } else if (mode === '止盈止损') {
            endpoint = 'stopProfitLoss'
            body = { bagOrderId: row.id, ...protective }
        } else if (mode === '修改挂单') {
            if (!positive(limit) || !positive(volume)) throw Error('挂单价格或手数无效')
            endpoint = 'orderEdit'
            body = { orderId: row.id, limitPrice: limit, orderVolume: volume, ...protective }
        } else if (mode === '撤单') {
            endpoint = 'orderCancel'
            body = { id: row.id }
            params = body
        } else {
            if (!positive(amount)) throw Error('金额无效')
            endpoint = mode === '追加保证金' ? 'addMargin' : 'extractMargin'
            body = { bagOrderId: row.id, [endpoint]: amount }
        }
        const summary = [
            row.symbol,
            String(row.id),
            mode === '平仓' || mode === '修改挂单' ? volume + ' 手' : '',
            mode === '修改挂单' ? limit : '',
            mode === '止盈止损' || mode === '修改挂单'
                ? 'TP ' + (gain || '—') + ' / SL ' + (loss || '—')
                : '',
            amount,
        ]
            .filter(Boolean)
            .join('\n')
        if ((mode !== '平仓' || prefs.confirmClose) && !(await confirmAction(mode, summary))) return
        await api.post(orders + endpoint, body, params)
        home('position')
    }
    return (
        <Card>
            <Label big>{row.symbol}</Label>
            <Details data={row} fields={tradeFields} />
            <Choices
                value={mode}
                onChange={setMode}
                items={
                    kind === '持仓'
                        ? [
                              '平仓',
                              '止盈止损',
                              ...(row.marginType === 'ISOLATED_MARGIN' ? ['追加保证金', '提取保证金'] : []),
                          ]
                        : ['修改挂单', '撤单']
                }
            />
            {['平仓', '修改挂单'].includes(mode) && (
                <Field label="手数" value={volume} onChange={setVolume} numeric />
            )}
            {mode === '修改挂单' && <Field label="挂单价" value={limit} onChange={setLimit} numeric />}
            {['止盈止损', '修改挂单'].includes(mode) && (
                <>
                    <Field label="止盈" value={gain} onChange={setGain} numeric />
                    <Field label="止损" value={loss} onChange={setLoss} numeric />
                </>
            )}
            {mode.includes('保证金') && <Field label="金额" value={amount} onChange={setAmount} numeric />}
            {action.status}
            <Btn primary title={mode} disabled={action.busy} onPress={() => action.run(submit)} />
        </Card>
    )
}
function Detail() {
    const { screen, account } = useApp(),
        { row, kind } = screen.params
    const data = useLoad(
        async () => (kind === '历史委托' ? api.get(orders + 'orderDetail', { id: row.id }) : row),
        String(row.id)
    )
    return (
        <>
            <Card>
                <Label big>订单详情</Label>
                {data.status}
                <Details data={data.data} fields={tradeFields} />
            </Card>
            {kind === '历史委托' && (
                <Records
                    path={orders + 'tradeRecordsPage'}
                    params={{ orderId: row.id, accountId: account.id }}
                    render={(r) => <Details data={r} fields={tradeFields} />}
                />
            )}
        </>
    )
}
export function Portfolio() {
    const { screen, account, go, refresh } = useApp(),
        action = useAction(),
        history = screen.name === 'position/record'
    const [kind, setKind] = useState(history ? '历史持仓' : '持仓'),
        [revision, setRevision] = useState(0),
        [liveAccount, setLiveAccount] = useState<Row>({})
    const [side, setSide] = useState('全部'),
        [state, setState] = useState('全部'),
        [inOut, setInOut] = useState('全部')
    const [symbol, setSymbol] = useState(''),
        [from, setFrom] = useState(''),
        [to, setTo] = useState(''),
        [filter, setFilter] = useState<Row>({})
    const timer = useRef<ReturnType<typeof setTimeout> | undefined>(undefined)
    useEffect(() => () => clearTimeout(timer.current), [])
    useFeed(account.id ? '/000000/trade/' + account.id : '', (msg, body) => {
        if (msg === 'trade' && body?.type === 'ACCOUNT') setLiveAccount(body.account || {})
        if ((msg === 'open' || msg === 'trade') && !timer.current)
            timer.current = setTimeout(() => {
                timer.current = undefined
                setRevision((v) => v + 1)
            }, 600)
    })
    const profit = useLoad<number | null>(
        async () =>
            account.id && screen.name === 'position'
                ? api.get(accounts + 'count/accountProfit', { accountId: account.id })
                : null,
        String(account.id) + screen.name,
        screen.name === 'position' ? 5000 : 0
    )
    const current = { ...account, ...liveAccount },
        money = Number(current.money),
        occupied = Number(current.margin || 0) + Number(current.isolatedMargin || 0)
    const summary = {
        ...current,
        equity: profit.data != null ? money + Number(profit.data) : undefined,
        profit: profit.data,
        margin: occupied,
        availableMargin: Number.isFinite(money)
            ? money -
              occupied +
              (current.usableAdvanceCharge === 'PROFIT_LOSS' ? Number(profit.data || 0) : 0)
            : undefined,
    }
    if (screen.name === 'position/action')
        return <PositionAction row={screen.params.row} kind={screen.params.kind} />
    if (screen.name === 'position/record/detail') return <Detail />
    const path =
        kind === '资金流水'
            ? accounts + 'moneyRecords'
            : orders +
              ({
                  持仓: 'bgaOrderPage',
                  历史持仓: 'bgaOrderPage',
                  挂单: 'orderPage',
                  止盈止损: 'orderPage',
                  历史委托: 'orderPage',
                  成交记录: 'tradeRecordsPage',
              }[kind] || 'bgaOrderPage')
    const filters: Row = { accountId: account.id, ...filter }
    if (kind === '历史委托') filters.status = filter.status || 'CANCEL,FAIL,FINISH'
    if (kind === '持仓') filters.status = 'BAG'
    if (kind === '历史持仓')
        Object.assign(filters, { status: 'FINISH', orderByField: 'finishTime', orderBy: 'DESC' })
    if (kind === '挂单' || kind === '止盈止损')
        Object.assign(filters, {
            status: 'ENTRUST',
            type: kind === '挂单' ? pendingTypes : 'STOP_LOSS_ORDER,TAKE_PROFIT_ORDER',
        })
    if (!account.id) return <Btn title="选择账户" onPress={() => go('account/select')} />
    return (
        <>
            <Card>
                <Label big>{history ? '历史记录' : '仓位'}</Label>
                <Details
                    data={summary}
                    fields={{
                        id: '账户',
                        money: '余额',
                        availableMargin: '可用保证金',
                        availableBalance: '可用余额',
                        equity: '净值',
                        margin: '保证金',
                        profit: '盈亏',
                    }}
                />
                {!history && <Btn title="历史记录" onPress={() => go('position/record')} />}
                {account.isSimulate && (
                    <Btn
                        title="模拟入金"
                        disabled={action.busy}
                        onPress={() =>
                            action.run(async () => {
                                if (await confirmAction('模拟入金', String(account.id) + ' · 10000')) {
                                    await api.post(accounts + 'rechargeSimulate', {
                                        accountId: account.id,
                                        money: 10000,
                                        type: 'DEPOSIT_SIMULATE',
                                    })
                                    await refresh()
                                }
                            })
                        }
                    />
                )}
                {action.status}
            </Card>
            <Choices
                items={
                    history ? ['历史持仓', '历史委托', '成交记录', '资金流水'] : ['持仓', '挂单', '止盈止损']
                }
                value={kind}
                onChange={(v) => {
                    setKind(v)
                    setFilter({})
                    setSide('全部')
                    setState('全部')
                    setInOut('全部')
                }}
            />
            {history && (
                <Card>
                    <Field label="品种" value={symbol} onChange={setSymbol} />
                    <Field label="起始日期" value={from} onChange={setFrom} placeholder="YYYY-MM-DD" />
                    <Field label="结束日期" value={to} onChange={setTo} placeholder="YYYY-MM-DD" />
                    <Choices items={['全部', 'BUY', 'SELL']} value={side} onChange={setSide} />
                    {kind === '历史委托' && (
                        <Choices
                            items={['全部', 'CANCEL', 'FAIL', 'FINISH']}
                            value={state}
                            onChange={setState}
                        />
                    )}{' '}
                    {kind === '成交记录' && (
                        <Choices items={['全部', 'IN', 'OUT', 'IN_OUT']} value={inOut} onChange={setInOut} />
                    )}
                    <Btn
                        title="筛选"
                        onPress={() =>
                            setFilter({
                                buySell: side === '全部' ? undefined : side,
                                status: kind === '历史委托' && state !== '全部' ? state : undefined,
                                inOut: kind === '成交记录' && inOut !== '全部' ? inOut : undefined,
                                symbol: symbol.trim(),
                                startTime: from && from + ' 00:00:00',
                                endTime: to && to + ' 23:59:59',
                            })
                        }
                    />
                </Card>
            )}
            <Records
                key={JSON.stringify([kind, account.id, filter])}
                path={path}
                params={filters}
                revision={revision}
                render={(r) => (
                    <>
                        <Details data={r} fields={kind === '资金流水' ? moneyFields : tradeFields} />
                        {kind !== '资金流水' && (
                            <Btn
                                title={kind === '持仓' || kind === '挂单' ? '管理' : '详情'}
                                onPress={() =>
                                    go(
                                        kind === '持仓' || kind === '挂单'
                                            ? 'position/action'
                                            : 'position/record/detail',
                                        { row: r, kind }
                                    )
                                }
                            />
                        )}
                    </>
                )}
            />
        </>
    )
}
