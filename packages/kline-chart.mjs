/** 日、周、月的显示时间由行情服务按品种交易日历生成。klineTime 始终为原始桶起点。 */
export function applyQuote(last, resolution, buckets, timestamp, price) {
  if (!Number.isFinite(timestamp) || !Number.isFinite(price) || price <= 0) return
  const minutes = Number(resolution)
  let start, time
  if ([1, 5, 15, 30].includes(minutes)) {
    start = Math.floor(timestamp / (minutes * 60000)) * minutes * 60000
    time = start
  } else {
    const bucket = buckets.find(b => timestamp >= b.start && timestamp < b.end)
    if (!bucket) return
    start = Number(bucket.start)
    time = Number(bucket.chartTime)
  }
  if (start < last.klineTime) return
  if (start !== last.klineTime) {
    return { klineTime: start, time, open: price, high: price, low: price, close: price, firstTick: timestamp, lastTick: timestamp }
  }
  const earlier = last.firstTick != null && timestamp < last.firstTick
  const newest = last.lastTick == null || timestamp >= last.lastTick
  return {
    klineTime: start, time, open: earlier ? price : last.open, high: Math.max(last.high, price), low: Math.min(last.low, price),
    firstTick: earlier ? timestamp : last.firstTick, close: newest ? price : last.close, lastTick: newest ? timestamp : last.lastTick
  }
}
