import React from 'react'

interface CountryFlagProps {
  code?: string
  size?: number
  dimmed?: boolean
  className?: string
}

/**
 * Crisp inline circular SVG flags matching the prototype country list.
 * Zero external image dependencies so icons never fail to load.
 */
export default function CountryFlag({ code = '', size = 18, dimmed = false, className = '' }: CountryFlagProps) {
  const upper = code.toUpperCase()
  const clipId = `flag-clip-${upper || 'XX'}-${size}`

  const renderFlagGraphic = () => {
    switch (upper) {
      case 'US':
        return (
          <g>
            <rect width="24" height="24" fill="#FFFFFF" />
            <rect y="0" width="24" height="2" fill="#B22234" />
            <rect y="4" width="24" height="2" fill="#B22234" />
            <rect y="8" width="24" height="2" fill="#B22234" />
            <rect y="12" width="24" height="2" fill="#B22234" />
            <rect y="16" width="24" height="2" fill="#B22234" />
            <rect y="20" width="24" height="2" fill="#B22234" />
            <rect width="12" height="12" fill="#3C3B6E" />
            <circle cx="3" cy="3" r="0.8" fill="#FFFFFF" />
            <circle cx="6.5" cy="3" r="0.8" fill="#FFFFFF" />
            <circle cx="10" cy="3" r="0.8" fill="#FFFFFF" />
            <circle cx="4.8" cy="6" r="0.8" fill="#FFFFFF" />
            <circle cx="8.2" cy="6" r="0.8" fill="#FFFFFF" />
            <circle cx="3" cy="9" r="0.8" fill="#FFFFFF" />
            <circle cx="6.5" cy="9" r="0.8" fill="#FFFFFF" />
            <circle cx="10" cy="9" r="0.8" fill="#FFFFFF" />
          </g>
        )
      case 'CN':
        return (
          <g>
            <rect width="24" height="24" fill="#DE2910" />
            <polygon points="7,5.2 7.8,7.6 10.3,7.6 8.3,9.1 9.1,11.5 7,10 4.9,11.5 5.7,9.1 3.7,7.6 6.2,7.6" fill="#FFDE00" />
            <circle cx="12.5" cy="5.5" r="0.9" fill="#FFDE00" />
            <circle cx="14.2" cy="7.6" r="0.9" fill="#FFDE00" />
            <circle cx="14.2" cy="10.2" r="0.9" fill="#FFDE00" />
            <circle cx="12.5" cy="12.2" r="0.9" fill="#FFDE00" />
          </g>
        )
      case 'EA':
      case 'EU':
        return (
          <g>
            <rect width="24" height="24" fill="#003399" />
            {[0, 30, 60, 90, 120, 150, 180, 210, 240, 270, 300, 330].map((deg) => {
              const rad = (deg * Math.PI) / 180
              const cx = 12 + Math.cos(rad) * 6.8
              const cy = 12 + Math.sin(rad) * 6.8
              return <circle key={deg} cx={cx} cy={cy} r="0.95" fill="#FFCC00" />
            })}
          </g>
        )
      case 'GB':
      case 'UK':
        return (
          <g>
            <rect width="24" height="24" fill="#012169" />
            <path d="M0,0 L24,24 M24,0 L0,24" stroke="#FFFFFF" strokeWidth="4.4" />
            <path d="M0,0 L24,24 M24,0 L0,24" stroke="#C8102E" strokeWidth="2.2" />
            <path d="M12,0 V24 M0,12 H24" stroke="#FFFFFF" strokeWidth="6.4" />
            <path d="M12,0 V24 M0,12 H24" stroke="#C8102E" strokeWidth="3.6" />
          </g>
        )
      case 'CH':
        return (
          <g>
            <rect width="24" height="24" fill="#D52B1E" />
            <rect x="9.6" y="5" width="4.8" height="14" rx="0.5" fill="#FFFFFF" />
            <rect x="5" y="9.6" width="14" height="4.8" rx="0.5" fill="#FFFFFF" />
          </g>
        )
      case 'JP':
        return (
          <g>
            <rect width="24" height="24" fill="#FFFFFF" />
            <circle cx="12" cy="12" r="5.5" fill="#BC002D" />
          </g>
        )
      case 'DE':
        return (
          <g>
            <rect y="0" width="24" height="8" fill="#111111" />
            <rect y="8" width="24" height="8" fill="#DD0000" />
            <rect y="16" width="24" height="8" fill="#FFCE00" />
          </g>
        )
      case 'FR':
        return (
          <g>
            <rect x="0" width="8" height="24" fill="#002395" />
            <rect x="8" width="8" height="24" fill="#FFFFFF" />
            <rect x="16" width="8" height="24" fill="#ED2939" />
          </g>
        )
      case 'CA':
        return (
          <g>
            <rect x="0" width="6" height="24" fill="#D80621" />
            <rect x="6" width="12" height="24" fill="#FFFFFF" />
            <rect x="18" width="6" height="24" fill="#D80621" />
            <path
              d="M12 6.8 L13.1 9.5 L15.4 8.8 L14.5 11.4 L16 12.1 L13.4 13.7 L13.8 15.2 L12.5 14.9 L12.5 17.2 L11.5 17.2 L11.5 14.9 L10.2 15.2 L10.6 13.7 L8 12.1 L9.5 11.4 L8.6 8.8 L10.9 9.5 Z"
              fill="#D80621"
            />
          </g>
        )
      case 'MX':
        return (
          <g>
            <rect x="0" width="8" height="24" fill="#006847" />
            <rect x="8" width="8" height="24" fill="#FFFFFF" />
            <rect x="16" width="8" height="24" fill="#CE1126" />
            <circle cx="12" cy="12" r="2.2" fill="#8C5A2B" />
          </g>
        )
      case 'ZA':
        return (
          <g>
            <rect y="0" width="24" height="12" fill="#E03C31" />
            <rect y="12" width="24" height="12" fill="#001489" />
            <polygon points="0,0 13,12 0,24" fill="#FFFFFF" />
            <path d="M0,1.5 L10.8,12 L0,22.5 M10.2,12 H24" stroke="#FFFFFF" strokeWidth="6" fill="none" />
            <path d="M0,2 L10.2,12 L0,22 M9.8,12 H24" stroke="#007749" strokeWidth="3.8" fill="none" />
            <polygon points="0,4.5 7.5,12 0,19.5" fill="#FFB81C" />
            <polygon points="0,6.8 5.2,12 0,17.2" fill="#111111" />
          </g>
        )
      case 'AU':
        return (
          <g>
            <rect width="24" height="24" fill="#00008B" />
            <rect width="12" height="12" fill="#012169" />
            <path d="M0,0 L12,12 M12,0 L0,12" stroke="#FFFFFF" strokeWidth="2.2" />
            <path d="M0,0 L12,12 M12,0 L0,12" stroke="#C8102E" strokeWidth="1.1" />
            <path d="M6,0 V12 M0,6 H12" stroke="#FFFFFF" strokeWidth="3.2" />
            <path d="M6,0 V12 M0,6 H12" stroke="#C8102E" strokeWidth="1.8" />
            <circle cx="6.5" cy="17.2" r="1.5" fill="#FFFFFF" />
            <circle cx="17.8" cy="7" r="1.1" fill="#FFFFFF" />
            <circle cx="15.2" cy="11.5" r="1" fill="#FFFFFF" />
            <circle cx="19.5" cy="12" r="1" fill="#FFFFFF" />
            <circle cx="17.2" cy="17" r="1.2" fill="#FFFFFF" />
          </g>
        )
      case 'NZ':
        return (
          <g>
            <rect width="24" height="24" fill="#00247D" />
            <rect width="12" height="12" fill="#012169" />
            <path d="M0,0 L12,12 M12,0 L0,12" stroke="#FFFFFF" strokeWidth="2.2" />
            <path d="M0,0 L12,12 M12,0 L0,12" stroke="#CC142B" strokeWidth="1.1" />
            <path d="M6,0 V12 M0,6 H12" stroke="#FFFFFF" strokeWidth="3.2" />
            <path d="M6,0 V12 M0,6 H12" stroke="#CC142B" strokeWidth="1.8" />
            <circle cx="17.5" cy="7.2" r="1.2" fill="#CC142B" stroke="#FFFFFF" strokeWidth="0.5" />
            <circle cx="15" cy="11.5" r="1.1" fill="#CC142B" stroke="#FFFFFF" strokeWidth="0.5" />
            <circle cx="19.8" cy="11" r="1.1" fill="#CC142B" stroke="#FFFFFF" strokeWidth="0.5" />
            <circle cx="17.5" cy="16.8" r="1.3" fill="#CC142B" stroke="#FFFFFF" strokeWidth="0.5" />
          </g>
        )
      default:
        return (
          <g>
            <rect width="24" height="24" fill="#E2E8F0" />
            <circle cx="12" cy="12" r="7" fill="none" stroke="#64748B" strokeWidth="1.4" />
            <ellipse cx="12" cy="12" rx="3.5" ry="7" fill="none" stroke="#64748B" strokeWidth="1.2" />
            <line x1="5" y1="12" x2="19" y2="12" stroke="#64748B" strokeWidth="1.2" />
          </g>
        )
    }
  }

  return (
    <span
      className={`inline-flex items-center justify-center shrink-0 rounded-full overflow-hidden ${className}`}
      style={{
        width: size,
        height: size,
        opacity: dimmed ? 0.42 : 1,
        boxShadow: 'inset 0 0 0 1px rgba(15, 23, 42, 0.12)'
      }}
      aria-hidden="true"
    >
      <svg viewBox="0 0 24 24" width={size} height={size}>
        <defs>
          <clipPath id={clipId}>
            <circle cx="12" cy="12" r="12" />
          </clipPath>
        </defs>
        <g clipPath={`url(#${clipId})`}>{renderFlagGraphic()}</g>
      </svg>
    </span>
  )
}
