import Iconfont from '@/components/Base/Iconfont'
import { getEnum } from '@/constants/enum'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import Empty from '@/pages/webapp/components/Base/List/Empty'
import End from '@/pages/webapp/components/Base/List/End'
import GetMore from '@/pages/webapp/components/Base/List/GetMore'
import { IlistItemProps } from '@/pages/webapp/components/Base/List/ListItem'
import { ModalRef } from '@/pages/webapp/components/Base/SheetModal'
import { Text } from '@/pages/webapp/components/Base/Text'
import { View } from '@/pages/webapp/components/Base/View'
import FilterModal, { FilterModalRef } from '@/pages/webapp/components/settings/FilterModal'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { colorWhite } from '@/theme/theme.config'
import { push } from '@/utils/navigator'
import { FormattedMessage } from '@umijs/max'
import { PullToRefresh } from 'antd-mobile'
import { observer } from 'mobx-react'
import VirtualList from 'rc-virtual-list'
import { useMemo, useRef, useState } from 'react'

const Dot = observer(() => {
  const { search } = useStores()
  const searchParams = search.searchParams
  const show = useMemo(() => {
    return Object.entries(searchParams).some(([key, value]) => !!value)
  }, [searchParams])

  return <>{show && <div className="absolute top-0 right-0 w-2 h-2 rounded-full bg-red"></div>}</>
})

/**
 * 资金流水
 */
function RebatesRecords({
  onEndReached,
  onRefresh,
  total,
  data
}: {
  onEndReached: () => void
  onRefresh: () => Promise<any>
  total: number
  data: Agent.WithdrawalRecordPageListItem[]
}) {
  const i18n = useI18n()
  const { cn } = useTheme()

  const renderItem = ({ item }: { item: Agent.WithdrawalRecordPageListItem }) => {
    return (
      <View borderColor="weak" className={cn('flex flex-col justify-start mb-2 ')}>
        <View className={cn('flex flex-row ')} borderColor="weak">
          <View className={cn('flex flex-col items-center gap-0.5 ')}>
            <Iconfont name="fangdian" size={20} />
            <View className={cn('flex flex-col gap-1')}>
              <View style={{ width: 0.5, height: 2, borderRadius: 2, backgroundColor: 'black', marginRight: 2, marginTop: 4 }} />
              <View style={{ width: 0.5, height: 2, borderRadius: 2, backgroundColor: 'black', marginRight: 2 }} />
              <View style={{ width: 0.5, height: 2, borderRadius: 2, backgroundColor: 'black', marginRight: 2 }} />
              <View style={{ width: 0.5, height: 2, borderRadius: 2, backgroundColor: 'black', marginRight: 2 }} />
              <View style={{ width: 0.5, height: 2, borderRadius: 2, backgroundColor: 'black', marginRight: 2 }} />
              <View style={{ width: 0.5, height: 2, borderRadius: 2, backgroundColor: 'black', marginRight: 2 }} />
              <View style={{ width: 0.5, height: 2, borderRadius: 2, backgroundColor: 'black', marginRight: 2 }} />
              {/* <View style={{ width: 0.5, height: 2, borderRadius: 2, backgroundColor: 'black', marginRight: 2 }} /> */}
            </View>
          </View>
          <View className={cn('flex flex-1 flex-col gap-[6px]')}>
            <Text color="weak" size="xs" weight="medium" className="leading-5">
              {i18n.t('a.shijian')}: {item.withdrawalTime}
            </Text>
            <View>
              <View className={cn('flex flex-row justify-between items-center ')}>
                <Text size="base" weight="medium">
                  {getEnum().Enum.TransactionType[item?.transactionType || '']?.text}·{item?.tradeAccountId}
                </Text>
                <Text
                  size="lg"
                  font="dingpro-medium"
                  weight="medium"
                  color={item?.amount && Number(item.amount) > 0 ? 'green' : item?.amount && Number(item.amount) < 0 ? 'red' : 'primary'}
                >
                  {item.amount && Number(item.amount) > 0 ? `+ ${item.amount}` : 0}
                </Text>
              </View>
              <View className={cn('flex flex-row justify-between items-start mt-1')}>
                <Text size="sm" color={item?.status && item.status === 'SUCCESS' ? 'green' : item?.status === 'WAIT' ? 'yellow' : 'red'}>
                  {getEnum().Enum.WithdrawalStatus?.[item?.status || '']?.text}
                </Text>

                <Text color="weak" size="sm">
                  {i18n.t('a.jine')}
                </Text>
              </View>
            </View>
          </View>
        </View>
      </View>
    )
  }

  // 过滤类型
  const filterModalRef2 = useRef<FilterModalRef>(null)
  const [filterType, setFilterType] = useState<API.MoneyType | '' | undefined>('') // 当前筛选项
  const typeActive = (title: string) => title === filterType
  const typeClick = (title: string) => {
    title === filterType ? setFilterType('') : setFilterType(title as API.MoneyType)
    filterModalRef2.current?.close()
  }
  const typeFilters = useMemo(() => {
    // 可选项列表
    const uniqueTypes = new Set(data.map((item) => item.type))
    return Array.from(uniqueTypes).map((i) => {
      const title = i || ''
      return {
        title: i,
        onPress: () => typeClick(title),
        active: typeActive(title)
      } as IlistItemProps
    })
  }, [data, filterType])

  const datas = useMemo(() => {
    return data
      .filter((item) => {
        const typeMatch = filterType ? item.type === filterType : true
        return typeMatch
      })
      .map((item, index) => ({ item, index }))
  }, [data, filterType])

  const dateRangePickerRef = useRef<ModalRef>(null)

  return (
    <div
      className="md:rounded-[28px] rounded-[16px] mt-4"
      style={{
        height: '100%',
        flex: 1,
        backgroundColor: colorWhite,
        // aspectRatio: 505 / 270,
        padding: 14,
        display: 'flex',
        flexDirection: 'column',
        marginBottom: 80
      }}
    >
      <div className="flex flex-row justify-between">
        <span className="text-lg font-medium">
          <FormattedMessage id="a.qianbaoliushui" />
        </span>

        <div
          className="flex flex-row items-center text-sm"
          onClick={() => {
            push('/search/withdrawal?redirect=/withdrawal')
          }}
        >
          <div className=" relative">
            <Dot />
            <Iconfont name="a-bianzu3" size={20} />
          </div>
          <FormattedMessage id="a.shaixuantiaojian" />
        </div>
      </div>

      <div className={cn('w-full flex-1 overflow-y-auto mt-4')}>
        <PullToRefresh onRefresh={onRefresh}>
          <div className={cn('flex-1 rounded-2xl')}>
            {datas.length > 0 ? (
              <View className={cn('pt-2 ')}>
                <VirtualList
                  itemKey="index"
                  data={datas}
                  extraRender={() => <View>{data.length < total ? <GetMore onClick={onEndReached} /> : <End />}</View>}
                >
                  {renderItem}
                </VirtualList>
              </View>
            ) : (
              <View className={cn('flex flex-col items-center justify-center h-60')}>
                <Empty />
              </View>
            )}
            <FilterModal key="type" ref={filterModalRef2} data={typeFilters} />
          </div>
        </PullToRefresh>
      </div>
    </div>
  )
}

export default observer(RebatesRecords)
