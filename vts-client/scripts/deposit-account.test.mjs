import assert from 'node:assert/strict'
import test from 'node:test'

import { isOwnedDepositAccountId, normalizeDepositAccountId, resolveDepositAccountId } from '../src/utils/depositAccount.ts'

const largeId = '2123456789012345678'
const accounts = [
  { id: largeId, isSimulate: false },
  { id: '123', isSimulate: false },
  { id: '456', isSimulate: true }
]

test('masked route or cached account values cannot become deposit IDs', () => {
  assert.equal(normalizeDepositAccountId('180081679??'), undefined)
  assert.equal(resolveDepositAccountId('180081679??', largeId, accounts), undefined)
  assert.equal(resolveDepositAccountId(null, '180081679??', accounts), undefined)
})

test('preserves owned 19-digit IDs without numeric conversion', () => {
  assert.equal(resolveDepositAccountId(largeId, '123', accounts), largeId)
  assert.equal(resolveDepositAccountId(null, largeId, accounts), largeId)
})

test('rejects foreign and simulated accounts even when IDs are numeric', () => {
  assert.equal(isOwnedDepositAccountId('789', accounts), false)
  assert.equal(isOwnedDepositAccountId('456', accounts), false)
  assert.equal(resolveDepositAccountId('789', largeId, accounts), undefined)
})

test('accepts safe numeric IDs while rejecting rounded JavaScript numbers', () => {
  assert.equal(normalizeDepositAccountId(123), '123')
  assert.equal(isOwnedDepositAccountId('123', [{ id: 123 }]), true)
  assert.equal(normalizeDepositAccountId(Number(largeId)), undefined)
})

test('enforces the positive Java Long range and rejects formatting characters', () => {
  assert.equal(normalizeDepositAccountId('9223372036854775807'), '9223372036854775807')
  for (const value of ['9223372036854775808', '0', '-1', '01', '123 ', ' 123', '1e3', '12.3', '', undefined, null]) {
    assert.equal(normalizeDepositAccountId(value), undefined)
  }
})

test('waits for account data instead of accepting an unverified default', () => {
  assert.equal(resolveDepositAccountId(largeId, largeId, []), undefined)
  assert.equal(resolveDepositAccountId(largeId, largeId, accounts), largeId)
})
