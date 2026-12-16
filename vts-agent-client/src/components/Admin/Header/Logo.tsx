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
    // <img
    //   src={ENV.logo}
    //   alt="logo"
    //   onClick={() => {
    //     push(WEB_HOME_PAGE)
    //   }}
    //   className="!h-[48px] w-[171px]"
    // />
    <span
      className="!h-[auto] w-[195px] cursor-default"
      onClick={(e) => {
        e.stopPropagation()
        // if (STORAGE_GET_TOKEN()) {
        //   if (!currentUser?.accountList?.length) return
        //   push(WEB_HOME_PAGE)
        // } else {
        //   push('/user/login')
        // }
      }}
    >
      <img className="!h-[55px] w-[195px]" src={theme.isDark ? '/platform/img/pc-logo-dark.png' : '/platform/img/pc-logo.svg'} alt="logo" />
    </span>
  )
}
