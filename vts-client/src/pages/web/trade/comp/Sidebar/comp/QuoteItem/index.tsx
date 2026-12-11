import { formatNextOpenTime, useMarketStatus } from '@/hooks/useMarketClosed'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { useIntl } from '@umijs/max'
import { Col, Row, Tooltip } from 'antd'
import { observer } from 'mobx-react'
import { forwardRef, useTransition } from 'react'

import MarketClosedIcon from '@/components/Base/MarketClosedIcon'
import SymbolIcon from '@/components/Base/SymbolIcon'
import FavoriteIcon from '@/components/Web/FavoriteIcon'
import { useEnv } from '@/context/envProvider'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { gray } from '@/theme/theme.config'
import { cn } from '@/utils/cn'

import { useSwitchSymbol } from '@/pages/webapp/hooks/useSwitchSymbol'
import PricePercent from './PricePercent'

type IProps = {
  item: Account.TradeSymbolListItem
  popupRef?: any
}
/**
 * 行情list item
 * @returns
 */
function QuoteItem({ item, popupRef }: IProps, ref: any) {
  const [isPending, startTransition] = useTransition() // 切换内容，不阻塞渲染，提高整体响应性
  const { isMobileOrIpad } = useEnv()
  const { theme } = useTheme()
  const { isDark } = theme
  const { trade, ws, kline } = useStores()
  const intl = useIntl()
  const symbol = item.symbol
  const { closed, nextOpenTime } = useMarketStatus(symbol)
  const nextOpenLabel = formatNextOpenTime(nextOpenTime)
  const closedTooltip = nextOpenLabel
    ? `${intl.formatMessage({ id: 'mt.marketClosedShort' })} | ${intl.formatMessage({ id: 'mt.marketOpenAt' }, { time: nextOpenLabel })}`
    : intl.formatMessage({ id: 'mt.xiushizhong' })
  const isActive = trade.activeSymbolName === symbol
  const { switchSymbol } = useSwitchSymbol()

  const activeClassName = useEmotionCss(({ token }) => {
    return {
      '&:after': {
        position: 'absolute',
        left: 0,
        width: 4,
        height: 19,
        background: isDark ? gray[95] : '#000000',
        borderRadius: '0px 4px 4px 0px',
        content: '""'
      }
    }
  })

  return (
    <>
      <div
        className={cn('relative pl-1 border-b border-gray-100 dark:border-gray-630')}
        onClick={() => {
          // 如果正在切换品种，则不允许再次点击
          if (kline.switchSymbolLoading) {
            return
          }

          startTransition(() => {
            // 切换品种
            switchSymbol(symbol)

            if (isMobileOrIpad) {
              popupRef.current?.close()
            }
          })
        }}
      >
        <Row
          className={cn('flex cursor-pointer items-center rounded pl-2 py-[5px] hover:bg-[var(--list-hover-primary-bg)] relative', {
            'bg-[var(--list-hover-primary-bg)]': isActive,
            [activeClassName]: isActive
            // 'opacity-50 cursor-not-allowed': kline.switchSymbolLoading
          })}
        >
          <Col span={8} className="!flex items-center">
            <FavoriteIcon
              symbol={symbol}
              width={28}
              height={28}
              onClick={(e) => {
                e.stopPropagation()
                trade.toggleSymbolFavorite(symbol)
              }}
            />
            <SymbolIcon src={item?.imgUrl} width={20} height={20} symbol={symbol} />
            {/* 品种别名 */}
            <Tooltip placement="bottom" title={item.remark}>
              <span className="pl-[6px] text-sm font-pf-bold text-gray tracking-[0.5px] truncate">{(item.alias || '').slice(0, 7)}</span>
            </Tooltip>
            {closed && (
              <Tooltip placement="top" title={closedTooltip}>
                <span className="inline-flex items-center ml-1 text-[#8c95a6] dark:text-[#8b949e]">
                  <MarketClosedIcon size={13} />
                </span>
              </Tooltip>
            )}
          </Col>
          {/* 买卖价格、涨跌幅 */}
          <PricePercent symbol={symbol} closed={closed} />
        </Row>
      </div>
    </>
  )
}

export default observer(forwardRef(QuoteItem))
