import { PLATFORM_LOGO, PLATFORM_LOGO_DARK } from '@/constants/config'
import { getEnv } from '@/env'

type Props = {
  placement: 'header' | 'auth' | 'welcome'
  dark?: boolean
}

export default function PlatformLogo({ placement, dark }: Props) {
  const { name } = getEnv()
  const brandName = name && name !== 'VTS' ? name : 'BayGold'

  if (placement === 'welcome') {
    return <img src="/platform/img/logo-text.png" alt={brandName} style={{ width: 192, height: 54, left: -12 }} />
  }

  return (
    <img
      src={dark ? PLATFORM_LOGO_DARK : PLATFORM_LOGO}
      alt={brandName}
      className={placement === 'header' ? '!h-[48px] w-[171px]' : 'h-[68px] w-[242px]'}
    />
  )
}
