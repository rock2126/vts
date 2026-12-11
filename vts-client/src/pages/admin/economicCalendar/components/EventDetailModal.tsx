import { useIntl } from '@umijs/max'
import { Spin } from 'antd'
import ReactECharts from 'echarts-for-react'
import React, { useCallback, useEffect, useMemo, useState } from 'react'

import { useTheme } from '@/context/themeProvider'
import { getEconomicCalendarEventDetail } from '@/services/api/market/economicCalendar'

import CountryFlag from './CountryFlag'
import TimeRangeSlider from './TimeRangeSlider'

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

function resolveNumeric(num: number | null | undefined, display: string | null | undefined): number | null {
  if (typeof num !== 'number' || Number.isNaN(num)) {
    return null
  }
  if (display === '' && num === -1) {
    return null
  }
  return num
}

/**
 * Formats an X-axis tick label dynamically based on the currently visible time span,
 * matching the prototype's adaptive year/month/day labels when zooming or panning.
 */
function formatAdaptiveAxisLabel(timestamp: number, spanDays: number, offsetMinutes: number, isZh: boolean): string {
  const { year, month, day } = formatWithOffset(timestamp, offsetMinutes)
  const monthNamesEn = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']

  if (spanDays >= 450) {
    if (month === 1) {
      return String(year)
    }
    if (month === 7) {
      return isZh ? '7月' : 'Jul'
    }
    return isZh ? `${month}月` : monthNamesEn[month - 1]
  }
  if (spanDays >= 75) {
    if (month === 1) {
      return String(year)
    }
    return isZh ? `${month}月` : monthNamesEn[month - 1]
  }
  if (day <= 3) {
    return isZh ? `${month}月` : monthNamesEn[month - 1]
  }
  return String(day)
}

/**
 * Event detail & historical Actual vs Forecast bar chart modal:
 * - Header: "2026年12月10日 | 00:00" + close X
 * - Subheader: Circular Flag + CountryCode | EventName + Italic Period
 * - Collapsible "事件描述 v"
 * - Custom Legend: Yellow square "实际" vs Slate-gray square "预测"
 * - Grouped bar chart with right-side Y-axis, zero baseline, interactive hover card,
 *   wheel/drag zoom, and prototype-faithful bottom smooth-area timeline slider.
 */
