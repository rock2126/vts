import { FormattedMessage, useModel } from '@umijs/max'
import { observer } from 'mobx-react'

import ProList from '@/components/Admin/ProList'
import { getMoneyRecordsPageList } from '@/services/api/tradeCore/account'
import { formatNum } from '@/utils'

import { getAccountSynopsisByLng } from '@/utils/business'
import { IParams } from '..'

type IProps = {
  params: IParams
}

function TransferBadgeIcon() {
  return (
    <svg
      width="17"
      height="17"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M7 16 3 12l4-4" />
      <path d="M21 12H3" />
      <path d="m17 8 4 4-4 4" />
    </svg>
  )
}

function ArrowRightIcon() {
  return (
    <svg
      width="14"
      height="14"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.9"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M5 12h14" />
      <path d="m13 6 6 6-6 6" />
    </svg>
  )
}

// 划转记录
function Transfer({ params }: IProps) {
  const { initialState } = useModel('@@initialState')
  const accountList = initialState?.currentUser?.accountList || []

  const getTag = (accountId: any) => {
    const synopsis = getAccountSynopsisByLng(accountList.find((item) => item.id === accountId)?.synopsis)

    return synopsis?.abbr
  }

  const onQuery = async (params: IParams) => {
    const { tradeAccountId, firstTradeAccount, ...rest } = params || {}
    const accountId = tradeAccountId || firstTradeAccount
    if (!accountId) return
    const data = await getMoneyRecordsPageList({ current: 1, size: 10, type: 'TRANSFER', accountId, ...rest })

    const res = data.data
    const total = res?.total
    const list = (res?.records || []).filter((item) => item.remark)
    return { data: list, total, success: true }
  }

  return (
    <div className="record-ledger-card">
      <div className="record-ledger-header hidden md:grid md:grid-cols-[minmax(160px,0.9fr)_168px_minmax(320px,2fr)_minmax(150px,1fr)] items-center gap-4 px-6 py-3">
        <div>
          <FormattedMessage id="mt.leixing" />
        </div>
        <div>
          <FormattedMessage id="mt.shijian" />
        </div>
        <div>
          <FormattedMessage id="mt.zhanghu" />
        </div>
        <div className="text-right">
          <FormattedMessage id="mt.jine" />
        </div>
      </div>

      <ProList
        rowKey="id"
        action={{
          query: (params) => onQuery(params)
        }}
        pagination={{
          pageSize: 10
        }}
        params={params}
        className="home-custom-commision-list"
        ghost
        split={false}
        renderItem={(item: Account.MoneyRecordsPageListItem) => {
          const from = item.remark?.fromAccountId
          const to = item.remark?.toAccountId
          return (
            <div
              className="grid grid-cols-1 md:grid-cols-[minmax(160px,0.9fr)_168px_minmax(320px,2fr)_minmax(150px,1fr)] items-center gap-y-3 md:gap-4 px-5 md:px-6 py-4 transition-colors hover:bg-[#f8fafc] dark:hover:bg-[#222830]"
              key={item.id}
            >
              <div className="flex items-center gap-3.5 min-w-0">
                <div className="w-9 h-9 rounded-xl bg-[#f3f4f6] dark:bg-[#232a32] border border-[#e5e7eb] dark:border-[#2f3844] text-[#111827] dark:text-[#e5e7eb] flex items-center justify-center shrink-0">
                  <TransferBadgeIcon />
                </div>
                <div className="text-[14px] font-semibold text-[#111827] dark:text-[#f3f4f6] leading-5">
                  <FormattedMessage id="mt.huazhuan" />
                </div>
              </div>

              <div className="text-[13px] text-[#475569] dark:text-[#94a3b8] tabular-nums">{item.createTime}</div>

              <div className="flex flex-wrap items-center gap-2 min-w-0">
                <div className="flex items-center gap-1.5 min-w-0">
                  {getTag(from) && (
                    <span className="inline-flex h-5 items-center px-1.5 rounded bg-[#14171a] dark:bg-[#2c343e] text-[11px] font-medium text-white shrink-0">
                      {getTag(from)}
                    </span>
                  )}
                  <span className="text-[13px] font-medium text-[#111827] dark:text-[#e5e7eb] font-mono truncate">{from}</span>
                </div>
                <span className="text-[#94a3b8] shrink-0 flex items-center">
                  <ArrowRightIcon />
                </span>
                <div className="flex items-center gap-1.5 min-w-0">
                  {getTag(to) && (
                    <span className="inline-flex h-5 items-center px-1.5 rounded bg-[#14171a] dark:bg-[#2c343e] text-[11px] font-medium text-white shrink-0">
                      {getTag(to)}
                    </span>
                  )}
                  <span className="text-[13px] font-medium text-[#111827] dark:text-[#e5e7eb] font-mono truncate">{to}</span>
                </div>
              </div>

              <div className="text-left md:text-right tabular-nums">
                <span className="text-[15px] font-bold text-[#111827] dark:text-[#f8fafc]">{formatNum(item.money)}</span>
                <span className="text-xs font-medium text-[#64748b] dark:text-[#94a3b8] ml-1">USD</span>
              </div>
            </div>
          )
        }}
      />
    </div>
  )
}

export default observer(Transfer)
