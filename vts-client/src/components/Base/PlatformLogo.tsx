import { PLATFORM_LOGO, PLATFORM_LOGO_DARK } from '@/constants/config'
import { getEnv } from '@/env'

type Props = {
  placement: 'header' | 'auth' | 'welcome'
  dark?: boolean
}

export default function PlatformLogo({ placement, dark }: Props) {
  const { name } = getEnv()
  const isCv = !name || name === 'VTS' || name === 'CV'

  // Match the visible size of the icon in the horizontal logo, including its transparent padding.
  if (isCv) {
    const sizes = {
      header: '!h-[48px] w-[42px]',
      auth: 'h-[68px] w-[60px]',
      welcome: 'h-[54px] w-[48px]'
    }
    return <img src="/platform/img/logo-small.png" alt="CV" className={`object-contain ${sizes[placement]}`} />
  }

  if (placement === 'welcome') {
    return <img src="/platform/img/logo-text.png" alt={name} style={{ width: 192, height: 54, left: -12 }} />
  }

  return (
    <img
      src={dark ? PLATFORM_LOGO_DARK : PLATFORM_LOGO}
      alt={name}
      className={placement === 'header' ? '!h-[48px] w-[171px]' : 'h-[68px] w-[242px]'}
    />
  )
}
