import PlatformLogo from '@/components/Base/PlatformLogo'
import { useTheme } from '@/context/themeProvider'

export default function Logo({
  textColor = '#231916',
  iconColor1 = '#B8860B',
  iconColor2 = '#D4AF37'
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
