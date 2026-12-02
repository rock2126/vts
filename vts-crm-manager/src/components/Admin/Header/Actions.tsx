import { observer } from 'mobx-react'

import SwitchLanguage from '@/components/SwitchLanguage'
import { useStores } from '@/context/mobxProvider'

import { AvatarDropdown } from '../RightContent/AvatarDropdown'

function HeaderActions() {
  const { global } = useStores()
  return (
    <div className="crm-header-actions">
      <span className="crm-timezone">{global.timeZone || 'GMT+8'}</span>
      <SwitchLanguage isAdmin />
      <AvatarDropdown menu />
    </div>
  )
}

export default observer(HeaderActions)
