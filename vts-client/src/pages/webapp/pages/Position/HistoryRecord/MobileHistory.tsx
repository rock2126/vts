import TradeHistory, { HistoryKind, HistoryQuery } from '@/components/TradeHistory'
import { useStores } from '@/context/mobxProvider'
import { PullToRefresh } from '@/pages/webapp/components/Base/List/PullToRefresh'
import Empty from '@/pages/webapp/components/Base/List/Empty'
import End from '@/pages/webapp/components/Base/List/End'
import GetMore from '@/pages/webapp/components/Base/List/GetMore'
import { getOrderPage, getTradeRecordsPage, getBgaOrderPage } from '@/services/api/tradeCore/order'
import { useInfiniteScroll } from 'ahooks'
import { Spin } from 'antd'

import BubbleSpinner from '@/components/Base/BubbleSpinner'
import { observer } from 'mobx-react'
import { ComponentType } from 'react'
import HistoryPending from './comp/HistoryPending'
import HistoryClose from './comp/HistoryClose'
import HistoryPosition from './comp/HistoryPosition'

function HistoryList<T extends { id?: number | string }>({
  load,
  Card
}: {
  load: (page: number) => Promise<API.Response<API.PageResult<T>>>
  Card: ComponentType<{ item: T }>
}) {
  const { data, loading, loadingMore, loadMore, reloadAsync, error } = useInfiniteScroll<{ list: T[]; page: number; total: number }>(
    async (previous) => {
      const page = (previous?.page || 0) + 1
      const result = await load(page)
      if (!result.success || !result.data) throw new Error(result.msg || result.message)
      return { list: result.data.records, page, total: Number(result.data.total) }
    }
  )
  return (
    <PullToRefresh
      onRefresh={async () => {
        await reloadAsync()
      }}
    >
      {loading && <Spin indicator={<BubbleSpinner size={22} />} className="block p-4" />}
      {data?.list.map((item) => (
        <Card key={item.id} item={item} />
      ))}
      {error && <div role="alert">{error.message}</div>}
      {!loading && !error && !data?.list.length && <Empty />}
      {loadingMore ? (
        <Spin indicator={<BubbleSpinner size={22} />} className="block p-4" />
      ) : (
        data && data.list.length > 0 && (data.list.length < data.total ? <GetMore onClick={loadMore} /> : <End />)
      )}
    </PullToRefresh>
  )
}

function historyList(kind: HistoryKind, query: HistoryQuery) {
  if (kind === 'HistoryPending')
    return <HistoryList Card={HistoryPending} load={(current) => getOrderPage({ ...query, current, size: 10 })} />
  if (kind === 'HistoryClose')
    return <HistoryList Card={HistoryClose} load={(current) => getTradeRecordsPage({ ...query, current, size: 10 })} />
  return (
    <HistoryList
      Card={HistoryPosition}
      load={(current) => getBgaOrderPage({ ...query, status: 'FINISH', current, size: 10, orderByField: 'finishTime', orderBy: 'DESC' })}
    />
  )
}

export default observer(function MobileHistory({ initialKind }: { initialKind?: HistoryKind }) {
  const { trade } = useStores()
  return (
    <TradeHistory key={trade.currentAccountInfo?.id} initialKind={initialKind}>
      {historyList}
    </TradeHistory>
  )
})
