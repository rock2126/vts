import type { ThemeConfig } from 'antd'

import { colorBrandPrimary, fontFamily } from './theme.config'

/** Clean modern Fintech CRM Light Theme tokens */
const themeConfig: ThemeConfig = {
  token: {
    colorPrimary: colorBrandPrimary,
    colorInfo: colorBrandPrimary,
    fontFamily,
    fontSize: 14,
    borderRadius: 8,
    borderRadiusLG: 10,
    borderRadiusSM: 6,
    colorBgLayout: '#f8fafc',
    colorBgContainer: '#ffffff',
    colorBorder: '#e2e8f0',
    colorBorderSecondary: '#edf2f7',
    colorText: '#0f172a',
    colorTextSecondary: '#475569',
    colorTextTertiary: '#64748b',
    boxShadowSecondary: '0 6px 20px rgba(15, 23, 42, 0.08)'
  },
  components: {
    Table: {
      cellPaddingBlock: 11,
      cellPaddingInline: 14,
      headerBg: '#f8fafc',
      headerColor: '#475569',
      headerSplitColor: '#e2e8f0',
      borderColor: '#edf2f7',
      rowHoverBg: '#f8fbff',
      headerBorderRadius: 10
    },
    Card: {
      borderRadiusLG: 10,
      headerBg: 'transparent'
    },
    Button: {
      borderRadius: 7,
      controlHeight: 34,
      fontWeight: 500
    },
    Input: {
      borderRadius: 7,
      controlHeight: 34
    },
    Select: {
      borderRadius: 7,
      controlHeight: 34
    },
    Form: {
      itemMarginBottom: 16
    }
  }
}

export default themeConfig
