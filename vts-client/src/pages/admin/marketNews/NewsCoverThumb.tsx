import React, { useEffect, useState } from 'react'

export type NewsCoverTheme = 'gold' | 'crypto' | 'rates' | 'macro' | 'forex' | 'tech' | 'equities' | 'speaker' | 'policy' | 'industry'

interface NewsCoverThumbProps {
  imageUrl?: string | null
  variant?: string | null
  title: string
  summary?: string | null
  tags?: string[] | null
  tagCodes?: string[] | null
  sentiment?: MarketNews.Sentiment | null
  sourceTier?: string | null
}

const SPECIFIC_THEMES = new Set<NewsCoverTheme>(['gold', 'crypto', 'rates', 'macro', 'tech', 'speaker', 'policy', 'industry'])

function normalizeVariant(raw?: string | null): NewsCoverTheme | null {
  const v = (raw || '').trim().toLowerCase()
  if (!v) return null
  if (v === 'bank') return 'rates'
  if (v === 'commodity') return 'macro'
  if (v === 'coins') return 'forex'
  if (
    v === 'gold' ||
    v === 'crypto' ||
    v === 'rates' ||
    v === 'macro' ||
    v === 'forex' ||
    v === 'tech' ||
    v === 'equities' ||
    v === 'speaker' ||
    v === 'policy' ||
    v === 'industry'
  ) {
    return v
  }
  return null
}

function inferThemeFromContent(
  title: string,
  summary?: string | null,
  tags?: string[] | null,
  tagCodes?: string[] | null,
  sourceTier?: string | null
): NewsCoverTheme {
  const hay = `${title} ${summary || ''} ${(tags || []).join(' ')} ${(tagCodes || []).join(' ')}`.toLowerCase()

  if (/\b(xau|xag|xauusd|xagusd|gold|silver)\b|黄金|白银|贵金属|金价|银价/.test(hay)) {
    return 'gold'
  }
  if (
    /\b(btc|eth|sol|xrp|usdt|usdc|btcusd|ethusd|crypto|bitcoin|ethereum|web3|defi|nft)\b|比特币|以太坊|以太币|加密|币圈|区块链|质押|链上|巨鲸/.test(
      hay
    )
  ) {
    return 'crypto'
  }
  if (
    sourceTier === 'official' ||
    /\b(fed|fomc|ecb|boj|boe|bis|bea|cpi|ppi|gdp|pce|rate cut|rate hike|treasury|bond|yield|inflation|monetary policy)\b|美联储|欧央行|欧洲央行|日央行|日本央行|英央行|央行|降息|加息|利率|通胀|国债|新债|美债|债市|收益率|货币政策/.test(
      hay
    )
  ) {
    return 'rates'
  }
  if (
    /\b(speech|speaks|remarks|testifies|press conference|interview|powell|lagarde|ueda|bailey)\b|发表讲话|讲话|演讲|专访|新闻发布会|发布会|主席表示|行长表示/.test(
      hay
    )
  ) {
    return 'speaker'
  }
  if (
    /\b(oil|wti|brent|opec|usoil|ukoil|crude|natural gas|copper|commodity|commodities|lng|energy)\b|原油|石油|天然气|欧佩克|大宗商品|铜价|铁矿|煤炭|能源|航运/.test(
      hay
    )
  ) {
    return 'macro'
  }
  if (
    /\b(nvda|aapl|msft|tsla|amd|meta|googl|amzn|hstech|gpu|cpu|ai|llm|chip|semiconductor|cloud|nvidia|openai|deepseek)\b|芯片|半导体|算力|人工智能|大模型|科技股|科网股|软件|云服务|机器人|英伟达|黄仁勋|苹果|特斯拉|微软/.test(
      hay
    )
  ) {
    return 'tech'
  }
  if (
    /\b(sec|tariff|tariffs|sanction|sanctions|antitrust|lawsuit|regulat|geopolit|trade war|export control)\b|关税|制裁|贸易战|监管|起诉|索赔|诉讼|罚款|反垄断|地缘|峰会|法案|禁令/.test(
      hay
    )
  ) {
    return 'policy'
  }
  if (
    /\b(eurusd|gbpusd|usdjpy|audusd|usdcad|usdcnh|usdcny|usdchf|nzdusd|dxy|forex|fx|dollar index|exchange rate)\b|汇市|汇率|外汇|交叉盘|美元指数|美元\/|欧元\/|英镑\/|人民币汇率|离岸人民币|日圆|日元走/.test(
      hay
    )
  ) {
    return 'forex'
  }
  if (
    /\b(pharma|biotech|boeing|airbus|airline|auto|ev|shipbuilding|manufacturing|property|real estate|ba)\b|制药|医药|生物|航空|波音|空客|造船|汽车|新能源车|制造|地产|房地产/.test(
      hay
    )
  ) {
    return 'industry'
  }
  return 'equities'
}

