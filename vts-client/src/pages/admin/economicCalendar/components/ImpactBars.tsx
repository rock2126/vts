import { useIntl } from '@umijs/max'
import React from 'react'

interface ImpactBarsProps {
  impact?: number
  dimmed?: boolean
  size?: 'sm' | 'md'
}

/**
 * Three-bar impact indicator matching the prototype:
 * - Level 1 (Low):    1 amber bar  + 2 muted gray bars
 * - Level 2 (Medium): 2 amber bars + 1 muted gray bar
 * - Level 3 (High):   3 red bars
 */
export default function ImpactBars({ impact = 1, dimmed = false, size = 'sm' }: ImpactBarsProps) {
  const intl = useIntl()
  const level = Math.max(1, Math.min(3, impact || 1))
  const isHigh = level === 3
  const activeColor = isHigh ? '#C94141' : '#F4BE2A'
  const inactiveColor = 'var(--ec-impact-inactive, #DDE1E6)'

  const barWidth = size === 'md' ? 4 : 3.5
  const barHeight = size === 'md' ? 14 : 12
  const gap = size === 'md' ? 3 : 2.5

  return (
    <span
      className="inline-flex items-center align-middle"
      style={{ gap, opacity: dimmed ? 0.42 : 1 }}
      aria-label={intl.formatMessage({ id: `economicCalendar.impact.${['low', 'medium', 'high'][level - 1]}` })}
    >
      {[1, 2, 3].map((idx) => (
        <span
          key={idx}
          style={{
            width: barWidth,
            height: barHeight,
            borderRadius: 1,
            backgroundColor: idx <= level ? activeColor : inactiveColor,
            display: 'inline-block'
          }}
        />
      ))}
    </span>
  )
}
