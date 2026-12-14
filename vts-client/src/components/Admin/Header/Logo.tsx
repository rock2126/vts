import PlatformLogo from '@/components/Base/PlatformLogo'
import { useTheme } from '@/context/themeProvider'

export default function Logo({
  textColor = '#231916',
  iconColor1 = '#00A29A',
  iconColor2 = '#183EFC'
}: {
  textColor?: string
  iconColor1?: string
  iconColor2?: string
}) {
  const { theme } = useTheme()

  return (
    <span className="cursor-default" onClick={(e) => e.stopPropagation()}>
      <PlatformLogo placement="header" dark={theme.isDark} />
    </span>
  )
}
