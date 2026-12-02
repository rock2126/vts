/** Permission identities stay unchanged; their module titles share navigation translations. */
const menuLocales: Record<string, string> = {
  quoteSource: 'menu.quote-sources',
  symbols: 'menu.symbol',
  accountGroup: 'menu.account-group',
  clientGroup: 'menu.client-groups',
  clientManage: 'menu.customer',
  order: 'menu.order',
  systemUser: 'menu.system-user',
  message: 'menu.msg',
  system: 'menu.sys',
  operations: 'menu.operations',
  clientList: 'menu.customer.list',
  clientAccount: 'menu.customer.account',
  clientPosition: 'menu.customer.position',
  clientPending: 'menu.customer.pending',
  messages: 'menu.msg.sms',
  mail: 'menu.msg.email',
  notice: 'menu.msg.station-msg',
  time: 'menu.sys.time',
  vacation: 'menu.sys.holiday'
}

type PermissionNode = {
  id: string
  value: string
  title: string
  children?: PermissionNode[]
}

export function presentPermissionTree(nodes: PermissionNode[], translate: (id: string) => string): PermissionNode[] {
  return nodes.map((node) => ({
    ...node,
    title: menuLocales[node.value] ? translate(menuLocales[node.value]) : node.title,
    ...(node.children ? { children: presentPermissionTree(node.children, translate) } : {})
  }))
}
