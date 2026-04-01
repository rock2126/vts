import Empty from '@/components/Base/Empty'
import Popup from '@/components/UI/Popup'
import { stores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { Text } from '@/pages/webapp/components/Base/Text'
import { View } from '@/pages/webapp/components/Base/View'
import { cn } from '@/utils/cn'
import { FormattedMessage } from '@umijs/max'
import { forwardRef, useImperativeHandle, useRef } from 'react'

const Item = ({ item, onSuccess }: { item: Agent.TradeAccountList; onSuccess: () => void }) => {
  const { cn, theme } = useTheme()
  const { agent } = stores

  return (
    <div
      className={cn('p-4 mx-3 rounded-xl')}
      onClick={() => {
        agent.setCurrentAccountInfo(item)
        onSuccess()
      }}
      style={{
        borderColor:
          item.tradeAccountId === agent.currentAccountInfo.tradeAccountId
            ? theme.colors.backgroundColor.reverse
            : theme.colors.borderColor.weak,
        borderWidth: 1
      }}
    >
      <View className={cn('flex flex-row justify-between items-center')}>
        <Text color="primary" size="lg" font="pf-bold" className={cn('max-w-[190px] pr-1 truncate')}>
          {item.name}
        </Text>
        {/* <Text color="primary" size="xl" font="dingpro-medium">
          {!Number(item.money) ? '0.00' : formatNum(item.money, { precision: item.currencyDecimal ?? DEFAULT_CURRENCY_DECIMAL })}
        </Text> */}
      </View>
      <View className={cn('flex flex-row items-center justify-between')}>
        <View className={cn('flex flex-row items-center justify-between gap-2')}>
          <View className={cn('items-center flex-row gap-x-2')}>
            <Text color="primary" size="sm" weight="light" className="max-w-[120px] inline-block truncate">
              #{item.tradeAccountId}
            </Text>
          </View>
        </View>
        {/* <Text color="weak" size="xs">
          {SOURCE_CURRENCY}
        </Text> */}
      </View>
    </div>
  )
}

const PopupDetail = forwardRef(({ items }: { items: Agent.TradeAccountList[] }, ref: any) => {
  const { theme } = useTheme()
  const detailRef = useRef<any>(null)

  useImperativeHandle(ref, () => ({
    show: () => {
      detailRef.current?.show()
    }
  }))

  const onSuccess = () => {
    detailRef.current?.close()
  }

  return (
    <Popup
      bodyStyle={{ height: 'auto' }}
      ref={detailRef}
      showFooter={false}
      title={<FormattedMessage id="a.tixianjiaoyizhanghu" />}
      destroyOnClose
    >
      <View>
        {items.length > 0 ? (
          <View className={cn('flex flex-col gap-3')}>
            {items.map((item: Agent.TradeAccountList) => (
              <Item key={item.id} item={item} onSuccess={onSuccess} />
            ))}
          </View>
        ) : (
          <div className="h-[376px] flex items-center justify-center">
            <Empty />
          </div>
        )}
      </View>
    </Popup>
  )
})

export default PopupDetail
