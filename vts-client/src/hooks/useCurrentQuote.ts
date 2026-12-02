import { useStores } from '@/context/mobxProvider'
import { getCurrentQuoteV2 } from '@/utils/wsUtil'

export const useCurrentQuote = (symbolName?: string) => {
  const { trade, ws } = useStores()
  const symbol = symbolName ?? trade.activeSymbolName
  if (!symbol || !trade.symbolMapAll?.[symbol]) return null
  return getCurrentQuoteV2(ws.quotes, symbol, trade.symbolMapAll)
}
