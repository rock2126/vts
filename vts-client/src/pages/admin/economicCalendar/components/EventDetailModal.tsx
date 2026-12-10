import { useIntl } from '@umijs/max'
import { Spin } from 'antd'
import ReactECharts from 'echarts-for-react'
import React, { useEffect, useMemo, useState } from 'react'

import { useTheme } from '@/context/themeProvider'
import { getEconomicCalendarEventDetail } from '@/services/api/market/economicCalendar'

import CountryFlag from './CountryFlag'

interface EventDetailModalProps {
  open: boolean
  event: EconomicCalendar.EventItem | null
  offsetMinutes: number
  onClose: () => void
}

function formatWithOffset(timestamp: number, offsetMinutes: number) {
  const shifted = new Date(timestamp + offsetMinutes * 60_000)
  const year = shifted.getUTCFullYear()
  const month = shifted.getUTCMonth() + 1
  const day = shifted.getUTCDate()
  const hh = String(shifted.getUTCHours()).padStart(2, '0')
  const mm = String(shifted.getUTCMinutes()).padStart(2, '0')
  return { year, month, day, timeStr: `${hh}:${mm}` }
}

/**
 * Event detail & historical Actual vs Forecast bar chart modal matching prototype screenshot #2:
 * - Header: "2026年12月10日 | 00:00" + close X
 * - Subheader: Circular Flag + CountryCode | EventName + Italic Period
 * - Collapsible "事件描述 v"
 * - Custom Legend: Yellow square "实际" vs Slate-gray square "预测"
 * - Grouped bar chart with right-side Y-axis + bottom area-thumbnail range slider (ECharts dataZoom)
 */
