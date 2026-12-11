declare namespace MarketNews {
  type SourceTier = 'official' | 'wire' | 'market'
  type Sentiment = 'bullish' | 'bearish' | 'neutral'

  interface NewsItem {
    id: string
    title: string
    summary: string
    content?: string
    author: string
    publishedAtUtc: string
    publishedTimestamp: number
    imageUrl?: string | null
    coverVariant?: string | null
    tags: string[]
    tagCodes?: string[]
    breaking?: boolean
    sourceUrl?: string | null
    sourceAdapter?: string | null
    sourceTier?: SourceTier | string | null
    sentiment?: Sentiment | string | null
    sentimentScore?: number | null
    aiImpact?: string | null
    aiEnriched?: boolean | null
  }

  interface ListResponse {
    provider: string
    fallback: boolean
    page: number
    pageSize: number
    total: number
    hasMore: boolean
    serverTime: number
    items: NewsItem[]
  }

  interface QueryParams {
    tag?: string
    keyword?: string
    sentiment?: Sentiment
    tier?: SourceTier
    page?: number
    pageSize?: number
    lang?: string
  }
}
