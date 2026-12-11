import './index.less'

import { useIntl, useModel } from '@umijs/max'
import { Segmented } from 'antd'
import * as echarts from 'echarts'
import { default as EChartsReact, default as ReactECharts } from 'echarts-for-react'
import { useEffect, useMemo, useRef, useState } from 'react'

import Empty from '@/components/Base/Empty'
import { useTheme } from '@/context/themeProvider'

type IProps = {
  earningRates?: {
    date: string | undefined
    value: number | undefined
  }[]
  profitAmounts?: {
    date: string | undefined
    value: number | undefined
  }[]
}

/**
 * 累計盈虧
 */
const Cumulative = (props: IProps) => {
  const intl = useIntl()
  const { theme } = useTheme()
  const isDark = theme === 'dark'

  const [segment, setSegment] = useState<'earningRates' | 'profitAmounts'>('earningRates')

  const seriesItems = props?.[segment] || []
  const xAxis = useMemo(() => seriesItems.map((item) => item.date), [seriesItems])
  const data = useMemo(() => seriesItems.map((item) => item.value ?? 0), [seriesItems])
  const seriesLabel = intl.formatMessage({ id: segment === 'earningRates' ? 'mt.shouyilv' : 'mt.yingkuie' })

  const option = useMemo(
    () => ({
      tooltip: {
        trigger: 'axis',
        backgroundColor: isDark ? '#1e293b' : '#ffffff',
        borderColor: isDark ? '#334155' : '#e2e8f0',
        textStyle: {
          color: isDark ? '#f1f5f9' : '#0f172a'
        },
        valueFormatter: (value: any) =>
          segment === 'earningRates' ? `${Number(value ?? 0).toFixed(2)}%` : `${Number(value ?? 0).toFixed(2)} USD`
      },
      grid: {
        left: '2%',
        right: '5%',
        bottom: '4%',
        top: '10%',
        containLabel: true
      },
      xAxis: [
        {
          type: 'category',
          boundaryGap: false,
          data: xAxis,
          axisLine: {
            lineStyle: { color: isDark ? '#334155' : '#e2e8f0' }
          },
          axisLabel: {
            color: isDark ? '#94a3b8' : '#64748b'
          }
        }
      ],
      yAxis: [
        {
          type: 'value',
          axisLabel: {
            color: isDark ? '#94a3b8' : '#64748b',
            formatter: segment === 'earningRates' ? '{value}%' : '{value}'
          },
          splitLine: {
            show: true,
            lineStyle: {
              color: isDark ? 'rgba(148, 163, 184, 0.14)' : '#f0f0f0'
            }
          }
        }
      ],
      series: [
        {
          name: seriesLabel,
          type: 'line',
          smooth: true,
          lineStyle: {
            color: isDark ? '#3b82f6' : '#2563eb',
            width: 2
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: isDark ? 'rgba(59, 130, 246, 0.28)' : 'rgba(37, 99, 235, 0.24)'
              },
              {
                offset: 1,
                color: isDark ? 'rgba(59, 130, 246, 0)' : 'rgba(37, 99, 235, 0)'
              }
            ])
          },
          showSymbol: data.length <= 1,
          data
        }
      ]
    }),
    [data, xAxis, segment, seriesLabel, isDark]
  ) as echarts.EChartOption

  const chartRef = useRef<EChartsReact | null>(null)
  const { sidebarCollapsed } = useModel('global')

  useEffect(() => {
    if (chartRef.current) {
      setTimeout(() => {
        chartRef.current?.getEchartsInstance().resize()
      }, 100)
    }
  }, [sidebarCollapsed])

  return (
    <div className="leijiyingkui flex flex-col items-start gap-4 w-full">
      <Segmented<'earningRates' | 'profitAmounts'>
        options={[
          {
            value: 'earningRates',
            label: intl.formatMessage({ id: 'mt.shouyilv' })
          },
          {
            value: 'profitAmounts',
            label: intl.formatMessage({ id: 'mt.yingkuie' })
          }
        ]}
        value={segment}
        onChange={(value) => {
          setSegment(value)
        }}
      />
      {data.length > 0 ? (
        <ReactECharts ref={chartRef} option={option} style={{ height: 230, width: '100%', maxWidth: '100%' }} notMerge />
      ) : (
        <div className="w-full h-[230px] flex items-center justify-center">
          <Empty />
        </div>
      )}
    </div>
  )
}

export default Cumulative
