import { CheckOutlined, CopyOutlined } from '@ant-design/icons'
import { getIntl } from '@umijs/max'
import { notification as antdNotification } from 'antd'
import { Toast } from 'antd-mobile'
import type { NotificationInstance } from 'antd/es/notification/interface'
import React, { useState } from 'react'
import { formatNum, isPCByWidth } from '.'
import { parseOrderMessage, removeOrderMessageFieldNames } from './business'
import { cn } from './cn'
import { message } from './message'
import { STORAGE_GET_TRADE_SOUND_MUTED } from './storage'

export type TradeNoticeEvent = 'OPEN' | 'CLOSE' | 'FILL' | 'PENDING' | 'MODIFY' | 'CANCEL' | 'TPSL' | 'MARGIN' | 'ERROR' | 'SYSTEM'

export type TradeNoticePayload = {
  event: TradeNoticeEvent
  /** Order or position ID (always treated as string for large ID safety) */
  orderId?: string | number
  symbol?: string
  buySell?: API.TradeBuySell | string
  volume?: string | number
  price?: string | number
  profit?: string | number
  fees?: string | number
  stopLoss?: string | number
  takeProfit?: string | number
  marginDelta?: string | number
  isMarginAdd?: boolean
  currency?: string
  symbolDecimal?: number
  priceDecimal?: number
  title?: string
  description?: string
  /** Mark this event as emitted from REST so duplicate WS push is suppressed */
  markDeduped?: boolean
  duration?: number
}

type DedupeKeyKind = 'FILL' | 'PENDING' | 'CANCEL' | 'MODIFY' | 'TPSL' | 'MARGIN'

let boundNotificationApi: NotificationInstance | null = null

export const bindNotificationApi = (api: NotificationInstance | null) => {
  boundNotificationApi = api
}

const getNotificationApi = () => boundNotificationApi || antdNotification

const DEDUPE_TTL_MS = 10_000
const dedupeMap = new Map<string, number>()

const pruneDedupe = (now: number) => {
  dedupeMap.forEach((expiresAt, key) => {
    if (expiresAt <= now) dedupeMap.delete(key)
  })
}

const toDedupeKind = (event: TradeNoticeEvent): DedupeKeyKind | null => {
  if (event === 'OPEN' || event === 'CLOSE' || event === 'FILL') return 'FILL'
  if (event === 'PENDING' || event === 'CANCEL' || event === 'MODIFY' || event === 'TPSL' || event === 'MARGIN') return event
  return null
}

export const markOrderNotified = (orderId: string | number | undefined, event: TradeNoticeEvent) => {
  if (orderId === undefined || orderId === null || orderId === '') return
  const kind = toDedupeKind(event)
  if (!kind) return
  const now = Date.now()
  pruneDedupe(now)
  dedupeMap.set(`${kind}:${String(orderId)}`, now + DEDUPE_TTL_MS)
}

export const wasOrderNotified = (orderId: string | number | undefined, event: TradeNoticeEvent) => {
  if (orderId === undefined || orderId === null || orderId === '') return false
  const kind = toDedupeKind(event)
  if (!kind) return false
  const now = Date.now()
  pruneDedupe(now)
  const expiresAt = dedupeMap.get(`${kind}:${String(orderId)}`)
  return typeof expiresAt === 'number' && expiresAt > now
}

// Lightweight Web Audio chime with zero external audio assets
let sharedAudioCtx: AudioContext | null = null

