import './index.less'

import { useIntl } from '@umijs/max'
import { Empty, Spin } from 'antd'
import React, { useCallback, useEffect, useState } from 'react'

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

const MONTH_ABBR = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']

function formatGmtTime(timestamp: number): string {
  const d = new Date(timestamp)
  const mon = MONTH_ABBR[d.getUTCMonth()]
  const day = String(d.getUTCDate()).padStart(2, '0')
  const hh = String(d.getUTCHours()).padStart(2, '0')
  const mm = String(d.getUTCMinutes()).padStart(2, '0')
  return `${mon} ${day}, ${hh}:${mm} GMT`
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
  const [items, setItems] = useState<MarketNews.NewsItem[]>([])
  const [page, setPage] = useState(1)
  const [hasMore, setHasMore] = useState(false)
  const [loading, setLoading] = useState(false)
  const [loadingMore, setLoadingMore] = useState(false)
  const [expandedIds, setExpandedIds] = useState<Record<string, boolean>>({})

  const pageSize = 6

  const loadNews = useCallback(
    async (targetPage: number, tag: string, append: boolean) => {
      if (append) {
        setLoadingMore(true)
      } else {
        setLoading(true)
      }
      try {
        const res = await getMarketNewsList({
          tag: tag || undefined,
          page: targetPage,
          pageSize,
          lang: intl.locale
        })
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
        setLoading(false)
        setLoadingMore(false)
      }
    },
    [intl.locale]
  )

  useEffect(() => {
    setExpandedIds({})
    loadNews(1, selectedTag, false)
  }, [selectedTag, loadNews])

  const handleToggleTag = (tag: string) => {
    setSelectedTag((prev) => (prev === tag ? '' : tag))
  }

  const toggleExpand = (id: string) => {
    setExpandedIds((prev) => ({
      ...prev,
      [id]: !prev[id]
    }))
  }

  const isCustomTag = Boolean(selectedTag) && !PRESET_TAGS.some((t) => t.code === selectedTag)

  return (
    <PageContainer pageBgColorMode="white">
      <div className="mn-page">
        <div className="mn-header">
          <h1 className="mn-title">{intl.formatMessage({ id: 'marketNews.title' })}</h1>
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
          </div>
        </div>

        <div className="mn-feed">
          {loading ? (
            <div className="mn-state">
              <Spin />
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

              return (
                <article key={item.id} className={`mn-card ${idx % 2 === 0 ? 'is-tinted' : ''} ${expanded ? 'is-expanded' : ''}`}>
                  <NewsCoverThumb imageUrl={item.imageUrl} variant={item.coverVariant} title={item.title} />

                  <div className="mn-card-body">
                    <h2 className="mn-card-title" onClick={() => toggleExpand(item.id)}>
                      <span>{item.title}</span>
                      {item.breaking && <span className="mn-breaking-dot" aria-label="breaking" />}
                      <span className="mn-title-arrows" aria-hidden="true">
                        »
                      </span>
                    </h2>

                    <div className="mn-card-meta">
                      <span className="mn-author">{item.author}</span>
                      <span className="mn-meta-sep">|</span>
                      <span className="mn-time">{formatGmtTime(item.publishedTimestamp)}</span>
                    </div>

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
                </article>
              )
            })
          )}
        </div>

        {!loading && items.length > 0 && hasMore && (
          <div className="mn-load-more-wrap">
            <button type="button" className="mn-load-more-btn" disabled={loadingMore} onClick={() => loadNews(page + 1, selectedTag, true)}>
              {loadingMore ? intl.formatMessage({ id: 'marketNews.loadingMore' }) : intl.formatMessage({ id: 'marketNews.loadMore' })}
            </button>
          </div>
        )}
      </div>
    </PageContainer>
  )
}
