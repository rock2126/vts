// 合约时段使用其交易时区。旧配置保留原有的浏览器本地时间约定。
export function sessionClock(date, timeZone) {
  if (!timeZone) {
    return { day: ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'][date.getDay()],
      minute: date.getHours() * 60 + date.getMinutes() }
  }
  const fields = Object.fromEntries(new Intl.DateTimeFormat('en-US', {
    timeZone, weekday: 'long', hour: '2-digit', minute: '2-digit', hourCycle: 'h23'
  }).formatToParts(date).map(({ type, value }) => [type, value]))
  return { day: fields.weekday.toUpperCase(), minute: Number(fields.hour) * 60 + Number(fields.minute) }
}
