import './index.less'

import { useIntl } from '@umijs/max'
import { Empty, Spin } from 'antd'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

import BubbleSpinner from '@/components/Base/BubbleSpinner'
import PageContainer from '@/components/Admin/PageContainer'
import { getMarketNewsList } from '@/services/api/market/news'

const PRESET_TAGS = [
  { code: 'EURUSD', labelId: 'marketNews.tag.EURUSD' },
  { code: 'GBPUSD', labelId: 'marketNews.tag.GBPUSD' },
  { code: 'USDJPY', labelId: 'marketNews.tag.USDJPY' },
  { code: 'AUDUSD', labelId: 'marketNews.tag.AUDUSD' },
  { code: 'USDCAD', labelId: 'marketNews.tag.USDCAD' },
  { code: 'DXY', labelId: 'marketNews.tag.DXY' }
]

const TIER_OPTIONS: Array<{ value: '' | MarketNews.SourceTier; labelId: string }> = [
  { value: '', labelId: 'marketNews.tier.all' },
  { value: 'official', labelId: 'marketNews.tier.official' },
  { value: 'wire', labelId: 'marketNews.tier.wire' },
  { value: 'market', labelId: 'marketNews.tier.market' }
]

const SENTIMENT_OPTIONS: Array<{ value: '' | MarketNews.Sentiment; labelId: string }> = [
  { value: '', labelId: 'marketNews.sentiment.all' },
  { value: 'bullish', labelId: 'marketNews.sentiment.bullish' },
  { value: 'bearish', labelId: 'marketNews.sentiment.bearish' },
  { value: 'neutral', labelId: 'marketNews.sentiment.neutral' }
]

function normalizeSentiment(raw?: string | null): MarketNews.Sentiment | null {
  if (!raw) return null
  const val = raw.toLowerCase()
  if (val === 'bullish' || val === 'bearish' || val === 'neutral') {
    return val
  }
  return null
}

function formatSentimentScore(score?: number | null): string {
  if (typeof score !== 'number' || !Number.isFinite(score) || Math.abs(score) < 0.05) {
    return ''
  }
  const sign = score > 0 ? '+' : ''
  return `${sign}${score.toFixed(2)}`
}

/**
 * Editorial collage-style fallback thumbnail matching the prototype aesthetics
 * when upstream articles don't supply an external image URL.
 */
function NewsCoverThumb({ imageUrl, variant, title }: { imageUrl?: string | null; variant?: string | null; title: string }) {
  if (imageUrl) {
    return (
      <div className="mn-thumb">
        <img src={imageUrl} alt={title} loading="lazy" />
      </div>
    )
  }

  const renderArtwork = () => {
    switch (variant) {
      case 'speaker':
        return (
          <svg viewBox="0 0 64 64" width="60" height="60">
            <rect width="64" height="64" fill="#eceae4" />
            <circle cx="52" cy="14" r="14" fill="#e86a33" opacity="0.88" />
            <rect x="0" y="42" width="64" height="22" fill="#23272c" />
            <circle cx="24" cy="24" r="10" fill="#464d56" />
            <path d="M10 56c0-9 6.5-15 14-15s14 6 14 15" fill="#181b1f" />
            <rect x="40" y="34" width="16" height="22" rx="2" fill="#d97745" opacity="0.9" />
            <path d="M44 41h8M44 46h8M44 51h5" stroke="#fff" strokeWidth="1.6" strokeLinecap="round" />
          </svg>
        )
      case 'bank':
        return (
          <svg viewBox="0 0 64 64" width="60" height="60">
            <rect width="64" height="64" fill="#ebe8e2" />
            <circle cx="16" cy="14" r="15" fill="#e86a33" opacity="0.9" />
            <polygon points="34,14 58,26 10,26" fill="#2e343b" />
            <rect x="14" y="26" width="40" height="4" fill="#1b1f24" />
            <rect x="18" y="30" width="5" height="20" fill="#4c5560" />
            <rect x="28" y="30" width="5" height="20" fill="#4c5560" />
            <rect x="38" y="30" width="5" height="20" fill="#4c5560" />
            <rect x="47" y="30" width="5" height="20" fill="#4c5560" />
            <rect x="10" y="50" width="48" height="14" fill="#23272c" />
          </svg>
        )
      case 'commodity':
        return (
          <svg viewBox="0 0 64 64" width="60" height="60">
            <rect width="64" height="64" fill="#f3efe6" />
            <circle cx="32" cy="22" r="11" fill="#ec9468" opacity="0.82" />
            <ellipse cx="18" cy="48" rx="11" ry="9" fill="#6f757c" />
            <ellipse cx="34" cy="49" rx="13" ry="10" fill="#899098" />
            <ellipse cx="50" cy="47" rx="10" ry="8" fill="#5e646b" />
            <path d="M8 58h48" stroke="#c8c2b6" strokeWidth="1.5" />
          </svg>
        )
      case 'coins':
      default:
        return (
          <svg viewBox="0 0 64 64" width="60" height="60">
            <rect width="64" height="64" fill="#f0ede7" />
            <circle cx="8" cy="10" r="16" fill="#e86a33" />
            <circle cx="58" cy="54" r="14" fill="#e86a33" opacity="0.88" />
            <circle cx="28" cy="24" r="12" fill="#6c737b" stroke="#2c3138" strokeWidth="1.6" />
            <circle cx="43" cy="36" r="11" fill="#8c949c" stroke="#2c3138" strokeWidth="1.6" />
            <circle cx="24" cy="44" r="12" fill="#555c63" stroke="#2c3138" strokeWidth="1.6" />
            <circle cx="24" cy="44" r="7" fill="none" stroke="#cfd5dc" strokeWidth="1.2" />
          </svg>
        )
    }
  }

  return <div className="mn-thumb">{renderArtwork()}</div>
}

