import React from 'react'

type Props = {
  size?: number
  className?: string
  style?: React.CSSProperties
}

export default function BubbleSpinner({ size, className = '', style }: Props) {
  const customStyle: React.CSSProperties = {
    ...(size ? ({ '--vts-loader-size': `${size}px` } as React.CSSProperties) : {}),
    ...style
  }

  return (
    <span className={`vts-bubble-loader ${className}`.trim()} style={customStyle} role="status" aria-label="Loading">
      <span className="vts-bubble-orbit">
        <span className="vts-bubble-ring" />
      </span>
      <span className="vts-bubble-dot vts-bubble-dot-1" />
      <span className="vts-bubble-dot vts-bubble-dot-2" />
      <span className="vts-bubble-dot vts-bubble-dot-3" />
      <span className="vts-bubble-dot vts-bubble-dot-4" />
    </span>
  )
}
