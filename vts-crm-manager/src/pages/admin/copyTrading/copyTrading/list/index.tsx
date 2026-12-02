import { FormattedMessage } from '@umijs/max'
import { Segmented } from 'antd'
import { useState } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import Hidden from '@/components/Base/Hidden'

import CurrentCopyTrading from '../../comp/CurrentCopyTrading'
import HistoryCopyTrading from '../../comp/HistoryCopyTrading'
import currentCopyTrading from './currentCopyTrading'
import historyCopyTrading from './historyCopyTrading'

export default function CopyTrading() {
  const [tabKey, setTabKey] = useState('CURRENT')
  const tabs = [
    { label: <FormattedMessage id="mt.dangqiangendan" />, value: 'CURRENT' },
    { label: <FormattedMessage id="mt.lishigendan" />, value: 'HISTORY' }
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
        <CurrentCopyTrading {...currentCopyTrading()} tableExtraRender={renderStatusTabs} />
      </Hidden>
      <Hidden show={tabKey === 'HISTORY'}>
        <HistoryCopyTrading {...historyCopyTrading()} tableExtraRender={renderStatusTabs} />
      </Hidden>
    </PageContainer>
  )
}
