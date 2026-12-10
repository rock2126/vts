import { FormattedMessage, useModel } from '@umijs/max'
import { observer } from 'mobx-react'

import ProList from '@/components/Admin/ProList'
import { getWithdrawalAddressList } from '@/services/api/wallet'
import { Popconfirm } from 'antd'
import { forwardRef, useImperativeHandle, useRef } from 'react'
import { IParams } from '../Address'

type IProps = {
  params: IParams
  onSelectItem: (item: Wallet.WithdrawalAddress) => void
  onDeleteItem: (item: Wallet.WithdrawalAddress) => void
}

function WalletBadgeIcon() {
  return (
    <svg
      width="18"
      height="18"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <rect x="3" y="6" width="18" height="13" rx="2.5" />
      <path d="M3 10h18" />
      <path d="M16 14.5h2.5" />
    </svg>
  )
}

function TrashIcon() {
  return (
    <svg
      width="16"
      height="16"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M3 6h18" />
      <path d="M8 6V4a1 1 0 0 1 1-1h6a1 1 0 0 1 1 1v2" />
      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" />
      <path d="M10 11v6" />
      <path d="M14 11v6" />
    </svg>
  )
}

function CryptoAddress({ params, onSelectItem, onDeleteItem }: IProps, ref: any) {
  const { initialState } = useModel('@@initialState')
  const accountList = initialState?.currentUser?.accountList || []
  void accountList

  const onQuery = async () => {
    const data = await getWithdrawalAddressList({
      current: 1,
      size: 1000
    })

    const res = data.data

    const total = res?.total
    const list = res?.records || []
    return { data: list, total, success: true }
  }

  const listRef = useRef<any>()

  useImperativeHandle(ref, () => ({
    onQuery: () => {
      listRef.current?.reload()
    }
  }))

  return (
    <div className="vts-ledger-card">
      <ProList
        rowKey="id"
        actionRef={listRef}
        action={{
          query: () => onQuery()
        }}
        pagination={{
          pageSize: 10
        }}
        params={params}
        className="setting-address-list"
        ghost
        split={false}
        renderItem={(item: Wallet.WithdrawalAddress) => (
          <div className="flex items-center flex-wrap gap-4 justify-between px-6 py-4 transition-colors hover:bg-[#f8fafc] dark:hover:bg-[#222830]">
            <div className="flex items-center gap-3.5 min-w-[200px]">
              <div className="w-10 h-10 rounded-xl bg-[#f3f5f8] dark:bg-[#232a32] border border-[#e6ebf1] dark:border-[#2f3844] text-[#14171a] dark:text-[#f3f4f6] flex items-center justify-center shrink-0">
                <WalletBadgeIcon />
              </div>
              <div className="min-w-0">
                <div className="text-[14px] font-semibold text-[#111827] dark:text-[#f3f4f6] leading-5 truncate">{item.channelName}</div>
                {item.remark && <div className="text-xs text-[#64748b] dark:text-[#94a3b8] mt-0.5 truncate">{item.remark}</div>}
              </div>
            </div>
            <div className="flex-1 flex items-center justify-start md:justify-center min-w-[220px]">
              <div className="inline-flex flex-wrap items-center gap-2 px-3 py-1.5 rounded-lg bg-[#f8fafc] dark:bg-[#161a1e] border border-[#e2e8f0] dark:border-[#2b333d] text-xs">
                {item.symbol && (
                  <span className="inline-flex items-center px-1.5 py-0.5 rounded bg-[#14171a] dark:bg-[#baf640] text-[#baf640] dark:text-[#111618] text-[11px] font-semibold">
                    {item.symbol}
                  </span>
                )}
                <span className="text-[#64748b] dark:text-[#94a3b8]">
                  <FormattedMessage id="mt.dizhi" />
                </span>
                <span className="font-mono font-medium text-[#111827] dark:text-[#e5e7eb] break-all">{item.address}</span>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => onSelectItem(item)}
                className="inline-flex items-center px-3 py-1.5 rounded-lg border border-[#e2e8f0] dark:border-[#2f3844] bg-[#f8fafc] dark:bg-[#232a32] hover:bg-[#14171a] dark:hover:bg-[#baf640] hover:text-[#baf640] dark:hover:text-[#111618] hover:border-[#14171a] dark:hover:border-[#baf640] text-xs font-semibold text-[#111827] dark:text-[#f3f4f6] transition-all cursor-pointer"
              >
                <FormattedMessage id="mt.xiugai" />
              </button>

              <Popconfirm
                title={<FormattedMessage id="mt.tishi" />}
                description={<FormattedMessage id="mt.querenshanchugaidizhima" />}
                onConfirm={() => onDeleteItem(item)}
              >
                <button
                  type="button"
                  className="w-8 h-8 rounded-lg border border-transparent hover:border-[#fecaca] hover:bg-[#fef2f2] text-[#94a3b8] hover:text-[#dc2626] flex items-center justify-center transition-colors cursor-pointer"
                >
                  <TrashIcon />
                </button>
              </Popconfirm>
            </div>
          </div>
        )}
      />
    </div>
  )
}

export default observer(forwardRef(CryptoAddress))
