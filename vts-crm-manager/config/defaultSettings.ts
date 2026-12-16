import { ProLayoutProps } from '@ant-design/pro-components'

import { ICONFONT_URL } from '../src/constants'
import { colorBrandPrimary } from '../src/theme/theme.config'
import { workspace } from '../src/theme/workspace'

const Settings: ProLayoutProps & { pwa?: boolean; logo?: string } = {
  navTheme: 'light',
  colorPrimary: colorBrandPrimary,
  layout: 'mix',
  splitMenus: true,
  contentWidth: 'Fluid',
  fixedHeader: true,
  fixSiderbar: true,
  colorWeak: false,
  title: '',
  pwa: true,
  iconfontUrl: ICONFONT_URL,
  token: {
    header: {
      colorBgHeader: workspace.header,
      colorHeaderTitle: '#fff',
      colorTextMenu: '#cbd5e1',
      colorTextMenuSelected: '#fff',
      colorTextMenuActive: '#fff',
      colorBgMenuItemSelected: workspace.headerSelected,
      colorBgMenuItemHover: workspace.headerHover,
      colorTextRightActionsItem: '#e2e8f0',
      colorBgRightActionsItemHover: workspace.headerHover
    },
    sider: {
      colorMenuBackground: workspace.sider,
      colorTextMenu: workspace.text,
      colorTextMenuSelected: workspace.textSelected,
      colorTextSubMenuSelected: workspace.textSelected,
      colorBgMenuItemSelected: workspace.siderSelected,
      colorBgMenuItemHover: workspace.siderHover
    }
  }
}

export default Settings
