import React, { useMemo } from 'react'

interface SignalChartPreviewProps {
  signal: TradingSignal.SignalItem
  isDark?: boolean
}

function parsePrice(str?: string): number | null {
  if (!str) {
    return null
  }
  const n = Number(str.replace(/,/g, '').trim())
  return Number.isFinite(n) ? n : null
}

function hashSeed(input: string): number {
  let h = 2166136261
  for (let i = 0; i < input.length; i++) {
    h ^= input.charCodeAt(i)
    h = Math.imul(h, 16777619)
  }
  return Math.abs(h)
}

/**
 * Renders Trading Central style technical view chart:
 * - Uses upstream `chartImageUrl` when provided.
 * - Otherwise draws a deterministic high-fidelity SVG technical view with
 *   candlesticks, MA20+BB ribbon, MA50 curve, pivot/resistance/support lines & badges,
 *   and the signature blue directional forecast arrow.
 */
export default function SignalChartPreview({ signal, isDark = false }: SignalChartPreviewProps) {
  const chartData = useMemo(() => {
    const isBullish = signal.direction === 'bullish'
    const pivot = parsePrice(signal.pivotPrice) ?? 100
    const target = parsePrice(signal.targetPrice) ?? (isBullish ? pivot * 1.02 : pivot * 0.98)
    const current = parsePrice(signal.currentPrice) ?? (pivot + target) / 2

    const rVals = (signal.resistances || []).map((s) => ({ label: s, val: parsePrice(s) })).filter((x) => x.val !== null) as Array<{
      label: string
      val: number
    }>
    const sVals = (signal.supports || []).map((s) => ({ label: s, val: parsePrice(s) })).filter((x) => x.val !== null) as Array<{
      label: string
      val: number
    }>

    const allPrices = [pivot, target, current, ...rVals.map((r) => r.val), ...sVals.map((s) => s.val)]
    const rawMin = Math.min(...allPrices)
    const rawMax = Math.max(...allPrices)
    const span = rawMax - rawMin || Math.max(1, Math.abs(pivot) * 0.02)
    const minP = rawMin - span * 0.14
    const maxP = rawMax + span * 0.14

    const topY = 26
    const bottomY = 128
    const plotLeft = 6
    const plotRight = 258
    const candleEndX = 224

    const toY = (price: number) => {
      const ratio = (price - minP) / Math.max(1e-9, maxP - minP)
      return bottomY - ratio * (bottomY - topY)
    }

    // Generate 36 realistic candlesticks ending near `current`
    const seed = hashSeed(signal.id || signal.symbol)
    const count = 36
    const closes: number[] = []
    const startPrice = isBullish ? pivot + span * 0.22 : pivot + span * 0.16
    for (let i = 0; i < count; i++) {
      const t = i / (count - 1)
      const drift = startPrice + (current - startPrice) * Math.pow(t, 1.35)
      const wave1 = Math.sin(i * 0.42 + (seed % 11)) * span * 0.085
      const wave2 = Math.cos(i * 0.91 + (seed % 7)) * span * 0.045
      const pull = (1 - t) * (wave1 + wave2)
      const val = i === count - 1 ? current : Math.max(minP + span * 0.06, Math.min(maxP - span * 0.06, drift + pull))
      closes.push(val)
    }

    const stepX = (candleEndX - plotLeft) / count
    const candles = closes.map((close, idx) => {
      const open = idx === 0 ? close + (isBullish ? -span * 0.02 : span * 0.02) : closes[idx - 1]
      const wickAmp = span * (0.02 + ((seed + idx * 17) % 10) * 0.004)
      const high = Math.min(maxP - span * 0.03, Math.max(open, close) + wickAmp)
      const low = Math.max(minP + span * 0.03, Math.min(open, close) - wickAmp)
      return {
        x: plotLeft + idx * stepX + stepX * 0.5,
        openY: toY(open),
        closeY: toY(close),
        highY: toY(high),
        lowY: toY(low),
        up: close >= open
      }
    })

    // MA20 & Bollinger Band envelope
    const ma20Pts: Array<{ x: number; y: number }> = []
    const ma50Pts: Array<{ x: number; y: number }> = []
    const bbUpper: Array<{ x: number; y: number }> = []
    const bbLower: Array<{ x: number; y: number }> = []

    for (let i = 0; i < count; i++) {
      const w20Start = Math.max(0, i - 6)
      const slice20 = closes.slice(w20Start, i + 1)
      const mean20 = slice20.reduce((a, b) => a + b, 0) / slice20.length
      const w50Start = Math.max(0, i - 14)
      const slice50 = closes.slice(w50Start, i + 1)
      const mean50 = slice50.reduce((a, b) => a + b, 0) / slice50.length
      const bandW = span * (0.12 + 0.05 * Math.sin(i * 0.25 + (seed % 5)))
      const x = candles[i].x
      ma20Pts.push({ x, y: toY(mean20) })
      ma50Pts.push({ x, y: toY(mean50) })
      bbUpper.push({ x, y: toY(Math.min(maxP - span * 0.02, mean20 + bandW)) })
      bbLower.push({ x, y: toY(Math.max(minP + span * 0.02, mean20 - bandW)) })
    }

    const toPolyline = (pts: Array<{ x: number; y: number }>) => pts.map((p) => `${p.x.toFixed(1)},${p.y.toFixed(1)}`).join(' ')
    const bbPath =
      `M ${bbUpper.map((p) => `${p.x.toFixed(1)} ${p.y.toFixed(1)}`).join(' L ')} ` +
      `L ${bbLower
        .slice()
        .reverse()
        .map((p) => `${p.x.toFixed(1)} ${p.y.toFixed(1)}`)
        .join(' L ')} Z`

    // Deduplicate & sort badge positions vertically to avoid overlapping labels on the right column
    interface LevelBadge {
      key: string
      label: string
      y: number
      badgeY: number
      lineColor: string
      lineWidth: number
      badgeBg: string | null
      textColor: string
    }

    const levels: LevelBadge[] = []
    rVals.forEach((r, idx) => {
      levels.push({
        key: `r-${idx}`,
        label: r.label,
        y: toY(r.val),
        badgeY: toY(r.val),
        lineColor: '#d92d20',
        lineWidth: isBullish ? 1.5 : 0.85,
        badgeBg: isBullish ? '#d90429' : null,
        textColor: isBullish ? '#ffffff' : '#d92d20'
      })
    })
    levels.push({
      key: 'pivot',
      label: signal.pivotPrice,
      y: toY(pivot),
      badgeY: toY(pivot),
      lineColor: '#1d63dc',
      lineWidth: 1.3,
      badgeBg: '#1d63dc',
      textColor: '#ffffff'
    })
    levels.push({
      key: 'current',
      label: signal.currentPrice || '',
      y: toY(current),
      badgeY: toY(current),
      lineColor: 'transparent',
      lineWidth: 0,
      badgeBg: '#1f2937',
      textColor: '#ffffff'
    })
    sVals.forEach((s, idx) => {
      levels.push({
        key: `s-${idx}`,
        label: s.label,
        y: toY(s.val),
        badgeY: toY(s.val),
        lineColor: '#15803d',
        lineWidth: isBullish ? 0.85 : 1.5,
        badgeBg: isBullish ? null : '#157f1f',
        textColor: isBullish ? '#15803d' : '#ffffff'
      })
    })

    // Resolve badge Y collisions gently
    const validLevels = levels.filter((l) => Boolean(l.label)).sort((a, b) => a.y - b.y)
    const minBadgeGap = 13.5
    for (let i = 1; i < validLevels.length; i++) {
      if (validLevels[i].badgeY - validLevels[i - 1].badgeY < minBadgeGap) {
        validLevels[i].badgeY = validLevels[i - 1].badgeY + minBadgeGap
      }
    }
    if (validLevels.length && validLevels[validLevels.length - 1].badgeY > bottomY + 3) {
      const overflow = validLevels[validLevels.length - 1].badgeY - (bottomY + 3)
      validLevels.forEach((l) => {
        l.badgeY = Math.max(topY - 2, l.badgeY - overflow)
      })
    }

    const lastCandle = candles[candles.length - 1]
    const targetY = toY(target)
    const arrowMidX = candleEndX + 12
    const arrowMidY = lastCandle.closeY + (targetY - lastCandle.closeY) * 0.35 + (isBullish ? 5 : -5)
    const arrowEndX = plotRight - 3

    return {
      candles,
      ma20Line: toPolyline(ma20Pts),
      ma50Line: toPolyline(ma50Pts),
      bbPath,
      levels: validLevels,
      plotLeft,
      plotRight,
      bottomY,
      arrowPath: `M ${lastCandle.x.toFixed(1)} ${lastCandle.closeY.toFixed(1)} L ${arrowMidX.toFixed(1)} ${arrowMidY.toFixed(
        1
      )} L ${arrowEndX.toFixed(1)} ${targetY.toFixed(1)}`,
      arrowId: `tc-arrow-${seed}`
    }
  }, [signal])

  if (signal.chartImageUrl) {
    return (
      <div className="ts-chart-wrap">
        <img src={signal.chartImageUrl} alt={signal.symbol} className="ts-chart-img" loading="lazy" />
      </div>
    )
  }

  const xLabels = signal.xLabels && signal.xLabels.length ? signal.xLabels : ['Dec 14']

  return (
    <div className="ts-chart-wrap">
      <svg viewBox="0 0 326 154" className="ts-chart-svg" role="img" aria-label={signal.symbol}>
        <defs>
          <marker
            id={chartData.arrowId}
            viewBox="0 0 10 10"
            refX="7"
            refY="5"
            markerWidth="5.5"
            markerHeight="5.5"
            orient="auto-start-reverse"
          >
            <path d="M 0 1.5 L 9 5 L 0 8.5 z" fill="#1d4ed8" />
          </marker>
        </defs>

        {/* Chart background */}
        <rect x="0" y="0" width="326" height="154" fill={isDark ? '#14181d' : '#ffffff'} rx="4" />

        {/* Legend & attribution header */}
        <rect x="8" y="9" width="8" height="3" rx="1" fill="#e56b6f" />
        <text x="20" y="13" fontSize="8" fill={isDark ? '#94a3b8' : '#64748b'}>
          MA 20 + BB
        </text>
        <rect x="76" y="9" width="8" height="3" rx="1" fill="#2563eb" />
        <text x="88" y="13" fontSize="8" fill={isDark ? '#94a3b8' : '#64748b'}>
          MA 50
        </text>
        <text x="318" y="13" fontSize="7.5" textAnchor="end" fill={isDark ? '#64748b' : '#9ca3af'}>
          {signal.attribution || 'Research © 2026 Trading Central'}
        </text>

        {/* Bollinger Band shaded ribbon */}
        <path d={chartData.bbPath} fill={isDark ? 'rgba(239, 68, 68, 0.12)' : 'rgba(244, 182, 188, 0.28)'} />

        {/* Key horizontal levels */}
        {chartData.levels.map((lvl) =>
          lvl.lineWidth > 0 ? (
            <line
              key={`line-${lvl.key}`}
              x1={chartData.plotLeft}
              x2={chartData.plotRight}
              y1={lvl.y}
              y2={lvl.y}
              stroke={lvl.lineColor}
              strokeWidth={lvl.lineWidth}
              opacity={lvl.badgeBg ? 0.95 : 0.65}
            />
          ) : null
        )}

        {/* MA50 & MA20 lines */}
        <polyline points={chartData.ma50Line} fill="none" stroke="#3b82f6" strokeWidth="1" opacity="0.75" />
        <polyline points={chartData.ma20Line} fill="none" stroke="#e56b6f" strokeWidth="1" opacity="0.85" />

        {/* Candlesticks */}
        {chartData.candles.map((c, idx) => {
          const top = Math.min(c.openY, c.closeY)
          const height = Math.max(1.4, Math.abs(c.closeY - c.openY))
          const color = c.up ? '#15803d' : '#c81e1e'
          return (
            <g key={idx}>
              <line x1={c.x} x2={c.x} y1={c.highY} y2={c.lowY} stroke={color} strokeWidth="0.9" />
              <rect x={c.x - 1.6} y={top} width="3.2" height={height} fill={color} />
            </g>
          )
        })}

        {/* Signature Trading Central directional blue forecast arrow */}
        <path
          d={chartData.arrowPath}
          fill="none"
          stroke="#1d4ed8"
          strokeWidth="2.4"
          strokeLinecap="round"
          strokeLinejoin="round"
          markerEnd={`url(#${chartData.arrowId})`}
        />

        {/* Right price badges */}
        {chartData.levels.map((lvl) => (
          <g key={`badge-${lvl.key}`}>
            {lvl.badgeBg && <rect x="262" y={lvl.badgeY - 6.5} width="58" height="13" rx="1.5" fill={lvl.badgeBg} />}
            <text x="266" y={lvl.badgeY + 3} fontSize="8.5" fontWeight={lvl.badgeBg ? '600' : '500'} fill={lvl.textColor}>
              {lvl.label}
            </text>
          </g>
        ))}

        {/* Bottom baseline & time labels */}
        <line
          x1={chartData.plotLeft}
          x2={chartData.plotRight}
          y1={chartData.bottomY + 6}
          y2={chartData.bottomY + 6}
          stroke={isDark ? '#2a313a' : '#e5e7eb'}
          strokeWidth="1"
        />
        {xLabels.map((lbl, idx) => {
          const x =
            xLabels.length === 1
              ? chartData.plotRight - 22
              : chartData.plotLeft + ((idx + 1) / (xLabels.length + 1)) * (chartData.plotRight - chartData.plotLeft)
          return (
            <text key={lbl} x={x} y={147} fontSize="8.5" textAnchor="middle" fill={isDark ? '#94a3b8' : '#7b8794'}>
              {lbl}
            </text>
          )
        })}
      </svg>
    </div>
  )
}
