import { GlobalOutlined } from '@ant-design/icons'
import { getAllLocales, useIntl } from '@umijs/max'
import { Button, Dropdown, Tooltip } from 'antd'
import { observer } from 'mobx-react'

import { ILanguage, LanguageMap } from '@/constants/enum'
import { useLang } from '@/context/languageProvider'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { getEnv } from '@/env'

import { AvatarDropdown } from '../RightContent/AvatarDropdown'

function SunIcon() {
  return (
    <svg
      width="18"
      height="18"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <circle cx="12" cy="12" r="4.6" />
      <path d="M12 1.8v2.4M12 19.8v2.4M4.79 4.79l1.7 1.7M17.51 17.51l1.7 1.7M1.8 12h2.4M19.8 12h2.4M4.79 19.21l1.7-1.7M17.51 6.49l1.7-1.7" />
    </svg>
  )
}

function MoonIcon() {
  return (
    <svg
      width="18"
      height="18"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <path d="M21 12.79A9 9 0 1 1 11.21 3a7 7 0 0 0 9.79 9.79Z" />
    </svg>
  )
}

function HeaderActions() {
  const { global } = useStores()
  const { lng, setLng } = useLang()
  const { theme, setTheme } = useTheme()
  const intl = useIntl()
  const isDark = theme === 'dark'
  const zh = intl.locale.startsWith('zh')
  const themeTooltip = isDark ? (zh ? '切换浅色模式' : 'Switch to light mode') : zh ? '切换深色模式' : 'Switch to dark mode'

  return (
    <div className="crm-header-actions">
      <span className="crm-timezone">{global.timeZone || 'GMT+8'}</span>
      <Tooltip title={themeTooltip} placement="bottom">
        <Button
          type="text"
          shape="circle"
          className="crm-header-icon-btn crm-theme-toggle"
          icon={isDark ? <SunIcon /> : <MoonIcon />}
          aria-label={themeTooltip}
          onClick={() => setTheme(isDark ? 'light' : 'dark')}
        />
      </Tooltip>
      {!getEnv().HIDE_SWITCH_LANGUAGE && (
        <Dropdown
          menu={{
            selectedKeys: [lng],
            items: getAllLocales().map((key) => ({ key, label: LanguageMap[key]?.label || key })),
            onClick: ({ key }) => setLng(key as ILanguage)
          }}
        >
          <Button
            type="text"
            shape="circle"
            className="crm-header-icon-btn"
            icon={<GlobalOutlined aria-hidden />}
            aria-label={intl.formatMessage({ id: 'menu.workspace.language' })}
          />
        </Dropdown>
      )}
      <AvatarDropdown menu />
    </div>
  )
}

export default observer(HeaderActions)
