import { depositRecordAmount } from '@/utils/paymentFlow'
import Iconfont from '@/components/Base/Iconfont'
import { stores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { getEnv } from '@/env'
import { statusMapDeposit } from '@/pages/admin/record'
import DateRangePickerSheetModal from '@/pages/webapp/components/Base/DatePickerSheetModal/DateRangePickerSheetModal'
import Empty from '@/pages/webapp/components/Base/List/Empty'
import End from '@/pages/webapp/components/Base/List/End'
import GetMore from '@/pages/webapp/components/Base/List/GetMore'
import { ModalRef } from '@/pages/webapp/components/Base/SheetModal'
import { Text } from '@/pages/webapp/components/Base/Text'
import { View } from '@/pages/webapp/components/Base/View'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { getDepositOrderList } from '@/services/api/wallet'
import { formatNum } from '@/utils'
import { getAccountSynopsisByLng } from '@/utils/business'
import { FormattedMessage, useModel } from '@umijs/max'
import { PullToRefresh } from 'antd-mobile'
import dayjs from 'dayjs'
import { observer } from 'mobx-react'
import VirtualList from 'rc-virtual-list'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import DepositDetailModal from './DepositDetailModal'

/**
 * 资金流水
 */
function DepositList({ onUpload }: { onUpload: (item: Wallet.depositOrderListItem) => void }) {
  const i18n = useI18n()
  const { cn } = useTheme()

  const [data, setData] = useState<Wallet.depositOrderListItem[]>([])
  const [current, setCurrent] = useState(1)
  const [size, setSize] = useState(10)
  const [total, setTotal] = useState(0)
  const [startTime, setStartTime] = useState<string | undefined>(undefined)
  const [endTime, setEndTime] = useState<string | undefined>(undefined)

  const initData = (isRefresh = false) => {
    getDepositOrderList({
      current: current,
      size: size,
      tradeAccountId: stores.trade.currentAccountInfo?.id,
      startTime,
      endTime
    }).then((res) => {
      if (res.success && res?.data && res?.data?.records) {
        const list = res.data?.records || []
        const listData = isRefresh ? list : data.concat(list)
        setData(listData)
        setTotal(Number(res.data.total))
      }
    })
  }

  // 加载更多
  const onEndReached = useCallback(() => {
    if (data.length < total) {
      setCurrent(current + 1)
    }
  }, [data.length, total])

  const onRefresh = async () => {
    setData([])
    setTotal(0)
    setCurrent(1)
    initData(true)
  }

  useEffect(() => {
    onRefresh()
  }, [startTime, endTime])

  useEffect(() => {
    initData()
  }, [current])

  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const accountList = (currentUser?.accountList || []).filter((v) => !v.isSimulate) // 真实账号

  const { theme } = useTheme()

  const renderItem = ({ item }: { item: Wallet.depositOrderListItem }) => {
    const synopsis = getAccountSynopsisByLng(accountList.find((v) => v.id === item.tradeAccountId)?.synopsis)

    return (
      <div className="flex flex-col gap-[6px] mb-5" onClick={() => onSelectItem(item)}>
        <div className=" text-xs font-medium text-gray-900 flex flex-row items-center gap-1">
          <Iconfont name="shijian" size={14} color={theme.colors.textColor.primary} />
          <span className="text-gray-900">{item.createTime}</span>
        </div>
        <div className="flex items-center bg-white flex-wrap gap-y-4 justify-betwee p-3 rounded-lg">
          <div className="flex flex-row-reverse justify-between w-full">
            <div className="text-end min-w-[120px] text-base  md:text-xl font-pf-bold flex-1">
              {depositRecordAmount(item) === null ? '—' : formatNum(depositRecordAmount(item), { precision: 2 })} {item.baseCurrency}
            </div>
            <div className="flex flew-row items-center gap-3 text-start min-w-[180px] flex-shrink-0">
              <div className=" bg-gray-50 w-10 h-10 rounded-full bg-secondary border border-gray-130 flex items-center justify-center">
                <Iconfont name="rujin" color="gray" width={18} height={18} />
              </div>
              <div className="w-[100px] overflow-visible text-nowrap">
                {/* <div className="text-primary font-bold">
                  <FormattedMessage id="mt.rujin" />
                </div> */}
                <div className="text-primary font-bold flex items-center">
                  <FormattedMessage id="mt.rujin" />
                  <span className=" text-xs font-normal" style={{ color: statusMapDeposit[item.status ?? 'FAIL']?.color }}>
                    &nbsp;·&nbsp;{statusMapDeposit[item.status ?? 'FAIL']?.text || '[status]'}
                  </span>
                </div>
                <div className="text-weak text-xs overflow-visible whitespace-nowrap text-nowrap">
                  <FormattedMessage id="mt.danhao" />:{item.orderNo}
                </div>
              </div>
            </div>
          </div>
          <div className="flex flex-row justify-between w-full">
            <div className=" flex flex-row gap-2.5 items-center justify-center pl-[2px] ">
              <div className="text-end text-sm font-medium flex-1 flex flex-row items-center justify-start flex-shrink gap-1">
                <div>
                  {item.type === 'bank' ? (
                    <span>{item.bank}</span>
                  ) : (
                    <div className="flex flex-row items-center gap-1">
                      <img src={`${getEnv().imgDomain}${item.channelIcon}`} className="w-[22px] h-[22px] rounded-full" />
                      <span> {item.channelRevealName || '[channelRevealName]'}</span>
                    </div>
                  )}
                </div>
              </div>

              <Iconfont name="go" width={16} color="black" height={16} />

              <div className="flex text-sm flex-row items-center gap-1 overflow-hidden  ">
                <div className="flex h-4 min-w-[34px] items-center px-1 justify-center rounded bg-black text-xs font-normal text-white ">
                  {synopsis?.abbr}
                </div>
                <span className=" text-nowrap text-ellipsis overflow-hidden">
                  {/* {accountList.find((v) => v.id === item.tradeAccountId)?.synopsis?.name} */}
                  &nbsp;#{accountList.find((v) => v.id === item.tradeAccountId)?.id}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    )
  }

  const onSelectItem = (item: Wallet.depositOrderListItem) => {
    setItem(item)
    depositDetailModalRef.current?.show()
  }

  const datas = useMemo(() => {
    return data.map((item, index) => ({ item, index }))
  }, [data])

  const dateRangePickerRef = useRef<ModalRef>(null)
  const onDateRangeConfirm = (startDate: Date, endDate: Date) => {
    setStartTime(dayjs(startDate).format('YYYY-MM-DD 00:00:00'))
    setEndTime(dayjs(endDate).format('YYYY-MM-DD 23:59:59'))
  }

  const [item, setItem] = useState<Wallet.depositOrderListItem | undefined>(undefined)
  const depositDetailModalRef = useRef<ModalRef>(null)

  return (
    <PullToRefresh onRefresh={onRefresh}>
      <View bgColor="secondary" className={cn('flex-1 min-h-[90vh]')}>
        <View className={cn('flex flex-row justify-between items-center pt-[14px] px-[14px] pb-2 border-b border-gray-70')}>
          <View
            onPress={() => {
              if (startTime && endTime) {
                // 清空日期
                setStartTime(undefined)
                setEndTime(undefined)
              } else {
                dateRangePickerRef.current?.show()
              }
            }}
          >
            {startTime && endTime ? (
              <div
                className="flex flex-row items-center gap-[5px]"
                // onClick={() => {
                // }}
              >
                <Iconfont name="riqi" size={28} />
                <Text size="sm" color="primary">
                  {startTime ? dayjs(startTime).format('YYYY.MM.DD') : i18n.t('pages.position.Start Date')}
                </Text>
                -
                <Text size="sm" color="primary">
                  {endTime ? dayjs(endTime).format('YYYY.MM.DD') : i18n.t('pages.position.End Date')}
                </Text>
                <Iconfont name="down" size={28} />
              </div>
            ) : (
              <div className="flex flex-row items-center gap-[5px]">
                <Iconfont name="riqi" size={28} />
                <Text size="sm" color="primary">
                  {i18n.t('mt.xuanzeshijianfanwei')}
                </Text>
                <Iconfont name="down" size={28} />
              </div>
            )}
          </View>
        </View>
        <div className="px-[14px] pt-5">
          {datas.length > 0 ? (
            <View className={cn('pt-2')}>
              <VirtualList
                itemKey="index"
                data={datas}
                extraRender={() => <View>{data.length < total ? <GetMore onClick={onEndReached} /> : <End />}</View>}
              >
                {renderItem}
              </VirtualList>
            </View>
          ) : (
            <View className={cn('flex flex-col items-center justify-center h-80')}>
              <Empty />
            </View>
          )}
        </div>
        <DateRangePickerSheetModal ref={dateRangePickerRef} onConfirm={onDateRangeConfirm} />
        <DepositDetailModal ref={depositDetailModalRef} item={item} onUpload={onUpload} />
      </View>
    </PullToRefresh>
  )
}

export default observer(DepositList)
