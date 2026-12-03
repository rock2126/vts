import React, { createContext, useContext, useEffect, useRef, useState } from 'react'
import { ActivityIndicator, Alert, Pressable, StyleSheet, Text, TextInput, View } from 'react-native'
import { api, Row } from './api'
import dictionary from './labels.json'

export const Locale = createContext('zh-CN')
export const languages: Record<string, string> = {
    'zh-CN': '简体中文',
    'zh-TW': '繁體中文',
    'en-US': 'English',
    'vi-VN': 'Tiếng Việt',
    'id-ID': 'Bahasa Indonesia',
    'th-TH': 'ไทย',
    'ms-MY': 'Bahasa Melayu',
    'ja-JP': '日本語',
}
function translate(lang: string, label: string): string {
    if (label.startsWith('✓ ')) return '✓ ' + translate(lang, label.slice(2))
    return (dictionary as Record<string, Record<string, string>>)[label]?.[lang] || label
}
export function useText() {
    const lang = useContext(Locale)
    return (label: string) => translate(lang, label)
}
export const palette = {
    ink: '#112836',
    muted: '#576d75',
    line: '#d5e0df',
    brand: '#006b60',
    paper: '#ffffff',
    bg: '#f2f6f5',
    red: '#aa353f',
}
export function Label({
    children,
    big = false,
    muted = false,
}: {
    children: React.ReactNode
    big?: boolean
    muted?: boolean
}) {
    const t = useText()
    return (
        <Text
            selectable
            style={{
                fontSize: big ? 23 : 15,
                lineHeight: big ? 30 : 22,
                fontWeight: big ? '700' : '400',
                color: muted ? palette.muted : palette.ink,
            }}
        >
            {typeof children === 'string' ? t(children) : children}
        </Text>
    )
}
export function Card({ children }: { children: React.ReactNode }) {
    return <View style={s.card}>{children}</View>
}
export function Btn({
    title,
    onPress,
    disabled,
    primary = false,
}: {
    title: string
    onPress: () => unknown
    disabled?: boolean
    primary?: boolean
}) {
    const t = useText()
    return (
        <Pressable
            accessibilityRole="button"
            accessibilityState={{ disabled: !!disabled }}
            disabled={disabled}
            onPress={onPress}
            style={({ pressed }) => [
                s.button,
                primary && { backgroundColor: palette.brand },
                (pressed || disabled) && { opacity: 0.55 },
            ]}
        >
            <Text style={{ color: primary ? 'white' : palette.brand, fontSize: 15, fontWeight: '600' }}>
                {t(title)}
            </Text>
        </Pressable>
    )
}
export function Field({
    label,
    value,
    onChange,
    secret,
    numeric,
    placeholder,
}: {
    label: string
    value: string
    onChange: (s: string) => void
    secret?: boolean
    numeric?: boolean
    placeholder?: string
}) {
    const t = useText()
    return (
        <View style={{ gap: 4 }}>
            <Label muted>{label}</Label>
            <TextInput
                accessibilityLabel={t(label)}
                value={value}
                onChangeText={onChange}
                secureTextEntry={secret}
                autoCapitalize="none"
                autoCorrect={false}
                textContentType={
                    secret
                        ? label === '新密码' || label === '确认密码'
                            ? 'newPassword'
                            : 'password'
                        : label === '电子邮箱'
                        ? 'emailAddress'
                        : label === '验证码'
                        ? 'oneTimeCode'
                        : undefined
                }
                keyboardType={numeric ? 'decimal-pad' : 'default'}
                placeholder={placeholder}
                placeholderTextColor="#718781"
                style={s.input}
            />
        </View>
    )
}
export function Choices({
    items,
    value,
    onChange,
}: {
    items: readonly string[]
    value: string
    onChange: (v: string) => void
}) {
    return (
        <View style={s.row}>
            {items.map((v) => (
                <Btn key={v} title={v} primary={v === value} onPress={() => onChange(v)} />
            ))}
        </View>
    )
}
export function Details({ data, fields }: { data?: Row; fields: Record<string, string> }) {
    return (
        <>
            {Object.entries(fields)
                .filter(([k]) => data?.[k] != null && data[k] !== '' && typeof data[k] !== 'object')
                .map(([k, name]) => (
                    <View key={k} style={s.pair}>
                        <Label muted>{name}</Label>
                        <Text selectable style={{ flexShrink: 1, color: palette.ink, textAlign: 'right' }}>
                            {String(data![k])}
                        </Text>
                    </View>
                ))}
        </>
    )
}
export function useAction() {
    const [busy, setBusy] = useState(false),
        [error, setError] = useState('')
    const t = useText()
    const pending = useRef(false)
    const run = async (fn: () => Promise<void>) => {
        if (pending.current) return
        pending.current = true
        setBusy(true)
        setError('')
        try {
            await fn()
        } catch (e) {
            setError(e instanceof Error ? e.message : String(e))
        } finally {
            pending.current = false
            setBusy(false)
        }
    }
    const status = (
        <>
            {busy && <ActivityIndicator />}
            {!!error && (
                <Text accessibilityRole="alert" style={{ color: palette.red }}>
                    {t(error)}
                </Text>
            )}
        </>
    )
    return { busy, run, status }
}
export function useLoad<T>(load: () => Promise<T>, key: string, interval = 0) {
    const [state, set] = useState<{ key: string; data?: T; error?: string }>({ key: '' })
    const [attempt, retry] = useState(0)
    const fn = useRef(load)
    fn.current = load
    useEffect(() => {
        let live = true,
            timer: ReturnType<typeof setTimeout>
        const read = async () => {
            try {
                const data = await fn.current()
                if (live) set({ key, data })
            } catch (e) {
                if (live)
                    set((old) => ({
                        ...old,
                        key,
                        data: old.key === key ? old.data : undefined,
                        error: e instanceof Error ? e.message : String(e),
                    }))
            } finally {
                if (live && interval) timer = setTimeout(read, interval)
            }
        }
        void read()
        return () => {
            live = false
            clearTimeout(timer)
        }
    }, [key, attempt, interval])
    const data = state.key === key ? state.data : undefined
    const error = state.key === key ? state.error : undefined
    const reload = () => retry((n) => n + 1)
    const status = error ? (
        <>
            <Label>{error}</Label>
            <Btn title="重试" onPress={reload} />
        </>
    ) : data === undefined ? (
        <ActivityIndicator />
    ) : null
    return { data, status, reload }
}
export function confirmAction(title: string, body: string): Promise<boolean> {
    return new Promise((resolve) =>
        Alert.alert(
            translate(api.locale, title),
            translate(api.locale, body),
            [
                { text: translate(api.locale, '取消'), style: 'cancel', onPress: () => resolve(false) },
                { text: translate(api.locale, '确认'), onPress: () => resolve(true) },
            ],
            { cancelable: true, onDismiss: () => resolve(false) }
        )
    )
}
export const s = StyleSheet.create({
    card: {
        padding: 16,
        backgroundColor: palette.paper,
        borderRadius: 14,
        gap: 12,
        borderWidth: StyleSheet.hairlineWidth,
        borderColor: palette.line,
    },
    row: { flexDirection: 'row', flexWrap: 'wrap', gap: 8, alignItems: 'center' },
    pair: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', gap: 12 },
    button: {
        minHeight: 42,
        alignItems: 'center',
        justifyContent: 'center',
        backgroundColor: '#e4f0ed',
        borderRadius: 8,
        paddingHorizontal: 13,
        paddingVertical: 8,
    },
    input: {
        backgroundColor: '#fff',
        color: palette.ink,
        borderColor: '#9bb2b0',
        borderWidth: 1,
        borderRadius: 8,
        paddingHorizontal: 12,
        minHeight: 46,
        fontSize: 16,
    },
})
