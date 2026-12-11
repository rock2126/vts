/* eslint-disable react/no-unknown-property */
import './index.less'

import { FormattedMessage } from '@umijs/max'
import { Statistic, StatisticProps } from 'antd'
import { FormatConfig } from 'antd/es/statistic/utils'
import { useEffect, useRef } from 'react'
import CountUp from 'react-countup'

type IProps = {
  datas: TradeSocialLead.TradeSocialLeadStatisticsItem
  time?: string
}

const formatHoldingDuration = (seconds?: number) => {
  if (seconds === null || seconds === undefined || Number.isNaN(Number(seconds)) || seconds <= 0) {
    return '--'
  }
  const total = Math.floor(seconds)
  const day = Math.floor(total / 86400)
  const hour = Math.floor((total % 86400) / 3600)
  const minute = Math.floor((total % 3600) / 60)
  const second = total % 60
  return `${day}天${hour}小时${minute}分钟${second}秒`
}

const safeNumber = (val?: number | string | null, disallowNegativeOneWhenEmpty = false, hasTrades = true) => {
  const num = Number(val ?? 0)
  if (!Number.isFinite(num)) return 0
  if (disallowNegativeOneWhenEmpty && !hasTrades && num === -1) return 0
  return num
}

const getMetricColor = (val: number) => {
  if (val > 0) return 'var(--color-green-700)'
  if (val < 0) return 'var(--color-red)'
  return 'var(--color-text-primary)'
}

const formatter: StatisticProps['formatter'] = (value, props) => {
  const num = Number(value ?? 0)
  const safeVal = Number.isFinite(num) ? num : 0
  const magnitude = Math.abs(safeVal)
  const n = magnitude >= 1 ? Math.floor(Math.log10(magnitude)) : 0
  const duration = Math.min(1.2, Math.max(0.3, 0.45 * Math.pow(1.15, n)))
  const decimals = props?.precision ?? 2

  return <CountUp {...props} end={safeVal} decimals={decimals} separator="," duration={duration} />
}

/**
 * 帶單表現
 */