export const playTradeSound = (kind: 'fill' | 'pending' | 'error') => {
  if (STORAGE_GET_TRADE_SOUND_MUTED() === true) return
  if (typeof window === 'undefined') return
  try {
    const AudioCtx = window.AudioContext || (window as any).webkitAudioContext
    if (!AudioCtx) return
    if (!sharedAudioCtx) {
      sharedAudioCtx = new AudioCtx()
    }
    if (sharedAudioCtx.state === 'suspended') {
      sharedAudioCtx.resume().catch(() => {})
    }
    const ctx = sharedAudioCtx
    const now = ctx.currentTime
    const osc = ctx.createOscillator()
    const gain = ctx.createGain()

    osc.type = 'sine'
    if (kind === 'fill') {
      osc.frequency.setValueAtTime(660, now)
      osc.frequency.exponentialRampToValueAtTime(880, now + 0.08)
      gain.gain.setValueAtTime(0.0001, now)
      gain.gain.linearRampToValueAtTime(0.045, now + 0.015)
      gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.16)
    } else if (kind === 'pending') {
      osc.frequency.setValueAtTime(520, now)
      gain.gain.setValueAtTime(0.0001, now)
      gain.gain.linearRampToValueAtTime(0.032, now + 0.012)
      gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.11)
    } else {
      osc.frequency.setValueAtTime(240, now)
      osc.frequency.exponentialRampToValueAtTime(180, now + 0.12)
      gain.gain.setValueAtTime(0.0001, now)
      gain.gain.linearRampToValueAtTime(0.04, now + 0.015)
      gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.18)
    }

    osc.connect(gain)
    gain.connect(ctx.destination)
    osc.start(now)
    osc.stop(now + 0.2)
  } catch {
    // Ignore audio autoplay or unsupported browser errors
  }
}

const formatShortId = (id?: string | number) => {
  if (id === undefined || id === null || id === '') return ''
  const raw = String(id).trim()
  if (raw.length <= 8) return `#${raw}`
  return `#...${raw.slice(-6)}`
}

const hasNumericValue = (val: unknown) => {
  if (val === undefined || val === null || val === '') return false
  return Number.isFinite(Number(val))
}

const formatPriceValue = (val: string | number | undefined, precision?: number) => {
  if (!hasNumericValue(val)) return '—'
  if (typeof precision === 'number' && precision >= 0 && precision <= 10) {
    return formatNum(val, { precision })
  }
  // Keep readable decimal precision without trailing noise
  const numStr = String(val)
  const decimals = numStr.includes('.') ? Math.min(numStr.split('.')[1]?.length || 2, 6) : 2
  return formatNum(val, { precision: decimals })
}

const formatVolumeValue = (val: string | number | undefined) => {
  if (!hasNumericValue(val)) return '—'
  return String(val)
    .replace(/(\.\d*?[1-9])0+$/, '$1')
    .replace(/\.0+$/, '')
}

const getSafeIntlText = (id: string, fallback: string) => {
  try {
    const intl = getIntl()
    const val = intl?.formatMessage?.({ id })
    return val && val !== id ? val : fallback
  } catch {
    return fallback
  }
}

const getTone = (payload: TradeNoticePayload): 'buy' | 'sell' | 'gold' | 'error' | 'neutral' => {
  if (payload.event === 'ERROR') return 'error'
  if (payload.event === 'SYSTEM') return 'neutral'
  if (
    payload.event === 'PENDING' ||
    payload.event === 'MODIFY' ||
    payload.event === 'CANCEL' ||
    payload.event === 'TPSL' ||
    payload.event === 'MARGIN'
  ) {
    return 'gold'
  }
  if (payload.buySell === 'BUY') return 'buy'
  if (payload.buySell === 'SELL') return 'sell'
  return 'buy'
}

const getBadgeLabel = (payload: TradeNoticePayload) => {
  if (payload.event === 'PENDING') return getSafeIntlText('mt.guadan', '挂单')
  if (payload.event === 'CANCEL') return getSafeIntlText('mt.cexiao', '撤销')
  if (payload.event === 'MODIFY') return getSafeIntlText('mt.xiugaiguadan', '修改')
  if (payload.event === 'TPSL') return getSafeIntlText('mt.zhiyingzhisun', '止盈止损')
  if (payload.event === 'MARGIN') return getSafeIntlText('mt.baozhengjin', '保证金')
  if (payload.event === 'ERROR') return getSafeIntlText('mt.shibai', '失败')
  if (payload.buySell === 'BUY') return getSafeIntlText('mt.mairu', '买入')
  if (payload.buySell === 'SELL') return getSafeIntlText('mt.maichu', '卖出')
  return getSafeIntlText('mt.chengjiao', '成交')
}

