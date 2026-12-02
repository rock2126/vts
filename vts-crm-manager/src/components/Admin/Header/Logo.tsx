import { useModel } from '@umijs/max'

import { cn } from '@/utils/cn'
import { push } from '@/utils/navigator'
import { platformAssetUrl } from '@/utils/platformAsset'

export default function Logo() {
  const { sidebarCollapsed } = useModel('global')
  return (
    <img
      src={platformAssetUrl(sidebarCollapsed ? 'img/logo-small.png' : 'img/pc-logo.svg')}
      alt="logo"
      onClick={() => push('/')}
      className={cn(sidebarCollapsed ? '!h-[28px] !w-[28px]' : '!h-[32px] !w-auto !max-w-[160px]')}
    />
  )
}
