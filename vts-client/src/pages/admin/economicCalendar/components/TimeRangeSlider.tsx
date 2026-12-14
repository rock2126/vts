import { useIntl } from '@umijs/max'
import React, { useCallback, useMemo, useRef, useState } from 'react'

export interface SliderDataPoint {
  timestamp: number
  value: number
}

interface TimeRangeSliderProps {
  points: SliderDataPoint[]
  /** Selected range start in [0, 100] */
  startPercent: number
  /** Selected range end in [0, 100] */
  endPercent: number
  /** Minimum allowed span in percentage */
  minSpanPercent?: number
  offsetMinutes: number
  isDark: boolean
  onChange: (startPercent: number, endPercent: number) => void
}

interface TimeTick {
  percent: number
  label: string
}

type DragMode = 'left' | 'right' | 'move' | null

function toShiftedDate(ts: number, offsetMinutes: number) {
  return new Date(ts + offsetMinutes * 60_000)
}

function fromShiftedUtc(year: number, monthIndex: number, day: number, offsetMinutes: number) {
  return Date.UTC(year, monthIndex, day, 0, 0, 0) - offsetMinutes * 60_000
}

/**
 * Generates clean calendar ticks matching the prototype timeline axis:
 * e.g. "2022 | 7月 | 2023 | 7月 | 2024 | 7月 | 2025 | 7月 | 2026 | 7月"
 */
export function buildCalendarTicks(minTs: number, maxTs: number, offsetMinutes: number, locale: string, maxTicks = 10): TimeTick[] {
  if (maxTs <= minTs) {
    return []
  }
  const spanDays = (maxTs - minTs) / 86_400_000
  const startDate = toShiftedDate(minTs, offsetMinutes)
  const endDate = toShiftedDate(maxTs, offsetMinutes)
  const ticks: TimeTick[] = []
  const monthFormat = new Intl.DateTimeFormat(locale, { month: 'short', timeZone: 'UTC' })

  const formatMonth = (year: number, monthIdx: number) => {
    if (monthIdx === 0) {
      return String(year)
    }
    return monthFormat.format(Date.UTC(year, monthIdx, 1))
  }

  if (spanDays >= 450) {
    // Multi-year span: Jan (year) + Jul (7月), or yearly if very long
    const stepMonths = spanDays > 2200 ? 12 : 6
    let year = startDate.getUTCFullYear()
    let monthIdx = stepMonths === 6 ? (startDate.getUTCMonth() < 6 ? 0 : 6) : 0
    while (year <= endDate.getUTCFullYear() + 1) {
      const ts = fromShiftedUtc(year, monthIdx, 1, offsetMinutes)
      if (ts >= minTs && ts <= maxTs) {
        ticks.push({
          percent: ((ts - minTs) / (maxTs - minTs)) * 100,
          label: formatMonth(year, monthIdx)
        })
      }
      monthIdx += stepMonths
      if (monthIdx >= 12) {
        year += Math.floor(monthIdx / 12)
        monthIdx %= 12
      }
    }
  } else if (spanDays >= 90) {
    // 3 months to 15 months: every 1, 2, or 3 months
    const stepMonths = spanDays > 300 ? 3 : spanDays > 160 ? 2 : 1
    let year = startDate.getUTCFullYear()
    let monthIdx = Math.floor(startDate.getUTCMonth() / stepMonths) * stepMonths
    while (year <= endDate.getUTCFullYear() + 1) {
      const ts = fromShiftedUtc(year, monthIdx, 1, offsetMinutes)
      if (ts >= minTs && ts <= maxTs) {
        ticks.push({
          percent: ((ts - minTs) / (maxTs - minTs)) * 100,
          label: formatMonth(year, monthIdx)
        })
      }
      monthIdx += stepMonths
      if (monthIdx >= 12) {
        year += Math.floor(monthIdx / 12)
        monthIdx %= 12
      }
    }
  } else {
    // Short span: 8-day or 2-day cadence with month markers on the 1st
    const stepDays = spanDays > 30 ? 8 : Math.max(1, Math.round(spanDays / Math.max(4, maxTicks)))
    let cursor = new Date(Date.UTC(startDate.getUTCFullYear(), startDate.getUTCMonth(), startDate.getUTCDate()))
    let lastMonth = -1
    while (cursor.getTime() - offsetMinutes * 60_000 <= maxTs) {
      const ts = cursor.getTime() - offsetMinutes * 60_000
      if (ts >= minTs && ts <= maxTs) {
        const m = cursor.getUTCMonth()
        const d = cursor.getUTCDate()
        let label = String(d)
        if (lastMonth !== -1 && m !== lastMonth) {
          label = monthFormat.format(cursor)
        }
        lastMonth = m
        ticks.push({
          percent: ((ts - minTs) / (maxTs - minTs)) * 100,
          label
        })
      }
      cursor = new Date(cursor.getTime() + stepDays * 86_400_000)
    }
  }

  // Filter overlapping edge ticks cleanly
  const minGap = 100 / Math.max(4, maxTicks + 2)
  const pruned: TimeTick[] = []
  ticks.forEach((tick) => {
    if (tick.percent < 1 || tick.percent > 99) {
      return
    }
    if (!pruned.length || tick.percent - pruned[pruned.length - 1].percent >= minGap) {
      pruned.push(tick)
    }
  })
  return pruned
}

