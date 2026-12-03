import React, { useEffect, useState } from 'react'
import { Switch, View } from 'react-native'
import * as SecureStore from 'expo-secure-store'
import { useApp } from './context'
import { Card, Label, s, useAction } from './ui'
export interface TradePrefs {
    quick: boolean
    confirmOrder: boolean
    confirmClose: boolean
}
const defaults: TradePrefs = { quick: false, confirmOrder: true, confirmClose: true }
export function usePrefs() {
    const { session } = useApp(),
        key = 'vts.prefs.' + session?.user_id
    const [prefs, set] = useState(defaults)
    useEffect(() => {
        let active = true
        SecureStore.getItemAsync(key)
            .then((v) => {
                if (active) set({ ...defaults, ...(v ? JSON.parse(v) : {}) })
            })
            .catch(() => {})
        return () => {
            active = false
        }
    }, [key])
    const update = async (k: keyof TradePrefs, v: boolean) => {
        const next = { ...prefs, [k]: v }
        await SecureStore.setItemAsync(key, JSON.stringify(next))
        set(next)
    }
    return { prefs, update }
}
export function Preferences() {
    const { prefs, update } = usePrefs(),
        a = useAction()
    const labels: Record<keyof TradePrefs, string> = {
        quick: '快速交易',
        confirmOrder: '下单确认',
        confirmClose: '平仓确认',
    }
    return (
        <Card>
            {(Object.keys(labels) as (keyof TradePrefs)[]).map((k) => (
                <View key={k} style={s.pair}>
                    <Label>{labels[k]}</Label>
                    <Switch
                        accessibilityLabel={labels[k]}
                        disabled={a.busy}
                        value={prefs[k]}
                        onValueChange={(v) => a.run(() => update(k, v))}
                    />
                </View>
            ))}
            {a.status}
        </Card>
    )
}
