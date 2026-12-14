import { getIntl } from '@umijs/max'
import React from 'react'

type Props = {
  size?: number
  className?: string
  style?: React.CSSProperties
}

/**
 * Clean 2x2 four-dot pulsing grid loader (no container rotation).
 * Keeps the `.vts-bubble-loader` root class so Ant Design Spin overrides stay compatible.
 */
export default function BubbleSpinner({ size, className = '', style }: Props) {
  const customStyle: React.CSSProperties = {
    ...(size ? ({ '--vts-loader-size': `${size}px` } as React.CSSProperties) : {}),
    ...style
  }

  return (
    <span
      className={`vts-bubble-loader ${className}`.trim()}
      style={customStyle}
      role="status"
      aria-label={getIntl().formatMessage({ id: 'ui.loading' })}
    >
      <span className="vts-grid-dot vts-grid-dot-1" />
      <span className="vts-grid-dot vts-grid-dot-2" />
      <span className="vts-grid-dot vts-grid-dot-3" />
      <span className="vts-grid-dot vts-grid-dot-4" />
    </span>
  )
}
