declare namespace TradingSignal {
  type Category = 'forex' | 'crypto' | 'stocks' | 'indices' | 'commodities'
  type Direction = 'bullish' | 'bearish'

  interface SignalItem {
    id: string
    symbol: string
    tradeSymbol: string
    category: Category
    timeframe: string
    publishedAtUtc: string
    publishedTimestamp: number
    publishedLabel?: string
    direction: Direction
    expectedMove: string
    targetPrice: string
    pivotPrice: string
    currentPrice?: string
    resistances?: string[]
    supports?: string[]
    decimals?: number
    xLabels?: string[]
    chartImageUrl?: string | null
    preferredScenario?: string
    alternativeScenario?: string
    attribution?: string
  }

  interface ListResponse {
    provider: string
    fallback: boolean
    category: string
    serverTime: number
    items: SignalItem[]
  }

  interface QueryParams {
    category?: Category | 'all'
    keyword?: string
    lang?: string
  }
}