export default function EventDetailModal({ open, event, offsetMinutes, onClose }: EventDetailModalProps) {
  const intl = useIntl()
  const { theme } = useTheme()
  const isZh = intl.locale.toLowerCase().startsWith('zh')

  const [loading, setLoading] = useState(false)
  const [detail, setDetail] = useState<EconomicCalendar.EventDetail | null>(null)
  const [descExpanded, setDescExpanded] = useState(false)

  useEffect(() => {
    if (!open || !event) {
      return
    }
    let cancelled = false
    setDescExpanded(false)
    setLoading(true)
    setDetail(null)

    getEconomicCalendarEventDetail(event.eventId, {
      eventDateId: event.id,
      lang: intl.locale
    })
      .then((res) => {
        if (!cancelled && res?.success && res?.data) {
          setDetail(res.data)
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false)
        }
      })

    return () => {
      cancelled = true
    }
  }, [open, event, intl.locale])

  useEffect(() => {
    if (!open) {
      return
    }
    const handleEsc = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose()
      }
    }
    document.addEventListener('keydown', handleEsc)
    return () => document.removeEventListener('keydown', handleEsc)
  }, [open, onClose])

  const history = detail?.history || []
  const unit = detail?.unit || event?.unit || ''
  const description = detail?.description || event?.description || ''
  const source = detail?.source || event?.source || ''

  const chartOption = useMemo(() => {
    if (!history.length) {
      return null
    }
    const isDark = theme.isDark
    const axisLabelColor = isDark ? '#94a3b8' : '#64748b'
    const splitLineColor = isDark ? 'rgba(148, 163, 184, 0.14)' : '#eceef2'
    const tooltipBg = isDark ? '#1e242b' : '#ffffff'
    const tooltipBorder = isDark ? '#334155' : '#e2e8f0'
    const tooltipText = isDark ? '#f8fafc' : '#111827'

    const actualLabel = intl.formatMessage({ id: 'economicCalendar.detail.actual' })
    const forecastLabel = intl.formatMessage({ id: 'economicCalendar.detail.forecast' })
    const previousLabel = intl.formatMessage({ id: 'economicCalendar.detail.previous' })

    const xLabels = history.map((pt, idx) => {
      const { month, day } = formatWithOffset(pt.timestamp, offsetMinutes)
      if (idx === 0) {
        return isZh ? `${month}月${day}日` : `${month}/${day}`
      }
      const prev = formatWithOffset(history[idx - 1].timestamp, offsetMinutes)
      if (prev.month !== month) {
        return isZh ? `${month}月` : `${month}/${day}`
      }
      return String(day)
    })

    const resolveNumeric = (num: number | null | undefined, display: string | null | undefined) => {
      if (typeof num !== 'number' || Number.isNaN(num)) {
        return null
      }
      if (display === '' && num === -1) {
        return null
      }
      return num
    }

    const actualSeries = history.map((pt) => resolveNumeric(pt.actual, pt.displayActual))
    const forecastSeries = history.map((pt) => resolveNumeric(pt.forecast, pt.displayForecast))

    const formatYAxis = (val: number) => {
      if (val === 0) {
        return `0${unit}`
      }
      const sign = val > 0 && unit === '%' ? '+' : ''
      return `${sign}${val}${unit}`
    }

    // Default show recent window like prototype slider positioned near right edge
    const startPercent = history.length > 8 ? Math.max(0, Math.round(((history.length - 7) / history.length) * 100)) : 0

    return {
      animationDuration: 350,
      grid: {
        top: 18,
        left: 16,
        right: 54,
        bottom: 108,
        containLabel: false
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow',
          shadowStyle: {
            color: isDark ? 'rgba(148, 163, 184, 0.08)' : 'rgba(15, 23, 42, 0.04)'
          }
        },
        backgroundColor: tooltipBg,
        borderColor: tooltipBorder,
        borderWidth: 1,
        textStyle: { color: tooltipText, fontSize: 12 },
        formatter: (params: any[]) => {
          if (!Array.isArray(params) || !params.length) {
            return ''
          }
          const dataIndex = params[0].dataIndex
          const pt = history[dataIndex]
          if (!pt) {
            return ''
          }
          const { year, month, day, timeStr } = formatWithOffset(pt.timestamp, offsetMinutes)
          const dateTitle = isZh
            ? `${year}年${month}月${day}日 ${timeStr}`
            : `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')} ${timeStr}`
          const resolvedActual = resolveNumeric(pt.actual, pt.displayActual)
          const resolvedForecast = resolveNumeric(pt.forecast, pt.displayForecast)
          const resolvedPrev = resolveNumeric(pt.previous, pt.displayPrevious)
          const actualVal = pt.displayActual || (resolvedActual !== null ? `${resolvedActual}${unit}` : '-')
          const forecastVal = pt.displayForecast || (resolvedForecast !== null ? `${resolvedForecast}${unit}` : '-')
          const prevVal = pt.displayPrevious || (resolvedPrev !== null ? `${resolvedPrev}${unit}` : '-')
          return `
            <div style="min-width:150px;line-height:1.7;">
              <div style="font-weight:600;margin-bottom:4px;">${dateTitle}</div>
              <div style="display:flex;justify-content:space-between;gap:16px;">
                <span><span style="display:inline-block;width:8px;height:8px;border-radius:2px;background:#FFDA00;margin-right:6px;"></span>${actualLabel}</span>
                <strong>${actualVal}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;gap:16px;">
                <span><span style="display:inline-block;width:8px;height:8px;border-radius:2px;background:#8FA0AD;margin-right:6px;"></span>${forecastLabel}</span>
                <strong>${forecastVal}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;gap:16px;opacity:0.75;">
                <span>${previousLabel}</span>
                <span>${prevVal}</span>
              </div>
            </div>
          `
        }
      },
      xAxis: {
        type: 'category',
        data: xLabels,
        axisLine: { lineStyle: { color: splitLineColor } },
        axisTick: { show: true, alignWithLabel: true, lineStyle: { color: splitLineColor } },
        axisLabel: { color: axisLabelColor, fontSize: 11, margin: 10 }
      },
      yAxis: {
        type: 'value',
        position: 'right',
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { lineStyle: { color: splitLineColor } },
        axisLabel: {
          color: axisLabelColor,
          fontSize: 11,
          formatter: formatYAxis
        }
      },
      dataZoom: [
        {
          type: 'inside',
          start: startPercent,
          end: 100
        },
        {
          type: 'slider',
          start: startPercent,
          end: 100,
          height: 46,
          bottom: 24,
          left: 16,
          right: 54,
          borderColor: 'transparent',
          backgroundColor: isDark ? 'rgba(148, 163, 184, 0.12)' : '#e7ecf0',
          fillerColor: isDark ? 'rgba(100, 116, 139, 0.45)' : 'rgba(95, 117, 134, 0.42)',
          handleIcon: 'circle',
          handleSize: 12,
          handleStyle: {
            color: '#6b7f8f',
            borderColor: '#6b7f8f',
            borderWidth: 1
          },
          moveHandleSize: 0,
          dataBackground: {
            lineStyle: { color: isDark ? '#64748b' : '#9aaab7', width: 1 },
            areaStyle: { color: isDark ? 'rgba(148, 163, 184, 0.25)' : '#a9b6c1', opacity: 0.75 }
          },
          selectedDataBackground: {
            lineStyle: { color: isDark ? '#94a3b8' : '#5e7486', width: 1.5 },
            areaStyle: { color: isDark ? 'rgba(148, 163, 184, 0.45)' : '#698091', opacity: 0.85 }
          },
          textStyle: {
            color: axisLabelColor,
            fontSize: 11
          },
          showDetail: false
        }
      ],
      series: [
        {
          name: actualLabel,
          type: 'bar',
          barMaxWidth: 22,
          barGap: '24%',
          itemStyle: {
            color: '#FFDA00',
            borderRadius: [2, 2, 0, 0]
          },
          data: actualSeries
        },
        {
          name: forecastLabel,
          type: 'bar',
          barMaxWidth: 22,
          itemStyle: {
            color: '#8FA0AD',
            borderRadius: [2, 2, 0, 0]
          },
          data: forecastSeries
        }
      ]
    }
  }, [history, theme.isDark, intl, offsetMinutes, isZh, unit])

  if (!open || !event) {
    return null
  }

  const { year, month, day, timeStr } = formatWithOffset(event.timestamp, offsetMinutes)
  const dateHeaderStr = isZh ? `${year}年${month}月${day}日` : `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`

  return (
    <div
      className="ec-modal-backdrop"
      role="dialog"
      aria-modal="true"
      onClick={(e) => {
        if (e.target === e.currentTarget) {
          onClose()
        }
      }}
    >
      <div className="ec-detail-modal">
        <div className="ec-detail-top">
          <div className="ec-detail-datetime">
            <span>{dateHeaderStr}</span>
            <span className="ec-detail-pipe">|</span>
            <span>{timeStr}</span>
          </div>
          <button type="button" className="ec-detail-close" onClick={onClose} aria-label="Close">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
              <path d="M18 6 6 18M6 6l12 12" strokeLinecap="round" />
            </svg>
          </button>
        </div>

        <div className="ec-detail-event-row">
          <CountryFlag code={event.countryCode} size={22} />
          <span className="ec-detail-country">{event.countryCode}</span>
          <span className="ec-detail-pipe">|</span>
          <span className="ec-detail-name">
            {event.name}
            {event.period ? <em className="ec-period-italic">{event.period}</em> : null}
          </span>
        </div>

        <div className="ec-detail-desc-section">
          <button type="button" className="ec-detail-desc-toggle" onClick={() => setDescExpanded((prev) => !prev)}>
            <span>{intl.formatMessage({ id: 'economicCalendar.detail.description' })}</span>
            <svg
              className={`ec-chevron ${descExpanded ? 'is-open' : ''}`}
              width="15"
              height="15"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
            >
              <path d="m6 9 6 6 6-6" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
          </button>

          {descExpanded && (
            <div className="ec-detail-desc-body">
              <p>{description || intl.formatMessage({ id: 'economicCalendar.detail.noDescription' })}</p>
              {source && (
                <div className="ec-detail-source">
                  {intl.formatMessage({ id: 'economicCalendar.detail.source' })}: {source}
                </div>
              )}
            </div>
          )}
        </div>

        <div className="ec-detail-legend">
          <span className="ec-legend-item">
            <span className="ec-legend-swatch is-actual" />
            <span>{intl.formatMessage({ id: 'economicCalendar.detail.actual' })}</span>
          </span>
          <span className="ec-legend-vs">{intl.formatMessage({ id: 'economicCalendar.detail.vs' })}</span>
          <span className="ec-legend-item">
            <span className="ec-legend-swatch is-forecast" />
            <span>{intl.formatMessage({ id: 'economicCalendar.detail.forecast' })}</span>
          </span>
        </div>

        <div className="ec-detail-chart-box">
          {loading ? (
            <div className="ec-detail-state">
              <Spin />
            </div>
          ) : chartOption ? (
            <ReactECharts option={chartOption} style={{ width: '100%', height: 340 }} notMerge lazyUpdate />
          ) : (
            <div className="ec-detail-state ec-detail-empty">{intl.formatMessage({ id: 'economicCalendar.detail.noHistory' })}</div>
          )}
        </div>
      </div>
    </div>
  )
}
