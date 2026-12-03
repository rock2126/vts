import React, { useEffect, useMemo, useRef, useState } from 'react'
import { View } from 'react-native'
import { WebView, type WebViewMessageEvent } from 'react-native-webview'
import { loadChartPage, applyQuote } from '../../packages/kline-chart.mjs'
import { api, origin, type Row } from './api'
import { useApp } from './context'
import { chartDocument, chartPeriods } from './chartDocument'
import { Label, Btn } from './ui'

export function AdvancedChart({ symbol, quote }: { symbol: Row; quote?: Row }) {
    const { locale } = useApp()
    const [attempt, setAttempt] = useState(0),
        [failed, setFailed] = useState(false)
    const web = useRef<WebView<object>>(null)
    const series = useRef(new Map<string, { last: Row; buckets: Row[] }>())
    const listeners = useRef(new Map<string, string>())
    const source = useMemo(
        () => ({
            baseUrl: origin + '/tradingview/',
            html: chartDocument(
                origin,
                symbol.symbol,
                Number(symbol.symbolDecimal ?? 5),
                locale,
                api.config.name || 'VTS'
            ),
        }),
        [symbol.symbol, symbol.symbolDecimal, locale]
    )
    const version = useRef(0)
    useEffect(() => {
        version.current++
        setFailed(false)
        series.current.clear()
        listeners.current.clear()
        return () => {
            version.current++
        }
    }, [source, attempt])
    function publish(data: Row) {
        web.current?.injectJavaScript(
            'window.receiveChartEvent?.(' + JSON.stringify(data).replace(/</g, '\\u003c') + ');true;'
        )
    }
    async function message(event: WebViewMessageEvent) {
        let msg: Row
        try {
            msg = JSON.parse(event.nativeEvent.data)
        } catch {
            return
        }
        if (!msg || typeof msg !== 'object') return
        if (msg.type === 'unavailable') {
            setFailed(true)
            return
        }
        if (msg.type === 'unsubscribe') {
            listeners.current.delete(msg.uid)
            return
        }
        if (!chartPeriods.includes(msg.period)) return
        if (msg.type === 'subscribe' && typeof msg.uid === 'string') {
            listeners.current.set(msg.uid, msg.period)
            return
        }
        if (
            msg.type !== 'history' ||
            !Number.isSafeInteger(msg.id) ||
            !Number.isSafeInteger(msg.end) ||
            msg.end <= 0
        )
            return
        const stamp = version.current
        try {
            const page = await loadChartPage(
                (params: Row) =>
                    api.raw('/api/trade-market/marketApi/kline/symbol/klineList', 'GET', undefined, params),
                {
                    symbol: symbol.symbol,
                    resolution: msg.period,
                    end: msg.end,
                    size: Math.max(2, Math.min(500, Number(msg.count) || 120)),
                    first: msg.first === true,
                },
                (price: number) =>
                    Number(price.toFixed(Math.max(0, Math.min(12, Number(symbol.symbolDecimal ?? 5))))),
                String
            )
            if (stamp !== version.current) return
            const latest = page.bars.at(-1),
                old = series.current.get(msg.period)?.last
            if (
                latest &&
                (!old ||
                    latest.klineTime > old.klineTime ||
                    (latest.klineTime === old.klineTime && !old.lastTick))
            )
                series.current.set(msg.period, { last: latest, buckets: page.buckets })
            publish({ type: 'history', id: msg.id, bars: page.bars })
        } catch {
            if (stamp === version.current) publish({ type: 'error', id: msg.id })
        }
    }
    useEffect(() => {
        if (!quote) return
        for (const period of new Set(listeners.current.values())) {
            const entry = series.current.get(period)
            if (!entry) continue
            const bar = applyQuote(entry.last, period, entry.buckets, Number(quote.id), Number(quote.buy))
            if (!bar) continue
            entry.last = bar
            listeners.current.forEach((p, uid) => {
                if (p === period) publish({ type: 'bar', uid, bar })
            })
        }
    }, [quote])
    return (
        <View style={{ height: 420 }}>
            {failed ? (
                <>
                    <Label>无法加载高级图表</Label>
                    <Btn title="重试" onPress={() => setAttempt((n) => n + 1)} />
                </>
            ) : (
                <WebView<object>
                    key={attempt}
                    ref={web}
                    source={source}
                    javaScriptEnabled
                    originWhitelist={['*']}
                    incognito
                    allowFileAccess={false}
                    allowFileAccessFromFileURLs={false}
                    allowUniversalAccessFromFileURLs={false}
                    setSupportMultipleWindows={false}
                    sharedCookiesEnabled={false}
                    thirdPartyCookiesEnabled={false}
                    onShouldStartLoadWithRequest={({ url }) =>
                        url === 'about:blank' ||
                        url === 'about:srcdoc' ||
                        url.startsWith('data:text/html') ||
                        url.startsWith('blob:' + origin + '/') ||
                        url.startsWith(origin + '/tradingview/')
                    }
                    onMessage={message}
                    onError={() => setFailed(true)}
                />
            )}
        </View>
    )
}
