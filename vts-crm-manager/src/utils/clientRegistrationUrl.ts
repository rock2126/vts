/** The customer website has its own origin; the API address is not a registration page. */
export function clientRegistrationUrl(clientWebUrl?: string, groupCode?: string): string | undefined {
  if (!clientWebUrl?.trim() || !groupCode?.trim()) return undefined
  try {
    const url = new URL(clientWebUrl.trim())
    if (!['https:', 'http:'].includes(url.protocol) || url.username || url.password) return undefined
    url.searchParams.set('code', groupCode.trim())
    return url.toString()
  } catch {
    return undefined
  }
}
