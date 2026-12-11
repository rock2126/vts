import { useIntl } from '@umijs/max'
import ReactECharts from 'echarts-for-react'
import { useMemo, useRef } from 'react'

import Empty from '@/components/Base/Empty'
import { useTheme } from '@/context/themeProvider'

export default function PieChart({ datas = [] }: { datas: Record<string, any>[] }) {
  const instance = useRef<any>(null)
  const intl = useIntl()
  const { theme } = useTheme()
  const isDark = theme === 'dark'

  const data = useMemo(
    () =>
      (datas || [])
        .map((item) => ({
          value: Number(item.tradeCount ?? 0),
          name: item.symbol,
          meta: {
            profit: Number(item.profit ?? 0),
            rate: Number(item.rate ?? 0)
          }
        }))
        .filter((item) => item.name && item.value > 0)
        .sort((a, b) => b.value - a.value)
        .slice(0, 10),
    [datas]
  )

  const options = useMemo(() => {
    const primaryText = isDark ? '#f1f5f9' : '#0f172a'
    const secondaryText = isDark ? '#94a3b8' : '#64748b'
    const profitUp = isDark ? '#34d399' : '#16a34a'
    const profitDown = isDark ? '#f87171' : '#dc2626'

    return {
      tooltip: {
        trigger: 'item',
        backgroundColor: isDark ? '#1e293b' : '#ffffff',
        borderColor: isDark ? '#334155' : '#e2e8f0',
        textStyle: { color: primaryText },
        formatter: (params: any) =>
          `${params.name}<br/>${intl.formatMessage({ id: 'mt.jiaoyicishu' })}: ${params.value} (${params.percent}%)`
      },
      graphic: [
        {
          type: 'group',
          right: 10,
          top: 10,
          children: [
            {
              type: 'text',
              style: {
                text: `${intl.formatMessage({ id: 'mt.jiaoyidui' })}               ${intl.formatMessage({
                  id: 'mt.jiaoyicishu'
                })}            ${intl.formatMessage({ id: 'mt.jiaoyiyingkui' })}`,
                font: '600 12px sans-serif',
                fill: secondaryText
              },
              position: [0, 0]
            }
          ]
        }
      ],
      legend: {
        orient: 'vertical',
        right: 0,
        top: 34,
        symbolKeepAspect: true,
        formatter: function (name: string) {
          const target = data.find((item) => item.name === name)
          if (target) {
            const profitStr = `${target.meta.profit > 0 ? '+' : ''}${target.meta.profit.toFixed(2)} USD`
            const arr = [
              `{name|${name}}`,
              `{value|${target.value}}`,
              target.meta.profit >= 0 ? `{amount1|${profitStr}}` : `{amount2|${profitStr}}`
            ]
            return arr.join('')
          }
          return name
        },
        icon: 'circle',
        itemWidth: 7,
        itemHeight: 7,
        itemGap: 10,
        textStyle: {
          rich: {
            name: {
              width: 84,
              align: 'left',
              fontSize: 13,
              color: primaryText,
              fontWeight: 500,
              height: 20,
              lineHeight: 20
            },
            value: {
              width: 68,
              align: 'center',
              fontSize: 13,
              color: primaryText,
              fontWeight: 500,
              height: 20,
              lineHeight: 20
            },
            amount1: {
              width: 96,
              align: 'right',
              color: profitUp,
              fontSize: 13,
              fontWeight: 500,
              height: 20,
              lineHeight: 20
            },
            amount2: {
              width: 96,
              align: 'right',
              color: profitDown,
              fontSize: 13,
              fontWeight: 500,
              height: 20,
              lineHeight: 20
            }
          }
        }
      },
      series: [
        {
          name: '',
          type: 'pie',
          top: 32,
          radius: ['44%', '62%'],
          center: ['22%', '42%'],
          avoidLabelOverlap: false,
          label: {
            show: false,
            position: 'center',
            color: primaryText,
            formatter: (e: any) => `${e?.data?.name}\n${Number(e?.data?.meta?.rate ?? e?.percent ?? 0).toFixed(1)}%`
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 13,
              fontWeight: 'bold',
              color: primaryText
            }
          },
          labelLine: {
            show: false
          },
          data
        }
      ]
    }
  }, [data, isDark, intl])

  if (!data.length) {
    return (
      <div className="w-full h-[290px] flex items-center justify-center">
        <Empty />
      </div>
    )
  }

  return <ReactECharts option={options} ref={instance} style={{ height: 300 }} notMerge />
}
