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
  const menus = [item('logs'), item('payment'), item('customer'), item('order')]
  assert.deepEqual(
    groupWorkspaceMenus(menus, 'zh-CN').map((g) => g.name),
    ['business', 'funds', 'system']
  )
  assert.deepEqual(groupWorkspaceMenus([], 'zh-CN'), [])
})

test('every existing visible route belongs to a workspace without adding or dropping menus', () => {
  const localizeRoute = (r) => ({
    ...r,
    path: r.path.replace(':lng', 'zh-CN'),
    ...(r.routes ? { routes: r.routes.map(localizeRoute) } : {})
  })
  const visible = routes.filter((r) => r.name && !r.hideInMenu).map(localizeRoute)
  const grouped = groupWorkspaceMenus(visible, 'zh-CN')
  assert.deepEqual(
    grouped.map((g) => g.name),
    ['business', 'funds', 'operations', 'im-desk', 'system']
  )
  assert.deepEqual(
    grouped
      .flatMap((g) => (g.workspaceGroup ? g.children : [g]))
      .map((r) => r.code)
      .sort(),
    [...visible.map((r) => r.code), 'msg:im-desk'].sort()
  )
  assert.deepEqual(
    grouped.find((g) => g.name === 'business').children.map((r) => r.code),
    ['customer', 'client-groups', 'agent', 'sym', 'order', 'corporate-action', 'quote-sources', 'account-group', 'copy-trading']
  )
  assert.deepEqual(
    grouped.find((g) => g.name === 'funds').children.map((r) => r.code),
    ['payment', 'receive-payment']
  )
  assert.ok(!grouped.find((g) => g.name === 'operations').children.some((r) => r.code === 'msg'))
  const imDesk = grouped.find((g) => g.name === 'im-desk')
  assert.equal(imDesk.code, 'msg:im-desk')
  assert.equal(imDesk.workspaceGroup, false)
  assert.equal(imDesk.path, '/zh-CN/msg/im-desk')
  assert.equal(imDesk.locale, 'menu.msg.im-desk')
  const msgMenu = grouped.find((g) => g.name === 'system').children.find((r) => r.code === 'msg')
  assert.ok(msgMenu)
  assert.ok(!msgMenu.children.some((r) => r.code === 'msg:im-desk'))
  assert.equal(getMenuIconName(msgMenu.path), 'MessageOutlined')

  const { menuData } = transformRoute(grouped, true, ({ id }) => id, true)
  const imDeskMatched = getMatchMenu('/zh-CN/msg/im-desk', menuData, true)
  assert.deepEqual(
    imDeskMatched.map((m) => m.key),
    ['/zh-CN/msg/im-desk']
  )
  const emailMatched = getMatchMenu('/zh-CN/msg/email', menuData, true)
  assert.ok(emailMatched.some((m) => m.key === '/zh-CN/workspace/system'))
  assert.ok(emailMatched.some((m) => m.path === '/zh-CN/msg/email'))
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
  assert.equal(grouped[0].path, '/en-US/workspace/business')
  assert.equal(grouped[0].workspacePath, '/en-US/customer')
  assert.equal(grouped[0].children[0].locale, 'custom.customer')
})

test('new authorized modules stay accessible under System; hidden-only groups stay absent', () => {
  assert.equal(groupWorkspaceMenus([item('future-module')], 'zh-CN')[0].name, 'system')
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

test('detail pages inherit their menu icon across locales; reports, approvals and System workspace remain distinct', () => {
  assert.equal(getMenuIconName('/zh-CN/operations/customer/view/1001'), 'ContactsOutlined')
  assert.equal(getMenuIconName('/en-US/customer/account/edit/101?tab=info'), 'IdcardOutlined')
  assert.equal(getMenuIconName('/zh-TW/operations/user-rank'), 'TrophyOutlined')
  assert.notEqual(getMenuIconName('/payment/withdrawal-approve'), getMenuIconName('/payment/platform-report'))
  assert.equal(getMenuIconName('/zh-CN/workspace/business'), 'AppstoreOutlined')
  assert.equal(getMenuIconName('/zh-CN/workspace/system'), 'DesktopOutlined')
  assert.notEqual(getMenuIconName('/zh-CN/workspace/system'), getMenuIconName('/zh-CN/sys'))
})

test('Operations opens the dashboard and messaging configuration lives under System', () => {
  const groups = groupWorkspaceMenus([item('msg', [item('email')]), item('operations', [item('dashboard')])], 'zh-CN')
  assert.deepEqual(
    groups.map((g) => g.name),
    ['operations', 'system']
  )
  assert.equal(groups[0].children[0].code, 'operations')
  assert.equal(groups[0].workspacePath, '/zh-CN/dashboard')
  assert.equal(groups[1].children[0].code, 'msg')
})

test('im-desk is promoted as a top-level menu entry and drops an empty msg parent', () => {
  const imDesk = { code: 'msg:im-desk', name: 'im-desk', path: '/zh-CN/msg/im-desk' }
  const grouped = groupWorkspaceMenus([item('customer', [item('list')]), item('msg', [imDesk])], 'zh-CN')
  assert.deepEqual(
    grouped.map((g) => g.name),
    ['business', 'im-desk']
  )
  assert.equal(grouped[1].code, 'msg:im-desk')
  assert.equal(grouped[1].workspaceGroup, false)
  assert.equal(grouped[1].locale, 'menu.msg.im-desk')
  assert.equal(grouped[1].children, undefined)
  const { menuData } = transformRoute(grouped, true, ({ id }) => id, true)
  const matched = getMatchMenu('/zh-CN/msg/im-desk', menuData, true)
  assert.equal(matched.length, 1)
  assert.equal(matched[0].key, '/zh-CN/msg/im-desk')
  assert.equal(matched[0].path, '/zh-CN/msg/im-desk')
})
