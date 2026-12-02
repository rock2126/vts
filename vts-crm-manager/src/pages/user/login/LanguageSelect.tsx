import { DownOutlined, GlobalOutlined } from '@ant-design/icons'
import { getAllLocales, useIntl } from '@umijs/max'
import { Dropdown } from 'antd'

import { ILanguage, LanguageMap } from '@/constants/enum'
import { useLang } from '@/context/languageProvider'
import { getEnv } from '@/env'

import styles from './login.module.less'

export default function LanguageSelect() {
  const { lng, setLng } = useLang()
  const intl = useIntl()
  if (getEnv().HIDE_SWITCH_LANGUAGE) return null

  return (
    <Dropdown
      trigger={['click']}
      placement="bottomRight"
      menu={{
        selectedKeys: [lng],
        items: getAllLocales().map((locale) => ({ key: locale, label: LanguageMap[locale]?.label || locale })),
        onClick: ({ key }) => setLng(key as ILanguage)
      }}
    >
      <button type="button" className={styles.languageSelect} aria-label={intl.formatMessage({ id: 'mt.login.language' })}>
        <GlobalOutlined />
        <span>{LanguageMap[lng]?.label || lng}</span>
        <DownOutlined />
      </button>
    </Dropdown>
  )
}
