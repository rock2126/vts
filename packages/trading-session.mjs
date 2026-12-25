const formatters = new Map()

// 合约时段使用其交易时区。旧配置保留原有的浏览器本地时间约定。
export function sessionClock(date, timeZone) {
  if (!timeZone) {
    return { day: ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'][date.getDay()],
      minute: date.getHours() * 60 + date.getMinutes() }
  }
  let formatter = formatters.get(timeZone)
  if (!formatter) {
    formatter = new Intl.DateTimeFormat('en-US', {
      timeZone, weekday: 'long', hour: '2-digit', minute: '2-digit', hourCycle: 'h23'
    })
    formatters.set(timeZone, formatter)
  }
  const fields = Object.fromEntries(formatter.formatToParts(date).map(({ type, value }) => [type, value]))
  return { day: fields.weekday.toUpperCase(), minute: Number(fields.hour) * 60 + Number(fields.minute) }
}

const dayMinutes = 1440
const minuteMs = 60000
const beijingOffset = 480
const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']

export function beijingWeekStart(date = new Date()) {
  const local = new Date(date.getTime() + beijingOffset * minuteMs)
  local.setUTCDate(local.getUTCDate() - (local.getUTCDay() + 6) % 7)
  return local.setUTCHours(0, 0, 0, 0) - beijingOffset * minuteMs
}

function rangesOf(day, kind) {
  const independent = [true, 1, '1', 'true'].includes(day?.isAlone)
  return (kind === 'trade' && independent ? day.trade : day?.price) ?? []
}

export function inContractSession(schedule, kind, date = new Date()) {
  if (!Array.isArray(schedule)) return false
  const zone = schedule.find(day => day.weekDay === 'MONDAY')?.timeZone
  const clock = sessionClock(date, zone || 'Asia/Shanghai')
  const ranges = rangesOf(schedule.find(day => day.weekDay === clock.day), kind)
  for (let i = 0; i + 1 < ranges.length; i += 2) {
    if (clock.minute >= ranges[i] && (zone ? clock.minute < ranges[i + 1] : clock.minute <= ranges[i + 1])) return true
  }
  return false
}

function findHolidayEnd(ms, holidayRanges) {
  let end = null
  for (const range of holidayRanges) {
    if (ms >= range.startTime && ms < range.endTime) {
      if (end === null || range.endTime > end) end = range.endTime
    }
  }
  return end
}

// 查找休市后的下一次开盘时间（UTC Date），覆盖周末、夏令时切换与连续假期。开盘中或无有效时段时返回 null。
export function nextContractSessionOpen(schedule, kind = 'trade', date = new Date(), options = undefined) {
  if (!Array.isArray(schedule) || !schedule.length) return null
  const holidayRanges = Array.isArray(options?.holidayRanges)
    ? options.holidayRanges
        .map(r => ({ startTime: Number(r?.startTime), endTime: Number(r?.endTime) }))
        .filter(r => Number.isFinite(r.startTime) && Number.isFinite(r.endTime) && r.endTime > r.startTime)
        .sort((a, b) => a.startTime - b.startTime)
    : []

  const nowMs = date.getTime()
  const activeHolidayEnd = holidayRanges.length ? findHolidayEnd(nowMs, holidayRanges) : null
  if (activeHolidayEnd === null && inContractSession(schedule, kind, date)) return null

  const byDay = new Map(schedule.map(day => [day.weekDay, day]))
  const zone = byDay.get('MONDAY')?.timeZone
  const effectiveZone = zone || 'Asia/Shanghai'

  let cursorMs = activeHolidayEnd !== null
    ? Math.ceil(activeHolidayEnd / minuteMs) * minuteMs
    : (Math.floor(nowMs / minuteMs) + 1) * minuteMs
  const limitMs = nowMs + (holidayRanges.length ? 45 : 8) * dayMinutes * minuteMs

  while (cursorMs < limitMs) {
    const holidayEnd = holidayRanges.length ? findHolidayEnd(cursorMs, holidayRanges) : null
    if (holidayEnd !== null) {
      cursorMs = Math.max(cursorMs + minuteMs, Math.ceil(holidayEnd / minuteMs) * minuteMs)
      continue
    }

    const start = sessionClock(new Date(cursorMs), effectiveZone)
    const remaining = Math.min(dayMinutes - start.minute, Math.ceil((limitMs - cursorMs) / minuteMs))
    let length = Math.max(1, remaining)
    let last = sessionClock(new Date(cursorMs + (length - 1) * minuteMs), effectiveZone)
    while (length > 1 && (last.day !== start.day || last.minute !== start.minute + length - 1)) {
      length = Math.ceil(length / 2)
      last = sessionClock(new Date(cursorMs + (length - 1) * minuteMs), effectiveZone)
    }

    const ranges = rangesOf(byDay.get(start.day), kind)
    let earliest = null
    for (let i = 0; i + 1 < ranges.length; i += 2) {
      const from = Math.max(start.minute, Number(ranges[i]))
      const to = Math.min(start.minute + length, Number(ranges[i + 1]) + (zone ? 0 : 1))
      if (from < to && (earliest === null || from < earliest)) {
        earliest = from
      }
    }
    if (earliest !== null) {
      const candidateMs = cursorMs + (earliest - start.minute) * minuteMs
      const candidateHolidayEnd = holidayRanges.length ? findHolidayEnd(candidateMs, holidayRanges) : null
      if (candidateHolidayEnd !== null) {
        cursorMs = Math.max(candidateMs + minuteMs, Math.ceil(candidateHolidayEnd / minuteMs) * minuteMs)
        continue
      }
      return new Date(candidateMs)
    }
    cursorMs += length * minuteMs
  }

  return null
}

// 将本周的合约时段按北京时间的自然日拆分。夏令时切换前后分别投影，包含重复出现的本地时间。
export function beijingSessions(schedule, weekStart) {
  if (!Array.isArray(schedule) || !schedule.length) return []
  const byDay = new Map(schedule.map(day => [day.weekDay, day]))
  const zone = byDay.get('MONDAY')?.timeZone
  const at = minute => sessionClock(new Date(weekStart + minute * minuteMs), zone || 'Asia/Shanghai')
  return days.map((weekDay, dayIndex) => {
    const row = { weekDay, price: [], trade: [] }
    let minute = 0
    while (minute < dayMinutes) {
      const offset = dayIndex * dayMinutes + minute
      const start = at(offset)
      let length = Math.min(dayMinutes - minute, dayMinutes - start.minute)
      let last = at(offset + length - 1)
      while (last.day !== start.day || last.minute !== start.minute + length - 1) {
        length = Math.ceil(length / 2)
        last = at(offset + length - 1)
      }
      for (const kind of ['price', 'trade']) {
        const ranges = rangesOf(byDay.get(start.day), kind)
        for (let i = 0; i + 1 < ranges.length; i += 2) {
          const from = Math.max(start.minute, Number(ranges[i]))
          // 无时区的旧配置在服务端包含结束分钟，新配置使用左闭右开区间。
          const to = Math.min(start.minute + length, Number(ranges[i + 1]) + (zone ? 0 : 1))
          if (from < to) row[kind].push([minute + from - start.minute, minute + to - start.minute])
        }
      }
      minute += length
    }
    for (const kind of ['price', 'trade']) {
      const merged = []
      for (const [start, end] of row[kind].sort((a, b) => a[0] - b[0])) {
        const prev = merged[merged.length - 1]
        if (prev && start <= prev[1]) prev[1] = Math.max(prev[1], end)
        else merged.push([start, end])
      }
      row[kind] = merged
    }
    return row
  })
}
