/** Debugging keeps the explicitly opened PC/H5 route stable while DevTools resizes the viewport. */
export function resolveDeviceMode(pathname: string, width: number, debug: boolean): 'PC' | 'MOBILE' {
  if (debug) {
    const path = pathname.replace(/^\/[a-z]{2}-[a-z]{2}(?=\/|$)/i, '')
    return path === '/app' || path.startsWith('/app/') ? 'MOBILE' : 'PC'
  }
  return width >= 1200 ? 'PC' : 'MOBILE'
}
