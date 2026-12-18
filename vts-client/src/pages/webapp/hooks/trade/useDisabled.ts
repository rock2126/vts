import { useStores } from '@/context/mobxProvider'
import { useOrderQuoteReady } from '@/hooks/useCurrentQuote'
import { useMarketClosed } from '@/hooks/useMarketClosed'
import useSpSl from './useSpSl'

export default function useDisabled() {
  const { trade } = useStores()
  const { spFlag, slFlag } = useSpSl()

  const symbol = trade.recordModalItem.symbol || trade.activeSymbolName
  const closed = useMarketClosed(symbol)
  const ready = useOrderQuoteReady(symbol)
  const disabledBtnByCondition = spFlag || slFlag

  // 禁用交易
  const disabledTrade = trade.disabledTrade(symbol)

  // 禁用交易输入框
  const disabledInput = disabledTrade || closed || !trade.isMarketOpen(symbol)
  const disabledBtn = disabledInput || !ready || disabledBtnByCondition

  return {
    disabledBtn,
    disabledTrade,
    disabledInput
  }
}
