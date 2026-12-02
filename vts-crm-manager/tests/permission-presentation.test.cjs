const test = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const ts = require('typescript')
const exportsObject = {}
const js = ts.transpileModule(fs.readFileSync('src/utils/permissionPresentation.ts', 'utf8'), {
  compilerOptions: { module: ts.ModuleKind.CommonJS }
}).outputText
new Function('exports', js)(exportsObject)
const { presentPermissionTree } = exportsObject

test('uses navigation translations while preserving every checked permission identity', () => {
  const tree = [
    {
      id: 'module-1',
      key: 'module-1',
      value: 'clientGroup',
      title: '业务线',
      children: [{ id: 'write-1', key: 'write-1', value: 'clientGroupWrite', title: '新增/修改' }]
    }
  ]
  const original = JSON.stringify(tree)
  const updated = presentPermissionTree(tree, (key) => ({ 'menu.client-groups': '客户组配置' }[key]))
  assert.equal(updated[0].title, '客户组配置')
  assert.deepEqual(updated[0].children, tree[0].children)
  assert.deepEqual([updated[0].id, updated[0].key, updated[0].value], ['module-1', 'module-1', 'clientGroup'])
  assert.equal(JSON.stringify(tree), original)
})

test('unknown/custom permissions retain their title and language switches use current navigation labels', () => {
  const nodes = [
    { value: 'quoteSource', title: '数据源' },
    { value: 'custom-role', title: 'Custom permission' }
  ]
  assert.deepEqual(
    presentPermissionTree(nodes, () => 'Market Data').map((n) => n.title),
    ['Market Data', 'Custom permission']
  )
})