export default function MarketNewsPage() {
  const intl = useIntl()

  const [selectedTag, setSelectedTag] = useState<string>('')
  const [selectedTier, setSelectedTier] = useState<'' | MarketNews.SourceTier>('')
  const [selectedSentiment, setSelectedSentiment] = useState<'' | MarketNews.Sentiment>('')
  const [keyword, setKeyword] = useState<string>('')
  const [debouncedKeyword, setDebouncedKeyword] = useState<string>('')
  const [items, setItems] = useState<MarketNews.NewsItem[]>([])
  const [page, setPage] = useState(1)
  const [hasMore, setHasMore] = useState(false)
  const [loading, setLoading] = useState(false)
  const [loadingMore, setLoadingMore] = useState(false)
  const [expandedIds, setExpandedIds] = useState<Record<string, boolean>>({})

  const gmtTime = useMemo(
    () =>
      new Intl.DateTimeFormat(intl.locale, {
        month: 'short',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        hourCycle: 'h23',
        timeZone: 'UTC'
      }),
    [intl.locale]
  )
  const pageSize = 10

  useEffect(() => {
    const timer = setTimeout(() => setDebouncedKeyword(keyword.trim()), 280)
    return () => clearTimeout(timer)
  }, [keyword])

  const latestRequest = useRef(0)
  const loadNews = useCallback(
    async (
      targetPage: number,
      filters: {
        tag: string
        tier: '' | MarketNews.SourceTier
        sentiment: '' | MarketNews.Sentiment
        keyword: string
      },
      append: boolean
    ) => {
      const requestId = ++latestRequest.current
      if (append) {
        setLoadingMore(true)
      } else {
        setLoading(true)
      }
      try {
        const res = await getMarketNewsList({
          tag: filters.tag || undefined,
          tier: filters.tier || undefined,
          sentiment: filters.sentiment || undefined,
          keyword: filters.keyword || undefined,
          page: targetPage,
          pageSize,
          lang: intl.locale
        })
        if (requestId !== latestRequest.current) return
        if (res?.success && res?.data) {
          const nextItems = res.data.items || []
          setItems((prev) => (append ? [...prev, ...nextItems] : nextItems))
          setPage(res.data.page || targetPage)
          setHasMore(Boolean(res.data.hasMore))
        } else if (!append) {
          setItems([])
          setHasMore(false)
        }
      } finally {
        if (requestId === latestRequest.current) {
          setLoading(false)
          setLoadingMore(false)
        }
      }
    },
    [intl.locale]
  )

  useEffect(() => {
    setExpandedIds({})
    loadNews(
      1,
      {
        tag: selectedTag,
        tier: selectedTier,
        sentiment: selectedSentiment,
        keyword: debouncedKeyword
      },
      false
    )
  }, [selectedTag, selectedTier, selectedSentiment, debouncedKeyword, loadNews])

  const handleToggleTag = (tag: string) => {
    setSelectedTag((prev) => (prev === tag ? '' : tag))
  }

  const handleClearAllFilters = () => {
    setSelectedTag('')
    setSelectedTier('')
    setSelectedSentiment('')
    setKeyword('')
    setDebouncedKeyword('')
  }

  const toggleExpand = (id: string) => {
    setExpandedIds((prev) => ({
      ...prev,
      [id]: !prev[id]
    }))
  }

  const isCustomTag = Boolean(selectedTag) && !PRESET_TAGS.some((t) => t.code === selectedTag)
  const hasAnyFilter = Boolean(selectedTag || selectedTier || selectedSentiment || debouncedKeyword)

  return (
    <PageContainer pageBgColorMode="white">
      <div className="mn-page">
        <div className="mn-header">
          <h1 className="mn-title">{intl.formatMessage({ id: 'marketNews.title' })}</h1>

          <div className="mn-search-box">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1">
              <circle cx="11" cy="11" r="7" />
              <path d="m20 20-3.5-3.5" strokeLinecap="round" />
            </svg>
            <input
              type="text"
              value={keyword}
              placeholder={intl.formatMessage({ id: 'marketNews.searchPlaceholder' })}
              onChange={(e) => setKeyword(e.target.value)}
            />
            {keyword && (
              <button
                type="button"
                className="mn-search-clear"
                onClick={() => setKeyword('')}
                aria-label={intl.formatMessage({ id: 'ui.clear' })}
              >
                ×
              </button>
            )}
          </div>
        </div>

        {/* Source Tier & Sentiment Filter Bar */}
        <div className="mn-controls-row">
          <div className="mn-tier-tabs" role="tablist">
            {TIER_OPTIONS.map((opt) => {
              const active = selectedTier === opt.value
              return (
                <button
                  key={opt.value || 'all'}
                  type="button"
                  role="tab"
                  aria-selected={active}
                  className={`mn-tier-tab ${active ? 'is-active' : ''} ${opt.value === 'official' ? 'is-official-tab' : ''}`}
                  onClick={() => setSelectedTier(opt.value)}
                >
                  {opt.value === 'official' && (
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2">
                      <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" strokeLinecap="round" strokeLinejoin="round" />
                      <path d="m9 12 2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
                    </svg>
                  )}
                  <span>{intl.formatMessage({ id: opt.labelId })}</span>
                </button>
              )
            })}
          </div>

          <div className="mn-sentiment-group">
            <span className="mn-tag-prefix">{intl.formatMessage({ id: 'marketNews.sentimentLabel' })}</span>
            {SENTIMENT_OPTIONS.map((opt) => {
              const active = selectedSentiment === opt.value
              return (
                <button
                  key={opt.value || 'all'}
                  type="button"
                  className={`mn-sentiment-pill ${opt.value ? `is-${opt.value}` : ''} ${active ? 'is-active' : ''}`}
                  onClick={() => setSelectedSentiment(opt.value)}
                >
                  {opt.value === 'bullish' && <span aria-hidden="true">↑</span>}
                  {opt.value === 'bearish' && <span aria-hidden="true">↓</span>}
                  <span>{intl.formatMessage({ id: opt.labelId })}</span>
                </button>
              )
            })}
          </div>
        </div>

        <div className="mn-tag-bar">
          <span className="mn-tag-prefix">{intl.formatMessage({ id: 'marketNews.tagsLabel' })}</span>
          <div className="mn-tag-list">
            {PRESET_TAGS.map((tag) => {
              const active = selectedTag === tag.code
              return (
                <button
                  key={tag.code}
                  type="button"
                  className={`mn-tag-pill ${active ? 'is-active' : ''}`}
                  onClick={() => handleToggleTag(tag.code)}
                >
                  {intl.formatMessage({ id: tag.labelId })}
                </button>
              )
            })}
            {isCustomTag && (
              <button type="button" className="mn-tag-pill is-active" onClick={() => setSelectedTag('')}>
                <span>{selectedTag}</span>
                <span className="mn-tag-close">×</span>
              </button>
            )}
            {hasAnyFilter && (
              <button type="button" className="mn-clear-all-btn" onClick={handleClearAllFilters}>
                {intl.formatMessage({ id: 'marketNews.clearTag' })}
              </button>
            )}
          </div>
        </div>

        <div className="mn-feed">
          {loading ? (
            <div className="mn-state">
              <Spin indicator={<BubbleSpinner size={28} />} />
            </div>
          ) : items.length === 0 ? (
            <div className="mn-state">
              <Empty description={intl.formatMessage({ id: 'marketNews.empty' })} image={Empty.PRESENTED_IMAGE_SIMPLE} />
            </div>
          ) : (
            items.map((item, idx) => {
              const expanded = Boolean(expandedIds[item.id])
              const paragraphs = (item.content || item.summary || '')
                .split(/\n+/)
                .map((p) => p.trim())
                .filter(Boolean)
              const sentiment = normalizeSentiment(item.sentiment)
              const scoreText = formatSentimentScore(item.sentimentScore)
              const isOfficial = item.sourceTier === 'official'
              const isWire = item.sourceTier === 'wire'

              return (
                <article
                  key={item.id}
                  className={`mn-card ${idx % 2 === 0 ? 'is-tinted' : ''} ${expanded ? 'is-expanded' : ''} ${
                    isOfficial ? 'is-official-card' : ''
                  }`}
                >
                  <NewsCoverThumb imageUrl={item.imageUrl} variant={item.coverVariant} title={item.title} />

                  <div className="mn-card-body">
                    <h2 className="mn-card-title" onClick={() => toggleExpand(item.id)}>
                      <span>{item.title}</span>
                      {item.breaking && <span className="mn-breaking-dot" aria-label={intl.formatMessage({ id: 'ui.breaking' })} />}
                      <span className="mn-title-arrows" aria-hidden="true">
                        »
                      </span>
                    </h2>

                    <div className="mn-card-meta">
                      {isOfficial && (
                        <span className="mn-source-badge is-official">
                          <svg width="11" height="11" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.4">
                            <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" strokeLinecap="round" strokeLinejoin="round" />
                            <path d="m9 12 2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
                          </svg>
                          <span>{intl.formatMessage({ id: 'marketNews.badge.official' })}</span>
                        </span>
                      )}
                      {isWire && <span className="mn-source-badge is-wire">{intl.formatMessage({ id: 'marketNews.badge.wire' })}</span>}
                      <span className="mn-author">{item.author}</span>
                      <span className="mn-meta-sep">|</span>
                      <span className="mn-time">{gmtTime.format(item.publishedTimestamp) + ' GMT'}</span>

                      {sentiment && (
                        <span className={`mn-sentiment-badge is-${sentiment}`}>
                          {item.aiEnriched && <span className="mn-ai-tag">{intl.formatMessage({ id: 'marketNews.badge.ai' })}</span>}
                          <span className="mn-sentiment-text">
                            {sentiment === 'bullish' ? '↑ ' : sentiment === 'bearish' ? '↓ ' : ''}
                            {intl.formatMessage({ id: `marketNews.sentiment.${sentiment}` })}
                          </span>
                          {scoreText && <span className="mn-sentiment-score">{scoreText}</span>}
                        </span>
                      )}
                    </div>

                    {item.aiImpact && (
                      <div className="mn-ai-impact">
                        <span className="mn-ai-impact-label">{intl.formatMessage({ id: 'marketNews.aiImpactLabel' })}</span>
                        <span className="mn-ai-impact-text">{item.aiImpact}</span>
                      </div>
                    )}

                    <div className="mn-card-content">
                      {expanded ? (
                        paragraphs.map((para, pIdx) => (
                          <p key={pIdx} className="mn-paragraph">
                            {para}
                          </p>
                        ))
                      ) : (
                        <p className="mn-summary">{item.summary}</p>
                      )}
                    </div>

                    <div className="mn-card-footer">
                      <div className="mn-article-tags">
                        {(item.tags || []).map((tagText) => (
                          <button
                            key={tagText}
                            type="button"
                            className={`mn-chip ${selectedTag === tagText ? 'is-active' : ''}`}
                            onClick={() => handleToggleTag(tagText)}
                          >
                            {tagText}
                          </button>
                        ))}
                      </div>

                      <div className="mn-card-actions">
                        {item.sourceUrl && (
                          <a href={item.sourceUrl} target="_blank" rel="noopener noreferrer" className="mn-source-link">
                            {intl.formatMessage({ id: 'marketNews.sourceLink' })} ↗
                          </a>
                        )}
                        <button type="button" className="mn-expand-btn" aria-expanded={expanded} onClick={() => toggleExpand(item.id)}>
                          <svg
                            className={`mn-expand-icon ${expanded ? 'is-open' : ''}`}
                            width="16"
                            height="16"
                            viewBox="0 0 24 24"
                            fill="none"
                            stroke="currentColor"
                            strokeWidth="1.8"
                          >
                            <path d="m6 9 6 6 6-6" strokeLinecap="round" strokeLinejoin="round" />
                          </svg>
                        </button>
                      </div>
                    </div>
                  </div>
                </article>
              )
            })
          )}
        </div>

        {!loading && items.length > 0 && hasMore && (
          <div className="mn-load-more-wrap">
            <button
              type="button"
              className="mn-load-more-btn"
              disabled={loadingMore}
              onClick={() =>
                loadNews(
                  page + 1,
                  {
                    tag: selectedTag,
                    tier: selectedTier,
                    sentiment: selectedSentiment,
                    keyword: debouncedKeyword
                  },
                  true
                )
              }
            >
              {loadingMore ? intl.formatMessage({ id: 'marketNews.loadingMore' }) : intl.formatMessage({ id: 'marketNews.loadMore' })}
            </button>
          </div>
        )}
      </div>
    </PageContainer>
  )
}
