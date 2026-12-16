import './index.less'

import { useIntl } from '@umijs/max'
import { Empty, Spin } from 'antd'
import React, { useCallback, useEffect, useRef, useState } from 'react'

import BubbleSpinner from '@/components/Base/BubbleSpinner'
import PageContainer from '@/components/Admin/PageContainer'
import { useTheme } from '@/context/themeProvider'
import { getTradingSignalsList } from '@/services/api/market/tradingSignals'
import { push } from '@/utils/navigator'

import SignalChartPreview from './components/SignalChartPreview'

const CATEGORY_TABS: Array<{ key: TradingSignal.Category; labelId: string }> = [
  { key: 'forex', labelId: 'tradingSignals.tab.forex' },
  { key: 'crypto', labelId: 'tradingSignals.tab.crypto' },
  { key: 'stocks', labelId: 'tradingSignals.tab.stocks' },
  { key: 'indices', labelId: 'tradingSignals.tab.indices' },
  { key: 'commodities', labelId: 'tradingSignals.tab.commodities' }
]

function formatLocalTimeWithUtcOffset(timestamp: number): string {
  const d = new Date(timestamp)
  const hh = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  const offsetHours = -d.getTimezoneOffset() / 60
  const sign = offsetHours >= 0 ? '+' : ''
  return `${hh}:${mm} (UTC${sign}${offsetHours})`
}

