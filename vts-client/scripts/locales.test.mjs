import assert from 'node:assert/strict'
import { registerHooks } from 'node:module'
import test from 'node:test'
import { labels, widgetLabels, voiceLabels } from '../../packages/im/copy.ts'
import { countryName } from '../src/utils/countryName.ts'

const locales = ['en-US', 'id-ID', 'ja-JP', 'ms-MY', 'th-TH', 'vi-VN', 'zh-CN', 'zh-TW']

// Resolve the same extensionless TypeScript and JSON imports as the client bundler.
const hooks = registerHooks({
  resolve(specifier, context, next) {
    if (context.parentURL?.includes('/src/locales/') && specifier.startsWith('./')) {
      if (specifier.endsWith('.json')) return { ...next(specifier, context), importAttributes: { type: 'json' } }
      return next(specifier + '.ts', context)
    }
    return next(specifier, context)
  }
})

function flatten(object, prefix = '', result = {}) {
  for (const [key, value] of Object.entries(object)) {
    if (typeof value === 'string') result[prefix + key] = value
    else flatten(value, prefix + key + '.', result)
  }
  return result
}

const bundles = {}
try {
  for (const locale of locales) bundles[locale] = flatten((await import('../src/locales/' + locale + '.ts')).default)
} finally {
  hooks.deregister()
}

function placeholders(value) {
  return [...new Set(Array.from(value.matchAll(/\{\s*([\w]+)\s*[,}]/g), (m) => m[1]))].sort()
}

test('all eight locales supply the client message catalog and preserve variables', () => {
  for (const [key, text] of Object.entries(bundles['zh-CN'])) {
    if (!text.trim() || key.includes('===')) continue
    for (const [locale, messages] of Object.entries(bundles)) {
      assert.ok(messages[key]?.trim(), locale + ' missing ' + key)
      assert.deepEqual(placeholders(messages[key]), placeholders(text), locale + ' ' + key)
    }
  }
})

test('switching language covers payments, insights, chat, recording and country names', () => {
  for (const locale of locales) {
    const messages = bundles[locale]
    for (const key of ['header.addFunds', 'economicCalendar.title', 'tradingSignals.title', 'marketNews.title', 'mt.rujinfangshi', 'mt.paymentDepositAmount', 'common.queren']) {
      assert.ok(messages[key], locale + ' ' + key)
      if (locale !== 'en-US') assert.notEqual(messages[key], bundles['en-US'][key], locale + ' ' + key)
    }
    if (locale !== 'en-US') {
      assert.notEqual(widgetLabels(locale).endChatTitle, 'End chat')
      assert.notEqual(voiceLabels(locale).record, 'Record voice')
    }
    assert.ok(Object.values(labels(locale)).every(Boolean), locale)
    assert.ok(countryName({ abbr: 'JP' }, locale))
    for (const language of locales) assert.ok(messages['common.language.' + language])
  }
  assert.equal(countryName({ abbr: 'JP' }, 'ja-JP'), '日本')
  assert.equal(countryName({ nameEn: 'Fallback', abbr: '?' }, 'vi-VN'), 'Fallback')
})
