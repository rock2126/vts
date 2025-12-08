import Iconfont from '@/components/Base/Iconfont'
import { getEnum } from '@/constants/enum'
import { useTheme } from '@/context/themeProvider'
import Empty from '@/pages/webapp/components/Base/List/Empty'
import End from '@/pages/webapp/components/Base/List/End'
import GetMore from '@/pages/webapp/components/Base/List/GetMore'
import { IlistItemProps } from '@/pages/webapp/components/Base/List/ListItem'
import { Text } from '@/pages/webapp/components/Base/Text'
import { View } from '@/pages/webapp/components/Base/View'
import FilterModal, { FilterModalRef } from '@/pages/webapp/components/settings/FilterModal'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { getAgentCommissionDetailsPageList } from '@/services/api/agent'
import { PullToRefresh } from 'antd-mobile'
import { observer } from 'mobx-react'
import VirtualList from 'rc-virtual-list'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

/**
 * 资金流水
 */
function RebatesRecords() {
  const i18n = useI18n()
  const { cn } = useTheme()

  const [data, setData] = useState<Agent.AgentCommissionDetailsPageListItem[]>([])
  const [current, setCurrent] = useState(1)
  const [size, setSize] = useState(5)
  const [total, setTotal] = useState(0)

  const getDatas = useCallback(() => {
    // 分页加载数据
    getAgentCommissionDetailsPageList({
      current: current,
      size: size
    }).then((res) => {
      if (res.success && res.data?.records) {
        setData(data.concat(res.data.records))
        setTotal(Number(res.data.total))
      }
    })
  }, [current, size])

  // 加载更多
  const onEndReached = () => {
    if (data.length < total) {
      setCurrent(current + 1)
    }
  }

  const onRefresh = async () => {
    setData([])
    setTotal(0)
    setCurrent(1)
  }

  useEffect(() => {
    getDatas()
  }, [getDatas])

  const renderItem = ({ item }: { item: Agent.AgentCommissionDetailsPageListItem }) => {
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
              {i18n.t('a.wanchengshijian')}: {item.settlementTime}
            </Text>
            <View>
              <View className={cn('flex flex-row justify-between items-center ')}>
                <Text size="sm" weight="medium">
                  {item.level === 'single' ? i18n.t('a.dengjimoshi') : i18n.t('a.duocengjimoshi')} {i18n.t('a.jiangli')}
                </Text>
                <Text
                  size="lg"
                  font="dingpro-medium"
                  weight="medium"
                  color={item?.rebateCommission && Number(item.rebateCommission) > 0 ? 'green' : 'red'}
                >
                  {item.rebateCommission && Number(item.rebateCommission) > 0 ? `+ ${item.rebateCommission}` : 0}
                </Text>
              </View>
              <View className={cn('flex flex-row justify-between items-start ')}>
                <Text color="weak" size="xs">
                  {getEnum().Enum.RebateType?.[item?.rebateType || '']?.text}
                </Text>

                <Text color="weak" size="sm">
                  {i18n.t('a.fanyongyongjin')}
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

  return (
    <div className={cn('w-full flex-1 overflow-y-auto')}>
      <PullToRefresh onRefresh={onRefresh}>
        <div className={cn('flex-1 rounded-t-3xl')}>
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
            <View className={cn('flex flex-col items-center justify-center h-60')}>
              <Empty />
            </View>
          )}
          <FilterModal key="type" ref={filterModalRef2} data={typeFilters} />
        </div>
      </PullToRefresh>
    </div>
  )
}

export default observer(RebatesRecords)
