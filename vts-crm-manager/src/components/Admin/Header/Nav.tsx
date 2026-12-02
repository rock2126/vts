import { MenuFoldOutlined, MenuUnfoldOutlined } from '@ant-design/icons'
import { useIntl, useModel } from '@umijs/max'
import { Button } from 'antd'

import HeaderTabsView from '../HeaderTabsView'
import HeaderActions from './Actions'

type IProps = { position?: 'Forbid' }

export default function Nav({ position }: IProps) {
  const { sidebarCollapsed, setSidebarCollapsed } = useModel('global')
  const intl = useIntl()

  if (position === 'Forbid')
    return (
      <div className="crm-forbid-actions">
        <HeaderActions />
      </div>
    )

  return (
    <nav className="crm-workspace-bar" aria-label={intl.formatMessage({ id: 'menu.workspace.pages' })}>
      <Button
        type="text"
        aria-label={intl.formatMessage({ id: sidebarCollapsed ? 'menu.workspace.expand' : 'menu.workspace.collapse' })}
        icon={sidebarCollapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
        onClick={() => setSidebarCollapsed(!sidebarCollapsed)}
      />
      <HeaderTabsView />
    </nav>
  )
}
