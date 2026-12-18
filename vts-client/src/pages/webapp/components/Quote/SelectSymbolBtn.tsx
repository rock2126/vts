import { formatQuotePercent } from '@/utils/quotePrices'
import { useIntl } from '@umijs/max'
import { observer } from 'mobx-react'

import Iconfont from '@/components/Base/Iconfont'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { useCurrentQuote } from '@/hooks/useCurrentQuote'
import { useMarketClosed } from '@/hooks/useMarketClosed'

import { useRef } from 'react'
import { Text } from '../Base/Text'
import { View } from '../Base/View'
import SelectSymbolModal, { SelectSymbolModalRef } from './SelectSymbolModal'
import SymbolFavoriteIcon from './SymbolFavoriteIcon'
import SymbolIcon from './SymbolIcon'

type IProps = {
  /** 展示行情百分比 */
  showQuotePercent?: boolean
  onClick?: () => void
}

const TriggerDom = observer(({ showQuotePercent, onClick }: IProps) => {
  const { cn, theme } = useTheme()
  const intl = useIntl()
  const { trade } = useStores()
  const symbolInfo = trade.symbolListAll.find((item) => item.symbol === trade.activeSymbolName)
  const { activeSymbolName, symbolListAll } = trade
  const quoteInfo = useCurrentQuote()
  const per = useMarketClosed() ? quoteInfo?.closedMarket.percent : quoteInfo?.percent

  return (
    <View className={cn('flex-row items-center')} onClick={onClick}>
      {activeSymbolName && symbolListAll?.length > 0 && (
        <>
          <View className={cn('flex-row items-center gap-x-2 pr-[2px]')}>
            <SymbolIcon width={22} height={22} src={symbolInfo?.imgUrl} />
            <Text size="lg" color="primary" font="pf-bold">
              {activeSymbolName}
            </Text>
          </View>
          <Iconfont name="xialacaidan" size={22} color={theme.isDark ? '#fff' : theme.colors.textColor.weak} />
          {showQuotePercent && (
            <Text size="sm" color={Number(per) < 0 ? 'red' : Number(per) > 0 ? 'green' : 'weak'} weight="medium" className={cn('pl-1')}>
              {formatQuotePercent(per)}
            </Text>
          )}
        </>
      )}
    </View>
  )
})

function SelectSymbolBtn({ showQuotePercent }: IProps) {
  const { cn } = useTheme()
  const selectSymbolModalRef = useRef<SelectSymbolModalRef>(null)
  const { trade } = useStores()

  return (
    <>
      <View className={cn('flex-row items-center justify-between')}>
        <TriggerDom showQuotePercent={showQuotePercent} onClick={() => selectSymbolModalRef.current?.show()} />
        <SymbolFavoriteIcon />
      </View>
      <SelectSymbolModal
        ref={selectSymbolModalRef}
        afterClose={() => {
          trade.subscribeCurrentAndPositionSymbol({ cover: true })
        }}
      />
    </>
  )
}

export default observer(SelectSymbolBtn)
