import { useIntl } from '@umijs/max'
import { Button, DatePicker, Popover, Radio, Select } from 'antd'
import dayjs, { Dayjs } from 'dayjs'
import { observer } from 'mobx-react'
import { Fragment, ReactNode, useState } from 'react'
import { useStores } from '@/context/mobxProvider'

export type HistoryKind = 'HistoryPending' | 'HistoryClose' | 'HistoryPosition'
export type HistoryQuery = {
  accountId: string | number
  symbol?: string
  startTime?: string
  endTime?: string
  status?: string
  buySell?: API.TradeBuySell
  inOut?: API.OrderInOut
}
type Filters = { kind: HistoryKind; status?: string; buySell?: API.TradeBuySell; inOut?: API.OrderInOut }
const kinds = { HistoryPending: 'history.orders', HistoryClose: 'mt.chengjiao', HistoryPosition: 'history.positions' }
export function historyKind(tab: string | null): HistoryKind {
  return tab === 'HistoryClose' || tab === 'HistoryPosition' ? tab : 'HistoryPending'
}

export default observer(function TradeHistory({
  initialKind = 'HistoryPending',
  children
}: {
  initialKind?: HistoryKind
  children: (kind: HistoryKind, query: HistoryQuery) => ReactNode
}) {
  const intl = useIntl()
  const label = (id: string) => intl.formatMessage({ id })
  const { trade } = useStores()
  const [filters, setFilters] = useState<Filters>({ kind: initialKind })
  const [draft, setDraft] = useState(filters)
  const [open, setOpen] = useState(false)
  const [symbol, setSymbol] = useState<string>()
  const [period, setPeriod] = useState('quarter')
  const [custom, setCustom] = useState<[Dayjs, Dayjs]>()
  const today = dayjs()
  const range =
    period === 'custom'
      ? custom
      : period === 'all'
      ? undefined
      : [period === 'week' ? today.subtract(6, 'day') : today.subtract(period === 'quarter' ? 3 : 1, 'month'), today]
  const accountId = trade.currentAccountInfo?.id
  const query = {
    accountId,
    symbol,
    startTime: range?.[0].format('YYYY-MM-DD 00:00:00'),
    endTime: range?.[1].format('YYYY-MM-DD 23:59:59'),
    buySell: filters.buySell,
    inOut: filters.inOut,
    status: filters.kind === 'HistoryPending' ? filters.status || 'CANCEL,FAIL,FINISH' : undefined
  }
  const all = { value: '', label: label('common.all') }
  const sideOptions = [all, { value: 'BUY', label: label('mt.mairu') }, { value: 'SELL', label: label('mt.maichu') }]
  const panel = (
    <div className="flex max-w-[85vw] flex-col gap-3">
      <Radio.Group
        optionType="button"
        value={draft.kind}
        options={Object.entries(kinds).map(([value, id]) => ({ value, label: label(id) }))}
        onChange={(e) => setDraft({ kind: e.target.value })}
      />
      {draft.kind === 'HistoryPending' && (
        <>
          <span>{label('common.status')}</span>
          <Radio.Group
            value={draft.status || ''}
            options={[
              all,
              { value: 'FINISH', label: label('mt.yichengjiao') },
              { value: 'CANCEL', label: label('mt.yicexiao') },
              { value: 'FAIL', label: label('mt.shibai') }
            ]}
            onChange={(e) => setDraft({ ...draft, status: e.target.value || undefined })}
          />
        </>
      )}
      <span>{label('mt.fangxiang')}</span>
      {draft.kind === 'HistoryClose' ? (
        <Radio.Group
          value={draft.inOut || ''}
          options={[
            all,
            { value: 'IN', label: label('mt.kaicang') },
            { value: 'OUT', label: label('mt.pingcang') },
            { value: 'IN_OUT', label: label('mt.kaicang') + '/' + label('mt.pingcang') }
          ]}
          onChange={(e) => setDraft({ ...draft, inOut: e.target.value || undefined })}
        />
      ) : (
        <Radio.Group
          value={draft.buySell || ''}
          options={sideOptions}
          onChange={(e) => setDraft({ ...draft, buySell: e.target.value || undefined })}
        />
      )}
      <div className="flex justify-between">
        <Button onClick={() => setDraft({ kind: draft.kind })}>{label('mt.chongzhi')}</Button>
        <Button
          type="primary"
          onClick={() => {
            setFilters(draft)
            setOpen(false)
          }}
        >
          {label('common.confirm')}
        </Button>
      </div>
    </div>
  )
  return (
    <>
      <div className="flex flex-wrap items-center gap-2 px-3 py-2">
        <Select
          aria-label={label('history.period')}
          value={period}
          onChange={setPeriod}
          options={[
            ['week', 'history.week'],
            ['month', 'history.month'],
            ['quarter', 'history.quarter'],
            ['all', 'common.all'],
            ['custom', 'mt.zidingyi']
          ].map(([value, id]) => ({ value, label: label(id) }))}
        />
        <Popover
          content={panel}
          trigger="click"
          placement="bottom"
          open={open}
          onOpenChange={(value) => {
            if (value) setDraft(filters)
            setOpen(value)
          }}
        >
          <Button aria-expanded={open}>{label(kinds[filters.kind])} ▾</Button>
        </Popover>
        <Select
          aria-label={label('mt.symbol')}
          allowClear
          showSearch
          placeholder={label('mt.symbol')}
          value={symbol}
          onChange={setSymbol}
          className="min-w-[90px]"
          options={trade.symbolListAll.map((item) => ({ value: item.symbol, label: item.alias || item.symbol }))}
        />
        {period === 'custom' && (
          <DatePicker.RangePicker
            value={custom}
            onChange={(values) => setCustom(values?.[0] && values[1] ? [values[0], values[1]] : undefined)}
          />
        )}
      </div>
      {accountId && (period !== 'custom' || custom) && (
        <Fragment key={JSON.stringify([filters.kind, query])}>{children(filters.kind, query)}</Fragment>
      )}
    </>
  )
})
