const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const Module = require('node:module')
const test = require('node:test')
const ts = require('typescript')
const { transformRoute, getMatchMenu } = require('@umijs/route-utils')

function loadTS(file) {
  const filename = path.resolve(__dirname, '..', file)
  const mod = new Module(filename, module)
  mod.paths = module.paths
  mod._compile(
    ts.transpileModule(fs.readFileSync(filename, 'utf8'), {
      compilerOptions: { module: ts.ModuleKind.CommonJS }
    }).outputText,
    filename
  )
  return mod.exports
}
const { groupWorkspaceMenus, firstMenuPath } = loadTS('src/utils/workspaceMenu.ts')
const routes = loadTS('config/routes.ts').default
const item = (code, children) => ({ code, name: code, path: `/zh-CN/${code}`, ...(children && { children }) })

test('only authorized workspaces appear, in the selected business order', () => {
  const menus = [item('logs'), item('payment'), item('customer')]
  assert.deepEqual(
    groupWorkspaceMenus(menus, 'zh-CN').map((g) => g.name),
    ['customers', 'funds', 'settings']
  )
  assert.deepEqual(groupWorkspaceMenus([], 'zh-CN'), [])
})

test('every existing visible route belongs to a workspace without adding or dropping menus', () => {
  const visible = routes.filter((r) => r.name && !r.hideInMenu).map((r) => ({ ...r, path: r.path.replace(':lng', 'zh-CN') }))
  const grouped = groupWorkspaceMenus(visible, 'zh-CN')
  assert.equal(grouped.length, 5)
  assert.deepEqual(
    grouped
      .flatMap((g) => g.children)
      .map((r) => r.code)
      .sort(),
    [...visible.map((r) => r.code), 'msg:im-desk'].sort()
  )
  assert.deepEqual(
    grouped.find((g) => g.name === 'funds').children.map((r) => r.code),
    ['payment', 'receive-payment']
  )
  assert.ok(grouped.find((g) => g.name === 'customers').children.some((r) => r.code === 'msg:im-desk'))
  const msgMenu = grouped.find((g) => g.name === 'operations').children.find((r) => r.code === 'msg')
  assert.ok(!msgMenu.children.some((r) => r.code === 'msg:im-desk'))
})

test('keeps original locale IDs and does not mutate cached permission menus', () => {
  const menus = [item('customer', [item('list')])]
  const before = structuredClone(menus)
  const grouped = groupWorkspaceMenus(menus, 'zh-CN')
  assert.deepEqual(menus, before)
  assert.equal(grouped[0].children[0].children[0].locale, 'menu.customer.list')
  assert.equal(grouped[0].children[0].workspaceGroup, false)
})

test('group click targets a visible real page, even after ProLayout strips header children', () => {
  const grouped = groupWorkspaceMenus([item('payment', [{ ...item('hidden'), hideInMenu: true }, item('deposit-order')])], 'zh-CN')
  const header = { ...grouped[0], children: undefined, routes: undefined }
  assert.equal(header.workspacePath, '/zh-CN/deposit-order')
  assert.notEqual(header.workspacePath, header.path)
  assert.equal(firstMenuPath({ ...item('payment'), children: [{ ...item('hidden'), hideInMenu: true }] }), undefined)
})

test('deep links select the correct top workspace through ProLayout parent keys', () => {
  const grouped = groupWorkspaceMenus(
    [
      item('operations', [
        {
          code: 'operations:user-rank',
          name: 'user-rank',
          path: '/zh-CN/operations/user-rank'
        }
      ])
    ],
    'zh-CN'
  )
  const { menuData } = transformRoute(grouped, true, ({ id }) => id, true)
  const matched = getMatchMenu('/zh-CN/operations/user-rank', menuData, true)
  assert.ok(matched.some((menu) => menu.key === '/zh-CN/workspace/operations'))
  assert.ok(matched.some((menu) => menu.path === '/zh-CN/operations/user-rank'))
})

test('language switches rebuild group paths and preserve explicit locale overrides', () => {
  const grouped = groupWorkspaceMenus([{ ...item('customer'), path: '/en-US/customer', locale: 'custom.customer' }], 'en-US')
  assert.equal(grouped[0].path, '/en-US/workspace/customers')
  assert.equal(grouped[0].workspacePath, '/en-US/customer')
  assert.equal(grouped[0].children[0].locale, 'custom.customer')
})

test('new authorized modules stay accessible under System; hidden-only groups stay absent', () => {
  assert.equal(groupWorkspaceMenus([item('future-module')], 'zh-CN')[0].name, 'settings')
  assert.deepEqual(groupWorkspaceMenus([{ ...item('customer'), hideInMenu: true }], 'zh-CN'), [])
})

test('normalizes routes-shaped server menus to ProLayout children', () => {
  const grouped = groupWorkspaceMenus([{ code: 'customer', name: 'customer', path: '/zh-CN/customer', routes: [item('list')] }], 'zh-CN')
  const customer = grouped[0].children[0]
  assert.equal(customer.children[0].locale, 'menu.customer.list')
  assert.equal(customer.routes, undefined)
})

const { getMenuIconName, menuPresentation } = loadTS('src/utils/menuPresentation.ts')

test('all visible menu routes have a business-specific icon, including template edit pages', () => {
  const walk = (items) =>
    items.forEach((route) => {
      if (route.name && !route.hideInMenu) {
        const normalized = route.path.replace('/:lng', '').replace(/\/:id$/, '')
        assert.ok(menuPresentation[normalized], `Missing icon for ${route.path}`)
      }
      walk(route.routes || [])
    })
  walk(routes)
})

test('detail pages inherit their menu icon across locales; reports and approvals remain distinct', () => {
  assert.equal(getMenuIconName('/zh-CN/operations/customer/view/1001'), 'ContactsOutlined')
  assert.equal(getMenuIconName('/en-US/customer/account/edit/101?tab=info'), 'IdcardOutlined')
  assert.equal(getMenuIconName('/zh-TW/operations/user-rank'), 'TrophyOutlined')
  assert.notEqual(getMenuIconName('/payment/withdrawal-approve'), getMenuIconName('/payment/platform-report'))
})

test('Operations opens the dashboard rather than a messaging configuration page', () => {
  const group = groupWorkspaceMenus([item('msg', [item('email')]), item('operations', [item('dashboard')])], 'zh-CN')[0]
  assert.equal(group.children[0].code, 'operations')
  assert.equal(group.workspacePath, '/zh-CN/dashboard')
})

test('im-desk is promoted as a standalone entry under Customers and drops an empty msg parent', () => {
  const imDesk = { code: 'msg:im-desk', name: 'im-desk', path: '/zh-CN/msg/im-desk' }
  const grouped = groupWorkspaceMenus([item('customer', [item('list')]), item('msg', [imDesk])], 'zh-CN')
  assert.deepEqual(
    grouped.map((g) => g.name),
    ['customers']
  )
  assert.deepEqual(
    grouped[0].children.map((c) => c.code),
    ['customer', 'msg:im-desk']
  )
  assert.equal(grouped[0].children[1].locale, 'menu.msg.im-desk')
  const { menuData } = transformRoute(grouped, true, ({ id }) => id, true)
  const matched = getMatchMenu('/zh-CN/msg/im-desk', menuData, true)
  assert.ok(matched.some((menu) => menu.key === '/zh-CN/workspace/customers'))
  assert.ok(matched.some((menu) => menu.path === '/zh-CN/msg/im-desk'))
})
