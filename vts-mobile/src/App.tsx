import React, { useCallback, useEffect, useRef, useState } from 'react'
import {
    AppState as DeviceState,
    BackHandler,
    KeyboardAvoidingView,
    Linking,
    Platform,
    ScrollView,
    StatusBar,
    Text,
    View,
} from 'react-native'
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context'
import * as SecureStore from 'expo-secure-store'
import { api, crm, Row, Session } from './api'
import { Runtime, Screen } from './context'
import { Btn, Card, Label, Locale, palette, s, useLoad, useText } from './ui'
import { Auth } from './Auth'
import { Markets } from './Markets'
import { Portfolio } from './Portfolio'
import { Wallet } from './Wallet'
import { Profile } from './Profile'
import { useFeed } from './socket'
import { Support } from './Support'

const tabs: Record<string, string> = {
    quote: '行情',
    trade: '交易',
    position: '仓位',
    'user-center': '个人中心',
}
const item = (name: string, params: Row = {}): Screen => ({ name, params })
function Tabs({ name, open }: { name: string; open: (n: string) => void }) {
    const t = useText()
    return (
        <View
            style={{
                flexDirection: 'row',
                backgroundColor: 'white',
                borderTopWidth: 1,
                borderColor: palette.line,
            }}
        >
            {Object.entries(tabs).map(([key, title]) => (
                <Text
                    key={key}
                    accessibilityRole="tab"
                    accessibilityState={{ selected: key === name }}
                    onPress={() => open(key)}
                    style={{
                        flex: 1,
                        textAlign: 'center',
                        paddingVertical: 15,
                        fontWeight: key === name ? '800' : '500',
                        color: key === name ? palette.brand : palette.muted,
                    }}
                >
                    {t(title)}
                </Text>
            ))}
        </View>
    )
}
function Client() {
    const boot = useLoad(async () => {
        await api.init()
        return true
    }, 'init')
    const [session, setSession] = useState<Session | null>(null),
        [profile, setProfile] = useState<Row>({}),
        [id, setId] = useState('')
    const [locale, setLocale] = useState('zh-CN'),
        [stack, setStack] = useState<Screen[]>([item('login')]),
        [error, setError] = useState('')
    const [profileReady, setProfileReady] = useState(false)
    const screen = stack[stack.length - 1]
    const home = (name: string) => setStack([item(name)])
    const go = (name: string, params: Row = {}) => setStack((old) => [...old, item(name, params)])
    const back = () => setStack((old) => (old.length > 1 ? old.slice(0, -1) : old))
    const refresh = useCallback(async () => {
        const uid = api.session?.user_id
        if (!uid) throw Error('请先登录')
        const info = await api.get('/api/trade-crm/crmApi/client/detail', { id: uid })
        const stored = await SecureStore.getItemAsync('vts.account.' + uid)
        if (api.session?.user_id !== uid) throw Error('登录状态已变更')
        setProfile(info)
        setId(
            (info.accountList || []).some((a: Row) => String(a.id) === stored)
                ? stored!
                : String(info.accountList?.[0]?.id ?? '')
        )
        setProfileReady(true)
        setError('')
        return info as Row
    }, [])
    useEffect(() => {
        api.onSession = setSession
        return () => {
            api.onSession = () => {}
        }
    }, [])
    useEffect(() => {
        if (boot.data) {
            setSession(api.session)
            setLocale(api.locale)
        }
    }, [boot.data])
    const uid = session?.user_id
    useEffect(() => {
        let live = true
        setProfile({})
        setId('')
        setProfileReady(false)
        setError('')
        if (!uid) {
            home('login')
            return
        }
        refresh()
            .then((info) => {
                if (live) home(info.accountList?.length ? 'quote' : 'account/create')
            })
            .catch((e) => {
                if (live) setError(e.message)
            })
        return () => {
            live = false
        }
    }, [uid, refresh])
    useEffect(() => {
        if (!uid) return
        const h = DeviceState.addEventListener('change', (v) => {
            if (v === 'active') void refresh().catch((e) => setError(e.message))
        })
        return () => h.remove()
    }, [uid, refresh])
    useEffect(() => {
        const h = BackHandler.addEventListener('hardwareBackPress', () => {
            if (stack.length <= 1) return false
            back()
            return true
        })
        return () => h.remove()
    }, [stack.length])
    useEffect(() => {
        const receive = ({ url }: { url: string }) => {
            if (!api.session || !url.startsWith('vtsmobile://kyc-result?')) return
            const bizToken =
                new URL(url).searchParams.get('BizToken') || new URL(url).searchParams.get('bizToken')
            if (bizToken) go('user-center/verify-status-face', { bizToken })
        }
        const h = Linking.addEventListener('url', receive)
        if (uid && profileReady)
            Linking.getInitialURL()
                .then((url) => {
                    if (url) receive({ url })
                })
                .catch(() => {})
        return () => h.remove()
    }, [uid, profileReady])
    const switchAccount = async (next: string) => {
        if (!uid || !profile.accountList?.some((a: Row) => String(a.id) === next))
            throw Error('交易账户不存在')
        await SecureStore.setItemAsync('vts.account.' + uid, next)
        setId(next)
        home('quote')
    }
    const setLanguage = async (l: string) => {
        if (uid) await api.post('/api/trade-crm/crmApi/user/setLanguage', { language: l }, { language: l })
        await SecureStore.setItemAsync('vts.locale', l)
        api.locale = l
        setLocale(l)
    }
    const account = profile.accountList?.find((a: Row) => String(a.id) === id) || {}
    const [notice, setNotice] = useState<Row | null>(null)
    const topics = session
        ? [
              '/000000/public/1',
              '/000000/user/' + uid,
              ...(['role', 'dept', 'post'] as const).flatMap((key) => {
                  const value = session[(key + '_id') as 'role_id' | 'dept_id' | 'post_id']
                  return value
                      ? String(value)
                            .split(',')
                            .map((id) => '/000000/' + key + '/' + id)
                      : []
              }),
          ].join(',')
        : ''
    useFeed(topics, (kind, body) => {
        if (kind === 'notice' && body?.title && (tabs[screen.name] || screen.name === 'quote/kline'))
            setNotice(body)
    })
    useEffect(() => {
        setNotice(null)
    }, [uid, screen.name])
    useEffect(() => {
        if (!notice) return
        const timer = setTimeout(() => setNotice(null), 5000)
        return () => clearTimeout(timer)
    }, [notice])
    const name = screen.name
    let content
    if (!boot.data) content = boot.status
    else if (session && !profileReady)
        content = (
            <Card>
                {error ? (
                    <>
                        <Label>{error}</Label>
                        <Btn
                            title="重试"
                            onPress={() =>
                                refresh()
                                    .then((info) =>
                                        home(info.accountList?.length ? 'quote' : 'account/create')
                                    )
                                    .catch((e) => setError(e.message))
                            }
                        />
                    </>
                ) : (
                    <Label>正在加载账户</Label>
                )}
                <Btn title="退出登录" onPress={() => api.save(null)} />
            </Card>
        )
    else if (name === 'support') content = <Support />
    else if (name.startsWith('viewer/') || name === 'user-center/language') content = <Profile />
    else if (!session) content = <Auth />
    else if (name.startsWith('quote') || name === 'trade') content = <Markets />
    else if (name.startsWith('position')) content = <Portfolio />
    else if (/^(deposit|withdraw|record\/|wallet-address|bankcard-address)/.test(name)) content = <Wallet />
    else content = <Profile />
    return (
        <Locale.Provider value={locale}>
            <Runtime.Provider
                value={{
                    screen,
                    go,
                    back,
                    home,
                    session,
                    profile,
                    account,
                    config: api.config,
                    locale,
                    switchAccount,
                    refresh,
                    setLanguage,
                }}
            >
                <SafeAreaView style={{ flex: 1, backgroundColor: palette.bg }}>
                    <StatusBar barStyle="dark-content" />
                    {notice && session && (
                        <Card>
                            <Label>{notice.title}</Label>
                            <Label>
                                {String(notice.content || '')
                                    .replace(/<[^>]*>/g, ' ')
                                    .replace(/\[[^\]]+=/g, '')
                                    .replace(/\]/g, '')}
                            </Label>
                        </Card>
                    )}
                    <View style={[s.pair, { paddingHorizontal: 16, paddingVertical: 8 }]}>
                        <Label big>{api.config?.name || 'VTS'}</Label>
                        {stack.length > 1 ? (
                            <Btn title="返回" onPress={back} />
                        ) : session && profileReady ? (
                            <Btn title={account.name || '选择账户'} onPress={() => go('account/select')} />
                        ) : null}
                    </View>
                    <KeyboardAvoidingView
                        style={{ flex: 1 }}
                        behavior={Platform.OS === 'ios' ? 'padding' : undefined}
                    >
                        <ScrollView
                            key={[uid, id, name, stack.length].join('/')}
                            keyboardShouldPersistTaps="handled"
                            contentContainerStyle={{ padding: 16, gap: 12, paddingBottom: 32 }}
                        >
                            {profileReady && !!error && <Label>{error}</Label>}
                            {content}
                        </ScrollView>
                    </KeyboardAvoidingView>
                    {session && profileReady && !!tabs[name] && <Tabs name={name} open={home} />}
                </SafeAreaView>
            </Runtime.Provider>
        </Locale.Provider>
    )
}
export default function App() {
    return (
        <SafeAreaProvider>
            <Client />
        </SafeAreaProvider>
    )
}