/**
 * Builds a smooth cubic-Bezier area SVG path from normalized [0..1000] x [0..100] coordinates.
 */
function buildSmoothAreaPath(coords: Array<{ x: number; y: number }>, baseY: number): string {
  if (!coords.length) {
    return ''
  }
  if (coords.length === 1) {
    const p = coords[0]
    return `M 0 ${baseY} L 0 ${p.y} L 1000 ${p.y} L 1000 ${baseY} Z`
  }

  let d = `M ${coords[0].x.toFixed(2)} ${baseY} L ${coords[0].x.toFixed(2)} ${coords[0].y.toFixed(2)}`
  for (let i = 0; i < coords.length - 1; i++) {
    const p0 = coords[Math.max(0, i - 1)]
    const p1 = coords[i]
    const p2 = coords[i + 1]
    const p3 = coords[Math.min(coords.length - 1, i + 2)]

    const tension = 0.22
    const cp1x = p1.x + (p2.x - p0.x) * tension
    const cp1y = Math.max(4, Math.min(baseY - 4, p1.y + (p2.y - p0.y) * tension))
    const cp2x = p2.x - (p3.x - p1.x) * tension
    const cp2y = Math.max(4, Math.min(baseY - 4, p2.y - (p3.y - p1.y) * tension))

    d += ` C ${cp1x.toFixed(2)} ${cp1y.toFixed(2)}, ${cp2x.toFixed(2)} ${cp2y.toFixed(2)}, ${p2.x.toFixed(2)} ${p2.y.toFixed(2)}`
  }
  const last = coords[coords.length - 1]
  d += ` L ${last.x.toFixed(2)} ${baseY} Z`
  return d
}

/**
 * Interactive prototype-faithful bottom timeline range slider:
 * - Smooth area wave preview with muted unselected regions and deep slate selected window
 * - Thin horizontal track with solid circular left & right handles
 * - Drag left handle, drag right handle, drag selected area/track to pan, or click track to jump
 * - Full-range calendar timeline axis directly beneath the track
 */
