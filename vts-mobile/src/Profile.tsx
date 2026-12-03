import React, { useState } from 'react'
import { Linking } from 'react-native'
import * as SecureStore from 'expo-secure-store'
import { md5 } from 'js-md5'
import { accounts, api, crm, messages, oauth, origin, Row } from './api'
import { useApp } from './context'
import { Btn, Card, Choices, confirmAction, Details, Field, Label, languages, useAction, useLoad } from './ui'
import { Preferences } from './preferences'
import { availableFunds } from './trading'
import { Country, sendCode, registrationWay } from './Auth'
import { Records } from './Records'

const accountFields = {
    id: '账户编号',
    name: '账户名称',
    groupName: '账户组',
    currency: '币种',
    money: '余额',
    margin: '全仓保证金',
    isolatedMargin: '逐仓保证金',
    leverageMultiple: '杠杆',
    profit: '盈亏',
    createTime: '创建时间',
}
const identityFields = {
    firstName: '名',
    lastName: '姓',
    country: '国家',
    identificationType: '证件类型',
    identificationCode: '证件号码',
    status: '审核状态',
    remark: '审核意见',
}
function Account() {
    const { screen, go, profile, account, session, config, switchAccount, refresh, home } = useApp(),
        action = useAction(),
        name = screen.name
    const list: Row[] = profile.accountList || []
    const groups = useLoad<Row[]>(
        () => (name === 'account/create' ? api.get(crm + 'account/accountGroup') : Promise.resolve([])),
        name
    )
    const [group, setGroup] = useState<Row>(),
        [title, setTitle] = useState(name === 'account/info' ? account.name || '' : ''),
        [from, setFrom] = useState<Row>(account),
        [to, setTo] = useState<Row>(),
        [amount, setAmount] = useState('')
    if (name === 'account/transfer/detail') {
        const row = screen.params.row || screen.params
        const note = typeof row.remark === 'string' ? safeRecord(row.remark) : row.remark
        return (
            <Card>
                <Label big>划转详情</Label>
                <Details
                    data={{ ...row, ...note }}
                    fields={{
                        id: '流水号',
                        fromAccountId: '转出账户',
                        toAccountId: '转入账户',
                        money: '金额',
                        amount: '金额',
                        type: '类型',
                        createTime: '创建时间',
                    }}
                />
            </Card>
        )
    }
    if (name === 'account/transfer')
        return (
            <>
                <Card>
                    <Label big>资金划转</Label>
                    {['转出账户', '转入账户'].map((label, i) => (
                        <React.Fragment key={label}>
                            <Label>{label}</Label>
                            {list
                                .filter((r) => !r.isSimulate)
                                .map((r) => (
                                    <Btn
                                        key={r.id}
                                        title={r.name + ' · ' + r.id}
                                        primary={String(i ? to?.id : from.id) === String(r.id)}
                                        onPress={() => (i ? setTo(r) : setFrom(r))}
                                    />
                                ))}
                        </React.Fragment>
                    ))}
                    <Field label="金额" value={amount} onChange={setAmount} numeric />
                    {action.status}
                    <Btn
                        title="确认划转"
                        disabled={action.busy}
                        primary
                        onPress={() =>
                            action.run(async () => {
                                if (
                                    !from.id ||
                                    !to?.id ||
                                    from.isSimulate ||
                                    to.isSimulate ||
                                    String(from.id) === String(to.id)
                                )
                                    throw Error('请选择两个不同的真实账户')
                                if (
                                    !/^\d+(\.\d+)?$/.test(amount) ||
                                    Number(amount) <= 0 ||
                                    Number(amount) > availableFunds(from)
                                )
                                    throw Error('划转金额或可用余额不足')
                                if (
                                    !(await confirmAction(
                                        '确认划转',
                                        [
                                            from.name + ' · ' + from.id,
                                            '→ ' + to.name + ' · ' + to.id,
                                            amount + ' ' + (from.currency || ''),
                                        ].join('\n')
                                    ))
                                )
                                    return
                                await api.post(accounts + 'transfer', {
                                    fromAccountId: from.id,
                                    toAccountId: to.id,
                                    money: amount,
                                })
                                setAmount('')
                                await refresh()
                                go('account/transfer/detail', {
                                    fromAccountId: from.id,
                                    toAccountId: to.id,
                                    money: amount,
                                })
                            })
                        }
                    />
                </Card>
                <Records
                    path={accounts + 'moneyRecords'}
                    params={{ accountId: account.id, type: 'TRANSFER' }}
                    render={(r) => (
                        <>
                            <Details
                                data={r}
                                fields={{ money: '金额', type: '类型', createTime: '创建时间' }}
                            />
                            <Btn title="详情" onPress={() => go('account/transfer/detail', { row: r })} />
                        </>
                    )}
                />
            </>
        )
    if (name === 'account/create')
        return (
            <Card>
                <Label big>创建账户</Label>
                {groups.status}
                {groups.data?.map((r) => (
                    <Btn
                        key={r.id}
                        title={r.groupName || r.groupCode || String(r.id)}
                        primary={group?.id === r.id}
                        onPress={() => setGroup(r)}
                    />
                ))}
                <Field label="账户名称" value={title} onChange={setTitle} />
                {action.status}
                <Btn
                    title="创建账户"
                    primary
                    disabled={action.busy || !group || !title.trim() || config.HIDE_CREATE_ACCOUNT === true}
                    onPress={() =>
                        action.run(async () => {
                            await api.post(accounts + 'save', {
                                accountGroupId: group!.id,
                                clientId: session!.user_id,
                                name: title.trim(),
                            })
                            await refresh()
                            home('account/select')
                        })
                    }
                />
            </Card>
        )
    if (name === 'account/info')
        return (
            <Card>
                <Label big>账户详情</Label>
                <Details data={account} fields={accountFields} />
                {!config.HIDE_ACCOUNT_RENAME && (
                    <>
                        <Field label="账户名称" value={title} onChange={setTitle} />
                        <Btn
                            title="保存"
                            disabled={!title.trim() || action.busy}
                            onPress={() =>
                                action.run(async () => {
                                    await api.post(accounts + 'update', {
                                        id: account.id,
                                        name: title.trim(),
                                    })
                                    await refresh()
                                })
                            }
                        />
                    </>
                )}
                {action.status}
            </Card>
        )
    return (
        <>
            <Label big>选择账户</Label>
            {action.status}
            {list.map((r) => (
                <Card key={r.id}>
                    <Label big>{r.name}</Label>
                    <Label>{r.isSimulate ? '模拟账户' : '真实账户'}</Label>
                    <Details data={r} fields={accountFields} />
                    <Btn
                        title="切换账户"
                        disabled={action.busy || !r.enableConnect || r.status === 'DISABLED'}
                        primary
                        onPress={() => action.run(() => switchAccount(String(r.id)))}
                    />
                </Card>
            ))}
            {!config.HIDE_CREATE_ACCOUNT && <Btn title="创建账户" onPress={() => go('account/create')} />}
        </>
    )
}
function safeRecord(s: string) {
    try {
        return JSON.parse(s)
    } catch {
        return {}
    }
}
function Contact() {
    const { screen, go, profile, config, refresh, home } = useApp(),
        action = useAction(),
        password = screen.name === 'modify-password'
    const person = profile.userInfo || {}
    const lookup = password && !!config.SKIP_KYC_STEP_ONE
    const way = useLoad(() => (lookup ? registrationWay() : Promise.resolve('')), String(lookup))
    const phone = password ? (lookup ? way.data === 'PHONE' : !!person.phone) : screen.name.endsWith('phone'),
        method = phone ? 'Phone' : 'Email'
    const current = phone ? person.phone : person.email,
        changing = !!current && !password
    const [address, setAddress] = useState(password ? current || '' : ''),
        [area, setArea] = useState(String(person.phoneAreaCode || '+86')),
        [code, setCode] = useState(''),
        [old, setOld] = useState(''),
        [pass, setPass] = useState(''),
        [repeat, setRepeat] = useState('')
    if (lookup && !way.data) return <Card>{way.status}</Card>
    return (
        <Card>
            <Label big>{password ? '修改密码' : phone ? '手机号码' : '电子邮箱'}</Label>
            {current && <Label muted>{current}</Label>}
            {changing && (
                <>
                    <Btn
                        title="获取原账户验证码"
                        disabled={action.busy}
                        onPress={() =>
                            action.run(async () => {
                                await api.post(crm + 'validateCode/user' + method)
                            })
                        }
                    />
                    <Field label="原账户验证码" value={old} onChange={setOld} numeric />
                </>
            )}
            {!password && (
                <>
                    {phone && <Country value={area} onChange={(v) => setArea('+' + v.areaCode)} />}
                    <Field label={phone ? '手机号码' : '电子邮箱'} value={address} onChange={setAddress} />
                </>
            )}
            <Btn
                title="发送验证码"
                disabled={action.busy}
                onPress={() =>
                    action.run(async () => {
                        if (password) await api.post(crm + 'validateCode/user' + method)
                        else await sendCode(phone, address, area)
                    })
                }
            />
            <Field label="验证码" value={code} onChange={setCode} numeric />
            {password && (
                <>
                    <Field label="新密码" value={pass} onChange={setPass} secret />
                    <Field label="确认密码" value={repeat} onChange={setRepeat} secret />
                </>
            )}
            {action.status}
            <Btn
                title="确认"
                disabled={
                    action.busy || !code || !(password ? current : address.trim()) || (changing && !old)
                }
                primary
                onPress={() =>
                    action.run(async () => {
                        if (password) {
                            if (
                                pass !== repeat ||
                                pass.length < 6 ||
                                !/[A-Z]/.test(pass) ||
                                !/[a-z]/.test(pass) ||
                                !/[\W_]/.test(pass)
                            )
                                throw Error('请检查新密码和确认密码')
                            await api.post(crm + 'register/forgetPassword' + method, {
                                emailOrPhone: current,
                                newPassword: md5(pass),
                                validateCode: Number(code),
                            })
                            await api.save(null)
                            return
                        }
                        const body = phone
                            ? changing
                                ? {
                                      newPhone: address,
                                      newPhoneCode: Number(code),
                                      oldPhoneCode: Number(old),
                                      phoneAreaCode: area,
                                  }
                                : { phone: address, phoneAreaCode: area, phoneCode: Number(code) }
                            : changing
                            ? { newEmail: address, newEmailCode: Number(code), oldEmailCode: Number(old) }
                            : { email: address, emailCode: Number(code) }
                        await api.post(crm + 'user/' + (changing ? 'edit' : 'bind') + method, body)
                        await refresh()
                        home('user-center')
                    })
                }
            />
        </Card>
    )
}
function Identity() {
    const { screen, profile, go, refresh, config, home } = useApp(),
        action = useAction()
    const [country, setCountry] = useState<Row>({ abbr: profile.country || '' }),
        [first, setFirst] = useState(profile.firstName || ''),
        [last, setLast] = useState(profile.lastName || ''),
        [doc, setDoc] = useState(profile.identificationCode || ''),
        [kind, setKind] = useState('ID_CARD'),
        [file, setFile] = useState('')
    const name = screen.name,
        status = profile.kycAuth?.[0] || {}
    const face = useLoad(async () => {
        if (name !== 'user-center/verify-status-face') return true
        if (!screen.params.bizToken) throw Error('缺少核身回执')
        const key = 'vts.face.' + api.session?.user_id
        if ((await SecureStore.getItemAsync(key)) !== screen.params.bizToken)
            throw Error('核身回执与当前账户不匹配')
        await api.post(crm + 'face/updateFaceResult', { bizToken: screen.params.bizToken })
        await refresh()
        await SecureStore.deleteItemAsync(key)
        return true
    }, name + String(screen.params.bizToken || ''))
    if (name === 'user-center/verify-status-face')
        return (
            <Card>
                {face.status}
                {face.data && <Label>核身结果已同步</Label>}
                <Btn title="认证状态" onPress={() => go('user-center/verify-status')} />
            </Card>
        )
    if (name === 'user-center/verify-msg')
        return (
            <Card>
                <Label big>基础认证</Label>
                <Country value={country.nameCn || country.abbr} onChange={setCountry} />
                <Field label="姓" value={last} onChange={setLast} />
                <Field label="名" value={first} onChange={setFirst} />
                <Choices
                    items={config.ID_CARD_ONLY ? ['ID_CARD'] : ['ID_CARD', 'PASSPORT']}
                    value={kind}
                    onChange={setKind}
                />
                <Field label="证件号码" value={doc} onChange={setDoc} />
                {action.status}
                <Btn
                    title="提交"
                    disabled={action.busy || !country.abbr || !last.trim() || !first.trim() || !doc.trim()}
                    primary
                    onPress={() =>
                        action.run(async () => {
                            await api.post(crm + 'user/baseAuth', {
                                country: country.abbr,
                                lastName: last.trim(),
                                firstName: first.trim(),
                                identificationType: kind,
                                identificationCode: doc.trim(),
                            })
                            await refresh()
                            go('user-center/verify-document')
                        })
                    }
                />
            </Card>
        )
    if (name === 'user-center/verify-document')
        return (
            <Card>
                <Label big>高级认证</Label>
                {config.KYC_FACE || profile.clientGroup?.kycAuth === 'TENCENT_FACE_AUTH' ? (
                    <Btn
                        title="开始人脸核身"
                        disabled={action.busy}
                        onPress={() =>
                            action.run(async () => {
                                const r = await api.post(crm + 'face/getFaceAuthUrl', {
                                    idCard: profile.identificationCode,
                                    name: String(profile.lastName || '') + String(profile.firstName || ''),
                                    redirectUrl: 'vtsmobile://kyc-result',
                                })
                                const url = r?.url || r?.Url,
                                    token =
                                        r?.bizToken ||
                                        r?.BizToken ||
                                        (url && new URL(url).searchParams.get('bizToken'))
                                if (!url || !/^https:\/\//i.test(url) || !token || !api.session)
                                    throw Error('无法取得核身地址')
                                await SecureStore.setItemAsync(
                                    'vts.face.' + api.session!.user_id,
                                    String(token)
                                )
                                await Linking.openURL(url)
                            })
                        }
                    />
                ) : (
                    <>
                        <Btn
                            title="选择证件照片"
                            disabled={action.busy}
                            onPress={() =>
                                action.run(async () => {
                                    const f = await api.upload()
                                    if (f) setFile(f.name)
                                })
                            }
                        />
                        {!!file && <Label>{file.split('/').at(-1)}</Label>}
                        <Btn
                            title="提交审核"
                            primary
                            disabled={action.busy || !file}
                            onPress={() =>
                                action.run(async () => {
                                    await api.post(
                                        crm + 'user/seniorAuth',
                                        { authImgsUrl: file },
                                        { authImgsUrl: file }
                                    )
                                    await refresh()
                                    go('user-center/verify-status')
                                })
                            }
                        />
                    </>
                )}
                {action.status}
            </Card>
        )
    const passed = profile.isKycAuth,
        waiting = status.status === 'TODO'
    return (
        <Card>
            <Label big>实名认证</Label>
            <Label>
                {passed
                    ? '认证通过'
                    : waiting
                    ? '审核中'
                    : status.status === 'DISALLOW'
                    ? '审核未通过'
                    : profile.isBaseAuth
                    ? '待高级认证'
                    : '待基础认证'}
            </Label>
            <Details data={{ ...profile, ...status }} fields={identityFields} />
            {!passed && !waiting && (
                <Btn
                    title="继续认证"
                    onPress={() =>
                        go(
                            !profile.userInfo?.phone
                                ? 'user-center/bind-phone'
                                : !profile.userInfo?.email
                                ? 'user-center/bind-email'
                                : profile.isBaseAuth
                                ? 'user-center/verify-document'
                                : 'user-center/verify-msg'
                        )
                    }
                />
            )}
            {passed && <Btn title="入金" onPress={() => go('deposit')} />}
            <Btn
                title="刷新"
                disabled={action.busy}
                onPress={() =>
                    action.run(async () => {
                        await refresh()
                    })
                }
            />
            {action.status}
            <Btn title="个人中心" onPress={() => home('user-center')} />
        </Card>
    )
}
function messageContent(value: unknown) {
    return String(value ?? '')
        .replace(/<br\s*\/?\s*>/gi, '\n')
        .replace(/<[^>]*>/g, ' ')
        .replace(/\[[^\]]+=/g, '')
        .replace(/\]/g, '')
        .trim()
}
function Inbox() {
    const { screen, go } = useApp(),
        action = useAction(),
        [kind, setKind] = useState('通知'),
        [rev, setRev] = useState(0)
    const unread = useLoad<number>(
        () => api.post(messages + 'unReadSize'),
        String(rev) + String(screen.params.id),
        30000
    )
    const detail = useLoad<Row>(
        () =>
            screen.params.id ? api.get(messages + 'detail', { id: screen.params.id }) : Promise.resolve({}),
        String(screen.params.id)
    )
    if (screen.params.id)
        return (
            <Card>
                {detail.status}
                <Label big>{detail.data?.title}</Label>
                <Label muted>{detail.data?.createTime}</Label>
                <Label>{messageContent(detail.data?.content)}</Label>
            </Card>
        )
    return (
        <>
            <Label big>消息中心</Label>
            {Number(unread.data) > 0 && <Details data={{ count: unread.data }} fields={{ count: '未读' }} />}
            <Choices value={kind} items={['通知', '公告']} onChange={setKind} />
            <Btn
                title="全部已读"
                disabled={action.busy}
                onPress={() =>
                    action.run(async () => {
                        await api.post(messages + 'readAll')
                        setRev((r) => r + 1)
                    })
                }
            />
            {action.status}
            <Records
                key={kind}
                path={messages + 'my/list'}
                params={{ type: kind === '通知' ? 'SINGLE' : 'GROUP' }}
                revision={rev}
                render={(r) => (
                    <>
                        <Label>{r.title}</Label>
                        <Label>{messageContent(r.content)}</Label>
                        <Label muted>{r.createTime}</Label>
                        <Btn title="详情" onPress={() => go('user-center/message/detail', { id: r.id })} />
                    </>
                )}
            />
        </>
    )
}
function Document() {
    const { screen } = useApp(),
        doc = screen.params.doc === 'privacyAgreement' ? 'privacyAgreement' : 'serviceTerm'
    const data = useLoad<string>(async () => {
        const r = await fetch(origin + '/platform/docs/' + doc + '.md')
        if (!r.ok) throw Error('无法加载协议')
        return r.text()
    }, doc)
    return (
        <Card>
            <Label big>{doc === 'privacyAgreement' ? '隐私协议' : '服务条款'}</Label>
            {data.status}
            {data.data
                ?.split(/\n\s*\n/)
                .filter(Boolean)
                .map((p, i) => (
                    <Label key={i} big={/^# /.test(p)}>
                        {p.replace(/^#{1,6}\s*/, '').replace(/\*\*/g, '')}
                    </Label>
                ))}
        </Card>
    )
}
export function Profile() {
    const { screen, go, profile, session, config, locale, setLanguage, back } = useApp(),
        action = useAction(),
        name = screen.name
    if (name.startsWith('account/')) return <Account />
    if (name === 'viewer/markdown') return <Document />
    if (name === 'user-center/language')
        return (
            <Card>
                <Label big>语言</Label>
                {action.status}
                {Object.entries(languages).map(([l, v]) => (
                    <Btn
                        title={v}
                        primary={locale === l}
                        key={l}
                        disabled={action.busy}
                        onPress={() =>
                            action.run(async () => {
                                await setLanguage(l)
                                back()
                            })
                        }
                    />
                ))}
            </Card>
        )
    if (name === 'modify-password' || name.startsWith('user-center/bind-')) return <Contact />
    if (/verify-|kyc-webview|certification-information/.test(name)) return <Identity />
    if (name.startsWith('user-center/message')) return <Inbox />
    const links: Record<string, string> = {
        个人信息: 'person-info',
        账户详情: 'account/info',
        选择账户: 'account/select',
        创建账户: 'account/create',
        资金划转: 'account/transfer',
        入金: 'deposit',
        出金: 'withdraw',
        出入金记录: 'record/payment',
        实名认证: 'user-center/certification-information',
        消息中心: 'user-center/message',
        钱包地址: 'wallet-address',
        银行卡地址: 'bankcard-address',
        语言: 'user-center/language',
        安全设置: 'modify-password',
        在线客服: 'support',
        服务条款: 'viewer/markdown',
    }
    const person = name === 'person-info'
    const entries = person
        ? {
              手机号码: 'user-center/bind-phone',
              电子邮箱: 'user-center/bind-email',
              修改密码: 'modify-password',
              实名认证: 'user-center/certification-information',
          }
        : links
    return (
        <>
            <Card>
                <Label big>{person ? '个人信息' : '个人中心'}</Label>
                <Details
                    data={{ ...profile.userInfo, id: session?.user_id }}
                    fields={{
                        id: '用户编号',
                        account: '账户',
                        name: '姓名',
                        email: '电子邮箱',
                        phone: '手机号码',
                    }}
                />
            </Card>
            {Object.entries(entries)
                .filter(
                    ([, v]) =>
                        !(
                            (v === 'account/create' && config.HIDE_CREATE_ACCOUNT) ||
                            (v === 'account/transfer' && config.HIDE_ACCOUNT_TRANSFER) ||
                            (v === 'user-center/language' && config.HIDE_SWITCH_LANGUAGE)
                        )
                )
                .map(([label, path]) => (
                    <Btn
                        key={path}
                        title={label}
                        onPress={() => {
                            if (['deposit', 'withdraw'].includes(path)) {
                                if (!profile.userInfo?.phone) return go('user-center/bind-phone')
                                if (!profile.userInfo?.email) return go('user-center/bind-email')
                            }
                            go(path)
                        }}
                    />
                ))}
            {!person && <Preferences />}
            {!person && (
                <Btn
                    title="退出登录"
                    disabled={action.busy}
                    onPress={() =>
                        action.run(async () => {
                            if (await confirmAction('退出登录', String(profile.userInfo?.account || ''))) {
                                try {
                                    await api.raw(oauth + 'logout')
                                } finally {
                                    await api.save(null)
                                }
                            }
                        })
                    }
                />
            )}
            {action.status}
        </>
    )
}
