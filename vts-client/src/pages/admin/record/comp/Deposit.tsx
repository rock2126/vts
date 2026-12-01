import { depositRecordAmount } from '@/utils/paymentFlow'
import { FormattedMessage, useModel } from '@umijs/max'
import { observer } from 'mobx-react'

import ProList from '@/components/Admin/ProList'
import Iconfont from '@/components/Base/Iconfont'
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

// 入金记录
function Deposit({ params, onSelectItem }: IProps) {
  const { initialState } = useModel('@@initialState')
  const accountList = initialState?.currentUser?.accountList || []

  // const mockList: Wallet.DepositRecord[] = [
  //   {
  //     icon: '',
  //     orderId: '2042197400471',
  //     createTime: '2024-12-04 14:59:59',
  //     amount: 1000,
  //     type: 'crypto',
  //     currency: 'USDT',
  //     chain: 'ERC 20',
  //     status: 'pending',
  //     toAccountId: '1859151139088416770'
  //   },
  //   {
  //     icon: '',
  //     orderId: '2042197400472',
  //     createTime: '2024-12-04 14:59:59',
  //     amount: 1000,
  //     type: 'bank',
  //     currency: 'USD',
  //     bank: 'Bank of America',
  //     status: 'finished',
  //     toAccountId: '1826513486237188098'
  //   }
  // ]

  const onQuery = async (params: IParams) => {
    // if (!params.tradeAccountId) return
    const data = await getDepositOrderList({
      current: 1,
      size: 9999,
      startTime: params.startTime,
      endTime: params.endTime,
      tradeAccountId: params.tradeAccountId as string
    })

    const res = data.data

    let total = res?.total
    let list = res?.records || []
    return { data: list, total, success: data.success }
  }

  const optTypeIcon = (item: Wallet.withdrawalOrderListItem) => {
    const optType = item?.channelNoValue?.split('-')?.[0]

    if (optType === 'bank') {
      return 'yhk'
    } else if (optType === 'wechat') {
      return 'wx'
    } else if (optType === 'alipay') {
      return 'zfb'
    }

    return 'usdt'
  }

  return (
    <ProList
      rowKey="orderNo" // 设置列表唯一key
      action={{
        query: (params) => onQuery(params)
      }}
      pagination={{
        pageSize: 10
        // align: 'end'
      }}
      params={params}
      className="px-4 home-custom-commision-list"
      ghost
      split={false}
      renderItem={(item: Wallet.depositOrderListItem, index) => {
        const synopsis = getAccountSynopsisByLng(accountList.find((v) => v.id === item.tradeAccountId)?.synopsis)
        return (
          <div className="flex flex-col gap-2 mb-5" onClick={() => onSelectItem?.(item)}>
            <div className=" font-medium text-gray-900">{item.createTime} </div>
            <div className="flex items-center flex-wrap gap-y-4 justify-between border border-gray-150 py-5 px-4 rounded-lg">
              <div className="flex flew-row items-center gap-4 text-start min-w-[180px]">
                <div className=" bg-gray-50 w-10 h-10 rounded-full border-gray-100 flex items-center justify-center">
                  <Iconfont name="rujin" color="gray" width={18} height={18} />
                </div>
                <div>
                  <div className="text-primary font-bold">
                    <FormattedMessage id="mt.rujin" />
                  </div>
                  <div className="text-weak text-xs">
                    <FormattedMessage id="mt.danhao" />:{item.orderNo}
                  </div>
                </div>
              </div>
              <div className=" flex flex-row gap-2 md:gap-3 items-center justify-start min-w-[300px]">
                <div className=" text-sm font-medium flex flex-row items-center gap-1">
                  {item.type === 'bank' ? (
                    <span>{item.bank}</span>
                  ) : (
                    <>
                      {item?.channelIcon && <img src={`${getEnv().imgDomain}${item.channelIcon}`} className="w-6 h-6 rounded-full" />}
                      <span> {item.channelRevealName || '[channelRevealName]'}</span>
                    </>
                  )}
                </div>
                <div>
                  <Iconfont name="zhixiang" width={14} color="black" height={14} />
                </div>
                <div className="flex text-sm font-bold flex-row items-center gap-1  overflow-hidden  ">
                  <div className="ml-[6px] flex h-5 min-w-[42px] items-center px-1 justify-center rounded bg-black text-xs font-normal text-white ">
                    {synopsis?.abbr}
                  </div>
                  <span className=" text-nowrap text-ellipsis overflow-hidden">{synopsis?.name}</span>
                </div>
              </div>
              {/* <div className="text-start min-w-[100px]">{item.status || '[status]'}</div> */}

              <div
                className="text-sm flex items-center w-[80px] justify-center"
                style={{ color: statusMapDeposit[item.status ?? 'FAIL']?.color }}
              >
                <span
                  className={cn('w-[6px] h-[6px] rounded-full mr-1 mt-[1px]', item.status === 'WAIT' && 'animate-pulse')}
                  style={{ backgroundColor: statusMapDeposit[item.status ?? 'FAIL']?.color || '#9C9C9C' }}
                >
                  {/* 占位 */}
                </span>
                {statusMapDeposit[item.status ?? 'FAIL']?.text || '[status]'}
              </div>
              <div className="text-end min-w-[180px] text-base  md:text-xl font-bold">
                {depositRecordAmount(item) === null ? '—' : formatNum(depositRecordAmount(item), { precision: 2 })} {item.baseCurrency}
              </div>
            </div>
          </div>
        )
      }}
    />
  )
}

export default observer(Deposit)
