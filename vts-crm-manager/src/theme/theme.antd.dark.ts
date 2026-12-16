import type { ThemeConfig } from 'antd'

import { colorBrandPrimaryDark, fontFamily, gold } from './theme.config'

/** Clean modern Fintech CRM Dark Theme tokens (Slate / Obsidian palette) */
const darkTheme: ThemeConfig = {
  token: {
    colorPrimary: colorBrandPrimaryDark,
    colorInfo: colorBrandPrimaryDark,
    colorLink: gold['400'],
    colorLinkHover: gold['300'],
    colorPrimaryText: gold['400'],
    colorPrimaryTextHover: gold['300'],
    colorPrimaryBg: 'rgba(212, 175, 55, 0.16)',
    colorPrimaryBorder: 'rgba(255, 202, 40, 0.36)',
    fontFamily,
    fontSize: 14,
    borderRadius: 8,
    borderRadiusLG: 10,
    borderRadiusSM: 6,
    colorBgBase: '#0b1120',
    colorBgLayout: '#0b1120',
    colorBgContainer: '#111827',
    colorBgElevated: '#162032',
    colorBorder: '#26354d',
    colorBorderSecondary: '#1e293b',
    colorText: '#f1f5f9',
    colorTextSecondary: '#cbd5e1',
    colorTextTertiary: '#94a3b8',
    colorTextQuaternary: '#94a3b8',
    colorTextPlaceholder: '#94a3b8',
    colorIcon: '#94a3b8',
    colorIconHover: '#f8fafc',
    boxShadowSecondary: '0 10px 28px rgba(0, 0, 0, 0.45)'
  },
  components: {
    Table: {
      cellPaddingBlock: 11,
      cellPaddingInline: 14,
      headerBg: '#162032',
      headerColor: '#cbd5e1',
      headerSplitColor: '#243247',
      borderColor: '#1e293b',
      rowHoverBg: '#1b273b',
      headerBorderRadius: 10
    },
    Tree: {
      nodeSelectedBg: 'rgba(212, 175, 55, 0.2)',
      nodeHoverBg: '#162032'
    },
    Tag: {
      defaultBg: '#162032',
      defaultColor: '#cbd5e1'
    },
    Card: {
      borderRadiusLG: 10,
      colorBgContainer: '#111827'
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

export default darkTheme
