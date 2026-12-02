import { SOURCE_CURRENCY } from '@/constants'
import { stores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { Text } from '@/pages/webapp/components/Base/Text'
import { View } from '@/pages/webapp/components/Base/View'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { formatNum } from '@/utils'
import CoinHeader, { ISymbolItem } from '../../../comp/CoinHeader'

/**
 * 历史成交单
 */
function HistoryClose({ item }: { item: Order.TradeRecordsPageListItem }) {
  const i18n = useI18n()
  const { cn } = useTheme()

  const getItemDetails = (item: Order.TradeRecordsPageListItem) => [
    {
      label: i18n.t('pages.position.Profit and Loss'),
      value: item.profit,
      format: (val: string | number | undefined) => (
        <Text size="sm" weight="medium" color={Number(val) > 0 ? 'green' : 'red'}>
          {formatNum(Number(val), {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
          &nbsp;{SOURCE_CURRENCY}
        </Text>
      )
    },
    {
      label: i18n.t('pages.position.Hand Count'),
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
      ),
      visible: item.inOut === 'OUT'
    },
    {
      label: i18n.t('pages.position.Execute Price'),
      value: item.tradePrice,
      format: (val: string | number | undefined) => (
        <Text color="primary" size="sm" weight="medium">
          {formatNum(val, {
            precision: stores.trade.currentAccountInfo.currencyDecimal
          })}
        </Text>
      )
    },
    { label: i18n.t('History.Trade Time'), value: item.createTime },
    { label: i18n.t('pages.position.Order Number'), value: item.id }
  ]

  const DetailRow = ({
    label,
    value,
    format,
    visible = true
  }: {
    label: string
    value: string | number | undefined
    format?: (val: string | number | undefined) => JSX.Element
    visible?: boolean
  }) => (
    <>
      {visible && (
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
      )}
    </>
  )

  return (
    <View bgColor="primary" borderColor="weak" className={cn('flex flex-col p-[14px] gap-y-2 border-b')}>
      <View className={cn('flex flex-row items-center justify-between')}>
        <CoinHeader item={item as ISymbolItem} />

        <View className={cn('flex flex-row items-center')}>
          <Text size="sm" weight="medium">
            {/* 状态 */}
            {i18n.t(`common.enum.OrderInOut.${item.inOut}`) || '-'}
          </Text>
        </View>
      </View>

      {getItemDetails(item).map((detail, index) => (
        <DetailRow key={index} {...detail} />
      ))}
    </View>
  )
}

export default HistoryClose