const getStatusLabel = (payload: TradeNoticePayload) => {
  if (payload.title) return payload.title
  switch (payload.event) {
    case 'OPEN':
      return getSafeIntlText('mt.kaicangchenggong', '已开仓')
    case 'CLOSE':
      return getSafeIntlText('mt.pingcangchenggong', '已平仓')
    case 'FILL':
      if (payload.buySell === 'BUY') return getSafeIntlText('mt.mairuchengjiao', '买入成交')
      if (payload.buySell === 'SELL') return getSafeIntlText('mt.maichuchengjiao', '卖出成交')
      return getSafeIntlText('mt.yichengjiao', '已成交')
    case 'PENDING':
      return getSafeIntlText('mt.yiguadan', '已挂单')
    case 'MODIFY':
      return getSafeIntlText('mt.yixiugai', '已修改')
    case 'CANCEL':
      return getSafeIntlText('mt.yichexiao', '已撤销')
    case 'TPSL':
      return getSafeIntlText('mt.yigengxin', '已更新')
    case 'MARGIN':
      return payload.isMarginAdd
        ? getSafeIntlText('mt.zhuijiabaozhengjin', '已追加保证金')
        : getSafeIntlText('mt.tiqubaozhengjin', '已提取保证金')
    case 'ERROR':
      return getSafeIntlText('mt.caozuoshibai', '操作失败')
    default:
      return ''
  }
}

const CopyIdButton = ({ id }: { id: string | number }) => {
  const [copied, setCopied] = useState(false)
  const raw = String(id)

  const handleCopy = (e: React.MouseEvent) => {
    e.stopPropagation()
    const doNotify = () => {
      setCopied(true)
      message.success(getSafeIntlText('mt.fuzhichenggong', '复制成功'))
      setTimeout(() => setCopied(false), 1200)
    }

    if (navigator?.clipboard?.writeText) {
      navigator.clipboard
        .writeText(raw)
        .then(doNotify)
        .catch(() => {
          const input = document.createElement('input')
          input.value = raw
          document.body.appendChild(input)
          input.select()
          try {
            document.execCommand('copy')
            doNotify()
          } catch {
            message.error(getSafeIntlText('mt.caozuoshibai', '操作失败'))
          }
          document.body.removeChild(input)
        })
    } else {
      const input = document.createElement('input')
      input.value = raw
      document.body.appendChild(input)
      input.select()
      try {
        document.execCommand('copy')
        doNotify()
      } catch {
        message.error(getSafeIntlText('mt.caozuoshibai', '操作失败'))
      }
      document.body.removeChild(input)
    }
  }

  return (
    <button
      type="button"
      onClick={handleCopy}
      title={`${getSafeIntlText('mt.fuzhi', '复制单号')}: ${raw}`}
      className="vts-trade-notice__copy-btn"
    >
      <span className="vts-trade-notice__id">{formatShortId(raw)}</span>
      {copied ? <CheckOutlined style={{ fontSize: 10 }} /> : <CopyOutlined style={{ fontSize: 10 }} />}
    </button>
  )
}

