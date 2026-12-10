import { observer } from 'mobx-react'

import { useTheme } from '@/context/themeProvider'
import { cn } from '@/utils/cn'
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
function SwitchTheme({ isTrade = false }: { isTrade?: boolean }) {
  const { setMode, theme } = useTheme()
  const { isDark } = theme

  const handleSwitchTheme = () => {
    const themeMode = isDark ? 'light' : 'dark'
    setMode(themeMode)
    STORAGE_SET_TRADE_THEME(themeMode)
  }

  return (
    <button
      type="button"
      onClick={handleSwitchTheme}
      aria-label={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
      className={cn(
        'w-9 h-9 rounded-lg border-0 flex items-center justify-center cursor-pointer transition-colors text-[#111827] dark:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-[#baf640]/70',
        isTrade
          ? 'bg-gray-120 hover:bg-[#e8ebef] dark:bg-gray-700 dark:hover:bg-[#32373d]'
          : 'bg-transparent hover:bg-[#f3f4f6] dark:hover:bg-[#222830]'
      )}
    >
      {isDark ? <MoonIcon /> : <SunIcon />}
    </button>
  )
}

export default observer(SwitchTheme)
