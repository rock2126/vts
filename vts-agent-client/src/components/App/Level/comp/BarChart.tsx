import { useModel } from '@umijs/max'
import { default as EChartsReact, default as ReactECharts } from 'echarts-for-react'
import { useEffect, useRef } from 'react'

type IProps = {
  value: number
  max: number
}

export default function BarChart({ value = 1, max = 4 }: IProps) {
  const option = {
    grid: {
      left: 0,
      right: 0,
      top: 0,
      bottom: 0
    },
    xAxis: {
      type: 'value',
      max: max,
      show: false // 不显示横坐标轴
    },
    yAxis: {
      type: 'category',
      data: [''],
      show: false // 不显示纵坐标轴
    },
    series: [
      {
        type: 'bar',
        data: [value],
        barWidth: 12,
        label: {
          show: false,
          position: 'right',
          formatter: `${value} / ${max}`
        },
        itemStyle: {
          // color: '#4CAF50', // 当前值颜色
          borderRadius: [8, 8, 8, 8],
          decal: {
            rotation: -Math.PI / 3,
            symbol: 'rect',
            symbolSize: 1,
            color: 'rgba(2, 2, 2, 0.1)',
            dashArrayX: [1, 0],
            dashArrayY: [4, 5]
          },
          barBorderRadius: 4,
          color: '#e9e9e9'
          // 正數是藍色，負數是橙色
          // color: (params: any) => {
          //   return new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          //     { offset: 0, color: '#5462F1' },
          //     { offset: 1, color: '#395EF3' }
          //   ])
          // }
        }
      },
      {
        type: 'bar',
        data: [max],
        barGap: '-100%', // 重叠背景条
        barWidth: 12,
        itemStyle: {
          color: 'rgba(233, 233, 233, 0.05)', // 背景颜色
          borderRadius: [8, 8, 8, 8]
        },
        z: -1
      }
    ]
  }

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
    <div className="h-[32px] w-[154px]">
      <ReactECharts notMerge={true} lazyUpdate={true} ref={chartRef} option={option} style={{ height: 32, width: '100%' }} />
    </div>
  )
}
