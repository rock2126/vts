import { observer } from 'mobx-react'
import { useEffect, useState } from 'react'

import { useTheme } from '@/context/themeProvider'
import { STORAGE_SET_TRADE_THEME } from '@/utils/storage'

function SunIcon() {
  return (
    <svg
      width="20"
      height="20"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <circle cx="12" cy="12" r="4" />
      <path d="M12 2.5v2" />
      <path d="M12 19.5v2" />
      <path d="m4.93 4.93 1.41 1.41" />
      <path d="m17.66 17.66 1.41 1.41" />
      <path d="M2.5 12h2" />
      <path d="M19.5 12h2" />
      <path d="m6.34 17.66-1.41 1.41" />
      <path d="m19.07 4.93-1.41 1.41" />
    </svg>
  )
}

function MoonIcon() {
  return (
    <svg
      width="19"
      height="19"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M20.5 14.5A8.5 8.5 0 1 1 9.5 3.5a7 7 0 0 0 11 11Z" />
    </svg>
  )
}

// 主题切换
function SwitchTheme() {
  const { setMode, theme } = useTheme()
  const { isDark } = theme
  const [loading, setLoading] = useState(true) // 延迟加载，避免主题色切换闪烁

  useEffect(() => {
    const timer = setTimeout(() => {
      setLoading(false)
    }, 500)
    return () => clearTimeout(timer)
  }, [])

  if (loading) return null

  const handleSwitchTheme = () => {
    const themeMode = isDark ? 'light' : 'dark'
    setMode(themeMode)
    // 设置交易页面主题，因为交易页面主题不是全局的，所以需要单独设置
    STORAGE_SET_TRADE_THEME(themeMode)
  }

  return (
    <button
      type="button"
      onClick={handleSwitchTheme}
      aria-label={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
      className="w-9 h-9 rounded-lg border-0 flex items-center justify-center cursor-pointer transition-colors bg-gray-120 hover:bg-[#e8ebef] text-[#111827] dark:bg-gray-700 dark:hover:bg-[#32373d] dark:text-white"
    >
      {isDark ? <MoonIcon /> : <SunIcon />}
    </button>
  )
}

export default observer(SwitchTheme)
