import assert from 'node:assert/strict'
import test from 'node:test'
import { beijingSessions, beijingWeekStart, inContractSession, nextContractSessionOpen } from '../packages/trading-session.mjs'

const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']
const stock = days.map((weekDay, i) => ({
  weekDay, timeZone: 'America/New_York', isAlone: false, price: i < 5 ? [570, 960] : [], trade: []
}))
const week = instant => beijingWeekStart(new Date(instant))

test('纽约股票按北京时间拆分到次日，报价与非独立交易时段共用', () => {
  for (const [anchor, open, close] of [['2026-12-01', 1350, 300], ['2026-07-01', 1290, 240]]) {
    const rows = beijingSessions(stock, week(anchor))
    assert.deepEqual(rows[0].trade, [[open, 1440]])
    assert.deepEqual(rows[1].trade, [[0, close], [open, 1440]])
    assert.deepEqual(rows[5].trade, [[0, close]])
    assert.deepEqual(rows[6].trade, [])
    assert.deepEqual(rows.map(r => r.price), rows.map(r => r.trade))
  }
})

test('独立交易时段按分钟生效，未配置时区的旧时段包含结束分钟', () => {
  const schedule = [{ weekDay: 'MONDAY', isAlone: true, price: [360, 400], trade: [361, 400] }]
  const open = new Date('2026-11-30T06:00:00+08:00')
  assert.equal(inContractSession(schedule, 'price', open), true)
  assert.equal(inContractSession(schedule, 'trade', open), false)
  assert.deepEqual(beijingSessions(schedule, week(open))[0], {weekDay:'MONDAY', price:[[360,401]],trade:[[361,401]]})
})

test('夏令时跳过的本地时间无时段，冬令时重复的时段在北京时间出现两次', () => {
  const schedule = stock.map(row => ({...row, price: row.weekDay === 'SUNDAY' ? [90,105,135,150] : []}))
  assert.deepEqual(beijingSessions(schedule, week('2026-03-08'))[6].trade, [[870,885]])
  assert.deepEqual(beijingSessions(schedule, week('2026-11-01'))[6].trade, [[810,825],[870,885],[915,930]])
})

test('休市时正确计算下次开盘时间，跨周末与开盘中状态均准确', () => {
  // Friday 2026-12-11 17:00 America/New_York (after 16:00 close) -> Monday 2026-12-14 09:30 EST (14:30 UTC)
  const fridayAfterClose = new Date('2026-12-11T22:00:00Z')
  const nextMondayOpen = nextContractSessionOpen(stock, 'trade', fridayAfterClose)
  assert.equal(nextMondayOpen?.toISOString(), '2026-12-14T14:30:00.000Z')

  // During open session -> null
  const fridayOpen = new Date('2026-12-11T15:00:00Z')
  assert.equal(nextContractSessionOpen(stock, 'trade', fridayOpen), null)

  // Mid-day break -> resumes same day
  const splitSchedule = days.map(weekDay => ({
    weekDay, timeZone: 'Asia/Shanghai', isAlone: false, price: [540, 720, 780, 960], trade: []
  }))
  const lunchBreak = new Date('2026-12-11T12:15:00+08:00')
  assert.equal(nextContractSessionOpen(splitSchedule, 'trade', lunchBreak)?.toISOString(), new Date('2026-12-11T13:00:00+08:00').toISOString())
})

const makeNySchedule = (sunRange, weekdayRanges, friEnd = 1020) =>
  days.map((weekDay, i) => ({
    weekDay,
    timeZone: 'America/New_York',
    isAlone: false,
    price: i < 4 ? weekdayRanges : i === 4 ? [weekdayRanges[0], friEnd] : i === 5 ? [] : sunRange,
    trade: []
  }))

