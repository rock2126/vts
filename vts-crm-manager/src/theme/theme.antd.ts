import type { ThemeConfig } from 'antd'

import { colorBrandPrimary, fontFamily } from './theme.config'

/** Ant Design's light compact theme; custom components use the same tokens. */
const themeConfig: ThemeConfig = {
  token: {
    colorPrimary: colorBrandPrimary,
    fontFamily,
    fontSize: 14,
    borderRadius: 6
  },
  components: {
    Table: { cellPaddingBlock: 8, cellPaddingInline: 12 },
    Form: { itemMarginBottom: 16 }
  }
}

export default themeConfig