export default ({ datas }: IProps) => {
  const delay = 0.1
  const hasTrades = Boolean(datas?.lastTradeTime) || Number(datas?.winRate ?? 0) > 0
  const winRate = Math.max(0, Math.min(100, safeNumber(datas?.winRate, true, hasTrades)))
  const earningRateTotal = safeNumber(datas?.earningRateTotal, true, hasTrades)
  const assetScaleTotal = Math.max(0, safeNumber(datas?.assetScaleTotal, true, hasTrades))
  const leadProfit = safeNumber(datas?.leadProfit, true, hasTrades)
  const followerProfit = safeNumber(datas?.followerProfit, true, hasTrades)
  const averageProfitRate = safeNumber(datas?.averageProfitRate, true, hasTrades)

  const containerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          if (containerRef.current) {
            containerRef.current.classList.add('daidanbiaoxian')
            observer.unobserve(containerRef.current)
          }
        }
      })
    })

    if (containerRef.current) {
      observer.observe(containerRef.current)
    }

    return () => {
      if (containerRef.current) {
        observer.unobserve(containerRef.current)
      }
    }
  }, [])

  return (
    <div className="flex flex-col gap-4" ref={containerRef}>
      <div className="flex items-baseline gap-2">
        <span className="text-sm text-secondary">
          <FormattedMessage id="mt.shenglv" />
        </span>
        <Statistic
          title={<></>}
          value={winRate}
          formatter={(val) => formatter(val, { suffix: '%' } as FormatConfig)}
          valueRender={(val) => <span className="text-xl font-medium text-primary !font-dingpro-medium">{val}</span>}
        />
      </div>

      <div className="w-full overflow-hidden rounded">
        {hasTrades ? (
          <div
            className="flex flex-row items-center gap-1"
            style={{
              transform: 'translateX(-2rem)'
            }}
          >
            <div
              className="bg-green flex-shrink-0 h-3 lv rounded"
              style={{
                width: `calc(${Math.round(winRate)}% + 2rem)`
              }}
            />
            <div
              className="h-3 bg-red flex-shrink-0 hon rounded"
              style={{
                width: `calc(${100 - Math.round(winRate)}% + 2rem)`
              }}
            />
          </div>
        ) : (
          <div className="w-full h-3 rounded" style={{ backgroundColor: 'var(--crm-surface-muted)' }} />
        )}
      </div>

      <div className="flex flex-col gap-4 w-full fade-list">
        {/* 總收益率 */}
        <div className="flex flex-row w-full justify-between items-center">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.zongshouyilv" />
          </span>
          <span>
            <Statistic
              title={<></>}
              value={earningRateTotal}
              formatter={(val) =>
                formatter(val, { prefix: earningRateTotal > 0 ? '+' : '', suffix: '%', delay: 1 * delay } as FormatConfig)
              }
              valueStyle={{
                fontSize: '1rem',
                lineHeight: '1.25rem',
                fontWeight: 500,
                color: getMetricColor(earningRateTotal)
              }}
            />
          </span>
        </div>

        {/* 带单规模 */}
        <div className="flex flex-row w-full justify-between items-center">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.guanlizichanguimo" />
            (USD)
          </span>
          <span>
            <Statistic
              title={<></>}
              value={assetScaleTotal}
              formatter={(val) => formatter(val, { delay: 2 * delay } as FormatConfig)}
              valueStyle={{
                fontSize: '1rem',
                lineHeight: '1.25rem',
                fontWeight: 500,
                color: 'var(--color-text-primary)'
              }}
            />
          </span>
        </div>

        {/* 帶單盈虧 */}
        <div className="flex flex-row w-full justify-between items-center">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.daidanyingkui" />
            (USD)
          </span>
          <span>
            <Statistic
              title={<></>}
              value={leadProfit}
              formatter={(val) => formatter(val, { prefix: leadProfit > 0 ? '+' : '', delay: 3 * delay } as FormatConfig)}
              valueStyle={{
                fontSize: '1rem',
                lineHeight: '1.25rem',
                fontWeight: 500,
                color: getMetricColor(leadProfit)
              }}
            />
          </span>
        </div>

        {/* 跟單用戶盈虧 */}
        <div className="flex flex-row w-full justify-between items-center">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.gendanyonghuyingkui" />
            (USD)
          </span>
          <span>
            <Statistic
              title={<></>}
              value={followerProfit}
              formatter={(val) => formatter(val, { prefix: followerProfit > 0 ? '+' : '', delay: 4 * delay } as FormatConfig)}
              valueStyle={{
                fontSize: '1rem',
                lineHeight: '1.25rem',
                fontWeight: 500,
                color: getMetricColor(followerProfit)
              }}
            />
          </span>
        </div>

        {/* 平均持仓周期 */}
        <div className="flex flex-row w-full justify-between items-center">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.pingjunchicangzhouqi" />
          </span>
          <span className="text-base font-medium text-primary">{formatHoldingDuration(datas?.avgHoldingSeconds)}</span>
        </div>

        {/* 最后一次交易时间 */}
        <div className="flex flex-row w-full justify-between items-center">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.shangcijiaoyi" />
          </span>
          <span className="text-base font-medium text-primary">{datas?.lastTradeTime || '--'}</span>
        </div>

        {/* 平均每筆收益率 */}
        <div className="flex flex-row w-full justify-between items-center">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.pingjunmeibishouyilv" />
          </span>
          <span>
            <Statistic
              title={<></>}
              value={averageProfitRate}
              formatter={(val) =>
                formatter(val, { prefix: averageProfitRate > 0 ? '+' : '', suffix: '%', delay: 5 * delay } as FormatConfig)
              }
              valueStyle={{
                fontSize: '1rem',
                lineHeight: '1.25rem',
                fontWeight: 500,
                color: getMetricColor(averageProfitRate)
              }}
            />
          </span>
        </div>
      </div>
    </div>
  )
}
