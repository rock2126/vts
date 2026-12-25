import { useSyncExternalStore } from 'react'
import { useStores } from '@/context/mobxProvider'
import { inContractSession, nextContractSessionOpen } from '../../../packages/trading-session.mjs'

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

export function formatNextOpenTime(date: Date | null): string {
  if (!date || Number.isNaN(date.getTime())) return ''
  const hh = String(date.getHours()).padStart(2, '0')
  const mm = String(date.getMinutes()).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  const mo = String(date.getMonth() + 1).padStart(2, '0')
  return `${hh}:${mm} ${dd}/${mo}`
}

export function useMarketStatus(symbol?: string) {
  const { trade } = useStores()
  const minute = useSyncExternalStore(subscribe, currentMinute, currentMinute)
  const name = symbol || trade.activeSymbolName
  const schedule = trade.symbolMapAll[name]?.symbolConf?.tradeTimeConf

  const now = new Date(minute * 60000)
  const holidayWindows = trade.holidayWindowsMap?.[name]
  const holidayEndTime = trade.holidayEndTimeMap?.[name]
  const mergedHolidayRanges = [
    ...(Array.isArray(holidayWindows) ? holidayWindows : []),
    ...(typeof holidayEndTime === 'number' && holidayEndTime > now.getTime() ? [{ startTime: now.getTime(), endTime: holidayEndTime }] : [])
  ]
  const options = mergedHolidayRanges.length ? { holidayRanges: mergedHolidayRanges } : undefined

  if (trade.holidaySymbolMap[name] === false) {
    return {
      closed: true,
      isHoliday: true,
      nextOpenTime:
        Array.isArray(schedule) && schedule.length > 0 ? (nextContractSessionOpen(schedule, 'trade', now, options) as Date | null) : null
    }
  }

  const closed = Array.isArray(schedule) && schedule.length > 0 && !inContractSession(schedule, 'trade', now)
  if (!closed) {
    return { closed: false, isHoliday: false, nextOpenTime: null as Date | null }
  }

  return {
    closed: true,
    isHoliday: false,
    nextOpenTime: nextContractSessionOpen(schedule, 'trade', now, options) as Date | null
  }
}

export function useMarketClosed(symbol?: string) {
  return useMarketStatus(symbol).closed
}
