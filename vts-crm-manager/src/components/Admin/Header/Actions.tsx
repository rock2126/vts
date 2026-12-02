import { GlobalOutlined } from '@ant-design/icons'
import { getAllLocales, useIntl } from '@umijs/max'
import { Button, Dropdown } from 'antd'
import { observer } from 'mobx-react'

import { ILanguage, LanguageMap } from '@/constants/enum'
import { useLang } from '@/context/languageProvider'
import { useStores } from '@/context/mobxProvider'
import { getEnv } from '@/env'

import { AvatarDropdown } from '../RightContent/AvatarDropdown'

function HeaderActions() {
  const { global } = useStores()
  const { lng, setLng } = useLang()
  const intl = useIntl()
  return (
    <div className="crm-header-actions">
      <span className="crm-timezone">{global.timeZone || 'GMT+8'}</span>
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
