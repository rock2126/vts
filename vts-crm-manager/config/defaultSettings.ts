import { ProLayoutProps } from '@ant-design/pro-components'

import { ICONFONT_URL } from '../src/constants'
import { blue } from '../src/theme/theme.config'
import { workspace } from '../src/theme/workspace'

const Settings: ProLayoutProps & { pwa?: boolean; logo?: string } = {
  navTheme: 'light',
  colorPrimary: blue['700'],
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
      colorTextMenu: '#d6e2f1',
      colorTextMenuSelected: '#fff',
      colorTextMenuActive: '#fff',
      colorBgMenuItemSelected: workspace.headerSelected,
      colorBgMenuItemHover: '#203c5d',
      colorTextRightActionsItem: '#e5edf8',
      colorBgRightActionsItemHover: '#294a70'
    },
    sider: {
      colorMenuBackground: workspace.sider,
      colorTextMenu: workspace.text,
      colorTextMenuSelected: '#1456a5',
      colorTextSubMenuSelected: '#1456a5',
      colorBgMenuItemSelected: workspace.siderSelected,
      colorBgMenuItemHover: '#dbe6f4'
    }
  }
}

export default Settings
