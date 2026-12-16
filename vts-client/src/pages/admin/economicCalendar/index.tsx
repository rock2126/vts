import './index.less'

import { useIntl } from '@umijs/max'
import { Empty, Spin } from 'antd'
import dayjs, { Dayjs } from 'dayjs'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

import BubbleSpinner from '@/components/Base/BubbleSpinner'
import PageContainer from '@/components/Admin/PageContainer'
import { getEconomicCalendarEvents } from '@/services/api/market/economicCalendar'

import CountryFlag from './components/CountryFlag'
import CustomDateRangeModal from './components/CustomDateRangeModal'
import EventDetailModal from './components/EventDetailModal'
import FilterBar from './components/FilterBar'
import ImpactBars from './components/ImpactBars'
import { DatePresetKey, resolveDefaultTimezoneId, TIMEZONE_OPTIONS } from './constants'

interface DateGroup {
  dateKey: string
  dateLabel: string
  items: EconomicCalendar.EventItem[]
}

function getShiftedParts(timestampMs: number, offsetMinutes: number) {
  const shifted = new Date(timestampMs + offsetMinutes * 60_000)
  const year = shifted.getUTCFullYear()
  const month = shifted.getUTCMonth() + 1
  const day = shifted.getUTCDate()
  const weekday = shifted.getUTCDay()
  const hh = String(shifted.getUTCHours()).padStart(2, '0')
  const mm = String(shifted.getUTCMinutes()).padStart(2, '0')
  return {
    year,
    month,
    day,
    weekday,
    dateKey: `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`,
    timeStr: `${hh}:${mm}`
  }
}

function computeUtcRangeForPreset(
  preset: DatePresetKey,
  offsetMinutes: number,
  customRange: [Dayjs, Dayjs] | null
): { fromUtc: string; toUtc: string } {
  const nowParts = getShiftedParts(Date.now(), offsetMinutes)
  const tzToday = dayjs(`${nowParts.year}-${String(nowParts.month).padStart(2, '0')}-${String(nowParts.day).padStart(2, '0')}`)

  let startDay: Dayjs = tzToday
  let endDay: Dayjs = tzToday

  if (preset === 'custom' && customRange) {
    startDay = customRange[0].startOf('day')
    endDay = customRange[1].startOf('day')
  } else {
    switch (preset) {
      case 'yesterday':
        startDay = tzToday.subtract(1, 'day')
        endDay = startDay
        break
      case 'tomorrow':
        startDay = tzToday.add(1, 'day')
        endDay = startDay
        break
      case 'thisWeek': {
        const diffToMonday = (tzToday.day() + 6) % 7
        startDay = tzToday.subtract(diffToMonday, 'day')
        endDay = startDay.add(6, 'day')
        break
      }
      case 'lastWeek': {
        const diffToMonday = (tzToday.day() + 6) % 7
        startDay = tzToday.subtract(diffToMonday + 7, 'day')
        endDay = startDay.add(6, 'day')
        break
      }
      case 'nextWeek': {
        const diffToMonday = (tzToday.day() + 6) % 7
        startDay = tzToday.subtract(diffToMonday, 'day').add(7, 'day')
        endDay = startDay.add(6, 'day')
        break
      }
      case 'thisMonth':
        startDay = tzToday.startOf('month')
        endDay = tzToday.endOf('month')
        break
      case 'lastMonth':
        startDay = tzToday.subtract(1, 'month').startOf('month')
        endDay = startDay.endOf('month')
        break
      case 'today':
      default:
        startDay = tzToday
        endDay = tzToday
        break
    }
  }

  // Convert local day boundaries in selected timezone offset to exact UTC ISO instants
  const startUtcMs = Date.UTC(startDay.year(), startDay.month(), startDay.date(), 0, 0, 0, 0) - offsetMinutes * 60_000
  const endUtcMs = Date.UTC(endDay.year(), endDay.month(), endDay.date(), 23, 59, 59, 999) - offsetMinutes * 60_000

  return {
    fromUtc: new Date(startUtcMs).toISOString().replace(/\.\d{3}Z$/, 'Z'),
    toUtc: new Date(endUtcMs).toISOString().replace(/\.\d{3}Z$/, 'Z')
  }
}

