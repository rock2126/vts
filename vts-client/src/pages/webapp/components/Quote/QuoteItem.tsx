import { formatQuotePercent } from '@/utils/quotePrices'
import { useMarketClosed } from '@/hooks/useMarketClosed'
import dayjs from 'dayjs'
import { observer } from 'mobx-react'
import { forwardRef, useRef } from 'react'

import Iconfont from '@/components/Base/Iconfont'
import MarketClosedIcon from '@/components/Base/MarketClosedIcon'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { useCurrentQuote } from '@/hooks/useCurrentQuote'
import { formatNum } from '@/utils'

import { useInViewport } from 'ahooks'
import useQuoteColor from '../../hooks/useQuoteColor'
import { useSwitchSymbol } from '../../hooks/useSwitchSymbol'
import { navigateTo } from '../../utils/navigator'
import { Text } from '../Base/Text'
import { View } from '../Base/View'
import { TabKey } from './QuoteTopTabbar'
import SymbolIcon from './SymbolIcon'

type Item = Account.TradeSymbolListItem
type IProps = {
  item: Item
  tabKey?: TabKey
  /** 点击item */
  onItem?: (item?: Item) => void
}

function QuoteItem({ item, onItem, tabKey }: IProps, ref: any) {
  const { cn, theme } = useTheme()
  const { up: upColor, down: downColor, isDark } = theme
  const { trade, ws } = useStores()
  const { switchSymbol } = useSwitchSymbol()
  const symbol = item?.symbol
  const itemRef = useRef<HTMLDivElement>(null)
  const [inViewport] = useInViewport(itemRef)
  const res = useCurrentQuote(symbol)
  const closed = useMarketClosed(symbol)
  const shownBid = closed ? res?.closingQuote?.bid : res?.bid
  const shownAsk = closed ? res?.closingQuote?.ask : res?.ask
  const time = closed ? res?.closingQuote?.time : res?.quoteTimeStamp
  const lastQuote = closed && time ? dayjs(time) : null
  const percent = closed ? res?.closedMarket.percent : res?.percent

  const { quoteWrapperClassName, askColor, bidColor } = useQuoteColor({ item })

  const handleJump = () => {
    // 1. 切换品种
    switchSymbol(symbol)

    // 2. 订阅当前选中及持仓列表品种的行情
    trade.subscribeCurrentAndPositionSymbol({ cover: true })

    if (onItem) {
      onItem(item)
    } else {
      //  跳转到k线页面
      navigateTo('/app/quote/kline', {
        tabKey
      })
    }
  }

  if (!symbol) return null

  return (
    <div
      className={cn('mb-[10px] flex items-center flex-row justify-between py-2 px-1.5 rounded-xl bg-primary', quoteWrapperClassName)}
      onClick={handleJump}
      ref={itemRef}
      data-inviewport={inViewport}
    >
      <View className={cn('flex min-w-0 flex-1 flex-col pr-1')}>
        <View className={cn('flex min-w-0 flex-row flex-wrap items-center pb-1')}>
          {inViewport && <SymbolIcon src={item.imgUrl} width={20} height={20} />}
          <Text color="primary" size="base" font="pf-bold" className={cn('ml-1 break-all')}>
            {item.alias || item.symbol}
          </Text>
          {/* 休市中状态 */}
          {closed && <MarketClosedIcon size={14} className="ml-1 text-[#8c95a6] dark:text-[#8b949e]" />}
          {lastQuote && (
            <time
              className="ml-1 text-xs tabular-nums text-[#596472] dark:text-[#b2bfcc]"
              dateTime={lastQuote.toISOString()}
              title={lastQuote.format('YYYY-MM-DD HH:mm:ss')}
            >
              {lastQuote.format('MM/DD')}
            </time>
          )}
        </View>
        <View className={cn('flex flex-row flex-wrap items-center gap-y-0.5')}>
          <Text color="primary" size="xs" className="whitespace-nowrap tabular-nums">
            {lastQuote ? lastQuote.format('HH:mm') : time ? dayjs(time).format('HH:mm:ss') : '--'}
          </Text>
          <View className="mx-[2px] h-2 w-px" style={{ backgroundColor: theme.colors.Divider.primary }} />
          <View className={cn('flex items-center flex-row')}>
            <Iconfont name="hangqing-diancha" size={14} />
            {/* 点差 */}
            <Text color="primary" size="xs">
              {(closed ? res?.closedMarket.spread : res?.spread) ?? '--'}
            </Text>
          </View>
          <View className="mx-[2px] h-2 w-px" style={{ backgroundColor: theme.colors.Divider.heavy }} />
          <Text
            color={closed ? 'weak' : Number(percent) > 0 ? 'green' : Number(percent) < 0 ? 'red' : 'weak'}
            size="xs"
            className={cn('font-medium', {
              'px-1 py-[1px] rounded bg-[#dfe3e8] dark:bg-[#2d333d] !text-[#596472] dark:!text-[#cbd5e1]': closed
            })}
          >
            {inViewport ? formatQuotePercent(percent) : '--'}
          </Text>
        </View>
      </View>
      <View className={cn('flex shrink-0 items-center flex-row gap-x-[6px]')}>
        <View className={cn('relative w-[clamp(62px,19.5vw,84px)] overflow-hidden rounded-md')}>
          {inViewport ? (
            <>
              <View
                className={cn(
                  'rounded-md text-center relative top-[1px] pt-[1px] leading-[26px] h-[26px] min-h-[26px] overflow-hidden z-2 text-sm font-dingpro-medium',
                  closed ? 'bg-[#eef0f3] dark:bg-[#252a32] text-[#596472] dark:text-[#b2bfcc]' : bidColor
                )}
              >
                {shownBid ? formatNum(shownBid) : '--'}
              </View>
              <View
                className={cn(
                  'bg-gray-50 relative -top-[3px] items-center justify-center border-l border-b border-r rounded-bl-md rounded-br-md h-[18px] -z-1'
                )}
                borderColor="weak"
              >
                <Text className={cn('text-[9px] pt-[1.5px]')} color="weak" font="dingpro-medium">
                  L:
                  {formatNum(closed ? res?.closedMarket.low : res?.low)}
                </Text>
              </View>
            </>
          ) : (
            // <SpinLoading style={{ '--size': '18px' }} />
            <></>
          )}
        </View>
        <View className={cn('relative w-[clamp(62px,19.5vw,84px)] overflow-hidden rounded-md')}>
          {inViewport ? (
            <>
              <View
                className={cn(
                  'rounded-[6px] relative top-[1px] pt-[1px] text-center leading-[26px] h-[26px] min-h-[26px] overflow-hidden text-sm font-dingpro-medium',
                  closed ? 'bg-[#eef0f3] dark:bg-[#252a32] text-[#596472] dark:text-[#b2bfcc]' : askColor
                )}
              >
                {shownAsk ? formatNum(shownAsk) : '--'}
              </View>
              <View
                className={cn(
                  'bg-gray-50 relative -top-[3px] items-center justify-center border-l border-b border-r rounded-bl-md rounded-br-md h-[18px] -z-1'
                )}
                borderColor="weak"
              >
                <Text className={cn('text-[9px] pt-[1.5px]')} color="weak" font="dingpro-medium">
                  H:
                  {formatNum(closed ? res?.closedMarket.high : res?.high)}
                </Text>
              </View>
            </>
          ) : (
            // <SpinLoading style={{ '--size': '18px' }} />
            <></>
          )}
        </View>
      </View>
    </div>
  )
}

export default observer(forwardRef(QuoteItem))