export function resolveNewsCoverTheme(props: Omit<NewsCoverThumbProps, 'imageUrl'>): NewsCoverTheme {
  const normalized = normalizeVariant(props.variant)
  if (normalized && SPECIFIC_THEMES.has(normalized)) {
    return normalized
  }
  const inferred = inferThemeFromContent(props.title, props.summary, props.tags, props.tagCodes, props.sourceTier)
  if (inferred !== 'equities') {
    return inferred
  }
  return normalized || 'equities'
}

function renderArtwork(theme: NewsCoverTheme, sentiment?: MarketNews.Sentiment | null) {
  const trendColor = sentiment === 'bullish' ? '#16a34a' : sentiment === 'bearish' ? '#dc2626' : '#e86a33'

  switch (theme) {
    case 'gold':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#f7f1e1" />
          <circle cx="52" cy="12" r="14" fill="#f59e0b" opacity="0.28" />
          <polygon points="10,48 16,36 34,36 40,48" fill="#d99a1e" stroke="#6b4b08" strokeWidth="1.4" />
          <polygon points="16,36 34,36 31,40 19,40" fill="#f6cf5d" />
          <polygon points="24,48 30,36 48,36 54,48" fill="#c78814" stroke="#6b4b08" strokeWidth="1.4" />
          <polygon points="30,36 48,36 45,40 33,40" fill="#f9dc7a" />
          <polygon points="17,36 23,24 41,24 47,36" fill="#eab32e" stroke="#6b4b08" strokeWidth="1.4" />
          <polygon points="23,24 41,24 38,28 26,28" fill="#fde68a" />
          <path d="M47 14v6M44 17h6" stroke="#d97706" strokeWidth="1.8" strokeLinecap="round" />
        </svg>
      )

    case 'crypto':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#eef0f8" />
          <circle cx="12" cy="52" r="14" fill="#6366f1" opacity="0.2" />
          <circle cx="52" cy="12" r="12" fill="#f59e0b" opacity="0.28" />
          <path d="M16 20L32 11L48 20V38L32 47L16 38Z" fill="#23283b" stroke="#4f46e5" strokeWidth="1.6" />
          <polygon points="32,18 41,29 32,34 23,29" fill="#f59e0b" />
          <polygon points="32,36 41,31 32,42 23,31" fill="#fbbf24" />
          <circle cx="14" cy="18" r="3" fill="#6366f1" />
          <circle cx="50" cy="46" r="3" fill="#e86a33" />
          <path d="M17 18h4M45 43l3 2" stroke="#64748b" strokeWidth="1.4" strokeLinecap="round" />
        </svg>
      )

    case 'rates':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#ebe8e2" />
          <circle cx="16" cy="14" r="15" fill="#e86a33" opacity="0.88" />
          <polygon points="32,14 56,26 8,26" fill="#2b3138" />
          <rect x="12" y="26" width="40" height="4" fill="#181c20" />
          <rect x="16" y="30" width="5" height="20" fill="#4c5560" />
          <rect x="26" y="30" width="5" height="20" fill="#4c5560" />
          <rect x="36" y="30" width="5" height="20" fill="#4c5560" />
          <rect x="45" y="30" width="5" height="20" fill="#4c5560" />
          <rect x="8" y="50" width="48" height="14" fill="#23272c" />
        </svg>
      )

    case 'macro':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#f3eee5" />
          <circle cx="48" cy="16" r="12" fill="#ea8c4f" opacity="0.72" />
          <path d="M32 13C32 13 19 29 19 38a13 13 0 0 0 26 0c0-9-13-25-13-25Z" fill="#2c323a" />
          <path d="M26 39a6 6 0 0 0 6 6" fill="none" stroke="#f59e0b" strokeWidth="2.2" strokeLinecap="round" />
          <path d="M8 54q8-4 16 0t16 0 16 0" fill="none" stroke="#9ca3af" strokeWidth="2" strokeLinecap="round" />
        </svg>
      )

    case 'tech':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#eaf1f6" />
          <circle cx="52" cy="50" r="14" fill="#0ea5e9" opacity="0.22" />
          <rect x="18" y="18" width="28" height="28" rx="5" fill="#1e293b" stroke="#0284c7" strokeWidth="1.6" />
          <rect x="25" y="25" width="14" height="14" rx="2.5" fill="#38bdf8" opacity="0.9" />
          <rect x="29" y="29" width="6" height="6" rx="1" fill="#0f172a" />
          <path
            d="M24 12v6M32 12v6M40 12v6M24 46v6M32 46v6M40 46v6M12 24h6M12 32h6M12 40h6M46 24h6M46 32h6M46 40h6"
            stroke="#475569"
            strokeWidth="2"
            strokeLinecap="round"
          />
        </svg>
      )

    case 'speaker':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#eceae4" />
          <circle cx="52" cy="14" r="14" fill="#e86a33" opacity="0.86" />
          <rect x="0" y="44" width="64" height="20" fill="#23272c" />
          <circle cx="24" cy="24" r="9" fill="#464d56" />
          <path d="M10 56c0-9 6.5-15 14-15s14 6 14 15" fill="#181b1f" />
          <rect x="40" y="32" width="16" height="22" rx="2" fill="#d97745" opacity="0.92" />
          <path d="M44 39h8M44 44h8M44 49h5" stroke="#fff" strokeWidth="1.6" strokeLinecap="round" />
        </svg>
      )

    case 'policy':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#f1ece8" />
          <circle cx="14" cy="14" r="13" fill="#dc2626" opacity="0.2" />
          <path d="M32 12L49 19v13c0 10.5-7 17.5-17 21-10-3.5-17-10.5-17-21V19l17-7Z" fill="#27303f" stroke="#475569" strokeWidth="1.5" />
          <path d="M23 31h18M32 23v18" stroke="#f59e0b" strokeWidth="2" strokeLinecap="round" />
          <circle cx="23" cy="36" r="3" fill="#e86a33" />
          <circle cx="41" cy="36" r="3" fill="#e86a33" />
        </svg>
      )

    case 'industry':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#edf0ee" />
          <circle cx="48" cy="15" r="11" fill="#e86a33" opacity="0.78" />
          <path d="M10 52V28l14 8V28l14 8V22h16v30H10Z" fill="#334155" />
          <rect x="42" y="28" width="6" height="6" fill="#cbd5e1" />
          <rect x="42" y="38" width="6" height="6" fill="#cbd5e1" />
          <rect x="16" y="40" width="6" height="6" fill="#94a3b8" />
          <rect x="28" y="40" width="6" height="6" fill="#94a3b8" />
          <rect x="0" y="52" width="64" height="12" fill="#1e293b" />
        </svg>
      )

    case 'forex':
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#f0ede7" />
          <circle cx="10" cy="10" r="14" fill="#e86a33" opacity="0.85" />
          <circle cx="25" cy="27" r="12" fill="#334155" stroke="#1e293b" strokeWidth="1.5" />
          <text x="25" y="31" textAnchor="middle" fill="#f8fafc" fontSize="12" fontWeight="700">
            $
          </text>
          <circle cx="41" cy="39" r="12" fill="#64748b" stroke="#1e293b" strokeWidth="1.5" />
          <text x="41" y="43" textAnchor="middle" fill="#f8fafc" fontSize="12" fontWeight="700">
            €
          </text>
          <path d="M40 18h8m0 0-3-3m3 3-3 3" stroke="#e86a33" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
          <path d="M24 48h-8m0 0 3-3m-3 3 3 3" stroke="#334155" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      )

    case 'equities':
    default:
      return (
        <svg viewBox="0 0 64 64" width="60" height="60" aria-hidden="true">
          <rect width="64" height="64" fill="#f2f4f7" />
          <circle cx="52" cy="14" r="13" fill={trendColor} opacity="0.2" />
          <path d="M12 49h40" stroke="#cbd5e1" strokeWidth="1.5" strokeLinecap="round" />
          <rect x="15" y="34" width="6" height="15" rx="1.5" fill="#94a3b8" />
          <rect x="25" y="27" width="6" height="22" rx="1.5" fill="#64748b" />
          <rect x="35" y="31" width="6" height="18" rx="1.5" fill="#475569" />
          <rect x="45" y="19" width="6" height="30" rx="1.5" fill={trendColor} />
          <path d="M14 28l11-7 10 4 14-12" fill="none" stroke={trendColor} strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      )
  }
}

/**
 * Editorial financial thumbnail that uses upstream imagery when available and
 * falls back to content-matched vector artwork across 10 market themes.
 */
export default function NewsCoverThumb({ imageUrl, variant, title, summary, tags, tagCodes, sentiment, sourceTier }: NewsCoverThumbProps) {
  const [imgFailed, setImgFailed] = useState(false)

  useEffect(() => {
    setImgFailed(false)
  }, [imageUrl])

  if (imageUrl && !imgFailed) {
    return (
      <div className="mn-thumb">
        <img src={imageUrl} alt={title} loading="lazy" onError={() => setImgFailed(true)} />
      </div>
    )
  }

  const theme = resolveNewsCoverTheme({ variant, title, summary, tags, tagCodes, sentiment, sourceTier })
  return (
    <div className="mn-thumb" data-cover-theme={theme}>
      {renderArtwork(theme, sentiment)}
    </div>
  )
}