export default function EconomicCalendarPage() {
  const intl = useIntl()
  const isZh = intl.locale.toLowerCase().startsWith('zh')

  const defaultTimezoneId = useMemo(() => resolveDefaultTimezoneId(), [])

  const [timezoneId, setTimezoneId] = useState<string>(defaultTimezoneId)
  const [datePreset, setDatePreset] = useState<DatePresetKey>('today')
  const [customDateRange, setCustomDateRange] = useState<[Dayjs, Dayjs] | null>(null)
  const [customModalOpen, setCustomModalOpen] = useState(false)
  const [selectedCountries, setSelectedCountries] = useState<string[]>([])
  const [selectedImpacts, setSelectedImpacts] = useState<EconomicCalendar.ImpactLevel[]>([])
  const [eventType, setEventType] = useState<EconomicCalendar.EventTypeFilter>('all')

  const [searchOpen, setSearchOpen] = useState(false)
  const [searchKeyword, setSearchKeyword] = useState('')
  const searchInputRef = useRef<HTMLInputElement>(null)

  const [loading, setLoading] = useState(false)
  const [events, setEvents] = useState<EconomicCalendar.EventItem[]>([])
  const [serverTime, setServerTime] = useState<number>(() => Date.now())

  const [detailEvent, setDetailEvent] = useState<EconomicCalendar.EventItem | null>(null)

  const currentTimezone = useMemo(() => {
    return TIMEZONE_OPTIONS.find((item) => item.id === timezoneId) || TIMEZONE_OPTIONS[0]
  }, [timezoneId])

  const latestRequest = useRef(0)
  const fetchCalendarEvents = useCallback(async () => {
    const requestId = ++latestRequest.current
    setLoading(true)
    try {
      const { fromUtc, toUtc } = computeUtcRangeForPreset(datePreset, currentTimezone.offsetMinutes, customDateRange)
      const res = await getEconomicCalendarEvents({
        fromUtc,
        toUtc,
        countries: selectedCountries.length ? selectedCountries.join(',') : undefined,
        impacts: selectedImpacts.length ? selectedImpacts.join(',') : undefined,
        eventType,
        lang: intl.locale
      })
      if (requestId !== latestRequest.current) return
      if (res?.success && res?.data) {
        const next = res.data.items || []
        setEvents(next)
        setDetailEvent((old) => old && (next.find((item) => item.id === old.id) || null))
        if (res.data.serverTime) {
          setServerTime(res.data.serverTime)
        } else {
          setServerTime(Date.now())
        }
      } else {
        setEvents([])
      }
    } finally {
      if (requestId === latestRequest.current) setLoading(false)
    }
  }, [datePreset, currentTimezone.offsetMinutes, customDateRange, selectedCountries, selectedImpacts, eventType, intl.locale])

  useEffect(() => {
    fetchCalendarEvents()
  }, [fetchCalendarEvents])

  useEffect(() => {
    if (searchOpen) {
      requestAnimationFrame(() => searchInputRef.current?.focus())
    }
  }, [searchOpen])

  const filteredEvents = useMemo(() => {
    const q = searchKeyword.trim().toLowerCase()
    if (!q) {
      return events
    }
    return events.filter((item) => {
      const hay = `${item.name || ''} ${item.period || ''} ${item.countryCode || ''} ${item.countryName || ''}`.toLowerCase()
      return hay.includes(q)
    })
  }, [events, searchKeyword])

  const groupedEvents: DateGroup[] = useMemo(() => {
    const map = new Map<string, DateGroup>()
    filteredEvents.forEach((item) => {
      const parts = getShiftedParts(item.timestamp, currentTimezone.offsetMinutes)
      let group = map.get(parts.dateKey)
      if (!group) {
        const weekdayText = intl.formatMessage({ id: `economicCalendar.weekday.${parts.weekday}` })
        const dateLabel = isZh
          ? `${parts.year}年${parts.month}月${parts.day}日 ${weekdayText}`
          : `${parts.year}-${String(parts.month).padStart(2, '0')}-${String(parts.day).padStart(2, '0')} ${weekdayText}`
        group = {
          dateKey: parts.dateKey,
          dateLabel,
          items: []
        }
        map.set(parts.dateKey, group)
      }
      group.items.push(item)
    })
    return Array.from(map.values())
  }, [filteredEvents, currentTimezone.offsetMinutes, intl, isZh])

  const handleReset = () => {
    setTimezoneId(defaultTimezoneId)
    setDatePreset('today')
    setCustomDateRange(null)
    setSelectedCountries([])
    setSelectedImpacts([])
    setEventType('all')
    setSearchKeyword('')
    setSearchOpen(false)
  }

  return (
    <PageContainer pageBgColorMode="white">
      <div className="ec-page">
        <div className="ec-page-header">
          <h1 className="ec-page-title">{intl.formatMessage({ id: 'economicCalendar.title' })}</h1>
        </div>

        <FilterBar
          timezoneId={timezoneId}
          onTimezoneChange={setTimezoneId}
          datePreset={datePreset}
          customDateRange={customDateRange}
          onDatePresetChange={(preset) => {
            setDatePreset(preset)
            setCustomDateRange(null)
          }}
          onOpenCustomDate={() => setCustomModalOpen(true)}
          selectedCountries={selectedCountries}
          onCountriesChange={setSelectedCountries}
          selectedImpacts={selectedImpacts}
          onImpactsChange={setSelectedImpacts}
          eventType={eventType}
          onEventTypeChange={setEventType}
          onReset={handleReset}
        />

        <div className="ec-table-wrapper">
          <div className="ec-table-head">
            <div className="ec-col ec-col-time">{intl.formatMessage({ id: 'economicCalendar.col.time' })}</div>
            <div className="ec-col ec-col-country">{intl.formatMessage({ id: 'economicCalendar.col.country' })}</div>
            <div className="ec-col ec-col-event">
              {searchOpen ? (
                <div className="ec-inline-search">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                    <circle cx="11" cy="11" r="7" />
                    <path d="m20 20-3.5-3.5" strokeLinecap="round" />
                  </svg>
                  <input
                    ref={searchInputRef}
                    type="text"
                    value={searchKeyword}
                    placeholder={intl.formatMessage({ id: 'economicCalendar.searchPlaceholder' })}
                    onChange={(e) => setSearchKeyword(e.target.value)}
                    onKeyDown={(e) => {
                      if (e.key === 'Escape') {
                        setSearchKeyword('')
                        setSearchOpen(false)
                      }
                    }}
                  />
                  <button
                    type="button"
                    className="ec-inline-search-clear"
                    onClick={() => {
                      setSearchKeyword('')
                      setSearchOpen(false)
                    }}
                    aria-label={intl.formatMessage({ id: 'ui.closeSearch' })}
                  >
                    <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2">
                      <path d="M18 6 6 18M6 6l12 12" strokeLinecap="round" />
                    </svg>
                  </button>
                </div>
              ) : (
                <button type="button" className="ec-event-search-trigger" onClick={() => setSearchOpen(true)}>
                  <span>{intl.formatMessage({ id: 'economicCalendar.col.event' })}</span>
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                    <circle cx="11" cy="11" r="7" />
                    <path d="m20 20-3.5-3.5" strokeLinecap="round" />
                  </svg>
                </button>
              )}
            </div>
            <div className="ec-col ec-col-impact">{intl.formatMessage({ id: 'economicCalendar.col.impact' })}</div>
            <div className="ec-col ec-col-num">{intl.formatMessage({ id: 'economicCalendar.col.actual' })}</div>
            <div className="ec-col ec-col-num">{intl.formatMessage({ id: 'economicCalendar.col.forecast' })}</div>
            <div className="ec-col ec-col-num">{intl.formatMessage({ id: 'economicCalendar.col.previous' })}</div>
            <div className="ec-col ec-col-action" />
          </div>

          <div className="ec-table-body">
            {loading ? (
              <div className="ec-loading-state">
                <Spin indicator={<BubbleSpinner size={28} />} />
              </div>
            ) : groupedEvents.length === 0 ? (
              <div className="ec-empty-state">
                <Empty description={intl.formatMessage({ id: 'economicCalendar.empty' })} image={Empty.PRESENTED_IMAGE_SIMPLE} />
              </div>
            ) : (
              groupedEvents.map((group) => (
                <div key={group.dateKey} className="ec-date-group">
                  <div className="ec-date-group-header">{group.dateLabel}</div>
                  {group.items.map((item) => {
                    const parts = getShiftedParts(item.timestamp, currentTimezone.offsetMinutes)
                    const isPast = item.timestamp < serverTime
                    return (
                      <div
                        key={item.id}
                        className={`ec-table-row ${isPast ? 'is-past' : 'is-upcoming'}`}
                        onClick={() => setDetailEvent(item)}
                      >
                        <div className="ec-col ec-col-time">{parts.timeStr}</div>
                        <div className="ec-col ec-col-country">
                          <CountryFlag code={item.countryCode} size={18} dimmed={isPast} />
                          <span className="ec-country-code">{item.countryCode}</span>
                        </div>
                        <div className="ec-col ec-col-event">
                          <span className="ec-event-title">
                            {item.name}
                            {item.period ? <em className="ec-period-italic">{item.period}</em> : null}
                          </span>
                        </div>
                        <div className="ec-col ec-col-impact">
                          <ImpactBars impact={item.impact} dimmed={isPast} />
                        </div>
                        <div className="ec-col ec-col-num">{item.actual || '-'}</div>
                        <div className="ec-col ec-col-num">{item.forecast || '-'}</div>
                        <div className="ec-col ec-col-num">{item.previous || '-'}</div>
                        <div className="ec-col ec-col-action">
                          <button
                            type="button"
                            className="ec-chart-btn"
                            title={intl.formatMessage({ id: 'economicCalendar.detail.viewChart' })}
                            aria-label={intl.formatMessage({ id: 'economicCalendar.detail.viewChart' })}
                            onClick={(e) => {
                              e.stopPropagation()
                              setDetailEvent(item)
                            }}
                          >
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9">
                              <path d="M4 4v16h16" strokeLinecap="round" strokeLinejoin="round" />
                              <path d="m7 15 4-4 3 3 5-6" strokeLinecap="round" strokeLinejoin="round" />
                            </svg>
                          </button>
                        </div>
                      </div>
                    )
                  })}
                </div>
              ))
            )}
          </div>
        </div>
      </div>

      <CustomDateRangeModal
        open={customModalOpen}
        initialStart={customDateRange?.[0] || null}
        initialEnd={customDateRange?.[1] || null}
        onCancel={() => setCustomModalOpen(false)}
        onApply={(start, end) => {
          setCustomDateRange([start, end])
          setDatePreset('custom')
          setCustomModalOpen(false)
        }}
      />

      <EventDetailModal
        open={Boolean(detailEvent)}
        event={detailEvent}
        offsetMinutes={currentTimezone.offsetMinutes}
        onClose={() => setDetailEvent(null)}
      />
    </PageContainer>
  )
}
