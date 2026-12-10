import { useIntl } from '@umijs/max'
import dayjs, { Dayjs } from 'dayjs'
import React, { useEffect, useMemo, useRef, useState } from 'react'

import {
  COUNTRY_OPTIONS,
  DATE_PRESET_OPTIONS,
  DatePresetKey,
  EVENT_TYPE_OPTIONS,
  IMPACT_OPTIONS,
  TIMEZONE_OPTIONS,
  TimezoneOption
} from '../constants'
import CountryFlag from './CountryFlag'
import ImpactBars from './ImpactBars'

export interface FilterBarProps {
  timezoneId: string
  onTimezoneChange: (tzId: string) => void
  datePreset: DatePresetKey
  customDateRange: [Dayjs, Dayjs] | null
  onDatePresetChange: (preset: Exclude<DatePresetKey, 'custom'>) => void
  onOpenCustomDate: () => void
  selectedCountries: string[]
  onCountriesChange: (countries: string[]) => void
  selectedImpacts: EconomicCalendar.ImpactLevel[]
  onImpactsChange: (impacts: EconomicCalendar.ImpactLevel[]) => void
  eventType: EconomicCalendar.EventTypeFilter
  onEventTypeChange: (type: EconomicCalendar.EventTypeFilter) => void
  onReset: () => void
}

type OpenDropdownKey = 'timezone' | 'date' | 'country' | 'impact' | 'eventType' | null

