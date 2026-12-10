declare namespace EconomicCalendar {
  type EventType = 'economic' | 'holiday'
  type EventTypeFilter = 'all' | EventType
  type ImpactLevel = 1 | 2 | 3

  interface EventItem {
    id: string
    eventId: string
    name: string
    period?: string | null
    countryCode: string
    countryName?: string
    currencyCode?: string
    dateUtc: string
    timestamp: number
    impact: ImpactLevel
    eventType: EventType
    actual?: string | null
    forecast?: string | null
    previous?: string | null
    actualNum?: number | null
    forecastNum?: number | null
    previousNum?: number | null
    unit?: string | null
    description?: string | null
    source?: string | null
    hasHistory?: boolean
  }

  interface ListResponse {
    provider: string
    fallback: boolean
    serverTime: number
    items: EventItem[]
  }

  interface HistoryPoint {
    id: string
    dateUtc: string
    timestamp: number
    actual?: number | null
    forecast?: number | null
    previous?: number | null
    displayActual?: string | null
    displayForecast?: string | null
    displayPrevious?: string | null
    unit?: string | null
    period?: string | null
  }

  interface EventDetail {
    provider: string
    fallback: boolean
    event?: EventItem | null
    description?: string | null
    source?: string | null
    unit?: string | null
    history: HistoryPoint[]
  }

  interface QueryEventsParams {
    fromUtc?: string
    toUtc?: string
    countries?: string
    impacts?: string
    eventType?: EventTypeFilter
    keyword?: string
    lang?: string
  }

  interface QueryDetailParams {
    eventDateId?: string
    lang?: string
  }
}
