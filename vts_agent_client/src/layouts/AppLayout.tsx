import { observer } from 'mobx-react'

import { useEnv } from '@/context/envProvider'
import WebAppLayout from '@/pages/webapp/layouts/WebAppLayout'
import AdminBasicLayout from './AdminBasicLayout'
/**
 * webapp页面的布局-布局总入口
 * @returns
 */
function AppLayout() {
  const { isMobileOrIpad } = useEnv()

  return <div className="bg-primary h-full">{isMobileOrIpad ? <WebAppLayout /> : <AdminBasicLayout />}</div>
}
export default observer(AppLayout)
