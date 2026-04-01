import { useIntl } from '@umijs/max'
import { useState } from 'react'

import Tabs from '@/components/Admin/Tabs'
import Balance from '@/components/App/Balance'
import Commissions from '@/components/App/Commissions'
import Level from '@/components/App/Level'
import Rebates from '@/components/App/Rebates'

const Page = () => {
  const intl = useIntl()
  const [activeKey, setActiveKey] = useState<string>('1')

  const mode = [
    {
      key: '1',
      label: <span className="text-lg">{intl.formatMessage({ id: 'a.qianbao' })}</span>
    },
    {
      key: '2',
      label: <span className="text-lg">{intl.formatMessage({ id: 'a.shuju' })}</span>
    },
    {
      key: '3',
      label: <span className="text-lg">{intl.formatMessage({ id: 'a.dengjiyutuiguang' })}</span>
    }
  ]

  return (
    <>
      <Tabs
        tabList={mode}
        activeKey={activeKey}
        tabBarGutter={28}
        tabBarStyle={{ paddingLeft: 0, marginLeft: -10 }}
        style={{ marginBottom: 12 }}
        onChangeTab={(activeKey, activeLabel) => {
          setActiveKey(activeKey)
        }}
      />
      {activeKey === '1' && (
        <div className="px-3">
          <Balance style={{ aspectRatio: 351 / 248, backgroundSize: '100% 100%' }} />
          <div className="h-4 w-full"></div>
          <Rebates noMore />
          <div className="h-20 w-full"></div>
        </div>
      )}
      {activeKey === '2' && (
        <div className="px-3">
          <Commissions />
        </div>
      )}
      {activeKey === '3' && (
        <div className=" mb-20">
          <Level />
        </div>
      )}
    </>
  )
}
export default Page
