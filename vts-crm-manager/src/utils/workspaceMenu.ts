import type { MenuDataItem } from '@ant-design/pro-components'

type WorkspaceMenuItem = Omit<MenuDataItem, 'children' | 'routes'> & {
  children?: WorkspaceMenuItem[]
  routes?: WorkspaceMenuItem[]
}

type WorkspaceDefinition = { id: string; roots: string[] } | { id: string; standaloneCode: string }

const workspaces: WorkspaceDefinition[] = [
  {
    id: 'business',
    roots: ['customer', 'client-groups', 'agent', 'symbol', 'order', 'corporate-action', 'quote-sources', 'account-group', 'copy-trading']
  },
  { id: 'funds', roots: ['payment', 'receive-payment', 'asset'] },
  { id: 'operations', roots: ['operations', 'activity'] },
  { id: 'im-desk', standaloneCode: 'msg:im-desk' },
  { id: 'system', roots: ['sys', 'system-user', 'msg', 'logs', 'version', 'dict'] }
]

const standaloneCodes = new Set(workspaces.flatMap((workspace) => ('standaloneCode' in workspace ? [workspace.standaloneCode] : [])))

/** A workspace is a navigation group, never a new application route. */
export const firstMenuPath = (item: WorkspaceMenuItem): string | undefined => {
  if (item.hideInMenu || item.disabled) return undefined
  if (item.hideChildrenInMenu) return item.path
  const children = item.children || item.routes
  if (children?.length) {
    for (const child of children) {
      const path = firstMenuPath(child)
      if (path) return path
    }
    return undefined
  }
  return item.path
}

/** Group only menus already allowed by the server; preserve their translation keys. */
export const groupWorkspaceMenus = (menus: WorkspaceMenuItem[], lng: string): MenuDataItem[] => {
  const localize = (items: WorkspaceMenuItem[], parentLocale = 'menu'): MenuDataItem[] =>
    items.map((item) => {
      const { children, routes, ...rest } = item
      const locale = item.locale ?? `${parentLocale}.${item.name}`
      const nested = children || routes
      return {
        ...rest,
        workspaceGroup: false,
        locale,
        ...(nested ? { children: localize(nested, locale || parentLocale) } : {})
      }
    })

  const standaloneItems = new Map<string, MenuDataItem>()
  const extractStandalone = (items: MenuDataItem[]): MenuDataItem[] =>
    items.flatMap((item) => {
      const code = String(item.code || '')
      if (standaloneCodes.has(code)) {
        standaloneItems.set(code, item)
        return []
      }
      if (!item.children) return [item]
      const nextChildren = extractStandalone(item.children)
      if (nextChildren.length === item.children.length) {
        return [{ ...item, children: nextChildren }]
      }
      if (!nextChildren.some(firstMenuPath)) {
        return []
      }
      // Avoid prefix-matching extracted standalone routes (e.g. /:lng/msg matching /:lng/msg/im-desk).
      const groupPath = item.path ? item.path.replace(/^(\/[^/]+)\//, '$1/workspace/group/') : item.path
      return [{ ...item, key: groupPath || item.key, path: groupPath, children: nextChildren }]
    })

  const groups = new Map<string, MenuDataItem[]>()
  for (const item of extractStandalone(localize(menus))) {
    const roots = [String(item.code || '').split(':')[0], item.path?.split('/').filter(Boolean)[1]]
    const group =
      workspaces.find((workspace) => 'roots' in workspace && workspace.roots.some((root) => roots.includes(root)))?.id || 'system'
    groups.set(group, [...(groups.get(group) || []), item])
  }

  return workspaces.flatMap((workspace) => {
    if ('standaloneCode' in workspace) {
      const standalone = standaloneItems.get(workspace.standaloneCode)
      if (!standalone || !firstMenuPath(standalone)) return []
      return [
        {
          ...standalone,
          key: standalone.key || standalone.path,
          workspaceGroup: false
        }
      ]
    }

    const { id, roots } = workspace
    const children = [...(groups.get(id) || [])].sort((a, b) => {
      const rank = (item: MenuDataItem) => {
        const byCode = item.code ? roots.indexOf(String(item.code)) : -1
        if (byCode >= 0) return byCode
        return roots.indexOf(item.path?.split('/').filter(Boolean)[1] || '')
      }
      return rank(a) - rank(b)
    })
    if (!children.some(firstMenuPath)) return []
    return [
      {
        key: `/${lng}/workspace/${id}`,
        path: `/${lng}/workspace/${id}`,
        name: id,
        locale: `menu.workspace.${id}`,
        workspaceGroup: true,
        workspacePath: children.map(firstMenuPath).find(Boolean),
        children
      }
    ]
  })
}
