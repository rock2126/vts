declare namespace MarketNews {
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
    page?: number
    pageSize?: number
    lang?: string
  }
}
