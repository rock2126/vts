type Area = { abbr?: string; nameCn?: string; nameEn?: string; nameTw?: string }

const regions = new Map<string, Intl.DisplayNames>()

export function countryName(area: Area | null | undefined, locale: string) {
  if (!area) return ''
  if (locale === 'zh-CN' && area.nameCn) return area.nameCn
  if (locale === 'zh-TW' && area.nameTw) return area.nameTw
  const code = area.abbr?.toUpperCase()
  if (code && /^[A-Z]{2}$/.test(code) && typeof Intl.DisplayNames === 'function') {
    if (!regions.has(locale)) regions.set(locale, new Intl.DisplayNames(locale, { type: 'region', fallback: 'none' }))
    const label = regions.get(locale)?.of(code)
    if (label) return label
  }
  return (locale.startsWith('zh') && area.nameCn) || area.nameEn || area.nameCn || ''
}
