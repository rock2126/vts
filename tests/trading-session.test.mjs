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
