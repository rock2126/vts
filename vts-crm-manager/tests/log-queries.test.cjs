const test = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const ts = require('typescript')
const calls = []
const exportsObject = {}
const js = ts.transpileModule(fs.readFileSync('src/services/api/systemLog/index.ts', 'utf8'), {
  compilerOptions: { module: ts.ModuleKind.CommonJS }
}).outputText
new Function('require', 'exports', js)((name) => {
  assert.equal(name, '@/utils/request')
  return {
    request: async (url, options) => {
      calls.push({ url, ...options })
      return { success: true }
    }
  }
}, exportsObject)
const { getLogPage, logSummary } = exportsObject

test('admin and client pages query distinct bound URI filters', async () => {
  await getLogPage('admin', { current: 2, pageSize: 10, startTime: '2026-12-01', endTime: '2026-12-02' })
  const admin = calls.at(-1)
  assert.equal(admin.url, '/api/blade-log/api/list')
  assert.equal(admin.method, 'GET')
  assert.equal(admin.params.requestUri_notlike, 'Client/')
  assert.equal(admin.params.createTime_le, '2026-12-02 23:59:59')
  assert.equal(admin.params.size, 10)
  await getLogPage('client', {})
  assert.equal(calls.at(-1).params.requestUri_like, 'Client/')
})

test('personal logs fail closed without an account and use an exact current-account filter', async () => {
  const count = calls.length
  const empty = await getLogPage('personal', {})
  assert.equal(calls.length, count)
  assert.deepEqual(empty.data.records, [])
  await getLogPage('personal', { createBy: 'someone-else' }, 'admin-1')
  assert.equal(calls.at(-1).params.createBy_equal, 'admin-1')
  assert.equal(calls.at(-1).params.createBy_like, undefined)
})

test('SMS logs expose the event description instead of raw verification payloads', async () => {
  await getLogPage('sms', {})
  assert.equal(calls.at(-1).url, '/api/blade-log/usual/list')
  assert.equal(calls.at(-1).params.logId_equal, 'sms')
  assert.equal(logSummary({ logData: JSON.stringify({ description: '短信发送', params: 'private-code' }) }), '短信发送')
  assert.equal(logSummary({ logId: 'sms', logData: 'unstructured-private-data' }), 'sms')
})

test('errors and email delivery records use their existing read-only data sources', async () => {
  await getLogPage('system-error', {})
  assert.equal(calls.at(-1).url, '/api/blade-log/error/list')
  await getLogPage('email', { title: 'Delivery', current: 3, size: 20 })
  assert.equal(calls.at(-1).url, '/api/blade-email/emailApi/emailSend/list')
  assert.equal(calls.at(-1).params.title, 'Delivery')
  assert.equal(calls.at(-1).method, 'GET')
})

test('visible summary filters query columns present in each journal schema', async () => {
  await getLogPage('system-error', { title: 'IllegalArgumentException', createBy: 'admin' })
  assert.equal(calls.at(-1).params.exceptionName_like, 'IllegalArgumentException')
  assert.equal(calls.at(-1).params.title_like, undefined)
  assert.equal(calls.at(-1).params.createBy_like, 'admin')

  await getLogPage('sms', { title: '发送短信' })
  assert.equal(calls.at(-1).params.logData_like, '发送短信')
  assert.equal(calls.at(-1).params.title_like, undefined)

  await getLogPage('client', { title: '入金', createBy: '87491413' })
  assert.equal(calls.at(-1).params.title_like, '入金')
  assert.equal(calls.at(-1).params.createBy_like, '87491413')
})
