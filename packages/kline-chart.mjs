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

const periods = {
  1: '1min', 5: '5min', 15: '15min', 30: '30min', 60: '60min', 240: '4hour',
  '1D': '1day', '1W': '1week', '1M': '1mon', '1Y': '1year'
}

/** Keep the broker timestamp for pagination and the chart timestamp for display. */
export async function loadChartPage(request, { symbol, resolution, end, size, first }, round, formatTime) {
  const response = await request({ symbol, chart: true, first, current: 1, size, klineType: periods[resolution] || '1min', klineTime: end * 1000 })
  const page = response?.data
  if (response?.success === false || !Array.isArray(page?.bars) || !Array.isArray(page.buckets)) {
    throw new Error('Invalid chart history response')
  }
  const series = JSON.stringify([symbol, resolution])
  const bars = page.bars.map(row => {
    const fields = row.split(',')
    if (fields.length !== 6 || fields.some(value => !value.trim() || !Number.isFinite(Number(value)))) {
      throw new Error('Invalid chart history bar')
    }
    const [klineTime, open, high, low, close, time] = fields.map(Number)
    return { klineTime, time, open: round(open), high: round(high), low: round(low), close: round(close), series, mytime: formatTime(klineTime) }
  }).reverse()
  return { bars, buckets: page.buckets, series }
}
