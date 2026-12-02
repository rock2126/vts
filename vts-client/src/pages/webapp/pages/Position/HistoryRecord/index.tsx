import { historyKind } from '@/components/TradeHistory'
import { useTheme } from '@/context/themeProvider'
import Header from '@/pages/webapp/components/Base/Header'
import Tabs from '@/pages/webapp/components/Base/Tabs'
import Basiclayout from '@/pages/webapp/layouts/BasicLayout'
import { push } from '@/utils/navigator'
import { useIntl, useLocation } from '@umijs/max'
import { useState } from 'react'
import MobileHistory from './MobileHistory'
import FundRecord from './comp/FundRecord'

export default function HistoryRecord() {
  const { theme } = useTheme()
  const intl = useIntl()
  const requested = new URLSearchParams(useLocation().search).get('tab')
  const [tab, setTab] = useState(requested === 'FundRecord' ? 'FundRecord' : 'History')
  const items = [
    { key: 'History', title: intl.formatMessage({ id: 'history.title' }) },
    { key: 'FundRecord', title: intl.formatMessage({ id: 'mt.zijinliushui' }) }
  ]
  return (
    <Basiclayout
      fixedHeight
      bgColor="secondary"
      headerColor={theme.colors.backgroundColor.secondary}
      header={
        <div style={{ backgroundColor: theme.colors.backgroundColor.secondary }}>
          <Header title={intl.formatMessage({ id: 'history.title' })} back onBack={() => push('/app/position')} />
          <Tabs stretch items={items} onChange={setTab} activeKey={tab} />
        </div>
      }
    >
      {tab === 'FundRecord' ? <FundRecord /> : <MobileHistory initialKind={historyKind(requested)} />}
    </Basiclayout>
  )
}
