import { useModel } from '@umijs/max'

import { push } from '@/utils/navigator'
import { platformAssetUrl } from '@/utils/platformAsset'

export default function Logo() {
  const { sidebarCollapsed } = useModel('global')
  return (
    <span className="crm-brand" onClick={() => push('/')}>
      <img src={platformAssetUrl(sidebarCollapsed ? 'img/logo-small.png' : 'img/pc-logo.svg')} alt="logo" className="crm-logo-light" />
      <img src={platformAssetUrl('img/pc-logo-dark.svg')} alt="logo" className="crm-logo-dark" />
    </span>
  )
}