const TradeNoticeCard = ({ payload }: { payload: TradeNoticePayload }) => {
  const tone = getTone(payload)
  const lotLabel = getSafeIntlText('mt.lot', '手')
  const badgeLabel = getBadgeLabel(payload)
  const statusLabel = getStatusLabel(payload)
  const currency = payload.currency || 'USD'

  const showMetrics =
    payload.event === 'OPEN' ||
    payload.event === 'CLOSE' ||
    payload.event === 'FILL' ||
    payload.event === 'PENDING' ||
    payload.event === 'MODIFY' ||
    payload.event === 'CANCEL'

  const showProfit = payload.event === 'CLOSE' && hasNumericValue(payload.profit)
  const profitNum = Number(payload.profit)
  const showFees = hasNumericValue(payload.fees) && Number(payload.fees) !== 0
  const showTpSl =
    payload.event === 'TPSL' || (payload.event === 'MODIFY' && (hasNumericValue(payload.takeProfit) || hasNumericValue(payload.stopLoss)))

  return (
    <div className={cn('vts-trade-notice__card', `vts-trade-notice__card--${tone}`)}>
      <div className="vts-trade-notice__header">
        <div className="vts-trade-notice__identity">
          {payload.event !== 'SYSTEM' && (
            <span className={cn('vts-trade-notice__badge', `vts-trade-notice__badge--${tone}`)}>{badgeLabel}</span>
          )}
          {payload.symbol && <span className="vts-trade-notice__symbol">{payload.symbol}</span>}
          {payload.event === 'SYSTEM' && statusLabel && <span className="vts-trade-notice__symbol">{statusLabel}</span>}
        </div>
        {payload.event !== 'SYSTEM' && statusLabel && <span className="vts-trade-notice__status">{statusLabel}</span>}
      </div>

      {showMetrics && (hasNumericValue(payload.volume) || hasNumericValue(payload.price)) && (
        <div className="vts-trade-notice__metrics">
          {hasNumericValue(payload.volume) && (
            <div className="vts-trade-notice__metric">
              <span className="vts-trade-notice__label">{getSafeIntlText('mt.chengjiaoliang', '数量')}</span>
              <span className="vts-trade-notice__value">
                {formatVolumeValue(payload.volume)} {lotLabel}
              </span>
            </div>
          )}
          {hasNumericValue(payload.price) && (
            <div className="vts-trade-notice__metric vts-trade-notice__metric--right">
              <span className="vts-trade-notice__label">
                {payload.event === 'PENDING' || payload.event === 'MODIFY'
                  ? getSafeIntlText('mt.guadanjia', '挂单价')
                  : getSafeIntlText('mt.chengjiaojia', '成交价')}
              </span>
              <span className="vts-trade-notice__value">{formatPriceValue(payload.price, payload.symbolDecimal)}</span>
            </div>
          )}
        </div>
      )}

      {showTpSl && (
        <div className="vts-trade-notice__metrics">
          <div className="vts-trade-notice__metric">
            <span className="vts-trade-notice__label">{getSafeIntlText('mt.zhiying', '止盈')}</span>
            <span className="vts-trade-notice__value vts-trade-notice__value--up">
              {hasNumericValue(payload.takeProfit) && Number(payload.takeProfit) > 0
                ? formatPriceValue(payload.takeProfit, payload.symbolDecimal)
                : '—'}
            </span>
          </div>
          <div className="vts-trade-notice__metric vts-trade-notice__metric--right">
            <span className="vts-trade-notice__label">{getSafeIntlText('mt.zhisun', '止损')}</span>
            <span className="vts-trade-notice__value vts-trade-notice__value--down">
              {hasNumericValue(payload.stopLoss) && Number(payload.stopLoss) > 0
                ? formatPriceValue(payload.stopLoss, payload.symbolDecimal)
                : '—'}
            </span>
          </div>
        </div>
      )}

      {payload.event === 'MARGIN' && hasNumericValue(payload.marginDelta) && (
        <div className="vts-trade-notice__metrics">
          <div className="vts-trade-notice__metric">
            <span className="vts-trade-notice__label">
              {payload.isMarginAdd
                ? getSafeIntlText('mt.zengjiazhengjin', '增加保证金')
                : getSafeIntlText('mt.jianshaobaozhengjin', '减少保证金')}
            </span>
            <span className="vts-trade-notice__value">
              {payload.isMarginAdd ? '+' : '-'}
              {formatPriceValue(payload.marginDelta, payload.priceDecimal ?? 2)} {currency}
            </span>
          </div>
        </div>
      )}

      {payload.description && <div className="vts-trade-notice__desc">{payload.description}</div>}

      {(payload.orderId || showProfit || showFees) && (
        <div className="vts-trade-notice__footer">
          <div className="vts-trade-notice__footer-left">
            {payload.orderId !== undefined && payload.orderId !== null && payload.orderId !== '' && <CopyIdButton id={payload.orderId} />}
          </div>
          <div className="vts-trade-notice__footer-right">
            {showProfit && (
              <span
                className={cn(
                  'vts-trade-notice__meta',
                  profitNum > 0 ? 'vts-trade-notice__value--up' : profitNum < 0 ? 'vts-trade-notice__value--down' : ''
                )}
              >
                {getSafeIntlText('mt.yishixianyingkui', '盈亏')} {profitNum > 0 ? '+' : ''}
                {formatPriceValue(payload.profit, payload.priceDecimal ?? 2)} {currency}
              </span>
            )}
            {!showProfit && showFees && (
              <span className="vts-trade-notice__meta">
                {getSafeIntlText('mt.shouxufei', '手续费')} {formatPriceValue(Math.abs(Number(payload.fees)), payload.priceDecimal ?? 2)}{' '}
                {currency}
              </span>
            )}
          </div>
        </div>
      )}
    </div>
  )
}

