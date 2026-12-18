import { formatQuotePercent } from '@/utils/quotePrices'
import { formatNextOpenTime, useMarketStatus } from '@/hooks/useMarketClosed'
import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { observer } from 'mobx-react'
import { useMemo, useRef, useState } from 'react'

import MarketClosedIcon from '@/components/Base/MarketClosedIcon'
import SymbolIcon from '@/components/Base/SymbolIcon'
import FavoriteIcon from '@/components/Web/FavoriteIcon'
import { useStores } from '@/context/mobxProvider'
import { useCurrentQuote } from '@/hooks/useCurrentQuote'
import useClickOutside from '@/hooks/useOnClickOutside'
import { formatNum } from '@/utils'
import { cn } from '@/utils/cn'

import Sidebar from '../Sidebar'

type IProps = {
  sidebarRef?: any
}

function HeaderStatisInfo({ sidebarRef }: IProps) {
  const { ws, trade } = useStores()
  const intl = useIntl()
  const symbol = trade.activeSymbolName
  const [showSidebar, setShowSidebar] = useState(false)
  const { openTradeSidebar } = useModel('global')
  const symbolInfo = (trade.openSymbolNameList || []).find((item) => item?.symbol === symbol)
  const { closed, nextOpenTime } = useMarketStatus(symbol)
  const nextOpenLabel = formatNextOpenTime(nextOpenTime)

  const res = useCurrentQuote()
  const { close, high, low } = (closed ? res?.closedMarket : res) ?? {}
  const displayPrice = closed ? close || res?.closingQuote?.bid : res?.bid
  const displayPercent = closed ? res?.closedMarket.percent : res?.percent
  const color = displayPercent && Number(displayPercent) > 0 ? 'text-green' : Number(displayPercent) < 0 ? 'text-red' : 'text-primary'

  const openSidebarRef = useRef<any>()
  useClickOutside([openSidebarRef], () => {
    setShowSidebar(false)
  })

  const renderFavorite = useMemo(() => {
    return (
      <div
        onClick={() => {
          trade.toggleSymbolFavorite()
        }}
        className="cursor-pointer"
      >
        <FavoriteIcon
          width={34}
          height={34}
          symbol={symbol}
          onClick={(e) => {
            e.stopPropagation()
            trade.toggleSymbolFavorite(symbol)
          }}
        />
      </div>
    )
  }, [symbol])

  const renderSidebar = useMemo(() => {
    return (
      <div
        className="absolute z-[100] left-0 top-[50px] rounded-b-xl rounded-br-xl border-x border-b border-[#f3f3f3] dark:border-[var(--border-primary-color)] dark:overflow-hidden bg-white dark:!shadow-none"
        style={{
          boxShadow: '0px 2px 10px 10px rgba(227, 227, 227, 0.1)',
          display: showSidebar && !openTradeSidebar ? 'block' : 'none'
        }}
      >
        <Sidebar style={{ minWidth: 400 }} showFixSidebar={false} />
      </div>
    )
  }, [showSidebar, openTradeSidebar])

  return (
    <>
      <div className="trade-terminal__symbol-summary flex items-center justify-between px-[16px] py-3 border-b border-[var(--divider-line-color)]">
        <div className="flex items-center w-full gap-x-10">
          <div className="flex items-end xxl:flex-row xl:items-start xl:flex-col">
            <div
              className={cn('flex items-center relative xxl:top-1', {
                'cursor-pointer': !openTradeSidebar
              })}
              onClick={() => {
                setShowSidebar(true)
              }}
              ref={openSidebarRef}
            >
              <SymbolIcon width={28} height={28} src={symbolInfo?.imgUrl} className="relative xl:top-[9px] xxl:top-0" />
              <div
                className="flex items-center xl:relative xl:left-[5px] xxl:left-0"
                onClick={(e) => {
                  e.stopPropagation()
                  setShowSidebar(!showSidebar)
                }}
              >
                <span className="pl-[6px] pr-[5px] text-base font-pf-bold text-primary">{symbolInfo?.alias}</span>
                {/* 收起侧边栏才展示箭头 */}
                {!openTradeSidebar && (
                  <img
                    src="/img/down.png"
                    height={24}
                    width={24}
                    style={{ transform: showSidebar ? 'rotate(180deg)' : 'rotate(0deg)', transition: 'all 0.4s ease-in-out' }}
                  />
                )}
              </div>

              {renderSidebar}
            </div>
            <div className="flex flex-wrap items-center gap-y-1 xxl:pl-3 xl:pl-7 !pt-[2px] xl:relative xl:top-[-6px] xl:left-[10px] xxl:top-0 xxl:left-0">
              {(displayPrice || closed) && (
                <>
                  <span className={cn('!font-dingpro-medium text-xl', color)}>{displayPrice ? formatNum(displayPrice) : '--'}</span>
                  {displayPercent !== null && displayPercent !== undefined && (
                    <span className={cn('pl-2 text-base !font-dingpro-medium', color)}>{formatQuotePercent(displayPercent)}</span>
                  )}
                  {closed && (
                    <span className="inline-flex items-center gap-1.5 text-xs text-[#7c8594] dark:text-[#94a3b8] ml-3 whitespace-nowrap">
                      <MarketClosedIcon size={14} />
                      <span>
                        <FormattedMessage id="mt.marketClosedShort" />
                      </span>
                      {nextOpenLabel && (
                        <>
                          <span className="text-[#d1d5db] dark:text-[#3b4252]">|</span>
                          <span>{intl.formatMessage({ id: 'mt.marketOpenAt' }, { time: nextOpenLabel })}</span>
                        </>
                      )}
                    </span>
                  )}
                </>
              )}
            </div>
          </div>
          <div className="trade-terminal__stat-grid flex items-center gap-x-4 xxl:gap-x-10 flex-1">
            <div className="flex flex-col">
              <span className="text-xs text-weak">
                <FormattedMessage id="mt.kaipanjiage" />
              </span>
              <span className="!font-dingpro-medium text-sm text-primary">{formatNum(res?.open)}</span>
            </div>
            <div className="flex flex-col">
              <span className="text-xs text-weak">
                <FormattedMessage id="mt.shoupanjiage" />
              </span>
              <span className="!font-dingpro-medium text-sm text-primary">{close ? formatNum(close) : '--'}</span>
            </div>
            <div className="flex flex-col">
              <span className="text-xs text-weak">
                <FormattedMessage id="mt.24xiaoshizuigao" />
              </span>
              <span className="!font-dingpro-medium text-sm text-primary">{high ? formatNum(high) : '--'}</span>
            </div>
            <div className="flex flex-col">
              <span className="text-xs text-weak">
                <FormattedMessage id="mt.24xiaoshizuidi" />
              </span>
              <span className="!font-dingpro-medium text-sm text-primary">{low ? formatNum(low) : '--'}</span>
            </div>
          </div>
        </div>
        <div className="trade-terminal__favorite">{renderFavorite}</div>
      </div>
    </>
  )
}

export default observer(HeaderStatisInfo)
