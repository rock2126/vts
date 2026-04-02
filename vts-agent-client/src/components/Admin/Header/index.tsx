import { cn } from '@/utils/cn'

import { HeaderRightContent } from '../HeaderRightContent'
import Logo from './Logo'
import { HeaderTheme } from './types'

export default function Header({ classes, theme = 'black' }: { classes?: string; theme?: HeaderTheme }) {
  return (
    <div className={cn('flex items-center justify-between px-4 fixed top-0 left-0 w-full z-30 bg-primary h-[99px]', classes)}>
      <Logo textColor="white" iconColor1="white" iconColor2="white" />
      <HeaderRightContent key="content" isAdmin theme={theme} />
    </div>
  )
}
