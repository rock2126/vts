import { useIntl } from '@umijs/max'
import dayjs, { Dayjs } from 'dayjs'
import React, { useEffect, useMemo, useState } from 'react'

interface CustomDateRangeModalProps {
  open: boolean
  initialStart: Dayjs | null
  initialEnd: Dayjs | null
  onCancel: () => void
  onApply: (start: Dayjs, end: Dayjs) => void
}

const WEEKDAY_KEYS = [1, 2, 3, 4, 5, 6, 0]

/**
 * Single-month date range picker modal matching prototype screenshot #7:
 * "选择数据范围" / "开始 - 结束" / month navigation / Monday-Sunday grid / Cancel & Apply.
 */
export default function CustomDateRangeModal({ open, initialStart, initialEnd, onCancel, onApply }: CustomDateRangeModalProps) {
  const intl = useIntl()
  const isZh = intl.locale.toLowerCase().startsWith('zh')

  const [viewMonth, setViewMonth] = useState<Dayjs>(() => (initialStart || dayjs()).startOf('month'))
  const [startDate, setStartDate] = useState<Dayjs | null>(initialStart)
  const [endDate, setEndDate] = useState<Dayjs | null>(initialEnd)
  const [hoverDate, setHoverDate] = useState<Dayjs | null>(null)

  useEffect(() => {
    if (open) {
      const anchor = initialStart || dayjs()
      setViewMonth(anchor.startOf('month'))
      setStartDate(initialStart)
      setEndDate(initialEnd)
      setHoverDate(null)
    }
  }, [open, initialStart, initialEnd])

  const monthTitle = useMemo(() => {
    if (isZh) {
      const zhMonths = ['一月', '二月', '三月', '四月', '五月', '六月', '七月', '八月', '九月', '十月', '十一月', '十二月']
      return `${zhMonths[viewMonth.month()]} ${viewMonth.year()}`
    }
    return viewMonth.format('MMMM YYYY')
  }, [viewMonth, isZh])

  const calendarCells = useMemo(() => {
    const firstOfMonth = viewMonth.startOf('month')
    const daysInMonth = viewMonth.daysInMonth()
    // Monday = 0 ... Sunday = 6
    const leadingBlanks = (firstOfMonth.day() + 6) % 7
    const cells: Array<Dayjs | null> = []
    for (let i = 0; i < leadingBlanks; i++) {
      cells.push(null)
    }
    for (let d = 1; d <= daysInMonth; d++) {
      cells.push(firstOfMonth.date(d))
    }
    return cells
  }, [viewMonth])

  if (!open) {
    return null
  }

  const today = dayjs().startOf('day')

  const handleDayClick = (date: Dayjs) => {
    const clicked = date.startOf('day')
    if (!startDate || (startDate && endDate)) {
      setStartDate(clicked)
      setEndDate(null)
      return
    }
    if (clicked.isBefore(startDate, 'day')) {
      setEndDate(startDate)
      setStartDate(clicked)
    } else {
      setEndDate(clicked)
    }
  }

  const effectiveEnd = endDate || (startDate && hoverDate && !hoverDate.isBefore(startDate, 'day') ? hoverDate : null)
  const rangeSummary = () => {
    const startLabel = startDate ? startDate.format('YYYY/MM/DD') : intl.formatMessage({ id: 'economicCalendar.customDate.start' })
    const endLabel = endDate ? endDate.format('YYYY/MM/DD') : intl.formatMessage({ id: 'economicCalendar.customDate.end' })
    return { startLabel, endLabel, hasStart: Boolean(startDate), hasEnd: Boolean(endDate) }
  }

  const summary = rangeSummary()
  const canApply = Boolean(startDate)

  return (
    <div
      className="ec-modal-backdrop"
      role="dialog"
      aria-modal="true"
      onClick={(e) => {
        if (e.target === e.currentTarget) {
          onCancel()
        }
      }}
    >
      <div className="ec-date-modal">
        <div className="ec-date-modal-header">
          <div className="ec-date-modal-subtitle">{intl.formatMessage({ id: 'economicCalendar.customDate.title' })}</div>
          <div className="ec-date-modal-range">
            <span className={summary.hasStart ? 'ec-range-active' : 'ec-range-active'}>{summary.startLabel}</span>
            <span className="ec-range-sep">–</span>
            <span className={summary.hasEnd ? 'ec-range-active' : 'ec-range-placeholder'}>{summary.endLabel}</span>
          </div>
        </div>

        <div className="ec-date-modal-nav">
          <span className="ec-date-modal-month">{monthTitle}</span>
          <div className="ec-date-modal-arrows">
            <button
              type="button"
              className="ec-icon-btn"
              onClick={() => setViewMonth((prev) => prev.subtract(1, 'month'))}
              aria-label="Previous month"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <path d="m15 18-6-6 6-6" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </button>
            <button
              type="button"
              className="ec-icon-btn"
              onClick={() => setViewMonth((prev) => prev.add(1, 'month'))}
              aria-label="Next month"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <path d="m9 18 6-6-6-6" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </button>
          </div>
        </div>

        <div className="ec-date-grid ec-date-weekdays">
          {WEEKDAY_KEYS.map((dayIdx) => (
            <div key={dayIdx} className="ec-date-weekday">
              {intl.formatMessage({ id: `economicCalendar.weekdayShort.${dayIdx}` })}
            </div>
          ))}
        </div>

        <div className="ec-date-grid ec-date-days">
          {calendarCells.map((cell, idx) => {
            if (!cell) {
              return <div key={`blank-${idx}`} className="ec-date-cell-empty" />
            }
            const isToday = cell.isSame(today, 'day')
            const isStart = Boolean(startDate && cell.isSame(startDate, 'day'))
            const isEnd = Boolean(endDate && cell.isSame(endDate, 'day'))
            const isInRange = Boolean(startDate && effectiveEnd && cell.isAfter(startDate, 'day') && cell.isBefore(effectiveEnd, 'day'))

            return (
              <button
                key={cell.format('YYYY-MM-DD')}
                type="button"
                className={[
                  'ec-date-cell',
                  isStart || isEnd ? 'is-selected' : '',
                  isInRange ? 'is-in-range' : '',
                  isToday ? 'is-today' : ''
                ]
                  .filter(Boolean)
                  .join(' ')}
                onClick={() => handleDayClick(cell)}
                onMouseEnter={() => setHoverDate(cell)}
                onMouseLeave={() => setHoverDate(null)}
              >
                <span>{cell.date()}</span>
                {isToday && <span className="ec-today-dot" />}
              </button>
            )
          })}
        </div>

        <div className="ec-date-modal-footer">
          <button type="button" className="ec-btn-secondary" onClick={onCancel}>
            {intl.formatMessage({ id: 'economicCalendar.customDate.cancel' })}
          </button>
          <button
            type="button"
            className="ec-btn-primary"
            disabled={!canApply}
            onClick={() => {
              if (startDate) {
                onApply(startDate, endDate || startDate)
              }
            }}
          >
            {intl.formatMessage({ id: 'economicCalendar.customDate.apply' })}
          </button>
        </div>
      </div>
    </div>
  )
}
