import React, { useEffect, useState } from 'react'
import * as SecureStore from 'expo-secure-store'
import { md5 } from 'js-md5'
import { api, crm, groupCode, Row } from './api'
import { useApp } from './context'
import { Btn, Card, Choices, Field, Label, useAction, useLoad } from './ui'

export async function registrationWay(): Promise<string> {
    try {
        if (process.env.EXPO_PUBLIC_VTS_GROUP) {
            const row = await api.get(crm + 'public/clientGroup/' + encodeURIComponent(groupCode), {}, false)
            if (row?.registerWay) return row.registerWay
        }
    } catch {}
    return await api.get(crm + 'public/param/trade.recharge', {}, false)
}
export async function sendCode(phone: boolean, address: string, prefix: string) {
    if (!address.trim()) throw Error('请填写联系方式')
    const body = phone ? { phone: address.trim(), phoneAreaCode: prefix } : { email: address.trim() }
    await api.post(crm + 'validateCode/custom' + (phone ? 'Phone' : 'Email'), body, body, false)
}
export function Country({ value, onChange }: { value: string; onChange: (r: Row) => void }) {
    const [open, setOpen] = useState(false),
        [search, setSearch] = useState('')
    const countries = useLoad<Row[]>(() => api.get(crm + 'public/countryList', {}, false), 'countries')
    return (
        <>
            <Btn title={value || '选择国家或地区'} onPress={() => setOpen(!open)} />
            {open && (
                <Card>
                    <Field label="搜索" value={search} onChange={setSearch} />
                    {countries.status}
                    {countries.data
                        ?.filter((c) =>
                            [c.nameCn, c.nameEn, c.nameTw, c.abbr, c.areaCode].some((v) =>
                                String(v).toLowerCase().includes(search.toLowerCase())
                            )
                        )
                        .map((c) => (
                            <Btn
                                key={c.id}
                                title={c.nameCn + '  +' + c.areaCode}
                                onPress={() => {
                                    onChange(c)
                                    setOpen(false)
                                }}
                            />
                        ))}
                </Card>
            )}
        </>
    )
}
export function Auth() {
    const { screen, go, home, config } = useApp(),
        { run, busy, status } = useAction()
    const [remember, setRemember] = useState(false)
    const [address, setAddress] = useState(''),
        [pass, setPass] = useState(''),
        [repeat, setRepeat] = useState(''),
        [code, setCode] = useState('')
    const [country, setCountry] = useState<Row>({ abbr: 'CN', areaCode: '86', nameCn: '中国' }),
        [accepted, setAccepted] = useState(false),
        [seconds, setSeconds] = useState(0)
    useEffect(() => {
        let mounted = true
        if (screen.name === 'login')
            SecureStore.getItemAsync('vts.remembered')
                .then((value) => {
                    if (mounted && value) {
                        const item = JSON.parse(value)
                        setAddress(item.address)
                        setCountry(item.country)
                        setRemember(true)
                    }
                })
                .catch(() => {})
        return () => {
            mounted = false
        }
    }, [screen.name])
    const group = useLoad<string>(registrationWay, 'registration')
    useEffect(() => {
        if (!seconds) return
        const h = setTimeout(() => setSeconds(seconds - 1), 1000)
        return () => clearTimeout(h)
    }, [seconds])
    const phone = group.data === 'PHONE',
        prefix = '+' + country.areaCode,
        method = phone ? 'Phone' : 'Email'
    const register = screen.name === 'register',
        reset = screen.name === 'forget-pwd'
    const title = register ? '注册' : reset ? '重置密码' : '登录'
    if (screen.name === 'reset-success')
        return (
            <Card>
                <Label big>密码已重置</Label>
                <Btn title="登录" primary onPress={() => home('login')} />
            </Card>
        )
    async function submit() {
        if (!address.trim() || !pass) throw Error('请填写账户和密码')
        if (register || reset) {
            if (
                pass !== repeat ||
                pass.length < 6 ||
                !/[A-Z]/.test(pass) ||
                !/[a-z]/.test(pass) ||
                !/[\W_]/.test(pass)
            )
                throw Error('两次密码须一致，至少六位，含大小写字母和特殊字符')
            if (!/^\d+$/.test(code)) throw Error('请填写验证码')
            if (register && !accepted) throw Error('请阅读并同意服务条款')
            const common = { emailOrPhone: address.trim(), validateCode: Number(code) }
            if (reset) {
                await api.post(
                    crm + 'register/forgetPassword' + method,
                    { ...common, newPassword: md5(pass) },
                    undefined,
                    false
                )
                home('reset-success')
                return
            }
            await api.post(
                crm + 'register/submit' + method,
                {
                    ...common,
                    code: groupCode,
                    country: country.abbr,
                    password: md5(pass),
                    phoneAreaCode: phone ? prefix : undefined,
                },
                undefined,
                false
            )
        }
        if (register || screen.name === 'login') {
            if (remember)
                await SecureStore.setItemAsync(
                    'vts.remembered',
                    JSON.stringify({ address: address.trim(), country })
                )
            else await SecureStore.deleteItemAsync('vts.remembered')
        }
        await api.authenticate({
            username: address.trim(),
            phoneAreaCode: phone ? prefix : '',
            password: md5(pass),
            tenanId: '000000',
            type: 'account',
            grant_type: 'password',
            scope: 'all',
        })
    }
    return (
        <>
            <Card>
                <Label big>{title}</Label>
                {group.status}
                {(phone || register) && (
                    <Country value={country.nameCn + '  +' + country.areaCode} onChange={setCountry} />
                )}
                <Field label={phone ? '手机号码' : '电子邮箱'} value={address} onChange={setAddress} />
                <Field label="密码" value={pass} onChange={setPass} secret />
                {!register && !reset && (
                    <Btn
                        title={remember ? '✓ 记住账户' : '记住账户'}
                        onPress={() => setRemember(!remember)}
                    />
                )}
                {(register || reset) && (
                    <>
                        <Field label="确认密码" value={repeat} onChange={setRepeat} secret />
                        <Field label="验证码" value={code} onChange={setCode} numeric />
                        <Btn
                            title={seconds ? seconds + ' s' : '发送验证码'}
                            disabled={busy || !!seconds || !group.data}
                            onPress={() =>
                                run(async () => {
                                    await sendCode(phone, address, prefix)
                                    setSeconds(60)
                                })
                            }
                        />
                    </>
                )}
                {register && (
                    <>
                        <Btn
                            title={(accepted ? '✓ ' : '') + '同意服务条款和隐私协议'}
                            onPress={() => setAccepted(!accepted)}
                        />
                        {['serviceTerm', 'privacyAgreement'].map((doc, i) => (
                            <Btn
                                key={doc}
                                title={i ? '隐私协议' : '服务条款'}
                                onPress={() => go('viewer/markdown', { doc })}
                            />
                        ))}
                    </>
                )}
                {status}
                <Btn title={title} disabled={busy || !group.data} primary onPress={() => run(submit)} />
                {!reset && !register && (
                    <>
                        <Btn title="忘记密码" onPress={() => go('forget-pwd')} />
                        {config.REGISTER_MODULE !== false && (
                            <Btn title="注册" onPress={() => go('register')} />
                        )}
                    </>
                )}
            </Card>
            <Choices
                items={config.HIDE_SWITCH_LANGUAGE ? ['在线客服'] : ['语言', '在线客服']}
                value=""
                onChange={(v) => go(v === '语言' ? 'user-center/language' : 'support')}
            />
        </>
    )
}
