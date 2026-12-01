import test from 'node:test'
import assert from 'node:assert/strict'
import { paymentGroups, acceptsDepositAmount, validDepositAmount, depositRecordAmount } from '../src/utils/paymentFlow.ts'

const erc = { channelId: '2', paymentType: 'CHAIN', symbol: 'USDT', singleAmountMin: '0.1', singleAmountMax: '100000' }
const trc = { channelId: '1', paymentType: 'CHAIN', symbol: 'USDT', singleAmountMin: '50', singleAmountMax: '100000' }
const bank = { channelId: '3', paymentType: 'OTC', symbol: 'USD' }

test('Fiat and Crypto stay separate; USDT networks appear under one asset', () => {
  assert.deepEqual(paymentGroups([bank, erc, trc], true), [[erc, trc]])
  assert.deepEqual(paymentGroups([bank, erc, trc], false), [[bank]])
  assert.deepEqual(paymentGroups([], true), [])
})

test('network eligibility follows the configured amount limits, including a 0.1 ERC20 deposit', () => {
  assert.equal(acceptsDepositAmount(erc, '0.1'), true)
  assert.equal(acceptsDepositAmount(trc, '0.1'), false)
  assert.equal(acceptsDepositAmount(trc, '50'), true)
  assert.equal(acceptsDepositAmount(trc, '50.00000000'), true)
  assert.equal(acceptsDepositAmount(erc, '0.10000000'), true)
  assert.equal(acceptsDepositAmount(erc, '100000.1'), false)
  for (const value of ['', '0', '-1', 'Infinity', 'NaN', '1e3', '0.0000001']) assert.equal(validDepositAmount(value), false)
})

test('unknown historical amounts remain unknown, and a requested amount is retained before receipt', () => {
  assert.equal(depositRecordAmount({ baseOrderAmount: null }), null)
  assert.equal(depositRecordAmount({ baseOrderAmount: -1 }), null)
  assert.equal(depositRecordAmount({ baseOrderAmount: '10.00' }), '10.00')
})
