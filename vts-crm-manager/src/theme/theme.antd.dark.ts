import type { ThemeConfig } from 'antd'

import lightTheme from './theme.antd'

const darkTheme: ThemeConfig = {
  ...lightTheme,
  token: { ...lightTheme.token, motion: false }
}

export default darkTheme
