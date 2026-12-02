import { useSyncExternalStore } from 'react'
import { useStores } from '@/context/mobxProvider'
import { inContractSession } from '../../../packages/trading-session.mjs'

const listeners = new Set<() => void>()
let timer: ReturnType<typeof setTimeout>

function notify() {
  clearTimeout(timer)
  listeners.forEach((listener) => listener())
  if (listeners.size) timer = setTimeout(notify, 60000 - (Date.now() % 60000))
}

function subscribe(listener: () => void) {
  listeners.add(listener)
  if (listeners.size === 1) {
    timer = setTimeout(notify, 60000 - (Date.now() % 60000))
    document.addEventListener('visibilitychange', notify)
  }
  return () => {
    listeners.delete(listener)
    if (!listeners.size) {
      clearTimeout(timer)
      document.removeEventListener('visibilitychange', notify)
    }
  }
}
const currentMinute = () => Math.floor(Date.now() / 60000)

export function useMarketClosed(symbol?: string) {
  const { trade } = useStores()
  const minute = useSyncExternalStore(subscribe, currentMinute, currentMinute)
  const name = symbol || trade.activeSymbolName
  const schedule = trade.symbolMapAll[name]?.symbolConf?.tradeTimeConf
  if (trade.holidaySymbolMap[name] === false) return true
  return Array.isArray(schedule) && schedule.length > 0 && !inContractSession(schedule, 'trade', new Date(minute * 60000))
}
