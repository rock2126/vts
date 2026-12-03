import React, { useState } from 'react'
import { Pressable, Text, View } from 'react-native'
import { Btn, Card, Choices, Details, Label, palette, s } from './ui'
import { Row } from './api'
import { contract } from './trading'
import { beijingWeekStart, beijingSessions } from '../../packages/trading-session.mjs'

type Level = { price: string; amount: string }
export type Book = { asks: Level[]; bids: Level[]; symbol: string; group: string }
export function parseBook(body: any): Book | undefined {
    const parts = typeof body === 'string' ? body.split(',') : null
    if (!parts && !body?.symbol) return
    function side(data: any): Level[] {
        if (typeof data === 'string' && data.startsWith('[')) {
            try {
                data = JSON.parse(data)
            } catch {
                return []
            }
        }
        const rows =
            typeof data === 'string'
                ? data.split(';').map((v) => {
                      const [price, amount] = v.split(/[_*]/)
                      return { price, amount }
                  })
                : data
        return Array.isArray(rows)
            ? rows
                  .filter((v) => Number(v?.price) > 0 && Number(v?.amount) >= 0)
                  .map((v) => ({ price: String(v.price), amount: String(v.amount) }))
            : []
    }
    return {
        symbol: String(parts ? parts[3] : body.symbol),
        group: String(parts ? parts[4] : body.accountGroupId),
        asks: side(parts ? parts[0] : body.asks),
        bids: side(parts ? parts[1] : body.bids),
    }
}
export function Depth({ book, onPrice }: { book?: Book; onPrice?: (p: string) => void }) {
    const [mode, setMode] = useState('买卖盘')
    return (
        <Card>
            <Label big>市场深度</Label>
            <Choices items={['买卖盘', '买盘', '卖盘']} value={mode} onChange={setMode} />
            {!book && <Label muted>等待行情</Label>}
            {(['asks', 'bids'] as const).map((side) => {
                if (!book || (side === 'asks' && mode === '买盘') || (side === 'bids' && mode === '卖盘'))
                    return null
                const rows = book[side].slice(0, mode === '买卖盘' ? 10 : 20),
                    max = Math.max(...rows.map((r) => Number(r.amount)), 1)
                return (
                    <View key={side}>
                        <Label muted>{side === 'asks' ? '卖盘' : '买盘'}</Label>
                        {(side === 'asks' ? rows.reverse() : rows).map((r, i) => (
                            <Pressable
                                accessibilityRole="button"
                                disabled={!onPrice}
                                key={i}
                                style={[s.pair, { minHeight: 27 }]}
                                onPress={() => onPrice?.(r.price)}
                            >
                                <View
                                    style={{
                                        position: 'absolute',
                                        right: 0,
                                        height: 22,
                                        width: ((Number(r.amount) / max) * 100 + '%') as any,
                                        backgroundColor: side === 'asks' ? '#fae7e6' : '#dcf1e8',
                                    }}
                                />
                                <Text style={{ color: side === 'asks' ? palette.red : palette.brand }}>
                                    {r.price}
                                </Text>
                                <Text>{r.amount}</Text>
                            </Pressable>
                        ))}
                    </View>
                )
            })}
        </Card>
    )
}
export function ContractDetails({ symbol }: { symbol: Row }) {
    const [open, setOpen] = useState(false)
    const conf = contract(symbol)
    function times(ranges: number[][]) {
        const format = (n: number) =>
            String(Math.floor(n / 60)).padStart(2, '0') + ':' + String(n % 60).padStart(2, '0')
        return ranges.map(([a, b]) => format(a) + '–' + format(b)).join(', ') || '—'
    }
    return (
        <Card>
            <Btn title="合约属性" onPress={() => setOpen(!open)} />
            {open && (
                <>
                    <Details
                        data={{ ...symbol, ...conf, ...conf.prepaymentConf.fixed_margin }}
                        fields={{
                            symbol: '品种',
                            contractSize: '合约大小',
                            baseCurrency: '基准货币',
                            profitCurrency: '盈利货币',
                            symbolDecimal: '报价精度',
                            minTrade: '最小手数',
                            maxTrade: '最大手数',
                            tradeStep: '手数步长',
                            limitStopLevel: '停损级别',
                            initial_margin: '初始保证金',
                            locked_position_margin: '锁仓保证金',
                        }}
                    />
                    <Label>交易时段（北京时间）</Label>
                    {beijingSessions(conf.tradeTimeConf, beijingWeekStart()).map((d) => (
                        <Details
                            key={d.weekDay}
                            data={{ [d.weekDay]: times(d.trade) }}
                            fields={{ [d.weekDay]: d.weekDay }}
                        />
                    ))}
                </>
            )}
        </Card>
    )
}
