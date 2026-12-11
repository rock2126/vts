import { ConfigProvider, theme } from 'antd'
import { createContext, useContext, useEffect, useMemo, useState } from 'react'

import BubbleSpinner from '@/components/Base/BubbleSpinner'
import themeColor from '@/theme/theme.antd'
import themeDarkColor from '@/theme/theme.antd.dark'
import { showInsetEffect } from '@/utils/antdWave'
import { STORAGE_GET_THEME, STORAGE_SET_THEME } from '@/utils/storage'

const { defaultAlgorithm, darkAlgorithm, compactAlgorithm } = theme

export type IThemeMode = 'light' | 'dark'
type IDirection = 0 | 1

interface IThemeContextProps {
  /**全局主题色 */
  theme: IThemeMode
  /**0绿涨红跌 1红涨绿跌 */
  direction: IDirection
  /**涨 颜色 */
  upColor: string
  /**跌 颜色 */
  downColor: string
  setTheme: (theme: IThemeMode) => void
  /**设置0绿涨红跌 1红涨绿跌 */
  setDirection: (key: IDirection) => void
}

interface IProps {
  children: JSX.Element
}

function getInitialTheme(): IThemeMode {
  try {
    const saved = STORAGE_GET_THEME()
    if (saved === 'dark' || saved === 'light') {
      return saved
    }
  } catch {
    // ignore storage errors
  }
  return 'light'
}

export const ThemeContext = createContext<IThemeContextProps>({} as IThemeContextProps)

export const ThemeProvider = ({ children }: IProps): JSX.Element => {
  const [themeMode, setThemeMode] = useState<IThemeMode>(getInitialTheme)
  const [direction, setDirection] = useState<any>(0)

  const themeConfig = useMemo(() => {
    const themeToken = {
      light: themeColor,
      dark: themeDarkColor
    }[themeMode]

    return {
      themeToken,
      upColor: direction === 1 ? 'var(--color-red)' : 'var(--color-green)',
      downColor: direction === 1 ? 'var(--color-green)' : 'var(--color-red)'
    }
  }, [themeMode, direction])

  const applyThemeClass = (mode: IThemeMode) => {
    const resolved: IThemeMode = mode === 'dark' ? 'dark' : 'light'
    document.documentElement.className = resolved
    document.body.style.background = 'var(--bg-base-gray)'
  }

  const handleSetTheme = (mode: IThemeMode) => {
    const resolved: IThemeMode = mode === 'dark' ? 'dark' : 'light'
    STORAGE_SET_THEME(resolved)
    setThemeMode(resolved)
    applyThemeClass(resolved)
  }

  useEffect(() => {
    applyThemeClass(themeMode)
  }, [themeMode])

  return (
    <ThemeContext.Provider
      value={{
        theme: themeMode,
        direction,
        setDirection,
        upColor: themeConfig.upColor,
        downColor: themeConfig.downColor,
        setTheme: (mode: IThemeMode) => {
          if (mode) {
            handleSetTheme(mode)
          }
        }
      }}
    >
      <ConfigProvider
        theme={{
          ...themeConfig.themeToken,
          cssVar: true,
          algorithm: [themeMode === 'dark' ? darkAlgorithm : defaultAlgorithm, compactAlgorithm]
        }}
        warning={{ strict: false }}
        wave={{
          showEffect: showInsetEffect
        }}
        button={{
          autoInsertSpace: false
        }}
        spin={{
          indicator: <BubbleSpinner />
        }}
      >
        {children}
      </ConfigProvider>
    </ThemeContext.Provider>
  )
}

export const useTheme = (): IThemeContextProps => useContext(ThemeContext)
