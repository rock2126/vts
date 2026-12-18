import { useEffect, useReducer } from 'react'
import { useStores } from '@/context/mobxProvider'
import { orderQuoteIssue, quoteLifetimeMs } from '@/utils/quotePrices'
import { getCurrentQuoteV2 } from '@/utils/wsUtil'

export const useCurrentQuote = (symbolName?: string) => {
  const { trade, ws } = useStores()
  const symbol = symbolName ?? trade.activeSymbolName
  if (!symbol || !trade.symbolMapAll?.[symbol]) return null
  return getCurrentQuoteV2(ws.quotes, symbol, trade.symbolMapAll)
}

// Re-evaluate at expiry even when the stream stops emitting. A snapshot or
// historical close never enables a submit button. Recheck again on submit.
export function useOrderQuoteReady(symbol?: string) {
  const quote = useCurrentQuote(symbol)
  const live = quote?.orderPriceData
  const delay = quote?.symbolConf?.quotationDelay
  const [, refresh] = useReducer((n: number) => n + 1, 0)
  const ready = orderQuoteIssue(true, live, Date.now(), delay) === null
  const expires = Number(live?.id) + quoteLifetimeMs(delay)
  useEffect(() => {
    if (!ready) return
    let timer: ReturnType<typeof setTimeout>
    const check = () => {
      clearTimeout(timer)
      const remaining = expires - Date.now()
      if (remaining > 0) timer = setTimeout(check, remaining)
      else refresh()
    }
    check()
    document.addEventListener('visibilitychange', check)
    return () => {
      clearTimeout(timer)
      document.removeEventListener('visibilitychange', check)
    }
  }, [ready, expires])
  return ready
}
