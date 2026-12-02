import Iconfont from '@/components/Base/Iconfont'
import { SOURCE_CURRENCY } from '@/constants'
import { Enums } from '@/constants/enum'
import { stores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { Text } from '@/pages/webapp/components/Base/Text'
import { View } from '@/pages/webapp/components/Base/View'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { formatNum } from '@/utils'
import CoinHeader, { ISymbolItem } from '../../../comp/CoinHeader'

/**
 * 历史仓位
 */
function HistoryPosition({ item }: { item: Order.BgaOrderPageListItem }) {
  const i18n = useI18n()
  const { t } = i18n
  const { cn } = useTheme()

  const getItemDetails = (item: Order.BgaOrderPageListItem) => [
    {
      label: t('pages.position.Profit and Loss'),
      value: item.profit,
      format: (val: string | number | undefined) => (
        <Text size="sm" weight="medium" color={Number(val) > 0 ? 'green' : 'red'}>
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
          &nbsp;{SOURCE_CURRENCY}
        </Text>
      )
    },
    {
      label: t('pages.position.Opening Average Price'),
      value: item.startPrice,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
        </Text>
      )
    },
    {
      label: t('pages.position.Closing Average Price'),
      // @ts-ignore
      value: item.closePrice,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
        </Text>
      )
    },
    {
      label: t('pages.position.Hand Count'),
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
      label: t('pages.position.Inventory Fee'),
      value: item.interestFees,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
          &nbsp;{SOURCE_CURRENCY}
        </Text>
      )
    },
    {
      label: t('pages.position.Handling Fees'),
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
    {
      label: t('pages.position.Take Profit Price'),
      value: item.takeProfit,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
        </Text>
      )
    },
    {
      label: t('pages.position.Stop Loss Price'),
      value: item.stopLoss,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
        </Text>
      )
    },
    { label: t('pages.position.Opening Time'), value: item.createTime },
    { label: t('pages.position.Closing Time'), value: item.updateTime }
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

        <View className={cn('flex flex-row items-center')}>
          <Text size="sm" weight="medium">
            {/* 状态 */}
            {i18n.t(Enums.TradeBuySell[item.buySell as keyof typeof Enums.TradeBuySell]?.key ?? '')}
          </Text>
          {/* <Iconfont name="hangqing-xiaoanniu-gengduo" size={20} /> */}
        </View>
      </View>

      {getItemDetails(item).map((detail, index) => (
        <DetailRow key={index} {...detail} />
      ))}
    </View>
  )
}

export default HistoryPosition
