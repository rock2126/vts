import assert from 'node:assert/strict'
import test from 'node:test'
import { countHandingFee, createTransferPreview, depositExchangeRate, withdrawExchangeRate, formatBankCard } from '../packages/transfer-preview.ts'

const preview = createTransferPreview(2, (value) => value.toFixed(2))
const method = { exchangeRate: 2, userExchangeDifferencePercentage: 5, userSingleFixedFee: 1, userTradePercentageFee: 2, userSingleLeastFee: 3 }

test('出入金按各自汇差方向换算，取固定费加比例费与最低费中的较大值', () => {
  assert.equal(countHandingFee(10, method), 3)
  assert.equal(countHandingFee(200, method), 5)
  assert.equal(depositExchangeRate(method), 2.1)
  assert.equal(withdrawExchangeRate(method), 1.9)
  assert.equal(preview.depositTransferCurr(10, method), '27.30')
  assert.equal(preview.withdrawCountTransferCurr(10, method), 13.3)
  assert.equal(preview.withdrawTransferCurr(10, method), '13.30')
  assert.equal(preview.transferHandlingFee(200, method), '5.00')
})

test('未选渠道时保留数值零与格式化零的返回约定', () => {
  assert.equal(preview.transferHandlingFee(10), 0)
  assert.equal(preview.depositTransferCurr(10), 0)
  assert.equal(preview.withdrawCountTransferCurr(10), 0)
  assert.equal(preview.withdrawTransferCurr(10), '0.00')
  assert.equal(depositExchangeRate({ exchangeRate: 0 }), 1)
  assert.equal(formatBankCard('1234 5678 901'), '1234-5678-901')
})