export const notifyTradeExecution = (payload: TradeNoticePayload) => {
  if (payload.markDeduped && payload.orderId !== undefined && payload.orderId !== null && payload.orderId !== '') {
    markOrderNotified(payload.orderId, payload.event)
  }

  const tone = getTone(payload)
  if (payload.event === 'ERROR') {
    playTradeSound('error')
  } else if (payload.event === 'OPEN' || payload.event === 'CLOSE' || payload.event === 'FILL') {
    playTradeSound('fill')
  } else if (payload.event !== 'SYSTEM') {
    playTradeSound('pending')
  }

  const duration = payload.duration ?? (payload.event === 'ERROR' ? 5.5 : 3.8)
  const key = payload.orderId ? `trade-${payload.event}-${payload.orderId}` : undefined

  if (isPCByWidth()) {
    const api = getNotificationApi()
    api.open({
      key,
      message: null,
      description: <TradeNoticeCard payload={payload} />,
      placement: 'bottomLeft',
      duration,
      showProgress: true,
      pauseOnHover: true,
      className: `vts-trade-notice vts-trade-notice--${tone}`,
      closeIcon: <span className="vts-trade-notice__close">×</span>
    })
    return
  }

  // Mobile H5 styled top notification card
  Toast.show({
    position: 'top',
    duration: Math.round(duration * 1000),
    maskClassName: 'webapp-custom-message vts-mobile-trade-notice',
    content: (
      <div
        className="w-full"
        onClick={() => {
          Toast.clear()
        }}
      >
        <TradeNoticeCard payload={payload} />
      </div>
    )
  })
}

const normalizeBuySell = (raw?: string): API.TradeBuySell | undefined => {
  if (!raw) return undefined
  const val = raw.trim().toUpperCase()
  if (val === 'BUY' || val.includes('买') || val.includes('買') || val.includes('LONG')) return 'BUY'
  if (val === 'SELL' || val.includes('卖') || val.includes('賣') || val.includes('SHORT')) return 'SELL'
  return undefined
}

/**
 * Parse both `[key=value]` backend template payloads and rendered zh/en order fill text.
 */
