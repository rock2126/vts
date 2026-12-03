import React, { useMemo, useRef, useState } from 'react'
import { View } from 'react-native'
import Svg, { Line, Polyline, Rect, Text as SvgText } from 'react-native-svg'
import { Choices, Label, Details } from './ui'
export interface Candle {
    open: number
    high: number
    low: number
    close: number
    klineTime: number
    time: number
}
function average(bars: Candle[], end: number, length: number) {
    if (end + 1 < length) return
    const window = bars.slice(end - length + 1, end + 1)
    return window.reduce((sum, b) => sum + b.close, 0) / length
}
export function ChartPlot({ bars }: { bars: Candle[] }) {
    const [size, setSize] = useState(48),
        [cursor, setCursor] = useState<number | null>(null),
        [kind, setKind] = useState('蜡烛图'),
        [study, setStudy] = useState('MA 5/10/30')
    const [width, setWidth] = useState(320),
        [offset, setOffset] = useState(0)
    const [showMacd, setShowMacd] = useState(true)
    const gesture = useRef({ middle: 0, span: 0, size: 0, offset: 0 })
    const macd = useMemo(() => {
        let fast = bars[0]?.close ?? 0,
            slow = fast,
            signal = 0
        return bars.map((bar) => {
            fast += ((bar.close - fast) * 2) / 13
            slow += ((bar.close - slow) * 2) / 27
            const difference = fast - slow
            signal += ((difference - signal) * 2) / 10
            return { difference, signal, hist: difference - signal }
        })
    }, [bars])
    const end = Math.max(size, bars.length - Math.min(offset, Math.max(0, bars.length - size))),
        start = Math.max(0, end - size)
    const view = bars.slice(start, end),
        last = view[Math.min(cursor ?? view.length - 1, view.length - 1)]
    const macdView = macd.slice(start, end)
    const scale = Math.max(
        0.0000000001,
        ...macdView.flatMap((v) => [Math.abs(v.difference), Math.abs(v.signal), Math.abs(v.hist)])
    )
    const oscillatorY = (value: number) => 38 - (value / scale) * 32
    const lines = useMemo(() => {
        let ema: number | undefined
        return bars.map((b, i) => {
            ema = ema === undefined ? b.close : (b.close * 2) / 21 + ema * (1 - 2 / 21)
            const sma = average(bars, i, 20)
            if (study === 'MA 5/10/30') return [5, 10, 30].map((length) => average(bars, i, length))
            if (study === 'EMA 20') return [ema]
            if (study === 'SMA 20') return [sma]
            if (study === 'BOLL 20' && sma !== undefined) {
                const sigma = Math.sqrt(
                    bars.slice(i - 19, i + 1).reduce((sum, row) => sum + (row.close - sma) ** 2, 0) / 20
                )
                return [sma, sma + 2 * sigma, sma - 2 * sigma]
            }
            return []
        })
    }, [bars, study]).slice(start, end)
    const overlays = lines.flat().filter((v): v is number => v !== undefined)
    const high = Math.max(...view.map((b) => b.high), ...overlays),
        low = Math.min(...view.map((b) => b.low), ...overlays)
    const w = 360 / Math.max(view.length, 1),
        x = (i: number) => (i + 0.5) * w,
        y = (p: number) => 9 + ((high - p) / (high - low || 1)) * 155
    const inspect = (touch: number) =>
        setCursor(Math.max(0, Math.min(view.length - 1, Math.floor((touch / width) * view.length))))
    const points = (f: (b: Candle, i: number) => number | undefined) =>
        view
            .flatMap((b, i) => {
                const p = f(b, i)
                return p == null ? [] : [x(i) + ',' + y(p)]
            })
            .join(' ')
    return (
        <>
            <Choices items={['蜡烛图', '折线图', '美国线']} value={kind} onChange={setKind} />
            <Choices
                items={['MA 5/10/30', '无指标', 'SMA 20', 'EMA 20', 'BOLL 20']}
                value={study}
                onChange={setStudy}
            />
            <View
                onLayout={(e) => setWidth(Math.max(1, e.nativeEvent.layout.width))}
                onStartShouldSetResponder={() => !!view.length}
                onResponderGrant={(e) => {
                    const { touches, locationX } = e.nativeEvent
                    gesture.current = { middle: locationX, span: 0, size, offset }
                    if (touches.length === 1) inspect(locationX)
                }}
                onResponderMove={(e) => {
                    const touches = e.nativeEvent.touches
                    if (touches.length > 1) {
                        const span = Math.abs(touches[1].pageX - touches[0].pageX)
                        if (!gesture.current.span) {
                            gesture.current.span = span
                            gesture.current.size = size
                            return
                        }
                        setCursor(null)
                        if (span > 1)
                            setSize(
                                Math.max(
                                    12,
                                    Math.min(
                                        72,
                                        Math.round((gesture.current.size * gesture.current.span) / span)
                                    )
                                )
                            )
                    } else if (!gesture.current.span) {
                        const delta = e.nativeEvent.locationX - gesture.current.middle
                        if (Math.abs(delta) < 10) inspect(e.nativeEvent.locationX)
                        else {
                            setCursor(null)
                            setOffset(
                                Math.max(
                                    0,
                                    Math.min(
                                        bars.length - size,
                                        gesture.current.offset + Math.round((delta / width) * size)
                                    )
                                )
                            )
                        }
                    }
                }}
            >
                <Svg
                    width="100%"
                    height={180}
                    viewBox="0 0 360 180"
                    preserveAspectRatio="none"
                    pointerEvents="none"
                >
                    {[0, 1, 2, 3].map((i) => (
                        <Line
                            key={i}
                            x1={0}
                            x2={360}
                            y1={10 + i * 50}
                            y2={10 + i * 50}
                            stroke="#dce4e2"
                            strokeWidth={0.5}
                        />
                    ))}
                    {kind === '折线图' ? (
                        <Polyline
                            points={points((b) => b.close)}
                            fill="none"
                            stroke="#117666"
                            strokeWidth={1.5}
                        />
                    ) : (
                        view.map((b, i) => {
                            const color = b.close >= b.open ? '#087d67' : '#bc3b4a'
                            return (
                                <React.Fragment key={b.klineTime}>
                                    <Line x1={x(i)} x2={x(i)} y1={y(b.high)} y2={y(b.low)} stroke={color} />
                                    {kind === '美国线' ? (
                                        <>
                                            <Line
                                                x1={x(i) - w * 0.35}
                                                x2={x(i)}
                                                y1={y(b.open)}
                                                y2={y(b.open)}
                                                stroke={color}
                                            />
                                            <Line
                                                x1={x(i)}
                                                x2={x(i) + w * 0.35}
                                                y1={y(b.close)}
                                                y2={y(b.close)}
                                                stroke={color}
                                            />
                                        </>
                                    ) : (
                                        <Rect
                                            x={x(i) - w * 0.36}
                                            width={w * 0.72}
                                            y={Math.min(y(b.open), y(b.close))}
                                            height={Math.max(1, Math.abs(y(b.open) - y(b.close)))}
                                            fill={color}
                                        />
                                    )}
                                </React.Fragment>
                            )
                        })
                    )}
                    {['#aa7618', '#6763a9', '#4c86a1'].map((color, j) => (
                        <Polyline
                            key={j}
                            points={points((_, i) => lines[i]?.[j])}
                            stroke={color}
                            strokeWidth={1.1}
                            fill="none"
                        />
                    ))}
                    {cursor !== null && last && (
                        <>
                            <Line
                                x1={x(view.indexOf(last))}
                                x2={x(view.indexOf(last))}
                                y1={0}
                                y2={175}
                                stroke="#607979"
                                strokeDasharray="3 3"
                            />
                            <Line
                                x1={0}
                                x2={360}
                                y1={y(last.close)}
                                y2={y(last.close)}
                                stroke="#607979"
                                strokeDasharray="3 3"
                            />
                        </>
                    )}
                    {view.length > 0 &&
                        [high, low].map((price, i) => (
                            <SvgText key={i} x={2} y={i ? 166 : 11} fontSize={9} fill="#43505b">
                                {Number(price.toPrecision(8))}
                            </SvgText>
                        ))}
                </Svg>
            </View>
            <Choices
                items={['MACD 12/26/9', '—']}
                value={showMacd ? 'MACD 12/26/9' : '—'}
                onChange={(v) => setShowMacd(v !== '—')}
            />
            {showMacd && macdView.length > 0 && (
                <Svg width="100%" height={76} viewBox="0 0 360 76" preserveAspectRatio="none">
                    <Line x1={0} x2={360} y1={38} y2={38} stroke="#bcc9c7" />
                    {macdView.map((m, i) => (
                        <Rect
                            key={i}
                            x={x(i) - w * 0.34}
                            width={w * 0.68}
                            y={Math.min(38, oscillatorY(m.hist))}
                            height={Math.max(0.5, Math.abs(38 - oscillatorY(m.hist)))}
                            fill={m.hist >= 0 ? '#087d67' : '#bc3b4a'}
                        />
                    ))}
                    {(['difference', 'signal'] as const).map((field, j) => (
                        <Polyline
                            key={field}
                            points={macdView.map((m, i) => x(i) + ',' + oscillatorY(m[field])).join(' ')}
                            fill="none"
                            stroke={j ? '#aa7618' : '#4362b0'}
                        />
                    ))}
                </Svg>
            )}
            <Choices
                items={['←', '−', '＋', '→']}
                value=""
                onChange={(v) => {
                    setCursor(null)
                    if (v === '←' || v === '→')
                        setOffset((n) =>
                            Math.max(0, Math.min(bars.length - size, n + (v === '←' ? 12 : -12)))
                        )
                    else setSize((n) => Math.max(12, Math.min(72, n + (v === '＋' ? -12 : 12))))
                }}
            />
            {last && (
                <>
                    <Label muted>{new Date(last.klineTime).toLocaleString()}</Label>
                    <Details
                        data={last}
                        fields={{ open: '开盘', high: '最高', low: '最低', close: '收盘' }}
                    />
                </>
            )}
        </>
    )
}