export default function TradingSignalsPage() {
  const intl = useIntl()
  const { theme } = useTheme()

  const [activeCategory, setActiveCategory] = useState<TradingSignal.Category>('forex')
  const [keyword, setKeyword] = useState('')
  const [debouncedKeyword, setDebouncedKeyword] = useState('')
  const [loading, setLoading] = useState(false)
  const [items, setItems] = useState<TradingSignal.SignalItem[]>([])
  const [selectedSignal, setSelectedSignal] = useState<TradingSignal.SignalItem | null>(null)

  useEffect(() => {
    const timer = setTimeout(() => setDebouncedKeyword(keyword.trim()), 250)
    return () => clearTimeout(timer)
  }, [keyword])

  const latestRequest = useRef(0)
  const fetchSignals = useCallback(async () => {
    const requestId = ++latestRequest.current
    setLoading(true)
    try {
      const res = await getTradingSignalsList({
        category: activeCategory,
        keyword: debouncedKeyword || undefined,
        lang: intl.locale
      })
      if (requestId !== latestRequest.current) return
      if (res?.success && res?.data) {
        const next = res.data.items || []
        setItems(next)
        setSelectedSignal((old) => old && (next.find((item) => item.id === old.id) || null))
      } else {
        setItems([])
      }
    } finally {
      if (requestId === latestRequest.current) setLoading(false)
    }
  }, [activeCategory, debouncedKeyword, intl.locale])

  useEffect(() => {
    fetchSignals()
  }, [fetchSignals])

  const timeframe = (value: string) => {
    if (value === 'DAILY') return intl.formatMessage({ id: 'tradingSignals.daily' })
    if (value === '30 MIN') return intl.formatMessage({ id: 'tradingSignals.halfHour' })
    return value
  }

  const handleTradeNow = (signal: TradingSignal.SignalItem) => {
    const targetSymbol = signal.tradeSymbol || signal.symbol.replace('/', '')
    push(`/trade?symbol=${encodeURIComponent(targetSymbol)}`)
  }

  return (
    <PageContainer pageBgColorMode="white">
      <div className="ts-page">
        <div className="ts-top-row">
          <h1 className="ts-title">{intl.formatMessage({ id: 'tradingSignals.title' })}</h1>
        </div>

        <div className="ts-search-row">
          <div className="ts-search-box">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2">
              <circle cx="11" cy="11" r="7" />
              <path d="m20 20-3.5-3.5" strokeLinecap="round" />
            </svg>
            <input
              type="text"
              value={keyword}
              placeholder={intl.formatMessage({ id: 'tradingSignals.searchPlaceholder' })}
              onChange={(e) => setKeyword(e.target.value)}
            />
            {keyword && (
              <button
                type="button"
                className="ts-search-clear"
                onClick={() => setKeyword('')}
                aria-label={intl.formatMessage({ id: 'ui.clear' })}
              >
                ×
              </button>
            )}
          </div>
        </div>

        <div className="ts-tabs">
          {CATEGORY_TABS.map((tab) => {
            const isActive = activeCategory === tab.key && !debouncedKeyword
            return (
              <button
                key={tab.key}
                type="button"
                className={`ts-tab-btn ${isActive ? 'is-active' : ''}`}
                onClick={() => {
                  setActiveCategory(tab.key)
                  if (keyword) {
                    setKeyword('')
                    setDebouncedKeyword('')
                  }
                }}
              >
                {intl.formatMessage({ id: tab.labelId })}
              </button>
            )
          })}
        </div>

        {loading ? (
          <div className="ts-state">
            <Spin indicator={<BubbleSpinner size={28} />} />
          </div>
        ) : items.length === 0 ? (
          <div className="ts-state">
            <Empty description={intl.formatMessage({ id: 'tradingSignals.empty' })} image={Empty.PRESENTED_IMAGE_SIMPLE} />
          </div>
        ) : (
          <div className="ts-grid">
            {items.map((item) => {
              const isBullish = item.direction === 'bullish'
              return (
                <div key={item.id} className="ts-card">
                  <div className="ts-card-clickable" onClick={() => setSelectedSignal(item)}>
                    <div className="ts-card-head">
                      <div className="ts-card-symbol-wrap">
                        <span className="ts-card-symbol">{item.symbol}</span>
                        <span className="ts-card-timeframe">{timeframe(item.timeframe)}</span>
                      </div>
                      <span className="ts-card-time">{formatLocalTimeWithUtcOffset(item.publishedTimestamp)}</span>
                    </div>

                    <div className="ts-card-published">{item.publishedLabel || item.publishedAtUtc}</div>

                    <SignalChartPreview signal={item} isDark={theme.isDark} />
                  </div>

                  <div className="ts-metrics">
                    <div className="ts-metric-row">
                      <span className="ts-metric-label">{intl.formatMessage({ id: 'tradingSignals.expectedMove' })}</span>
                      <span className={`ts-metric-move ${isBullish ? 'is-bullish' : 'is-bearish'}`}>
                        <span className="ts-move-arrow" aria-hidden="true">
                          {isBullish ? '↑' : '↓'}
                        </span>
                        <span>{item.expectedMove}</span>
                      </span>
                    </div>

                    <div className="ts-metric-row">
                      <span className="ts-metric-label">{intl.formatMessage({ id: 'tradingSignals.target' })}</span>
                      <span className={`ts-metric-val ${isBullish ? 'is-bullish' : 'is-bearish'}`}>{item.targetPrice}</span>
                    </div>

                    <div className="ts-metric-row">
                      <span className="ts-metric-label">{intl.formatMessage({ id: 'tradingSignals.pivot' })}</span>
                      <span className="ts-metric-val is-pivot">{item.pivotPrice}</span>
                    </div>
                  </div>

                  <button type="button" className="ts-trade-btn" onClick={() => handleTradeNow(item)}>
                    {intl.formatMessage({ id: 'tradingSignals.tradeBtn' })}
                  </button>
                </div>
              )
            })}
          </div>
        )}
      </div>

      {/* Strategy scenario detail modal when clicking a signal card */}
      {selectedSignal && (
        <div
          className="ts-modal-backdrop"
          role="dialog"
          aria-modal="true"
          onClick={(e) => {
            if (e.target === e.currentTarget) {
              setSelectedSignal(null)
            }
          }}
        >
          <div className="ts-detail-modal">
            <div className="ts-detail-head">
              <div className="ts-card-symbol-wrap">
                <span className="ts-detail-symbol">{selectedSignal.symbol}</span>
                <span className="ts-card-timeframe">{timeframe(selectedSignal.timeframe)}</span>
              </div>
              <button
                type="button"
                className="ts-detail-close"
                onClick={() => setSelectedSignal(null)}
                aria-label={intl.formatMessage({ id: 'ui.close' })}
              >
                ×
              </button>
            </div>

            <div className="ts-card-published">{selectedSignal.publishedLabel || selectedSignal.publishedAtUtc}</div>

            <SignalChartPreview signal={selectedSignal} isDark={theme.isDark} />

            <div className="ts-detail-scenarios">
              {selectedSignal.preferredScenario && (
                <div className="ts-scenario-box">
                  <div className="ts-scenario-title">{intl.formatMessage({ id: 'tradingSignals.detail.preferred' })}</div>
                  <p>{selectedSignal.preferredScenario}</p>
                </div>
              )}
              {selectedSignal.alternativeScenario && (
                <div className="ts-scenario-box">
                  <div className="ts-scenario-title">{intl.formatMessage({ id: 'tradingSignals.detail.alternative' })}</div>
                  <p>{selectedSignal.alternativeScenario}</p>
                </div>
              )}
            </div>

            <div className="ts-detail-levels">
              <div className="ts-level-item">
                <span>{intl.formatMessage({ id: 'tradingSignals.detail.resistance' })}</span>
                <strong className="is-bullish">{(selectedSignal.resistances || []).join(' / ') || '-'}</strong>
              </div>
              <div className="ts-level-item">
                <span>{intl.formatMessage({ id: 'tradingSignals.pivot' })}</span>
                <strong className="is-pivot">{selectedSignal.pivotPrice}</strong>
              </div>
              <div className="ts-level-item">
                <span>{intl.formatMessage({ id: 'tradingSignals.detail.support' })}</span>
                <strong className="is-bearish">{(selectedSignal.supports || []).join(' / ') || '-'}</strong>
              </div>
            </div>

            <button
              type="button"
              className="ts-trade-btn"
              onClick={() => {
                const target = selectedSignal
                setSelectedSignal(null)
                handleTradeNow(target)
              }}
            >
              {intl.formatMessage({ id: 'tradingSignals.tradeBtn' })}
            </button>
          </div>
        </div>
      )}
    </PageContainer>
  )
}