export default function TimeRangeSlider({
  points,
  startPercent,
  endPercent,
  minSpanPercent = 8,
  offsetMinutes,
  isDark,
  onChange
}: TimeRangeSliderProps) {
  const intl = useIntl()
  const containerRef = useRef<HTMLDivElement>(null)
  const [dragMode, setDragMode] = useState<DragMode>(null)
  const dragOriginRef = useRef<{
    clientX: number
    start: number
    end: number
    width: number
  }>({ clientX: 0, start: 0, end: 100, width: 1 })

  const clipId = useMemo(() => `ec-slider-clip-${Math.random().toString(36).slice(2, 9)}`, [])

  const { areaPath, ticks } = useMemo(() => {
    if (!points.length) {
      return { areaPath: '', ticks: [] as TimeTick[] }
    }
    const minTs = points[0].timestamp
    const maxTs = points[points.length - 1].timestamp
    const values = points.map((p) => p.value)
    const minVal = Math.min(...values)
    const maxVal = Math.max(...values)
    const valSpan = maxVal - minVal || 1

    const coords = points.map((pt, idx) => {
      const x = maxTs > minTs ? ((pt.timestamp - minTs) / (maxTs - minTs)) * 1000 : (idx / Math.max(1, points.length - 1)) * 1000
      // Keep smooth wave clearly visible inside [12..82] of 100px height
      const norm = (pt.value - minVal) / valSpan
      const y = 84 - norm * 66
      return { x, y }
    })

    return {
      areaPath: buildSmoothAreaPath(coords, 100),
      ticks: buildCalendarTicks(minTs, maxTs, offsetMinutes, intl.locale, 10)
    }
  }, [points, offsetMinutes, intl.locale])

  const beginDrag = useCallback(
    (mode: Exclude<DragMode, null>, e: React.PointerEvent) => {
      e.preventDefault()
      e.stopPropagation()
      const rect = containerRef.current?.getBoundingClientRect()
      if (!rect || rect.width <= 0) {
        return
      }
      setDragMode(mode)
      dragOriginRef.current = {
        clientX: e.clientX,
        start: startPercent,
        end: endPercent,
        width: rect.width
      }

      const handlePointerMove = (moveEvt: PointerEvent) => {
        const { clientX, start, end, width } = dragOriginRef.current
        const deltaPct = ((moveEvt.clientX - clientX) / width) * 100

        if (mode === 'left') {
          const nextStart = Math.max(0, Math.min(end - minSpanPercent, start + deltaPct))
          onChange(nextStart, end)
        } else if (mode === 'right') {
          const nextEnd = Math.min(100, Math.max(start + minSpanPercent, end + deltaPct))
          onChange(start, nextEnd)
        } else {
          const span = end - start
          let nextStart = start + deltaPct
          if (nextStart < 0) {
            nextStart = 0
          }
          if (nextStart + span > 100) {
            nextStart = 100 - span
          }
          onChange(nextStart, nextStart + span)
        }
      }

      const handlePointerUp = () => {
        setDragMode(null)
        window.removeEventListener('pointermove', handlePointerMove)
        window.removeEventListener('pointerup', handlePointerUp)
        window.removeEventListener('pointercancel', handlePointerUp)
      }

      window.addEventListener('pointermove', handlePointerMove)
      window.addEventListener('pointerup', handlePointerUp)
      window.addEventListener('pointercancel', handlePointerUp)
    },
    [startPercent, endPercent, minSpanPercent, onChange]
  )

  const handleTrackJump = useCallback(
    (e: React.MouseEvent) => {
      if (dragMode) {
        return
      }
      const rect = containerRef.current?.getBoundingClientRect()
      if (!rect || rect.width <= 0) {
        return
      }
      const clickPct = Math.max(0, Math.min(100, ((e.clientX - rect.left) / rect.width) * 100))
      const span = endPercent - startPercent
      let nextStart = clickPct - span / 2
      if (nextStart < 0) {
        nextStart = 0
      }
      if (nextStart + span > 100) {
        nextStart = 100 - span
      }
      onChange(nextStart, nextStart + span)
    },
    [dragMode, startPercent, endPercent, onChange]
  )

  const unselectedFill = isDark ? 'rgba(148, 163, 184, 0.25)' : '#a5b3be'
  const selectedFill = isDark ? '#64748b' : '#657c8d'

  return (
    <div className={`ec-time-slider ${dragMode ? 'is-dragging' : ''}`} ref={containerRef}>
      {/* Smooth overview area wave */}
      <div className="ec-time-slider-wave" onClick={handleTrackJump}>
        <svg viewBox="0 0 1000 100" preserveAspectRatio="none" className="ec-time-slider-svg">
          <defs>
            <clipPath id={clipId}>
              <rect x={startPercent * 10} y="0" width={Math.max(0, (endPercent - startPercent) * 10)} height="100" />
            </clipPath>
          </defs>
          <path d={areaPath} fill={unselectedFill} />
          <path d={areaPath} fill={selectedFill} clipPath={`url(#${clipId})`} />
        </svg>

        {/* Draggable overlay over the selected wave segment for effortless window panning */}
        <div
          className="ec-time-slider-window-drag"
          style={{
            left: `${startPercent}%`,
            width: `${Math.max(0, endPercent - startPercent)}%`
          }}
          onPointerDown={(e) => beginDrag('move', e)}
          onClick={(e) => e.stopPropagation()}
        />
      </div>

      {/* Horizontal track rail with circular start & end handles */}
      <div className="ec-time-slider-rail-wrap" onClick={handleTrackJump}>
        <div className="ec-time-slider-rail" />
        <div
          className="ec-time-slider-rail-active"
          style={{
            left: `${startPercent}%`,
            width: `${Math.max(0, endPercent - startPercent)}%`
          }}
          onPointerDown={(e) => beginDrag('move', e)}
          onClick={(e) => e.stopPropagation()}
        />
        <button
          type="button"
          className={`ec-time-slider-handle ${dragMode === 'left' ? 'is-active' : ''}`}
          style={{ left: `${startPercent}%` }}
          aria-label={intl.formatMessage({ id: 'ui.rangeStart' })}
          onPointerDown={(e) => beginDrag('left', e)}
          onClick={(e) => e.stopPropagation()}
        />
        <button
          type="button"
          className={`ec-time-slider-handle ${dragMode === 'right' ? 'is-active' : ''}`}
          style={{ left: `${endPercent}%` }}
          aria-label={intl.formatMessage({ id: 'ui.rangeEnd' })}
          onPointerDown={(e) => beginDrag('right', e)}
          onClick={(e) => e.stopPropagation()}
        />
      </div>

      {/* Full-range calendar timeline labels below the slider */}
      <div className="ec-time-slider-axis">
        {ticks.map((tick, idx) => (
          <div key={`${tick.label}-${idx}`} className="ec-time-slider-tick" style={{ left: `${tick.percent}%` }}>
            <span className="ec-time-slider-tick-mark" />
            <span className="ec-time-slider-tick-label">{tick.label}</span>
          </div>
        ))}
      </div>
    </div>
  )
}
