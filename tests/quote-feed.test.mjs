import assert from 'node:assert/strict'
import test from 'node:test'
import { collectQuotes, matchesTradeEvent, parseQuoteFrame, priceForOrder } from '../vts-client/src/utils/quoteFeed.ts'
import { closedMarket, orderQuoteIssue } from '../vts-client/src/utils/quotePrices.ts'

const now = Date.parse('2026-12-18T02:45:00Z')
const group = '9007199254740992'
const other = '9007199254740993'
const tick = (id, buy, sell, accountGroupId = group) => [id, buy, 1, sell, 2, 'test-AAPL', 'AAPL', accountGroupId].join(',')
const key = group + '/AAPL'

test('两种报价帧都保留精确账户组，拒绝不完整、倒挂、时间异常和精度丢失的报价', () => {
  const raw = {
    quoteSource: 'test-AAPL',
    symbol: 'AAPL',
    accountGroupId: group,
    priceData: {
      id: String(now),
      buy: '326.35',
      sell: 326.47,
      buySize: '1',
      sellSize: 2
    }
  }
  const frame = parseQuoteFrame(raw, now)
  assert.deepEqual(frame, parseQuoteFrame(tick(now, 326.35, 326.47), now))
  assert.equal(frame.quoteKey, key)
  assert.equal(parseQuoteFrame([now, 10, 0, 11, 0, 'test-BTC-USD', '0', '0'].join(','), now).quoteKey, 'test/BTC-USD')
  for (const invalid of [
    tick(now, 326, 0),
    tick(now, 'NaN', 326),
    tick(now, 327, 326),
    tick(now + 5001, 325, 326),
    tick(0, 325, 326),
    tick(now, 326, 327, ''),
    { ...raw, accountGroupId: Number(group) },
    { ...raw, priceData: { id: now, buy: true, sell: 350 } },
    null,
    '',
    {},
    []
  ])
    assert.equal(parseQuoteFrame(invalid, now), undefined)
})

test('同价新时间仍驱动下单时效与末笔展示，晚到旧帧和单边价不会污染有效快照', () => {
  const cache = new Map()
  collectQuotes(cache, [tick(now - 18000, 326.35, 326.47)], now)
  assert.equal(orderQuoteIssue(true, cache.get(key).priceData, now), 'mt.zanwuhangqing')
  const changes = collectQuotes(cache, [tick(now, 326.35, 326.47), tick(now - 1, 100, 110), tick(now + 1, 326.39, 0)], now)
  const item = changes.get(key)
  assert.equal(item.bidDiff, 0)
  assert.equal(orderQuoteIssue(true, priceForOrder(item, group, 'AAPL'), now), null)
  assert.deepEqual(closedMarket(item.priceData, undefined, undefined, undefined, 2, now).pair, { bid: '326.35', ask: '326.47', time: now })
  assert.equal(collectQuotes(cache, [tick(now, 326.35, 326.47)], now).size, 0)
  assert.equal(cache.get(key).priceData.id, now)
})

test('相同代码不同账户组分别生成 K 线，价格回到同一水平也保留中间走势', () => {
  const changes = collectQuotes(
    new Map(),
    [tick(now - 3, 100, 110), tick(now - 2, 200, 207, other), tick(now - 2, 120, 122), tick(now - 1, 100, 110), tick(now, 100, 110)],
    now
  )
  const a = changes.get(key)
  const b = changes.get(other + '/AAPL')
  assert.deepEqual(
    a.klineList.map((x) => x.price),
    [100, 120, 100]
  )
  assert.deepEqual(b.klineList, [])
  assert.equal(b.priceData.buy, 200)
  assert.equal(priceForOrder(a, other, 'AAPL'), undefined)
  assert.equal(priceForOrder(a, group, 'AMD'), undefined)
  assert.equal(priceForOrder({ ...a, disconnected: true }, group, 'AAPL'), undefined)
  assert.equal(priceForOrder(b, Number(other), 'AAPL'), undefined)
  assert.equal(priceForOrder(b, other, 'AAPL'), b.priceData)
})

test('延迟到达的账户与交易事件、跨账户列表和不完整更新都不能替换当前账户', () => {
  const event = { accountId: group, type: 'ACCOUNT', account: { id: group } }
  assert.equal(matchesTradeEvent(group, event), true)
  assert.equal(matchesTradeEvent(other, event), false)
  assert.equal(matchesTradeEvent(group, { ...event, account: { id: other } }), false)
  assert.equal(matchesTradeEvent(group, { ...event, accountId: Number(group) }), false)
  for (const [type, list] of [
    ['MARKET_ORDER', 'bagOrderList'],
    ['LIMIT_ORDER', 'limiteOrderList']
  ]) {
    const data = { accountId: group, type }
    assert.equal(matchesTradeEvent(group, data), false)
    assert.equal(matchesTradeEvent(group, { ...data, [list]: [] }), true)
    assert.equal(
      matchesTradeEvent(group, {
        ...data,
        [list]: [{ accountId: group }]
      }),
      true
    )
    assert.equal(
      matchesTradeEvent(group, {
        ...data,
        [list]: [{ accountId: group }, { accountId: other }]
      }),
      false
    )
  }
})
