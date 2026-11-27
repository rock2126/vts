export function platformAssetUrl(path: string) {
  return `/platform/${path}?v=${process.env.COMMITHASH}`
}
