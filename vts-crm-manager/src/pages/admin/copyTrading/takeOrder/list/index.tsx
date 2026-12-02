import { FormattedMessage } from '@umijs/max'
import { Segmented } from 'antd'
import { useState } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import Hidden from '@/components/Base/Hidden'

import CurrentTakeOrder from '../../comp/CurrentTakeOrder'
import HistoryTakeOrder from '../../comp/HistoryTakeOrder'
import currentTakeOrder from './currentTakeOrder'
import historyTakeOrder from './historyTakeOrder'

export default function TakeOrder() {
  const [tabKey, setTabKey] = useState('CURRENT')
  const tabs = [
    { label: <FormattedMessage id="mt.dangqiandaidan" />, value: 'CURRENT' },
    { label: <FormattedMessage id="mt.lishidaidan" />, value: 'HISTORY' }
  ]
  const renderStatusTabs = () => (
    <div className="copy-trading-status-tabs py-3">
      <Segmented
        block
        value={tabKey}
        options={tabs}
        onChange={(value) => setTabKey(String(value))}
        style={{ width: 240, maxWidth: '100%' }}
      />
    </div>
  )

  return (
    <PageContainer pageBgColorMode="gray">
      <Hidden show={tabKey === 'CURRENT'}>
        <CurrentTakeOrder {...currentTakeOrder()} tableExtraRender={renderStatusTabs} />
      </Hidden>
      <Hidden show={tabKey === 'HISTORY'}>
        <HistoryTakeOrder {...historyTakeOrder()} tableExtraRender={renderStatusTabs} />
      </Hidden>
    </PageContainer>
  )
}