test('节假日跨周末与连续元旦假期时准确推进至真实下次开市时间', () => {
  // 2026-12-25 17:57 CST, Christmas holiday ends 2026-12-26 06:10 CST (Saturday)
  const nowXmas = new Date('2026-12-25T17:57:00+08:00')
  const xmasRanges = [
    { startTime: new Date('2026-12-25T06:10:00+08:00').getTime(), endTime: new Date('2026-12-26T06:10:00+08:00').getTime() }
  ]

  // EURUSD: Sun 17:01 EST -> Mon 2026-12-28 06:01 CST
  const eurusd = makeNySchedule([1021, 1440], [0, 1440], 1020)
  assert.equal(
    nextContractSessionOpen(eurusd, 'trade', nowXmas, { holidayRanges: xmasRanges })?.toISOString(),
    new Date('2026-12-28T06:01:00+08:00').toISOString()
  )

  // XAUUSD: Sun 18:01 EST -> Mon 2026-12-28 07:01 CST
  const xauusd = makeNySchedule([1081, 1440], [0, 1020, 1081, 1440], 1020)
  assert.equal(
    nextContractSessionOpen(xauusd, 'trade', nowXmas, { holidayRanges: xmasRanges })?.toISOString(),
    new Date('2026-12-28T07:01:00+08:00').toISOString()
  )

  // GER40: Sun 19:15 EST -> Mon 2026-12-28 08:15 CST
  const ger40 = makeNySchedule([1155, 1440], [0, 1020, 1155, 1440], 1020)
  assert.equal(
    nextContractSessionOpen(ger40, 'trade', nowXmas, { holidayRanges: xmasRanges })?.toISOString(),
    new Date('2026-12-28T08:15:00+08:00').toISOString()
  )

  // HK50: Sun 20:15 EST -> Mon 2026-12-28 09:15 CST
  const hk50 = makeNySchedule([1215, 1440], [0, 1020, 1215, 1440], 1020)
  assert.equal(
    nextContractSessionOpen(hk50, 'trade', nowXmas, { holidayRanges: xmasRanges })?.toISOString(),
    new Date('2026-12-28T09:15:00+08:00').toISOString()
  )

  // AAPL: Mon 09:30 EST -> Mon 2026-12-28 22:30 CST
  assert.equal(
    nextContractSessionOpen(stock, 'trade', nowXmas, { holidayRanges: xmasRanges })?.toISOString(),
    new Date('2026-12-28T22:30:00+08:00').toISOString()
  )

  // GER40 New Year 2026-12-31 00:00 ~ 2027-01-02 07:10 CST (Fri/Sat) + weekend -> Mon 2027-01-04 08:15 CST
  const nowNy = new Date('2026-12-31T09:00:00+08:00')
  const ger40NyRanges = [
    { startTime: new Date('2026-12-31T00:00:00+08:00').getTime(), endTime: new Date('2027-01-02T07:10:00+08:00').getTime() }
  ]
  assert.equal(
    nextContractSessionOpen(ger40, 'trade', nowNy, { holidayRanges: ger40NyRanges })?.toISOString(),
    new Date('2027-01-04T08:15:00+08:00').toISOString()
  )

  // Holiday ends during an open session -> returns exact holiday endTime
  const midSessionHoliday = [
    { startTime: new Date('2026-12-11T14:00:00Z').getTime(), endTime: new Date('2026-12-11T15:30:00Z').getTime() }
  ]
  assert.equal(
    nextContractSessionOpen(stock, 'trade', new Date('2026-12-11T15:00:00Z'), { holidayRanges: midSessionHoliday })?.toISOString(),
    '2026-12-11T15:30:00.000Z'
  )

  // Weekend break runs directly into Monday holiday -> skips to Tuesday open
  const monHoliday = [
    { startTime: new Date('2026-12-14T00:00:00+08:00').getTime(), endTime: new Date('2026-12-15T05:00:00+08:00').getTime() }
  ]
  assert.equal(
    nextContractSessionOpen(stock, 'trade', new Date('2026-12-11T22:00:00Z'), { holidayRanges: monHoliday })?.toISOString(),
    new Date('2026-12-15T22:30:00+08:00').toISOString()
  )
})