export default function EventDetailModal({ open, event, offsetMinutes, onClose }: EventDetailModalProps) {
  const intl = useIntl()
  const { theme } = useTheme()
  const isZh = intl.locale.toLowerCase().startsWith('zh')

  const [loading, setLoading] = useState(false)
  const [detail, setDetail] = useState<EconomicCalendar.EventDetail | null>(null)
  const [descExpanded, setDescExpanded] = useState(false)
  const [rangeStart, setRangeStart] = useState(0)
  const [rangeEnd, setRangeEnd] = useState(100)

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
          const pts = res.data.history || []
          setDetail(res.data)
          // Default to showing the full history (or a generous recent slice if > 32 points)
          if (pts.length > 32) {
            const defaultStart = Math.max(0, Math.round(((pts.length - 28) / pts.length) * 100))
            setRangeStart(defaultStart)
            setRangeEnd(100)
          } else {
            setRangeStart(0)
            setRangeEnd(100)
          }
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

  const sliderPoints = useMemo(() => {
    return history.map((pt) => {
      const a = resolveNumeric(pt.actual, pt.displayActual)
      const f = resolveNumeric(pt.forecast, pt.displayForecast)
      const p = resolveNumeric(pt.previous, pt.displayPrevious)
      return {
        timestamp: pt.timestamp,
        value: a ?? f ?? p ?? 0
      }
    })
  }, [history])

  // Compute the visible subset of history based on [rangeStart, rangeEnd] percentage over time
  const { visibleHistory, visibleSpanDays } = useMemo(() => {
    if (!history.length) {
      return { visibleHistory: [] as EconomicCalendar.HistoryPoint[], visibleSpanDays: 0 }
    }
    if (history.length === 1) {
      return { visibleHistory: history, visibleSpanDays: 1 }
    }
    const minTs = history[0].timestamp
    const maxTs = history[history.length - 1].timestamp
    const totalSpan = Math.max(1, maxTs - minTs)
    const winStartTs = minTs + (rangeStart / 100) * totalSpan
    const winEndTs = minTs + (rangeEnd / 100) * totalSpan

    let sliced = history.filter((pt) => pt.timestamp >= winStartTs - 1 && pt.timestamp <= winEndTs + 1)
    if (!sliced.length) {
      // Guarantee at least 1 nearest point stays visible
      const midTs = (winStartTs + winEndTs) / 2
      let nearest = history[0]
      let bestDist = Math.abs(nearest.timestamp - midTs)
      history.forEach((pt) => {
        const dist = Math.abs(pt.timestamp - midTs)
        if (dist < bestDist) {
          bestDist = dist
          nearest = pt
        }
      })
      sliced = [nearest]
    }
    const spanDays = Math.max(1, (winEndTs - winStartTs) / 86_400_000)
    return { visibleHistory: sliced, visibleSpanDays: spanDays }
  }, [history, rangeStart, rangeEnd])

  // Allow mouse wheel zooming directly on the chart canvas, synchronized with the bottom slider
  const handleChartWheel = useCallback(
    (e: React.WheelEvent<HTMLDivElement>) => {
      if (history.length < 3) {
        return
      }
      e.preventDefault()
      const currentSpan = rangeEnd - rangeStart
      const zoomFactor = e.deltaY > 0 ? 1.15 : 0.85
      const minSpan = Math.max(6, Math.min(20, (3 / history.length) * 100))
      const nextSpan = Math.max(minSpan, Math.min(100, currentSpan * zoomFactor))
      const center = (rangeStart + rangeEnd) / 2
      let nextStart = center - nextSpan / 2
      let nextEnd = center + nextSpan / 2
      if (nextStart < 0) {
        nextEnd = Math.min(100, nextEnd - nextStart)
        nextStart = 0
      }
      if (nextEnd > 100) {
        nextStart = Math.max(0, nextStart - (nextEnd - 100))
        nextEnd = 100
      }
      setRangeStart(nextStart)
      setRangeEnd(nextEnd)
    },
    [history.length, rangeStart, rangeEnd]
  )

  const chartOption = useMemo(() => {
    if (!visibleHistory.length) {
      return null
    }
    const isDark = theme.isDark
    const axisLabelColor = isDark ? '#94a3b8' : '#7b8794'
    const splitLineColor = isDark ? 'rgba(148, 163, 184, 0.14)' : '#eceef2'
    const zeroLineColor = isDark ? 'rgba(148, 163, 184, 0.38)' : '#c7cfd8'
    const tooltipBg = isDark ? '#1e242b' : '#ffffff'
    const tooltipBorder = isDark ? '#334155' : 'rgba(15, 23, 42, 0.08)'
    const tooltipText = isDark ? '#f8fafc' : '#14171a'

    const actualLabel = intl.formatMessage({ id: 'economicCalendar.detail.actual' })
    const forecastLabel = intl.formatMessage({ id: 'economicCalendar.detail.forecast' })

    const xLabels = visibleHistory.map((pt) => formatAdaptiveAxisLabel(pt.timestamp, visibleSpanDays, offsetMinutes, isZh))
    const actualSeries = visibleHistory.map((pt) => resolveNumeric(pt.actual, pt.displayActual))
    const forecastSeries = visibleHistory.map((pt) => resolveNumeric(pt.forecast, pt.displayForecast))

    // Decide how many labels to show cleanly without crowding
    const maxLabels = 9
    const labelStep = Math.max(1, Math.ceil(visibleHistory.length / maxLabels))

    const formatYAxis = (val: number) => {
      if (val === 0) {
        return `0${unit}`
      }
      const sign = val > 0 && unit === '%' ? '+' : ''
      return `${sign}${val}${unit}`
    }

    const barMaxWidth = visibleHistory.length <= 8 ? 26 : visibleHistory.length <= 16 ? 18 : 13

    return {
      animation: false,
      grid: {
        top: 14,
        left: 8,
        right: 52,
        bottom: 34,
        containLabel: false
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow',
          shadowStyle: {
            color: isDark ? 'rgba(148, 163, 184, 0.08)' : 'rgba(15, 23, 42, 0.035)'
          }
        },
        backgroundColor: tooltipBg,
        borderColor: tooltipBorder,
        borderWidth: 1,
        padding: [12, 14],
        extraCssText: 'border-radius: 8px; box-shadow: 0 8px 24px rgba(15, 23, 42, 0.14);',
        textStyle: { color: tooltipText, fontSize: 13 },
        formatter: (params: any[]) => {
          if (!Array.isArray(params) || !params.length) {
            return ''
          }
          const dataIndex = params[0].dataIndex
          const pt = visibleHistory[dataIndex]
          if (!pt) {
            return ''
          }
          const { year, month, day } = formatWithOffset(pt.timestamp, offsetMinutes)
          const dateFooter = isZh
            ? `${year}年${month}月${day}日`
            : `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
          const resolvedActual = resolveNumeric(pt.actual, pt.displayActual)
          const resolvedForecast = resolveNumeric(pt.forecast, pt.displayForecast)
          const actualVal = pt.displayActual || (resolvedActual !== null ? `${resolvedActual}${unit}` : '-')
          const forecastVal = pt.displayForecast || (resolvedForecast !== null ? `${resolvedForecast}${unit}` : '-')

          return `
            <div style="min-width:136px;line-height:1.85;">
              <div style="display:flex;align-items:center;justify-content:space-between;gap:14px;">
                <span style="display:inline-flex;align-items:center;gap:6px;">
                  <span style="display:inline-block;width:8px;height:8px;border-radius:2px;background:#FFDA00;"></span>
                  <span>${actualLabel}</span>
                </span>
                <span style="font-variant-numeric:tabular-nums;">${actualVal}</span>
              </div>
              <div style="display:flex;align-items:center;justify-content:space-between;gap:14px;">
                <span style="display:inline-flex;align-items:center;gap:6px;">
                  <span style="display:inline-block;width:8px;height:8px;border-radius:2px;background:#8FA0AD;"></span>
                  <span>${forecastLabel}</span>
                </span>
                <span style="font-variant-numeric:tabular-nums;">${forecastVal}</span>
              </div>
              <div style="margin-top:4px;font-weight:600;font-size:13px;">${dateFooter}</div>
            </div>
          `
        }
      },
      xAxis: {
        type: 'category',
        data: xLabels,
        axisLine: { lineStyle: { color: splitLineColor } },
        axisTick: { show: false },
        axisLabel: {
          color: axisLabelColor,
          fontSize: 11,
          margin: 12,
          interval: (index: number) => {
            if (visibleHistory.length <= maxLabels) {
              return true
            }
            const pt = visibleHistory[index]
            const { month } = formatWithOffset(pt.timestamp, offsetMinutes)
            if (visibleSpanDays >= 450 && month === 1) {
              return true
            }
            return index % labelStep === 0
          }
        }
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
      series: [
        {
          name: actualLabel,
          type: 'bar',
          barMaxWidth,
          barGap: '24%',
          itemStyle: {
            color: '#FFDA00'
          },
          markLine: {
            silent: true,
            symbol: 'none',
            animation: false,
            lineStyle: { color: zeroLineColor, width: 1, type: 'solid' },
            label: { show: false },
            data: [{ yAxis: 0 }]
          },
          data: actualSeries
        },
        {
          name: forecastLabel,
          type: 'bar',
          barMaxWidth,
          itemStyle: {
            color: '#8FA0AD'
          },
          data: forecastSeries
        }
      ]
    }
  }, [visibleHistory, visibleSpanDays, theme.isDark, intl, offsetMinutes, isZh, unit])

  if (!open || !event) {
    return null
  }

  const { year, month, day, timeStr } = formatWithOffset(event.timestamp, offsetMinutes)
  const dateHeaderStr = isZh ? `${year}年${month}月${day}日` : `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`

  const minSliderSpan = history.length > 3 ? Math.max(6, Math.min(20, (3 / history.length) * 100)) : 20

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
            <>
              <div className="ec-detail-echarts-wrap" onWheel={handleChartWheel}>
                <ReactECharts option={chartOption} style={{ width: '100%', height: 270 }} notMerge lazyUpdate />
              </div>
              {sliderPoints.length >= 2 && (
                <TimeRangeSlider
                  points={sliderPoints}
                  startPercent={rangeStart}
                  endPercent={rangeEnd}
                  minSpanPercent={minSliderSpan}
                  offsetMinutes={offsetMinutes}
                  isZh={isZh}
                  isDark={theme.isDark}
                  onChange={(nextStart, nextEnd) => {
                    setRangeStart(nextStart)
                    setRangeEnd(nextEnd)
                  }}
                />
              )}
            </>
          ) : (
            <div className="ec-detail-state ec-detail-empty">{intl.formatMessage({ id: 'economicCalendar.detail.noHistory' })}</div>
          )}
        </div>
      </div>
    </div>
  )
}