export default function FilterBar({
  timezoneId,
  onTimezoneChange,
  datePreset,
  customDateRange,
  onDatePresetChange,
  onOpenCustomDate,
  selectedCountries,
  onCountriesChange,
  selectedImpacts,
  onImpactsChange,
  eventType,
  onEventTypeChange,
  onReset
}: FilterBarProps) {
  const intl = useIntl()
  const [openDropdown, setOpenDropdown] = useState<OpenDropdownKey>(null)
  const [tzQuery, setTzQuery] = useState('')
  const containerRef = useRef<HTMLDivElement>(null)
  const tzInputRef = useRef<HTMLInputElement>(null)

  const currentTimezone: TimezoneOption = useMemo(() => {
    return TIMEZONE_OPTIONS.find((item) => item.id === timezoneId) || TIMEZONE_OPTIONS[0]
  }, [timezoneId])

  useEffect(() => {
    const handleOutsideClick = (event: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(event.target as Node)) {
        setOpenDropdown(null)
      }
    }
    document.addEventListener('mousedown', handleOutsideClick)
    return () => document.removeEventListener('mousedown', handleOutsideClick)
  }, [])

  useEffect(() => {
    if (openDropdown === 'timezone') {
      setTzQuery(currentTimezone.label)
      requestAnimationFrame(() => {
        tzInputRef.current?.focus()
        tzInputRef.current?.select()
      })
    } else {
      setTzQuery('')
    }
  }, [openDropdown, currentTimezone.label])

  const filteredTimezones = useMemo(() => {
    const q = tzQuery.trim().toLowerCase()
    if (!q || q === currentTimezone.label.toLowerCase()) {
      return TIMEZONE_OPTIONS
    }
    return TIMEZONE_OPTIONS.filter(
      (item) => item.label.toLowerCase().includes(q) || item.city.toLowerCase().includes(q) || item.iana.toLowerCase().includes(q)
    )
  }, [tzQuery, currentTimezone.label])

  const dateTriggerLabel = useMemo(() => {
    if (datePreset === 'custom' && customDateRange) {
      const [start, end] = customDateRange
      if (start.isSame(end, 'day')) {
        return start.format('MM/DD')
      }
      return `${start.format('MM/DD')} - ${end.format('MM/DD')}`
    }
    const found = DATE_PRESET_OPTIONS.find((d) => d.key === datePreset)
    return found ? intl.formatMessage({ id: found.labelId }) : intl.formatMessage({ id: 'economicCalendar.date.today' })
  }, [datePreset, customDateRange, intl])

  const countryTriggerLabel = useMemo(() => {
    if (selectedCountries.length === 0) {
      return intl.formatMessage({ id: 'economicCalendar.countries.all' })
    }
    if (selectedCountries.length === 1) {
      const found = COUNTRY_OPTIONS.find((c) => c.code === selectedCountries[0])
      return found ? intl.formatMessage({ id: found.labelId }) : selectedCountries[0]
    }
    return intl.formatMessage({ id: 'economicCalendar.countries.selectedCount' }, { count: selectedCountries.length })
  }, [selectedCountries, intl])

  const impactTriggerLabel = useMemo(() => {
    if (selectedImpacts.length === 0) {
      return intl.formatMessage({ id: 'economicCalendar.impact.all' })
    }
    if (selectedImpacts.length === 1) {
      const found = IMPACT_OPTIONS.find((item) => item.value === selectedImpacts[0])
      return found ? intl.formatMessage({ id: found.labelId }) : String(selectedImpacts[0])
    }
    return intl.formatMessage({ id: 'economicCalendar.impact.selectedCount' }, { count: selectedImpacts.length })
  }, [selectedImpacts, intl])

  const eventTypeTriggerLabel = useMemo(() => {
    const found = EVENT_TYPE_OPTIONS.find((item) => item.value === eventType)
    return found ? intl.formatMessage({ id: found.labelId }) : intl.formatMessage({ id: 'economicCalendar.eventType.all' })
  }, [eventType, intl])

  const toggleDropdown = (key: OpenDropdownKey) => {
    setOpenDropdown((prev) => (prev === key ? null : key))
  }

  const toggleCountry = (code: string) => {
    if (selectedCountries.includes(code)) {
      onCountriesChange(selectedCountries.filter((c) => c !== code))
    } else {
      onCountriesChange([...selectedCountries, code])
    }
  }

  const toggleImpact = (level: EconomicCalendar.ImpactLevel) => {
    if (selectedImpacts.includes(level)) {
      onImpactsChange(selectedImpacts.filter((item) => item !== level))
    } else {
      onImpactsChange([...selectedImpacts, level])
    }
  }

  const renderChevron = (isOpen: boolean) => (
    <svg
      className={`ec-chevron ${isOpen ? 'is-open' : ''}`}
      width="14"
      height="14"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
    >
      <path d="m6 9 6 6 6-6" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )

  return (
    <div className="ec-filter-bar" ref={containerRef}>
      {/* 1. Timezone selector (searchable input when open, matching prototype screenshots #4-#5) */}
      <div className="ec-filter-item">
        <div
          className={`ec-filter-trigger ${openDropdown === 'timezone' ? 'is-open' : ''}`}
          onClick={() => {
            if (openDropdown !== 'timezone') {
              setOpenDropdown('timezone')
            }
          }}
        >
          <span className="ec-filter-icon">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
              <circle cx="12" cy="12" r="9" />
              <path d="M12 7v5l3 2" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
          </span>
          {openDropdown === 'timezone' ? (
            <input
              ref={tzInputRef}
              type="text"
              className="ec-tz-input"
              value={tzQuery}
              placeholder={intl.formatMessage({ id: 'economicCalendar.timezonePlaceholder' })}
              onChange={(e) => setTzQuery(e.target.value)}
              onClick={(e) => e.stopPropagation()}
            />
          ) : (
            <span className="ec-filter-label" title={currentTimezone.label}>
              {currentTimezone.label}
            </span>
          )}
          <span
            className="ec-chevron-wrap"
            onClick={(e) => {
              e.stopPropagation()
              toggleDropdown('timezone')
            }}
          >
            {renderChevron(openDropdown === 'timezone')}
          </span>
        </div>

        {openDropdown === 'timezone' && (
          <div className="ec-dropdown ec-dropdown-scroll">
            {filteredTimezones.map((tz) => {
              const active = tz.id === timezoneId
              return (
                <button
                  key={tz.id}
                  type="button"
                  className={`ec-dropdown-option ${active ? 'is-active' : ''}`}
                  onClick={() => {
                    onTimezoneChange(tz.id)
                    setOpenDropdown(null)
                  }}
                >
                  <span className="ec-option-text">{tz.label}</span>
                </button>
              )
            })}
          </div>
        )}
      </div>

      {/* 2. Date range selector (matching prototype screenshot #6) */}
      <div className="ec-filter-item">
        <button
          type="button"
          className={`ec-filter-trigger ${openDropdown === 'date' ? 'is-open' : ''}`}
          onClick={() => toggleDropdown('date')}
        >
          <span className="ec-filter-icon">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
              <rect x="3" y="4.5" width="18" height="16.5" rx="2" />
              <path d="M16 2.5v4M8 2.5v4M3 9.5h18" strokeLinecap="round" />
            </svg>
          </span>
          <span className="ec-filter-label">{dateTriggerLabel}</span>
          {renderChevron(openDropdown === 'date')}
        </button>

        {openDropdown === 'date' && (
          <div className="ec-dropdown">
            {DATE_PRESET_OPTIONS.map((item) => {
              const active = datePreset === item.key
              return (
                <button
                  key={item.key}
                  type="button"
                  className={`ec-dropdown-option ${active ? 'is-active' : ''}`}
                  onClick={() => {
                    onDatePresetChange(item.key)
                    setOpenDropdown(null)
                  }}
                >
                  <span className="ec-option-text">{intl.formatMessage({ id: item.labelId })}</span>
                </button>
              )
            })}
            <div className="ec-dropdown-divider" />
            <button
              type="button"
              className={`ec-dropdown-option ${datePreset === 'custom' ? 'is-active' : ''}`}
              onClick={() => {
                setOpenDropdown(null)
                onOpenCustomDate()
              }}
            >
              <span className="ec-option-text">{intl.formatMessage({ id: 'economicCalendar.date.custom' })}</span>
            </button>
          </div>
        )}
      </div>

      {/* 3. Country selector (matching prototype screenshots #8-#9) */}
      <div className="ec-filter-item">
        <button
          type="button"
          className={`ec-filter-trigger ${openDropdown === 'country' ? 'is-open' : ''}`}
          onClick={() => toggleDropdown('country')}
        >
          <span className="ec-filter-icon">
            {selectedCountries.length === 1 ? (
              <CountryFlag code={selectedCountries[0]} size={15} />
            ) : (
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
                <circle cx="12" cy="12" r="9" />
                <ellipse cx="12" cy="12" rx="4" ry="9" />
                <path d="M3.5 9h17M3.5 15h17" />
              </svg>
            )}
          </span>
          <span className="ec-filter-label">{countryTriggerLabel}</span>
          {renderChevron(openDropdown === 'country')}
        </button>

        {openDropdown === 'country' && (
          <div className="ec-dropdown ec-dropdown-scroll">
            {COUNTRY_OPTIONS.map((country) => {
              const checked = selectedCountries.includes(country.code)
              return (
                <button
                  key={country.code}
                  type="button"
                  className={`ec-dropdown-option ${checked ? 'is-active' : ''}`}
                  onClick={() => toggleCountry(country.code)}
                >
                  <CountryFlag code={country.code} size={20} />
                  <span className="ec-option-text">{intl.formatMessage({ id: country.labelId })}</span>
                  {checked && (
                    <span className="ec-option-check">
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.4">
                        <path d="M20 6 9 17l-5-5" strokeLinecap="round" strokeLinejoin="round" />
                      </svg>
                    </span>
                  )}
                </button>
              )
            })}
          </div>
        )}
      </div>

      {/* 4. Impact level selector (matching prototype screenshot #10) */}
      <div className="ec-filter-item">
        <button
          type="button"
          className={`ec-filter-trigger ${openDropdown === 'impact' ? 'is-open' : ''}`}
          onClick={() => toggleDropdown('impact')}
        >
          <span className="ec-filter-icon">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
              <rect x="3" y="14" width="4" height="6" rx="0.8" />
              <rect x="10" y="10" width="4" height="10" rx="0.8" />
              <rect x="17" y="5" width="4" height="15" rx="0.8" />
            </svg>
          </span>
          <span className="ec-filter-label">{impactTriggerLabel}</span>
          {renderChevron(openDropdown === 'impact')}
        </button>

        {openDropdown === 'impact' && (
          <div className="ec-dropdown">
            {IMPACT_OPTIONS.map((item) => {
              const checked = selectedImpacts.includes(item.value)
              return (
                <button
                  key={item.value}
                  type="button"
                  className={`ec-dropdown-option ${checked ? 'is-active' : ''}`}
                  onClick={() => toggleImpact(item.value)}
                >
                  <ImpactBars impact={item.value} size="md" />
                  <span className="ec-option-text">{intl.formatMessage({ id: item.labelId })}</span>
                  {checked && (
                    <span className="ec-option-check">
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.4">
                        <path d="M20 6 9 17l-5-5" strokeLinecap="round" strokeLinejoin="round" />
                      </svg>
                    </span>
                  )}
                </button>
              )
            })}
          </div>
        )}
      </div>

      {/* 5. Event type selector (matching prototype screenshot #11) */}
      <div className="ec-filter-item">
        <button
          type="button"
          className={`ec-filter-trigger ${openDropdown === 'eventType' ? 'is-open' : ''}`}
          onClick={() => toggleDropdown('eventType')}
        >
          <span className="ec-filter-icon">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
              <rect x="5" y="4" width="14" height="9" rx="1.5" />
              <path d="M12 13v5M5 18h14" strokeLinecap="round" />
              <circle cx="12" cy="18" r="2" fill="var(--bg-primary, #fff)" />
            </svg>
          </span>
          <span className="ec-filter-label">{eventTypeTriggerLabel}</span>
          {renderChevron(openDropdown === 'eventType')}
        </button>

        {openDropdown === 'eventType' && (
          <div className="ec-dropdown">
            {EVENT_TYPE_OPTIONS.map((item) => {
              const active = eventType === item.value
              return (
                <button
                  key={item.value}
                  type="button"
                  className={`ec-dropdown-option ${active ? 'is-active' : ''}`}
                  onClick={() => {
                    onEventTypeChange(item.value)
                    setOpenDropdown(null)
                  }}
                >
                  <span className="ec-option-text">{intl.formatMessage({ id: item.labelId })}</span>
                </button>
              )
            })}
          </div>
        )}
      </div>

      {/* 6. Reset button */}
      <button
        type="button"
        className="ec-reset-btn"
        title={intl.formatMessage({ id: 'economicCalendar.resetFilters' })}
        aria-label={intl.formatMessage({ id: 'economicCalendar.resetFilters' })}
        onClick={() => {
          setOpenDropdown(null)
          onReset()
        }}
      >
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
          <path d="M18 6 6 18M6 6l12 12" strokeLinecap="round" />
        </svg>
      </button>
    </div>
  )
}
