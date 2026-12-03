import React, { useEffect, useMemo, useRef, useState } from 'react'
import * as SecureStore from 'expo-secure-store'
import Big from 'big.js'
import { AdvancedChart } from './AdvancedChart'
import { ChartPlot } from './analysisChart'
import { View } from 'react-native'
import { accounts, api, orders, Row } from './api'
import { useApp } from './context'
import { Btn, Card, Choices, confirmAction, Details, Field, Label, s, useAction, useLoad } from './ui'
import { canOpen, contract, priceFromAmount } from './trading'
import { usePrefs } from './preferences'
import { tick, useFeed } from './socket'
import { Book, parseBook, Depth, ContractDetails } from './Book'
import { inContractSession } from '../../packages/trading-session.mjs'
import { quotePrices, closingQuote, formatQuotePercent } from '../../vts-client/src/utils/quotePrices'
import { applyQuote, loadChartPage } from '../../packages/kline-chart.mjs'

const periods = ['1', '5', '15', '30', '60', '240', '1D', '1W', '1M', '1Y']
type Bar = { open: number; high: number; low: number; close: number; klineTime: number; time: number }
export function Candles({ symbol, quote }: { symbol: Row; quote?: Row }) {
    const [advanced, setAdvanced] = useState(false)
    return (
        <>
            <Choices
                items={['原生图表', '高级图表']}
                value={advanced ? '高级图表' : '原生图表'}
                onChange={(v) => setAdvanced(v === '高级图表')}
            />
            {advanced ? (
                <AdvancedChart key={symbol.id} symbol={symbol} quote={quote} />
            ) : (
                <NativeCandles symbol={symbol} quote={quote} />
            )}
        </>
    )
}
function NativeCandles({ symbol, quote }: { symbol: Row; quote?: Row }) {
    const [period, setPeriod] = useState('1'),
        [end, setEnd] = useState(0)
    const page = useLoad(
        async () =>
            loadChartPage(
                (p: Row) =>
                    api.raw('/api/trade-market/marketApi/kline/symbol/klineList', 'GET', undefined, p),
                {
                    symbol: symbol.symbol,
                    resolution: period,
                    end: end || Math.floor(Date.now() / 1000),
                    size: 72,
                    first: !end,
                },
                (p: number) => Number(p.toFixed(Number(symbol.symbolDecimal ?? 5))),
                (t: number) => String(t)
            ),
        JSON.stringify([symbol.id, period, end]),
        end ? 0 : 60000
    )
    const [bars, setBars] = useState<Bar[]>([])
    useEffect(() => {
        setBars(page.data?.bars || [])
    }, [page.data])
    useEffect(() => {
        const history = page.data
        if (!quote || end || !history) return
        setBars((old) => {
            const last = old.at(-1)
            if (!last) return old
            const next = applyQuote(last, period, history.buckets, Number(quote.id), Number(quote.buy))
            return next
                ? [...(next.klineTime === last.klineTime ? old.slice(0, -1) : old), next].slice(-72)
                : old
        })
    }, [quote, period, page.data, end])
    return (
        <Card>
            <Label big>{symbol.symbol}</Label>
            <Choices
                items={periods}
                value={period}
                onChange={(v) => {
                    setPeriod(v)
                    setEnd(0)
                }}
            />
            {page.status}
            {!!bars.length && <ChartPlot key={symbol.id + period + end} bars={bars} />}
            {!page.status && !bars.length && <Label>暂无数据</Label>}
            <View style={s.row}>
                <Btn
                    title="更早"
                    disabled={!bars.length}
                    onPress={() => setEnd(Math.floor(bars[0].klineTime / 1000) - 1)}
                />
                <Btn title="最新" onPress={() => setEnd(0)} />
            </View>
        </Card>
    )
}
function Ticket({
    symbol,
    price,
    online,
    fx,
    initialSide,
    book,
}: {
    book?: Book
    symbol: Row
    price: Row
    online: boolean
    fx: Record<string, Row>
    initialSide?: string
}) {
    const { account, home } = useApp(),
        action = useAction(),
        { prefs } = usePrefs()
    const holidays = useLoad<Row>(
        () => api.get('/api/trade-core/coreApi/holiday/symbolIsHoliday', { symbols: symbol.symbol }),
        symbol.symbol,
        60000
    )
    const [side, setSide] = useState(initialSide || '买入'),
        [kind, setKind] = useState('市价单'),
        [margin, setMargin] = useState('全仓')
    const conf = contract(symbol),
        prepayment = conf.prepaymentConf
    const [spUnit, setSpUnit] = useState('价格'),
        [slUnit, setSlUnit] = useState('价格')
    const [volume, setVolume] = useState(String(conf.minTrade || '')),
        [limit, setLimit] = useState(''),
        [sl, setSl] = useState(''),
        [tp, setTp] = useState(''),
        [lev, setLev] = useState(
            String(prepayment.fixed_leverage?.leverage_multiple || prepayment.float_leverage?.min_lever || 1)
        )
    const [estimate, setEstimate] = useState('')
    const buySell = side === '买入' ? 'BUY' : 'SELL'
    const type =
        kind === '市价单'
            ? 'MARKET_ORDER'
            : (kind === '限价单' ? 'LIMIT_' : 'STOP_LOSS_MARKET_') + buySell + '_ORDER'
    const buy = buySell === 'BUY',
        entry = Number(kind === '市价单' ? (buy ? price.ask : price.bid) : limit)
    const currency = account.currencyUnit || 'USD',
        unit = conf.profitCurrency,
        rateSide = buy ? 'buy' : 'sell'
    const direct = Number(fx[unit + currency]?.[rateSide]),
        inverse = Number(fx[currency + unit]?.[rateSide])
    const conversion = unit === currency ? 1 : inverse > 0 ? 1 / inverse : direct
    const protection = (v: string, mode: string, up: boolean) =>
        !v
            ? undefined
            : mode === '价格'
            ? v
            : priceFromAmount(
                  v,
                  entry,
                  volume,
                  Number(conf.contractSize),
                  conversion,
                  up,
                  Number(symbol.symbolDecimal ?? 5)
              )
    const takeProfit = protection(tp, spUnit, buy),
        stopLoss = protection(sl, slUnit, !buy)
    const tradable = !!holidays.data && canOpen(account, symbol, buy, holidays.data[symbol.symbol] === false)
    const draft = {
        type,
        buySell,
        tradeAccountId: account.id,
        symbol: symbol.symbol,
        orderVolume: volume,
        leverageMultiple: Number(lev),
        marginType: margin === '全仓' ? 'CROSS_MARGIN' : 'ISOLATED_MARGIN',
        limitPrice: kind === '市价单' ? undefined : limit,
        takeProfit,
        stopLoss,
    }
    const validate = () => {
        const positive = (v: string) => /^\d+(\.\d+)?$/.test(v) && new Big(v).gt(0)
        if (!tradable) throw Error('当前交易权限或交易时段不允许开仓')
        if (
            prepayment.mode === 'float_leverage' &&
            (Number(lev) < Number(prepayment.float_leverage?.min_lever || 1) ||
                Number(lev) > Number(prepayment.float_leverage?.max_lever || 30))
        )
            throw Error('杠杆超出范围')
        if ((tp && !takeProfit) || (sl && !stopLoss)) throw Error('缺少汇率或合约规格')
        if (!positive(volume) || !positive(lev) || !Number.isInteger(Number(lev)))
            throw Error('请检查交易手数和杠杆')
        if (
            (conf.minTrade && new Big(volume).lt(conf.minTrade)) ||
            (conf.maxTrade && new Big(volume).gt(conf.maxTrade)) ||
            (Number(conf.tradeStep) > 0 &&
                !new Big(volume)
                    .minus(conf.minTrade || 0)
                    .mod(conf.tradeStep)
                    .eq(0))
        )
            throw Error('手数超出品种范围或步长')
        if ((kind !== '市价单' && !positive(limit)) || (sl && !positive(sl)) || (tp && !positive(tp)))
            throw Error('请检查订单价格')
        const entry = kind === '市价单' ? (buySell === 'BUY' ? price.ask : price.bid) : limit
        if (!(Number(entry) > 0) || !(Number(price.ask) > 0) || !(Number(price.bid) > 0) || !online)
            throw Error('请等待实时行情')
        if (
            kind === '限价单' &&
            (buySell === 'BUY' ? Number(limit) >= Number(price.ask) : Number(limit) <= Number(price.bid))
        )
            throw Error('限价超出有效范围')
        if (
            kind === '止损单' &&
            (buySell === 'BUY' ? Number(limit) <= Number(price.ask) : Number(limit) >= Number(price.bid))
        )
            throw Error('触发价超出有效范围')
        const reference = kind === '市价单' ? Number(buy ? price.bid : price.ask) : Number(entry)
        const distance = Number(conf.limitStopLevel || 1) * 10 ** -Number(symbol.symbolDecimal ?? 5)
        if (
            (stopLoss &&
                (buy ? Number(stopLoss) > reference - distance : Number(stopLoss) < reference + distance)) ||
            (takeProfit &&
                (buy ? Number(takeProfit) < reference + distance : Number(takeProfit) > reference - distance))
        )
            throw Error('请检查止盈止损方向')
    }
    const marginQuote = async () => {
        validate()
        const value = await api.post(orders + 'newOrderMargin', draft)
        if (value == null) throw Error('未取得保证金')
        setEstimate(String(value))
        return value
    }
    useEffect(() => setEstimate(''), [volume, lev, kind, margin, side, limit, tp, sl])
    return (
        <Card>
            <Label big>{symbol.symbol}</Label>
            <Depth book={book} onPrice={kind !== '市价单' ? setLimit : undefined} />
            <Details data={price} fields={{ bid: '卖出价', ask: '买入价' }} />
            <Choices items={['买入', '卖出']} value={side} onChange={setSide} />
            <Choices items={['市价单', '限价单', '止损单']} value={kind} onChange={setKind} />
            <Choices
                items={account.enableIsolated ? ['全仓', '逐仓'] : ['全仓']}
                value={margin}
                onChange={setMargin}
            />
            {prepayment.mode === 'float_leverage' ? (
                <Field label="杠杆" value={lev} onChange={setLev} numeric />
            ) : (
                <Details data={{ mode: prepayment.mode, lev }} fields={{ mode: '保证金模式', lev: '杠杆' }} />
            )}
            <Field label="手数" value={volume} onChange={setVolume} numeric />
            {kind !== '市价单' && <Field label="挂单价" value={limit} onChange={setLimit} numeric />}
            <Label>止损方式</Label>
            <Choices items={['价格', '金额']} value={slUnit} onChange={setSlUnit} />
            <Field label="止损" value={sl} onChange={setSl} numeric />
            <Label>止盈方式</Label>
            <Choices items={['价格', '金额']} value={spUnit} onChange={setSpUnit} />
            <Field label="止盈" value={tp} onChange={setTp} numeric />
            <Btn
                title="预估保证金"
                disabled={action.busy}
                onPress={() =>
                    action.run(async () => {
                        await marginQuote()
                    })
                }
            />
            {estimate && <Label>{estimate + ' ' + (account.currency || '')}</Label>}
            {holidays.status}
            {!tradable && <Label muted>当前不可开仓</Label>}
            {action.status}
            <Btn
                title="提交订单"
                primary
                disabled={action.busy || !online || !tradable}
                onPress={() =>
                    action.run(async () => {
                        const cost = await marginQuote()
                        if (
                            prefs.confirmOrder &&
                            !(await confirmAction(
                                '确认订单',
                                [
                                    String(account.id),
                                    symbol.symbol,
                                    side,
                                    kind,
                                    volume + ' 手',
                                    limit,
                                    stopLoss && 'SL ' + stopLoss,
                                    takeProfit && 'TP ' + takeProfit,
                                    '保证金 ' + cost,
                                ]
                                    .filter(Boolean)
                                    .join('\n')
                            ))
                        )
                            return
                        await api.post(orders + 'createOrder', draft)
                        home('position')
                    })
                }
            />
        </Card>
    )
}
export function Markets() {
    const { screen, account, go, session, config } = useApp(),
        { prefs } = usePrefs()
    const [quickSide, setQuickSide] = useState('')
    const symbolList = useLoad<Row[]>(
        () =>
            account.id
                ? api.get(accounts + 'tradeSymbolList', { accountId: account.id })
                : Promise.resolve([]),
        String(account.id)
    )
    const list = symbolList.data || [],
        chosen = list.find((v) => v.symbol === screen.params.symbol) || list[0]
    const [quotes, setQuotes] = useState<Record<string, Row>>({}),
        [depth, setDepth] = useState<Book>(),
        [search, setSearch] = useState(''),
        [category, setCategory] = useState(config.SHOW_QUOTE_CATEGORY_ALL_TAB ? '全部' : '数字货币')
    const key = 'vts.watch.' + session!.user_id + '.' + account.id
    const [stars, setStars] = useState<string[]>([]),
        action = useAction()
    useEffect(() => {
        SecureStore.getItemAsync(key)
            .then((s) => {
                if (s) setStars(JSON.parse(s))
            })
            .catch(() => {})
    }, [key])
    const topics = useMemo(
        () =>
            [
                ...list.map((v) => '/000000/symbol/' + v.symbol + '/' + v.accountGroupId),
                ...(chosen && screen.name !== 'quote'
                    ? ['/000000/depth/' + chosen.symbol + '/' + chosen.accountGroupId]
                    : []),
            ].join(','),
        [list, chosen, screen.name]
    )
    const updates = useRef<Record<string, Row>>({}),
        latestBook = useRef<Book | undefined>(undefined)
    const groupBySymbol = useMemo(
        () => new Map(list.map((v) => [v.symbol, String(v.accountGroupId)])),
        [list]
    )
    useEffect(() => {
        const t = setInterval(() => {
            const values = updates.current
            updates.current = {}
            if (Object.keys(values).length)
                setQuotes((old) => {
                    const merged = { ...old }
                    for (const [name, q] of Object.entries(values))
                        if (!merged[name] || Number(q.id) >= Number(merged[name].id)) merged[name] = q
                    return merged
                })
            if (latestBook.current) {
                setDepth(latestBook.current)
                latestBook.current = undefined
            }
        }, 180)
        return () => clearInterval(t)
    }, [])
    const live = useFeed(topics, (kind, body) => {
        if (kind === 'symbol') {
            const q = tick(body)
            if (
                q &&
                String(q.group) === groupBySymbol.get(q.symbol) &&
                !(Number(updates.current[q.symbol]?.id) > Number(q.id))
            )
                updates.current[q.symbol] = q
        }
        if (kind === 'depth') {
            const book = parseBook(body)
            if (book && book.symbol === chosen?.symbol && book.group === String(chosen.accountGroupId))
                latestBook.current = book
        }
    })
    const prices = (v: Row) => {
        const digits = Math.max(0, Math.min(12, Number(v.symbolDecimal ?? 5)))
        const data = quotePrices(quotes[v.symbol], v.symbolNewPrice, v.symbolNewTicker, digits)
        const schedule = contract(v).tradeTimeConf,
            closed = schedule.length > 0 && !inContractSession(schedule, 'trade')
        const close = closed
            ? closingQuote(
                  quotes[v.symbol],
                  v.symbolNewPrice,
                  v.symbolClosingQuote,
                  v.symbolNewTicker?.time,
                  digits
              )
            : undefined
        const ts = closed ? close?.time : quotes[v.symbol]?.id || v.symbolNewPrice?.id
        return {
            ...data,
            bid: closed ? close?.bid || '—' : data.bid,
            ask: closed ? close?.ask || '—' : data.ask,
            change: formatQuotePercent(closed ? data.closePercent : data.percent),
            time: ts ? new Date(Number(ts)).toLocaleTimeString() : undefined,
        }
    }
    function favorite(v: string) {
        void action.run(async () => {
            const next = stars.includes(v) ? stars.filter((x) => x !== v) : [...stars, v]
            await SecureStore.setItemAsync(key, JSON.stringify(next))
            setStars(next)
        })
    }
    const [visibleCount, setVisibleCount] = useState(24)
    useEffect(() => setVisibleCount(24), [category, search])
    if (!chosen)
        return (
            <Card>
                {symbolList.status || <Label>此账户暂无可交易品种</Label>}
                <Btn title="选择账户" onPress={() => go('account/select')} />
            </Card>
        )
    if (screen.name === 'quote/kline' || screen.name === 'trade')
        return (
            <>
                <Btn title="选择品种" onPress={() => go('quote/search', { target: screen.name })} />
                <Label muted>{live ? '行情已连接' : '行情连接中'}</Label>
                {screen.name === 'quote/kline' ? (
                    <>
                        <Candles symbol={chosen} quote={quotes[chosen.symbol]} />
                        <Choices
                            items={['买入', '卖出']}
                            value={quickSide}
                            onChange={(side) =>
                                prefs.quick
                                    ? setQuickSide(side)
                                    : go('trade', { symbol: chosen.symbol, side })
                            }
                        />
                        {quickSide && (
                            <Ticket
                                book={depth}
                                key={quickSide}
                                initialSide={quickSide}
                                fx={quotes}
                                symbol={chosen}
                                price={prices(chosen)}
                                online={live && !!quotes[chosen.symbol]}
                            />
                        )}
                    </>
                ) : (
                    <Ticket
                        book={depth}
                        fx={quotes}
                        initialSide={screen.params.side}
                        key={chosen.id}
                        symbol={chosen}
                        price={prices(chosen)}
                        online={live && !!quotes[chosen.symbol]}
                    />
                )}
                {screen.name === 'quote/kline' && <Depth book={depth} />}
                <ContractDetails symbol={chosen} />
            </>
        )
    const names: Record<string, string> = {
        '10': '数字货币',
        '20': '商品',
        '30': '外汇',
        '40': '指数',
        '50': '股票',
    }
    const categories = [
        '自选',
        ...(config.SHOW_QUOTE_CATEGORY_ALL_TAB ? ['全部'] : []),
        ...Object.values(names).filter((n) => n !== '股票' || config.SHOW_QUOTE_CATEGORY_ALL_TAB),
    ]
    const visible = list.filter(
        (x) =>
            (screen.name === 'quote/search' ||
                category === '全部' ||
                (category === '自选'
                    ? stars.includes(x.symbol)
                    : category === (names[String(x.classify)] || String(x.classify)))) &&
            [x.symbol, x.alias].some((v) =>
                String(v || '')
                    .toLowerCase()
                    .includes(search.toLowerCase())
            )
    )
    return (
        <>
            <Label big>行情</Label>
            {screen.name !== 'quote/search' && <Btn title="搜索品种" onPress={() => go('quote/search')} />}
            <Field label="搜索品种" value={search} onChange={setSearch} />
            <Choices items={categories} value={category} onChange={setCategory} />
            {action.status}
            {visible.slice(0, visibleCount).map((v) => (
                <Card key={v.id}>
                    <View style={s.pair}>
                        <Label big>{v.symbol}</Label>
                        <Btn
                            title={stars.includes(v.symbol) ? '★' : '☆'}
                            onPress={() => favorite(v.symbol)}
                        />
                    </View>
                    <Details
                        data={prices(v)}
                        fields={{ bid: '卖出价', ask: '买入价', change: '涨跌幅 (%)', time: '报价时间' }}
                    />
                    <View style={s.row}>
                        <Btn title="K 线" onPress={() => go('quote/kline', { symbol: v.symbol })} />
                        <Btn title="交易" onPress={() => go('trade', { symbol: v.symbol })} />
                    </View>
                </Card>
            ))}
            {visible.length > visibleCount && (
                <Btn title="更多" onPress={() => setVisibleCount((v) => v + 24)} />
            )}
            {!visible.length && <Label>暂无数据</Label>}
        </>
    )
}