export const parseTradeWsMessage = (title: string, rawContent: string): TradeNoticePayload | null => {
  const cleanTitle = (title || '').trim()
  const raw = rawContent || ''
  const cleanContent = removeOrderMessageFieldNames(raw)

  // 1) Try structured template tokens: [symbol=BTC] [tradeVolume=0.01] ...
  const tokenFields = parseOrderMessage(raw)
  const isFillTitle = /成交|fill|executed/i.test(cleanTitle)
  const isCancelTitle = /撤销|撤銷|cancel/i.test(cleanTitle)
  const isPendingTitle = /挂单|掛單|委托|委託|pending|placed/i.test(cleanTitle)

  if (tokenFields?.symbol) {
    return {
      event: isCancelTitle ? 'CANCEL' : isFillTitle ? 'FILL' : isPendingTitle ? 'PENDING' : 'FILL',
      symbol: tokenFields.symbol,
      buySell: normalizeBuySell(tokenFields.tradeDirection),
      volume: tokenFields.tradeVolume,
      orderId: (tokenFields as any).orderId || (tokenFields as any).id,
      price: (tokenFields as any).tradePrice || (tokenFields as any).limitPrice
    }
  }

  // 2) Try rendered Chinese notification format:
  // "您的委托单 2136381481759068162 已成交。品种：BTC，方向：买，成交量：0.01 手，成交价：49803.345。"
  const zhIdMatch = cleanContent.match(/(?:委托单|委託單|订单|訂單)\s*([0-9A-Za-z_-]{6,})/)
  const zhSymbolMatch = cleanContent.match(/(?:品种|品種)[：:]\s*([A-Za-z0-9._/-]+)/)
  const zhDirMatch = cleanContent.match(/方向[：:]\s*([^，,。.\s]+)/)
  const zhVolMatch = cleanContent.match(/(?:成交量|手数|手數|数量|數量)[：:]\s*([0-9.]+)/)
  const zhPriceMatch = cleanContent.match(/(?:成交价|成交價|挂单价|掛單價|价格|價格)[：:]\s*([0-9.]+)/)

  if (zhSymbolMatch || (zhIdMatch && (zhVolMatch || zhPriceMatch))) {
    const event: TradeNoticeEvent =
      isCancelTitle || /已撤销|已撤銷/.test(cleanContent) ? 'CANCEL' : isFillTitle || /已成交/.test(cleanContent) ? 'FILL' : 'PENDING'
    return {
      event,
      orderId: zhIdMatch?.[1],
      symbol: zhSymbolMatch?.[1],
      buySell: normalizeBuySell(zhDirMatch?.[1]),
      volume: zhVolMatch?.[1],
      price: zhPriceMatch?.[1]
    }
  }

  // 3) Try rendered English notification format:
  // "Order 213638... filled. Symbol: BTC, Side: BUY, Volume: 0.01, Price: 49803.345"
  const enIdMatch = cleanContent.match(/Order\s+([0-9A-Za-z_-]{6,})/i)
  const enSymbolMatch = cleanContent.match(/Symbol[:\s]+([A-Za-z0-9._/-]+)/i)
  const enDirMatch = cleanContent.match(/(?:Side|Direction)[:\s]+(BUY|SELL|LONG|SHORT)/i)
  const enVolMatch = cleanContent.match(/(?:Volume|Qty|Lots?)[:\s]+([0-9.]+)/i)
  const enPriceMatch = cleanContent.match(/(?:Price)[:\s]+([0-9.]+)/i)

  if (enSymbolMatch || (enIdMatch && (enVolMatch || enPriceMatch))) {
    const event: TradeNoticeEvent =
      isCancelTitle || /cancel/i.test(cleanContent) ? 'CANCEL' : isFillTitle || /fill|execut/i.test(cleanContent) ? 'FILL' : 'PENDING'
    return {
      event,
      orderId: enIdMatch?.[1],
      symbol: enSymbolMatch?.[1],
      buySell: normalizeBuySell(enDirMatch?.[1]),
      volume: enVolMatch?.[1],
      price: enPriceMatch?.[1]
    }
  }

  return null
}

export const notifyWsOrderMessage = (info: { title?: string; content?: string }) => {
  const title = info?.title || ''
  const rawContent = info?.content || ''
  if (!title) return

  const parsed = parseTradeWsMessage(title, rawContent)
  if (parsed) {
    // Suppress duplicate popup if REST response already showed this exact order event
    if (parsed.orderId && wasOrderNotified(parsed.orderId, parsed.event)) {
      return
    }
    notifyTradeExecution(parsed)
    return
  }

  // Non-trade system notice: clean theme-aware card at bottomLeft (never blocks right order panel)
  const content = removeOrderMessageFieldNames(rawContent)
  notifyTradeExecution({
    event: 'SYSTEM',
    title,
    description: content,
    duration: 4
  })
}
