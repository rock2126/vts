const test = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const ts = require('typescript')
const exportsObject = {}
const js = ts.transpileModule(fs.readFileSync('src/utils/clientRegistrationUrl.ts', 'utf8'), {
  compilerOptions: { module: ts.ModuleKind.CommonJS }
}).outputText
new Function('exports', js)(exportsObject)
const { clientRegistrationUrl } = exportsObject

test('registration link uses the client website and selected customer group', () => {
  assert.equal(clientRegistrationUrl('http://localhost:8080', 'STANDARD'), 'http://localhost:8080/?code=STANDARD')
})

test('preserves the deployment path, existing parameters and fragment without duplicating code', () => {
  assert.equal(
    clientRegistrationUrl('https://client.example.com/zh-CN/user/login?campaign=one&code=old#signup', 'NEW & VIP'),
    'https://client.example.com/zh-CN/user/login?campaign=one&code=NEW+%26+VIP#signup'
  )
})

test('missing or invalid configuration never produces a copyable fake link', () => {
  for (const base of [undefined, '', 'undefined', '/api', 'javascript:alert(1)', 'https://user:password@example.com']) {
    assert.equal(clientRegistrationUrl(base, 'STANDARD'), undefined)
  }
  for (const code of [undefined, '', ' ']) assert.equal(clientRegistrationUrl('https://client.example.com', code), undefined)
})
