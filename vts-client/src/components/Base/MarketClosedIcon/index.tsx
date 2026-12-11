import React from 'react'

type MarketClosedIconProps = {
  size?: number
  className?: string
  style?: React.CSSProperties
}

/**
 * Clean outline crescent moon icon representing market-closed status.
 */
export default function MarketClosedIcon({ size = 14, className, style }: MarketClosedIconProps) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.9"
      strokeLinecap="round"
      strokeLinejoin="round"
      className={className}
      style={{ display: 'inline-block', verticalAlign: 'middle', flexShrink: 0, ...style }}
      aria-hidden="true"
    >
      <path d="M21 12.79A9 9 0 1 1 11.21 3a7 7 0 0 0 9.79 9.79Z" />
    </svg>
  )
}
