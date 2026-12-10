import { depositRecordAmount, paymentChannelLabel } from '@/utils/paymentFlow'
import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { observer } from 'mobx-react'

import ProList from '@/components/Admin/ProList'
import { getDepositOrderList } from '@/services/api/wallet'
import { formatNum } from '@/utils'

import { getEnv } from '@/env'
import { getAccountSynopsisByLng } from '@/utils/business'
import { cn } from '@/utils/cn'
import { IParams, statusMapDeposit } from '..'

type IProps = {
  params: IParams
  onSelectItem?: (item: Wallet.depositOrderListItem) => void
}

function DepositBadgeIcon() {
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
      <path d="M12 4v11" />
      <path d="m8 11 4 4 4-4" />
      <path d="M5 19h14" />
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

function RowChevronIcon() {
  return (
    <svg
      width="15"
      height="15"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="m9 6 6 6-6 6" />
    </svg>
  )
}

// 入金记录
function Deposit({ params, onSelectItem }: IProps) {
  const intl = useIntl()
  const { initialState } = useModel('@@initialState')
  const accountList = initialState?.currentUser?.accountList || []

  const onQuery = async (params: IParams) => {
    const data = await getDepositOrderList({
      current: 1,
      size: 9999,
      startTime: params.startTime,
      endTime: params.endTime,
      tradeAccountId: params.tradeAccountId as string
    })

    const res = data.data

    const total = res?.total
    const list = res?.records || []
    return { data: list, total, success: data.success }
  }

  return (
    <div className="record-ledger-card">
      <div className="record-ledger-header hidden md:grid md:grid-cols-[minmax(220px,1.5fr)_164px_minmax(260px,1.7fr)_116px_minmax(150px,1fr)] items-center gap-4 px-6 py-3">
        <div>
          <FormattedMessage id="mt.leixing" /> / <FormattedMessage id="mt.danhao" />
        </div>
        <div>
          <FormattedMessage id="mt.shijian" />
        </div>
        <div>
          <FormattedMessage id="mt.zhifufangshi" /> / <FormattedMessage id="mt.zhanghu" />
        </div>
        <div>
          <FormattedMessage id="common.status" />
        </div>
        <div className="text-right pr-6">
          <FormattedMessage id="mt.jine" />
        </div>
      </div>

      <ProList
        rowKey="orderNo"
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
        renderItem={(item: Wallet.depositOrderListItem) => {
          const synopsis = getAccountSynopsisByLng(accountList.find((v) => v.id === item.tradeAccountId)?.synopsis)
          const statusInfo = statusMapDeposit[item.status ?? 'FAIL']
          const amount = depositRecordAmount(item)
          return (
            <div
              className="group grid grid-cols-1 md:grid-cols-[minmax(220px,1.5fr)_164px_minmax(260px,1.7fr)_116px_minmax(150px,1fr)] items-center gap-y-3 md:gap-4 px-5 md:px-6 py-4 cursor-pointer transition-colors hover:bg-[#f8fafc] dark:hover:bg-[#222830]"
              onClick={() => onSelectItem?.(item)}
            >
              <div className="flex items-center gap-3.5 min-w-0">
                <div className="w-9 h-9 rounded-xl bg-[#f0fdf4] dark:bg-[rgba(34,197,94,0.14)] border border-[#dcfce7] dark:border-[rgba(34,197,94,0.28)] text-[#15803d] dark:text-[#4ade80] flex items-center justify-center shrink-0">
                  <DepositBadgeIcon />
                </div>
                <div className="min-w-0">
                  <div className="text-[14px] font-semibold text-[#111827] dark:text-[#f3f4f6] leading-5">
                    <FormattedMessage id="mt.rujin" />
                  </div>
                  <div className="text-xs text-[#64748b] dark:text-[#94a3b8] truncate mt-0.5 font-mono" title={item.orderNo}>
                    {item.orderNo}
                  </div>
                </div>
              </div>

              <div className="text-[13px] text-[#475569] dark:text-[#94a3b8] tabular-nums">{item.createTime}</div>

              <div className="flex flex-wrap items-center gap-2 min-w-0">
                <div className="text-[13px] font-medium text-[#111827] dark:text-[#e5e7eb] flex items-center gap-2 min-w-0">
                  {item.type === 'bank' ? (
                    <span className="truncate">{item.bank}</span>
                  ) : (
                    <>
                      {item?.channelIcon && (
                        <img src={`${getEnv().imgDomain}${item.channelIcon}`} className="w-5 h-5 rounded-full shrink-0 object-cover" />
                      )}
                      <span className="truncate">{paymentChannelLabel(item, intl.locale) || '[channelRevealName]'}</span>
                    </>
                  )}
                </div>
                <span className="text-[#94a3b8] shrink-0 flex items-center">
                  <ArrowRightIcon />
                </span>
                <div className="flex items-center gap-1.5 min-w-0">
                  {synopsis?.abbr && (
                    <span className="inline-flex h-5 items-center px-1.5 rounded bg-[#14171a] dark:bg-[#2c343e] text-[11px] font-medium text-white shrink-0">
                      {synopsis.abbr}
                    </span>
                  )}
                  <span className="text-[13px] font-medium text-[#374151] dark:text-[#cbd5e1] truncate">{synopsis?.name}</span>
                </div>
              </div>

              <div>
                <span
                  className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-medium leading-4"
                  style={{
                    color: statusInfo?.color || '#475569',
                    backgroundColor: statusInfo?.bg || '#f1f5f9'
                  }}
                >
                  <span
                    className={cn('w-1.5 h-1.5 rounded-full shrink-0', item.status === 'WAIT' && 'animate-pulse')}
                    style={{ backgroundColor: statusInfo?.color || '#94a3b8' }}
                  />
                  {statusInfo?.text || '[status]'}
                </span>
              </div>

              <div className="flex items-center justify-between md:justify-end gap-2">
                <div className="text-right tabular-nums">
                  <span className="text-[15px] font-bold text-[#111827] dark:text-[#f8fafc]">
                    {amount === null ? '—' : formatNum(amount, { precision: 2 })}
                  </span>
                  {item.baseCurrency && (
                    <span className="text-xs font-medium text-[#64748b] dark:text-[#94a3b8] ml-1">{item.baseCurrency}</span>
                  )}
                </div>
                <span className="text-[#cbd5e1] dark:text-[#475569] group-hover:text-[#111827] dark:group-hover:text-[#f8fafc] group-hover:translate-x-0.5 transition-all flex items-center shrink-0">
                  <RowChevronIcon />
                </span>
              </div>
            </div>
          )
        }}
      />
    </div>
  )
}

export default observer(Deposit)
