import Iconfont from '@/components/Base/Iconfont'
import { SOURCE_CURRENCY } from '@/constants'
import { stores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { Text } from '@/pages/webapp/components/Base/Text'
import { View } from '@/pages/webapp/components/Base/View'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { navigateTo } from '@/pages/webapp/utils/navigator'
import { formatNum } from '@/utils'
import CoinHeader, { ISymbolItem } from '../../../comp/CoinHeader'
import { getEnum } from '@/constants/enum'

/**
 * 历史委托单（历史挂单列表）
 */
function HistoryPending({ item }: { item: Order.OrderPageListItem }) {
  const i18n = useI18n()
  const { cn } = useTheme()

  const getItemDetails = (item: Order.OrderPageListItem) => [
    {
      label: i18n.t('pages.position.Entrusted Price'),
      value: item.limitPrice,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
          {/* &nbsp;{SOURCE_CURRENCY} */}
        </Text>
      )
    },
    {
      label: i18n.t('pages.position.Entrusted Count'),
      value: item.orderVolume,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
          &nbsp;{i18n.t('common.unit.Hand')}
        </Text>
      )
    },
    {
      label: i18n.t('pages.position.Trade Price'),
      value: item.tradePrice,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
          {/* &nbsp;{SOURCE_CURRENCY} */}
        </Text>
      )
    },
    {
      label: i18n.t('pages.position.Order Close Volume'),
      value: item.tradingVolume,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
          &nbsp;{i18n.t('common.unit.Hand')}
        </Text>
      )
    },
    {
      label: i18n.t('pages.position.Handling Fees'),
      value: item.handlingFees,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
          &nbsp;{SOURCE_CURRENCY}
        </Text>
      )
    },
    { label: i18n.t('History.Order Time'), value: item.createTime },
    {
      label: i18n.t('History.Trade Time'),
      // @ts-ignore TODO: 类型错误
      value: item.finishTime
    }
  ]

  const DetailRow = ({
    label,
    value,
    format
  }: {
    label: string
    value: string | number | undefined
    format?: (val: string | number | undefined) => JSX.Element
  }) => (
    <View className={cn('flex flex-row justify-between')}>
      <Text color="weak" size="sm">
        {label}
      </Text>

      {format ? (
        format(value)
      ) : (
        <Text color="primary" size="sm" weight="medium">
          {value}
        </Text>
      )}
    </View>
  )

  return (
    <View bgColor="primary" borderColor="weak" className={cn('flex flex-col p-[14px] gap-y-2 border-b')}>
      <View className={cn('flex flex-row items-center justify-between')}>
        <CoinHeader item={item as ISymbolItem} />
        <View
          onPress={() =>
            navigateTo('/app/position/record/detail', {
              id: item.id,
              imgUrl: item.imgUrl
            })
          }
          children={
            <View className={cn('flex flex-row items-center')}>
              <Text size="sm" weight="medium">
                {/* 状态 */}
                {/* {item.status} */}
                {getEnum().Enum.OrderStatus?.[item.status!]?.text || '-'}
              </Text>
              <Iconfont name="hangqing-xiaoanniu-gengduo" size={20} />
            </View>
          }
        />
      </View>

      {getItemDetails(item).map((detail, index) => (
        <DetailRow key={index} {...detail} />
      ))}
    </View>
  )
}

export default HistoryPending
