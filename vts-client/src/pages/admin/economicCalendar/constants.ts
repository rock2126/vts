export type DatePresetKey = 'lastMonth' | 'lastWeek' | 'yesterday' | 'today' | 'tomorrow' | 'thisWeek' | 'nextWeek' | 'thisMonth' | 'custom'

export interface TimezoneOption {
  id: string
  city: string
  iana: string
  offsetMinutes: number
  label: string
}

export interface CountryOption {
  code: string
  labelId: string
  defaultName: string
}

const formatOffsetLabel = (offsetMinutes: number): string => {
  const sign = offsetMinutes >= 0 ? '+' : '-'
  const abs = Math.abs(offsetMinutes)
  const h = String(Math.floor(abs / 60)).padStart(2, '0')
  const m = String(abs % 60).padStart(2, '0')
  return `GMT${sign}${h}:${m}`
}

const RAW_TIMEZONES: Array<{ id: string; city: string; iana: string; offsetMinutes: number }> = [
  { id: 'Pacific/Honolulu', city: 'Honolulu', iana: 'Pacific/Honolulu', offsetMinutes: -600 },
  { id: 'America/Anchorage', city: 'Anchorage', iana: 'America/Anchorage', offsetMinutes: -540 },
  { id: 'America/Los_Angeles', city: 'Los Angeles', iana: 'America/Los_Angeles', offsetMinutes: -480 },
  { id: 'America/Vancouver', city: 'Vancouver', iana: 'America/Vancouver', offsetMinutes: -480 },
  { id: 'America/Denver', city: 'Denver', iana: 'America/Denver', offsetMinutes: -420 },
  { id: 'America/Chicago', city: 'Chicago', iana: 'America/Chicago', offsetMinutes: -360 },
  { id: 'America/Mexico_City', city: 'Mexico City', iana: 'America/Mexico_City', offsetMinutes: -360 },
  { id: 'America/New_York', city: 'New York', iana: 'America/New_York', offsetMinutes: -300 },
  { id: 'America/Toronto', city: 'Toronto', iana: 'America/Toronto', offsetMinutes: -300 },
  { id: 'America/Sao_Paulo', city: 'Sao Paulo', iana: 'America/Sao_Paulo', offsetMinutes: -180 },
  { id: 'UTC', city: 'UTC', iana: 'UTC', offsetMinutes: 0 },
  { id: 'Europe/London', city: 'London', iana: 'Europe/London', offsetMinutes: 0 },
  { id: 'Europe/Berlin', city: 'Berlin', iana: 'Europe/Berlin', offsetMinutes: 60 },
  { id: 'Europe/Frankfurt', city: 'Frankfurt', iana: 'Europe/Berlin', offsetMinutes: 60 },
  { id: 'Europe/Paris', city: 'Paris', iana: 'Europe/Paris', offsetMinutes: 60 },
  { id: 'Europe/Zurich', city: 'Zurich', iana: 'Europe/Zurich', offsetMinutes: 60 },
  { id: 'Africa/Johannesburg', city: 'Johannesburg', iana: 'Africa/Johannesburg', offsetMinutes: 120 },
  { id: 'Europe/Athens', city: 'Athens', iana: 'Europe/Athens', offsetMinutes: 120 },
  { id: 'Europe/Moscow', city: 'Moscow', iana: 'Europe/Moscow', offsetMinutes: 180 },
  { id: 'Asia/Dubai', city: 'Dubai', iana: 'Asia/Dubai', offsetMinutes: 240 },
  { id: 'Asia/Karachi', city: 'Karachi', iana: 'Asia/Karachi', offsetMinutes: 300 },
  { id: 'Asia/Kolkata', city: 'Kolkata', iana: 'Asia/Kolkata', offsetMinutes: 330 },
  { id: 'Asia/Dhaka', city: 'Dhaka', iana: 'Asia/Dhaka', offsetMinutes: 360 },
  { id: 'Asia/Bangkok', city: 'Bangkok', iana: 'Asia/Bangkok', offsetMinutes: 420 },
  { id: 'Asia/Ho_Chi_Minh', city: 'Ho Chi Minh', iana: 'Asia/Ho_Chi_Minh', offsetMinutes: 420 },
  { id: 'Asia/Jakarta', city: 'Jakarta', iana: 'Asia/Jakarta', offsetMinutes: 420 },
  { id: 'Asia/Phnom_Penh', city: 'Phnom Penh', iana: 'Asia/Phnom_Penh', offsetMinutes: 420 },
  { id: 'Asia/Pontianak', city: 'Pontianak', iana: 'Asia/Pontianak', offsetMinutes: 420 },
  { id: 'Asia/Tomsk', city: 'Tomsk', iana: 'Asia/Tomsk', offsetMinutes: 420 },
  { id: 'Asia/Vientiane', city: 'Vientiane', iana: 'Asia/Vientiane', offsetMinutes: 420 },
  { id: 'Asia/Beijing', city: 'Beijing', iana: 'Asia/Shanghai', offsetMinutes: 480 },
  { id: 'Asia/Brunei', city: 'Brunei', iana: 'Asia/Brunei', offsetMinutes: 480 },
  { id: 'Antarctica/Casey', city: 'Casey', iana: 'Antarctica/Casey', offsetMinutes: 480 },
  { id: 'Asia/Hong_Kong', city: 'Hong Kong', iana: 'Asia/Hong_Kong', offsetMinutes: 480 },
  { id: 'Asia/Kuala_Lumpur', city: 'Kuala Lumpur', iana: 'Asia/Kuala_Lumpur', offsetMinutes: 480 },
  { id: 'Asia/Makassar', city: 'Makassar', iana: 'Asia/Makassar', offsetMinutes: 480 },
  { id: 'Asia/Manila', city: 'Manila', iana: 'Asia/Manila', offsetMinutes: 480 },
  { id: 'Australia/Perth', city: 'Perth', iana: 'Australia/Perth', offsetMinutes: 480 },
  { id: 'Asia/Singapore', city: 'Singapore', iana: 'Asia/Singapore', offsetMinutes: 480 },
  { id: 'Asia/Taipei', city: 'Taipei', iana: 'Asia/Taipei', offsetMinutes: 480 },
  { id: 'Asia/Ulaanbaatar', city: 'Ulaanbaatar', iana: 'Asia/Ulaanbaatar', offsetMinutes: 480 },
  { id: 'Australia/Eucla', city: 'Eucla', iana: 'Australia/Eucla', offsetMinutes: 525 },
  { id: 'Asia/Chita', city: 'Chita', iana: 'Asia/Chita', offsetMinutes: 540 },
  { id: 'Asia/Seoul', city: 'Seoul', iana: 'Asia/Seoul', offsetMinutes: 540 },
  { id: 'Asia/Tokyo', city: 'Tokyo', iana: 'Asia/Tokyo', offsetMinutes: 540 },
  { id: 'Australia/Sydney', city: 'Sydney', iana: 'Australia/Sydney', offsetMinutes: 600 },
  { id: 'Pacific/Auckland', city: 'Auckland', iana: 'Pacific/Auckland', offsetMinutes: 720 }
]

