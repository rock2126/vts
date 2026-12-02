import type { ThemeConfig } from 'antd'

import { colorBrandPrimary, fontFamily } from './theme.config'

/** Ant Design's light compact theme; custom components use the same tokens. */
const themeConfig: ThemeConfig = {
  token: {
    colorPrimary: colorBrandPrimary,
    fontFamily,
    fontSize: 14,
    borderRadius: 6,
    colorBgLayout: '#edf2f8',
    colorBorder: '#cdd8e6'
  },
  components: {
    Table: { cellPaddingBlock: 10, cellPaddingInline: 12, headerBg: '#e7eef8', headerColor: '#263b55', rowHoverBg: '#eef5ff' },
    Form: { itemMarginBottom: 16 }
  }
}

export default themeConfig
