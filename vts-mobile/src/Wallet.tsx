import React, { useState, useEffect } from 'react'
import { Share } from 'react-native'
import * as Clipboard from 'expo-clipboard'
import QRCode from 'react-native-qrcode-svg'
import { md5 } from 'js-md5'
import { availableFunds } from './trading'
import { accounts, api, decode, payment, Row } from './api'
import { useApp } from './context'
import { Btn, Card, Choices, confirmAction, Details, Field, Label, useAction, useLoad } from './ui'
import { Records } from './Records'
import { useFeed } from './socket'
import { sendCode, registrationWay } from './Auth'
import { createTransferPreview } from '../../packages/transfer-preview'
import { isOwnedDepositAccountId } from '../../vts-client/src/utils/depositAccount'
import {
    acceptsDepositAmount,
    paymentNetworkName,
    paymentMethodId,
} from '../../vts-client/src/utils/paymentFlow'

const preview = createTransferPreview(2, (x) => x.toFixed(2))
const fields = {
    id: '订单号',
    orderNo: '订单编号',
    account: '账户',
    tradeAccountId: '交易账户',
    status: '订单状态',
    certificateStatus: '凭证状态',
    channelRevealName: '渠道',
    channelName: '渠道',
    baseOrderAmount: '订单金额',
    baseHandlingFee: '手续费',
    baseReceiptAmount: '到账金额',
    receiptAmount: '到账金额',
    baseCurrency: '基准货币',
    symbol: '币种',
    createTime: '创建时间',
    userName: '收款人',
    bankName: '银行',
    bankCard: '银行卡号',
    remark: '备注',
}
const summary = {
    channelRevealName: '渠道',
    symbol: '币种',
    singleAmountMin: '单笔最低',
    singleAmountMax: '单笔最高',
    baseCurrency: '基准货币',
    exchangeRate: '汇率',
}
function Methods({ withdraw }: { withdraw: boolean }) {
    const { go, profile, account, locale } = useApp()
    const methods = useLoad<Row>(
        () =>
            api.get(payment + 'common/fundsMethodPageList', {
                fundsType: withdraw ? 'WITHDRAWAL' : 'DEPOSIT',
                current: 1,
                size: 1000,
                language: locale.replace('-', '').toUpperCase(),
            }),
        locale + withdraw
    )
    const allowed =
        profile.clientGroup?.kycAuth === 'NOT' || (withdraw ? profile.isKycAuth : profile.isBaseAuth)
    const owned = isOwnedDepositAccountId(account.id, profile.accountList || [])
    return (
        <>
            <Card>
                <Label big>{withdraw ? '出金' : '入金'}</Label>
                <Details
                    data={account}
                    fields={{ id: '交易账户', name: '账户名称', money: '余额', currency: '币种' }}
                />
                <Btn title="出入金记录" onPress={() => go('record/payment', { withdraw })} />
                {!owned && <Btn title="选择真实账户" onPress={() => go('account/select')} />}
                {!allowed && <Btn title="实名认证" onPress={() => go('user-center/verify-status')} />}
            </Card>
            {methods.status}
            {methods.data?.records?.map((m: Row) => (
                <Card key={paymentMethodId(m as any)}>
                    <Label big>{paymentNetworkName(m as any)}</Label>
                    <Details data={m} fields={summary} />
                    <Btn
                        title="继续"
                        disabled={!allowed || !owned}
                        onPress={() => go((withdraw ? 'withdraw' : 'deposit') + '/process', { method: m })}
                    />
                </Card>
            ))}
            {methods.data && !methods.data.records?.length && <Label>暂无可用渠道</Label>}
        </>
    )
}
function Form({ withdraw }: { withdraw: boolean }) {
    const { screen, account, profile, go } = useApp(),
        action = useAction(),
        m = screen.params.method,
        chain = m.paymentType === 'CHAIN'
    const [amount, setAmount] = useState(''),
        [address, setAddress] = useState(''),
        [bank, setBank] = useState(''),
        [card, setCard] = useState('')
    const saved = useLoad<Row[]>(
        async () =>
            withdraw
                ? (
                      await api.get(
                          payment + (chain ? 'withdrawalAddress' : 'withdrawalBank') + '/pageList',
                          { size: 100, current: 1 }
                      )
                  ).records
                : [],
        'saved'
    )
    const fee = preview.transferHandlingFee(Number(amount), m),
        net = withdraw
            ? preview.withdrawCountTransferCurr(Number(amount), m)
            : preview.depositTransferCurr(Number(amount), m)
    async function next() {
        const id = String(account.id),
            channelId = paymentMethodId(m)
        if (!isOwnedDepositAccountId(id, profile.accountList || [])) throw Error('请选择本人真实账户')
        if ((withdraw || !chain) && !acceptsDepositAmount(m, amount))
            throw Error('请检查单笔金额范围和小数位数')
        const data = { tradeAccountId: id, channelId, baseOrderAmount: amount || undefined }
        if (withdraw) {
            const profit = await api.get(accounts + 'count/accountProfit', { accountId: id })
            const available = availableFunds(account, profit)
            if (!Number.isFinite(available) || Number(amount) > available || Number(net) <= 0)
                throw Error('可用余额或到账金额不足')
            if (chain ? !address.trim() : !bank.trim() || !card.trim()) throw Error('请填写收款信息')
            go('withdraw/preview', {
                method: m,
                draft: {
                    ...data,
                    address: chain ? address.trim() : undefined,
                    bankName: chain ? undefined : bank.trim(),
                    bankCard: chain ? undefined : card.trim(),
                },
                fee,
                net,
            })
            return
        }
        const params = { tradeAccountId: id, channelId }
        let order = await api.get(payment + 'deposit/getOrderDetail', params)
        if (!order?.id) {
            if (!(await confirmAction('确认入金', [id, paymentNetworkName(m), amount].join('\n')))) return
            order = await api.post(payment + 'deposit/create', data)
        }
        if (!order?.id) throw Error('订单结果尚未确认，请核对入金记录')
        go(chain ? 'deposit/wait' : 'deposit/otc', { id: order.id, accountId: id })
    }
    return (
        <Card>
            <Label big>{withdraw ? '出金' : '入金'}</Label>
            <Details data={m} fields={summary} />
            {(withdraw || !chain) && <Field label="金额" value={amount} onChange={setAmount} numeric />}
            {withdraw && (
                <>
                    {saved.status}
                    {saved.data
                        ?.filter((v) => !v.channelId || String(v.channelId) === paymentMethodId(m))
                        .map((v) => (
                            <Btn
                                key={v.id}
                                title={v.remark || v.address || v.bankCard}
                                onPress={() => {
                                    setAddress(v.address || '')
                                    setBank(v.bankName || '')
                                    setCard(v.bankCard || '')
                                }}
                            />
                        ))}
                    {chain ? (
                        <Field label="钱包地址" value={address} onChange={setAddress} />
                    ) : (
                        <>
                            <Field label="银行" value={bank} onChange={setBank} />
                            <Field label="银行卡号" value={card} onChange={setCard} />
                        </>
                    )}
                </>
            )}
            {amount !== '' && (
                <Details
                    data={{ fee, net }}
                    fields={{ fee: '手续费', net: withdraw ? '预计到账' : '应付金额' }}
                />
            )}
            {m.notice && <Label muted>{String(m.notice).replace(/<[^>]*>/g, ' ')}</Label>}
            {action.status}
            <Btn title="继续" primary disabled={action.busy} onPress={() => action.run(next)} />
        </Card>
    )
}
function WithdrawPreview() {
    const { screen, go, profile, account } = useApp(),
        { draft, method, net, fee } = screen.params,
        action = useAction()
    const [password, setPassword] = useState(''),
        [code, setCode] = useState('')
    const way = useLoad(registrationWay, 'withdraw-registration')
    const phone = way.data === 'PHONE'
    const contact = phone ? profile.userInfo?.phone : profile.userInfo?.email
    return (
        <Card>
            <Label big>确认出金</Label>
            <Details
                data={{ ...draft, net, fee, symbol: method.symbol }}
                fields={{ ...fields, address: '钱包地址', net: '预计到账', fee: '手续费' }}
            />
            <Label>{contact}</Label>
            <Btn
                title="发送验证码"
                disabled={action.busy || !contact || !way.data}
                onPress={() => action.run(() => sendCode(phone, contact, profile.userInfo?.phoneAreaCode))}
            />
            <Field label="验证码" value={code} onChange={setCode} numeric />
            <Field label="密码" value={password} onChange={setPassword} secret />
            {action.status}
            <Btn
                title="确认出金"
                primary
                disabled={action.busy || !password || !code}
                onPress={() =>
                    action.run(async () => {
                        if (String(draft.tradeAccountId) !== String(account.id))
                            throw Error('账户已切换，请重新核对')
                        if (
                            !(await confirmAction(
                                '确认出金',
                                [
                                    String(account.id),
                                    method.channelRevealName,
                                    draft.address || draft.bankCard,
                                    draft.baseOrderAmount + ' ' + method.baseCurrency,
                                ].join('\n')
                            ))
                        )
                            return
                        const r = await api.post(payment + 'withdrawl/create', {
                            ...draft,
                            password: md5(password),
                            phoneCode: code,
                        })
                        if (!r?.id) throw Error('请核对出金记录')
                        go('withdraw/wait', { id: r.id, accountId: account.id })
                    })
                }
            />
            <Btn title="出入金记录" onPress={() => go('record/payment', { withdraw: true })} />
        </Card>
    )
}
function Order({ withdraw }: { withdraw: boolean }) {
    const { screen, go } = useApp(),
        id = screen.params.id,
        action = useAction(),
        [images, setImages] = useState<string[]>([])
    const data = useLoad<Row>(
        () => api.get(payment + (withdraw ? 'withdrawl' : 'deposit') + '/getOrderDetail', { id }),
        String(id),
        6000
    )
    useFeed(api.session?.user_id ? '/000000/msg/' + api.session.user_id : '', (kind, body) => {
        if (kind !== 'msg' || !body?.data) return
        let change
        try {
            change = typeof body.data === 'string' ? decode(body.data) : body.data
        } catch {
            return
        }
        if (
            [String(id), String(data.data?.orderNo)].includes(String(change?.orderNo)) &&
            change?.orderNo != null
        )
            data.reload()
    })
    const order = data.data,
        unpaid = order && order.status === 'WAIT',
        otc = screen.name === 'deposit/otc' || order?.paymentType === 'OTC'
    const [now, setNow] = useState(Date.now())
    useEffect(() => {
        if (!unpaid || withdraw) return
        const timer = setInterval(() => setNow(Date.now()), 1000)
        return () => clearInterval(timer)
    }, [unpaid, withdraw])
    const created = Date.parse(String(order?.createTime || '').replace(' ', 'T')),
        ttl = (Number(order?.canncelOrderTime) > 0 ? Number(order?.canncelOrderTime) : 5) * 60000
    const remaining = Number.isFinite(created)
        ? Math.max(0, Math.ceil((created + ttl - now) / 1000))
        : undefined
    const address =
        remaining !== 0 && !withdraw && unpaid && Number(order.addressStatus || 0) === 0
            ? order.address
            : undefined
    return (
        <>
            <Card>
                <Label big>{withdraw ? '出金详情' : '入金详情'}</Label>
                {data.status}
                <Details data={order} fields={fields} />
                {!withdraw && unpaid && remaining != null && (
                    <Label muted>
                        {remaining === 0
                            ? '支付时间已到，请刷新订单'
                            : Math.floor(remaining / 60) + ':' + String(remaining % 60).padStart(2, '0')}
                    </Label>
                )}
                {address && (
                    <>
                        <QRCode value={String(address)} size={176} />
                        <Label>{address}</Label>
                        <Btn
                            title="复制地址"
                            onPress={() =>
                                action.run(async () => {
                                    await Clipboard.setStringAsync(address)
                                })
                            }
                        />
                        <Btn
                            title="分享地址"
                            onPress={() =>
                                action.run(async () => {
                                    await Share.share({ message: address })
                                })
                            }
                        />
                    </>
                )}
                {otc && unpaid && ['NOSUBMIT', 'FAIL'].includes(order.certificateStatus) && (
                    <>
                        {images.map((img, i) => (
                            <Btn
                                key={i}
                                title={'移除 · ' + img.split('/').at(-1)}
                                onPress={() => setImages(images.filter((_, n) => i !== n))}
                            />
                        ))}
                        <Btn
                            title="添加凭证"
                            disabled={action.busy || images.length >= 3}
                            onPress={() =>
                                action.run(async () => {
                                    const img = await api.upload()
                                    if (img) setImages((old) => [...old, img.name])
                                })
                            }
                        />
                        <Btn
                            title="提交凭证"
                            disabled={action.busy || !images.length}
                            onPress={() =>
                                action.run(async () => {
                                    await api.post(payment + 'deposit/submitCertificate', {
                                        id,
                                        certificateUrl: images.join(','),
                                    })
                                    setImages([])
                                    data.reload()
                                })
                            }
                        />
                    </>
                )}
                {otc && unpaid && (
                    <Btn
                        title="取消入金订单"
                        disabled={action.busy}
                        onPress={() =>
                            action.run(async () => {
                                if (await confirmAction('取消入金订单', String(id))) {
                                    await api.post(payment + 'deposit/cancelDepositOrdder', { id })
                                    data.reload()
                                }
                            })
                        }
                    />
                )}
                {action.status}
                <Btn title="刷新" onPress={data.reload} />
                <Btn title="出入金记录" onPress={() => go('record/payment', { withdraw })} />
            </Card>
        </>
    )
}
function Destinations({ bank }: { bank: boolean }) {
    const path = payment + (bank ? 'withdrawalBank' : 'withdrawalAddress') + '/',
        action = useAction()
    const [edit, setEdit] = useState<Row | null>(null),
        [remark, setRemark] = useState(''),
        [rev, setRev] = useState(0)
    return (
        <>
            <Label big>{bank ? '银行卡地址' : '钱包地址'}</Label>
            {action.status}
            {edit && (
                <Card>
                    <Field label="备注" value={remark} onChange={setRemark} />
                    <Btn
                        title="保存"
                        disabled={action.busy}
                        onPress={() =>
                            action.run(async () => {
                                await api.post(path + 'modify', { id: edit.id, remark })
                                setEdit(null)
                                setRev((v) => v + 1)
                            })
                        }
                    />
                </Card>
            )}
            <Records
                path={path + 'pageList'}
                revision={rev}
                render={(r) => (
                    <>
                        <Details
                            data={r}
                            fields={{
                                address: '钱包地址',
                                bankName: '银行',
                                bankCard: '银行卡号',
                                channelName: '渠道',
                                remark: '备注',
                            }}
                        />
                        <Btn
                            title="编辑"
                            onPress={() => {
                                setEdit(r)
                                setRemark(r.remark || '')
                            }}
                        />
                        <Btn
                            title="删除"
                            disabled={action.busy}
                            onPress={() =>
                                action.run(async () => {
                                    if (await confirmAction('删除', r.address || r.bankCard)) {
                                        await api.post(path + 'remove', { id: r.id }, { id: r.id })
                                        setRev((v) => v + 1)
                                    }
                                })
                            }
                        />
                    </>
                )}
            />
        </>
    )
}
function Ledger() {
    const { screen, account, config, go } = useApp(),
        [kind, setKind] = useState(screen.params.withdraw ? '出金' : '入金'),
        withdraw = kind === '出金'
    const [start, setStart] = useState(''),
        [end, setEnd] = useState(''),
        [filters, setFilters] = useState<Row>({})
    return (
        <>
            <Label big>出入金记录</Label>
            <Choices
                items={config.HIDE_ACCOUNT_TRANSFER ? ['入金', '出金'] : ['入金', '出金', '划转']}
                value={kind}
                onChange={setKind}
            />
            <Card>
                <Field label="起始日期" value={start} onChange={setStart} placeholder="YYYY-MM-DD" />
                <Field label="结束日期" value={end} onChange={setEnd} placeholder="YYYY-MM-DD" />
                <Btn
                    title="筛选"
                    onPress={() =>
                        setFilters({
                            startTime: start && start + ' 00:00:00',
                            endTime: end && end + ' 23:59:59',
                        })
                    }
                />
            </Card>
            {kind === '划转' ? (
                <Records
                    path={accounts + 'moneyRecords'}
                    params={{ accountId: account.id, type: 'TRANSFER', ...filters }}
                    render={(r) => (
                        <>
                            <Details
                                data={r}
                                fields={{ id: '流水号', money: '金额', createTime: '创建时间' }}
                            />
                            <Btn title="详情" onPress={() => go('account/transfer/detail', { row: r })} />
                        </>
                    )}
                />
            ) : (
                <Records
                    key={kind + JSON.stringify(filters)}
                    path={payment + (withdraw ? 'withdrawl/withdrawalOrderList' : 'deposit/depositOrderList')}
                    params={{ tradeAccountId: account.id, ...filters }}
                    render={(r) => (
                        <>
                            <Details data={r} fields={fields} />
                            <Btn
                                title="详情"
                                onPress={() =>
                                    go(
                                        withdraw
                                            ? 'withdraw/wait'
                                            : r.paymentType === 'OTC'
                                            ? 'deposit/otc'
                                            : 'deposit/wait',
                                        { id: r.id, accountId: r.tradeAccountId }
                                    )
                                }
                            />
                        </>
                    )}
                />
            )}
        </>
    )
}
export function Wallet() {
    const { screen } = useApp(),
        name = screen.name,
        withdraw = name.startsWith('withdraw')
    if (name === 'wallet-address' || name === 'bankcard-address')
        return <Destinations bank={name === 'bankcard-address'} />
    if (name === 'record/payment') return <Ledger />
    if (name === 'withdraw/preview') return <WithdrawPreview />
    if (name.endsWith('/process')) return <Form withdraw={withdraw} />
    if (name.endsWith('/otc') || name.endsWith('/wait')) return <Order withdraw={withdraw} />
    return <Methods withdraw={withdraw} />
}