export const TIMEZONE_OPTIONS: TimezoneOption[] = RAW_TIMEZONES.map((tz) => ({
  ...tz,
  label: `(${formatOffsetLabel(tz.offsetMinutes)}) ${tz.city}`
}))

export const DEFAULT_TIMEZONE_ID = 'Asia/Beijing'

export function resolveDefaultTimezoneId(): string {
  try {
    const browserTz = Intl.DateTimeFormat().resolvedOptions().timeZone
    if (browserTz === 'Asia/Shanghai' || browserTz === 'Asia/Chongqing') {
      return DEFAULT_TIMEZONE_ID
    }
    const matchedByIana = TIMEZONE_OPTIONS.find((item) => item.iana === browserTz)
    if (matchedByIana) {
      return matchedByIana.id
    }
    const browserOffsetMinutes = -new Date().getTimezoneOffset()
    if (browserOffsetMinutes === 480) {
      return DEFAULT_TIMEZONE_ID
    }
    const matchedByOffset = TIMEZONE_OPTIONS.find((item) => item.offsetMinutes === browserOffsetMinutes)
    if (matchedByOffset) {
      return matchedByOffset.id
    }
  } catch {
    // ignore
  }
  return DEFAULT_TIMEZONE_ID
}

export const COUNTRY_OPTIONS: CountryOption[] = [
  { code: 'CN', labelId: 'economicCalendar.country.CN', defaultName: '中国' },
  { code: 'CA', labelId: 'economicCalendar.country.CA', defaultName: '加拿大' },
  { code: 'ZA', labelId: 'economicCalendar.country.ZA', defaultName: '南非' },
  { code: 'MX', labelId: 'economicCalendar.country.MX', defaultName: '墨西哥' },
  { code: 'DE', labelId: 'economicCalendar.country.DE', defaultName: '德国' },
  { code: 'NZ', labelId: 'economicCalendar.country.NZ', defaultName: '新西兰' },
  { code: 'JP', labelId: 'economicCalendar.country.JP', defaultName: '日本' },
  { code: 'EA', labelId: 'economicCalendar.country.EA', defaultName: '欧元区' },
  { code: 'FR', labelId: 'economicCalendar.country.FR', defaultName: '法国' },
  { code: 'AU', labelId: 'economicCalendar.country.AU', defaultName: '澳大利亚' },
  { code: 'CH', labelId: 'economicCalendar.country.CH', defaultName: '瑞士' },
  { code: 'US', labelId: 'economicCalendar.country.US', defaultName: '美国' },
  { code: 'GB', labelId: 'economicCalendar.country.GB', defaultName: '英国' }
]

export const DATE_PRESET_OPTIONS: Array<{ key: Exclude<DatePresetKey, 'custom'>; labelId: string }> = [
  { key: 'lastMonth', labelId: 'economicCalendar.date.lastMonth' },
  { key: 'lastWeek', labelId: 'economicCalendar.date.lastWeek' },
  { key: 'yesterday', labelId: 'economicCalendar.date.yesterday' },
  { key: 'today', labelId: 'economicCalendar.date.today' },
  { key: 'tomorrow', labelId: 'economicCalendar.date.tomorrow' },
  { key: 'thisWeek', labelId: 'economicCalendar.date.thisWeek' },
  { key: 'nextWeek', labelId: 'economicCalendar.date.nextWeek' },
  { key: 'thisMonth', labelId: 'economicCalendar.date.thisMonth' }
]

export const IMPACT_OPTIONS: Array<{ value: EconomicCalendar.ImpactLevel; labelId: string }> = [
  { value: 1, labelId: 'economicCalendar.impact.low' },
  { value: 2, labelId: 'economicCalendar.impact.medium' },
  { value: 3, labelId: 'economicCalendar.impact.high' }
]

export const EVENT_TYPE_OPTIONS: Array<{ value: EconomicCalendar.EventTypeFilter; labelId: string }> = [
  { value: 'all', labelId: 'economicCalendar.eventType.all' },
  { value: 'economic', labelId: 'economicCalendar.eventType.economic' },
  { value: 'holiday', labelId: 'economicCalendar.eventType.holiday' }
]
