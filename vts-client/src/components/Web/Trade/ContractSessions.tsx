import { useIntl } from '@umijs/max'
import { useEffect, useMemo, useState } from 'react'

import { transferWeekDay } from '@/constants/enum'
import { beijingSessions, beijingWeekStart, type ContractDay } from '../../../../../packages/trading-session.mjs'

function time(minute: number) {
  return [Math.floor(minute / 60), minute % 60].map((n) => String(n).padStart(2, '0')).join(':')
}

export default function ContractSessions({ schedule }: { schedule: ContractDay[] }) {
  const intl = useIntl()
  const [week, setWeek] = useState(() => beijingWeekStart())
  useEffect(() => {
    const update = () => setWeek(beijingWeekStart())
    const timer = setTimeout(update, Math.max(0, week + 7 * 86400000 - Date.now()))
    document.addEventListener('visibilitychange', update)
    return () => {
      clearTimeout(timer)
      document.removeEventListener('visibilitychange', update)
    }
  }, [week])
  const rows = useMemo(() => beijingSessions(schedule, week), [schedule, week])
  if (!rows.length) return null

  return (
    <table className="my-4 w-full text-left text-sm text-primary">
      <thead>
        <tr className="border-b border-gray-100">
          <th scope="col" className="py-2 pr-2">
            UTC+8
          </th>
          <th scope="col" className="px-2">
            {intl.formatMessage({ id: 'mt.quoteHours' })}
          </th>
          <th scope="col" className="pl-2">
            {intl.formatMessage({ id: 'pages.trade.Fetures Trade Time' })}
          </th>
        </tr>
      </thead>
      <tbody>
        {rows.map((row) => (
          <tr key={row.weekDay} className="border-b border-gray-100 align-top">
            <th scope="row" className="py-1 pr-2 font-normal">
              {transferWeekDay(row.weekDay)}
            </th>
            {(['price', 'trade'] as const).map((kind) => (
              <td key={kind} className="py-1 pl-2 tabular-nums">
                {row[kind].length
                  ? row[kind].map(([start, end]) => (
                      <div key={start} className="whitespace-nowrap">
                        {time(start)}–{time(end)}
                      </div>
                    ))
                  : '—'}
              </td>
            ))}
          </tr>
        ))}
      </tbody>
    </table>
  )
}
