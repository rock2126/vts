import { Base64 } from 'js-base64'
import { parse } from 'lossless-json'
import * as SecureStore from 'expo-secure-store'
import * as DocumentPicker from 'expo-document-picker'

export let origin = (process.env.EXPO_PUBLIC_VTS_ORIGIN || 'https://client.vts.io').replace(/\/+$/, '')
export const localPreview = origin === 'http://10.0.2.2:8080'
export const groupCode = process.env.EXPO_PUBLIC_VTS_GROUP || 'STANDARD'
export type Row = Record<string, any>
export type Session = {
    access_token: string
    token_type: string
    refresh_token?: string
    user_id: string
    expires_in?: number
    expiresAt?: number
    role_id?: string
    dept_id?: string
    post_id?: string
}
export type Config = {
    CLIENT_ID_H5: string
    CLIENT_SECRET_H5: string
    ws: string
    name?: string
    imgDomain?: string
    [flag: string]: unknown
}
export const crm = '/api/trade-crm/crmClient/'
export const accounts = '/api/trade-core/coreApi/account/'
export const orders = '/api/trade-core/coreApi/orders/'
export const payment = '/api/trade-payment/paymentClient/'
export const messages = '/api/blade-message/message/'
export const oauth = '/api/blade-auth/oauth/'
const sessionKey = () => 'vts.mobile.session.' + Base64.encodeURI(origin)
export function query(values: Row = {}) {
    return Object.entries(values)
        .filter(([, v]) => v !== undefined && v !== null && v !== '')
        .map(([k, v]) => encodeURIComponent(k) + '=' + encodeURIComponent(String(v)))
        .join('&')
}
export function decode(raw: string): any {
    return parse(raw, undefined, (n) =>
        /^-?\d+$/.test(n) && !Number.isSafeInteger(Number(n)) ? n : Number(n)
    )
}
export class VtsApi {
    session: Session | null = null
    locale = 'zh-CN'
    config!: Config
    onSession: (s: Session | null) => void = () => {}
    private refreshing?: Promise<void>
    private generation = 0
    private storage = Promise.resolve()
    async init() {
        if (!/^https:\/\//.test(origin) && !localPreview && !(__DEV__ && /^http:\/\//.test(origin)))
            throw Error('请配置 HTTPS 站点')
        const candidates = localPreview ? ['http://127.0.0.1:8080', 'http://10.0.2.2:8080'] : [origin]
        let conf: Config | undefined
        for (const site of candidates) {
            const controller = new AbortController()
            const deadline = setTimeout(() => controller.abort(), localPreview ? 3500 : 15000)
            try {
                const response = await fetch(site + '/platform/config.json', { signal: controller.signal })
                if (!response.ok) continue
                const candidate = await response.json()
                if (!candidate?.CLIENT_ID_H5 || !candidate?.CLIENT_SECRET_H5 || !candidate?.ws) continue
                conf = candidate
                origin = site
                break
            } catch {
            } finally {
                clearTimeout(deadline)
            }
        }
        if (!conf) throw Error('无法加载平台配置')

        this.config = conf
        this.locale = (await SecureStore.getItemAsync('vts.locale')) || 'zh-CN'
        const saved = await SecureStore.getItemAsync(sessionKey())
        this.session = saved ? JSON.parse(saved) : null
    }
    async save(s: Session | null) {
        this.generation++
        this.session = s
        this.onSession(s)
        this.storage = this.storage
            .catch(() => {})
            .then(() =>
                s
                    ? SecureStore.setItemAsync(sessionKey(), JSON.stringify(s))
                    : SecureStore.deleteItemAsync(sessionKey())
            )
        await this.storage
    }
    async authenticate(params: Row) {
        const response = await this.raw(oauth + 'token', 'POST', undefined, params, false)
        if (!response.access_token || !response.user_id) throw Error('登录响应缺少账户信息')
        await this.save({ ...response, expiresAt: Date.now() + Number(response.expires_in || 3600) * 1000 })
    }
    async ready() {
        if (!this.session) throw Error('请先登录')
        if (!this.session.refresh_token || Number(this.session.expiresAt) > Date.now() + 30000) return
        if (!this.refreshing) {
            const generation = this.generation
            const current = this.session
            this.refreshing = this.raw(
                oauth + 'token',
                'POST',
                undefined,
                { grant_type: 'refresh_token', scope: 'all', refresh_token: current.refresh_token },
                false
            )
                .then(async (r) => {
                    if (this.generation !== generation) throw Error('登录状态已变更')
                    if (!r.access_token) throw Error('请重新登录')
                    await this.save({
                        ...current,
                        ...r,
                        expiresAt: Date.now() + Number(r.expires_in || 3600) * 1000,
                    })
                })
                .catch(async (e) => {
                    if (this.generation === generation && (e.status === 400 || e.status === 401))
                        await this.save(null)
                    throw e
                })
                .finally(() => {
                    this.refreshing = undefined
                })
        }
        await this.refreshing
    }
    async raw(
        path: string,
        method = 'GET',
        body?: Row | FormData,
        params?: Row,
        auth = true,
        extra: Record<string, string> = {}
    ) {
        if (!path.startsWith('/api/')) throw Error('无效请求路径')
        if (auth) await this.ready()
        const sent = this.session
        const search = query(params)
        const headers: Record<string, string> = {
            Authorization:
                'Basic ' + Base64.encode(this.config.CLIENT_ID_H5 + ':' + this.config.CLIENT_SECRET_H5),
            'Tenant-Id': '000000',
            Language: this.locale,
            ...extra,
        }
        if (auth && sent) headers['Blade-Auth'] = (sent.token_type || 'Bearer') + ' ' + sent.access_token
        const upload = body instanceof FormData
        if (body && !upload) headers['Content-Type'] = 'application/json'
        const abort = new AbortController()
        const timeout = setTimeout(() => abort.abort(), 25000)
        let result: any, status: number
        try {
            const res = await fetch(origin + path + (search ? '?' + search : ''), {
                method,
                headers,
                body: body ? (upload ? (body as FormData) : JSON.stringify(body)) : undefined,
                signal: abort.signal,
            })
            status = res.status
            const raw = await res.text()
            try {
                result = raw ? decode(raw) : {}
            } catch {
                throw Error('网关返回了无效数据 (' + status + ')')
            }
        } catch (e) {
            if (method !== 'GET') throw Error('请求结果尚未确认，请先刷新记录核对。')
            throw e
        } finally {
            clearTimeout(timeout)
        }
        if (
            status < 200 ||
            status >= 300 ||
            result?.success === false ||
            (result?.code != null && Number(result.code) !== 200) ||
            result?.error
        ) {
            if (auth && sent === this.session && (status === 401 || result?.code === 401))
                await this.save(null)
            throw Object.assign(
                Error(
                    result?.msg || result?.error_description || result?.message || '请求失败 (' + status + ')'
                ),
                { status }
            )
        }
        return result
    }
    async get(path: string, params?: Row, auth = true) {
        return (await this.raw(path, 'GET', undefined, params, auth)).data
    }
    async post(path: string, body?: Row, params?: Row, auth = true) {
        return (await this.raw(path, 'POST', body, params, auth)).data
    }
    async upload() {
        const file = await DocumentPicker.getDocumentAsync({ type: 'image/*', copyToCacheDirectory: true })
        if (file.canceled) return
        const a = file.assets[0]
        const form = new FormData()
        form.append('file', { uri: a.uri, type: a.mimeType || 'image/jpeg', name: a.name } as any)
        const data = (await this.raw('/api/blade-resource/oss/endpoint/put-file', 'POST', form)).data
        if (!data?.name) throw Error('上传失败')
        return data as { name: string; link: string }
    }
}
export const api = new VtsApi()
