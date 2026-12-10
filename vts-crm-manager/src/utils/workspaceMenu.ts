import type { MenuDataItem } from '@ant-design/pro-components'

type WorkspaceMenuItem = Omit<MenuDataItem, 'children' | 'routes'> & {
  children?: WorkspaceMenuItem[]
  routes?: WorkspaceMenuItem[]
}

const workspaces = [
  { id: 'customers', roots: ['customer', 'client-groups', 'agent', 'msg:im-desk'] },
  { id: 'trading', roots: ['symbol', 'order', 'quote-sources', 'account-group', 'copy-trading'] },
  { id: 'funds', roots: ['payment', 'receive-payment', 'asset'] },
  { id: 'operations', roots: ['operations', 'activity', 'msg'] },
  { id: 'settings', roots: ['sys', 'system-user', 'logs', 'version', 'dict'] }
]

const promotedToWorkspace: Record<string, string> = {
  'msg:im-desk': 'customers'
}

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

  const promoted: MenuDataItem[] = []
  const extractPromoted = (items: MenuDataItem[]): MenuDataItem[] =>
    items.flatMap((item) => {
      const code = String(item.code || '')
      if (promotedToWorkspace[code]) {
        promoted.push(item)
        return []
      }
      if (!item.children) return [item]
      const nextChildren = extractPromoted(item.children)
      if (nextChildren.length !== item.children.length && !nextChildren.some(firstMenuPath)) {
        return []
      }
      return [{ ...item, children: nextChildren }]
    })

  const groups = new Map<string, MenuDataItem[]>()
  for (const item of extractPromoted(localize(menus))) {
    const roots = [String(item.code || '').split(':')[0], item.path?.split('/').filter(Boolean)[1]]
    const group = workspaces.find((workspace) => workspace.roots.some((root) => roots.includes(root)))?.id || 'settings'
    groups.set(group, [...(groups.get(group) || []), item])
  }
  for (const item of promoted) {
    const group = promotedToWorkspace[String(item.code || '')] || 'settings'
    groups.set(group, [...(groups.get(group) || []), item])
  }

  return workspaces.flatMap(({ id, roots }) => {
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
