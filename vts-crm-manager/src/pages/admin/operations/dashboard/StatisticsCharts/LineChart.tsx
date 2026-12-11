import { useModel } from '@umijs/max'
import ReactECharts from 'echarts-for-react'
import { observer } from 'mobx-react'
import { useEffect, useMemo, useRef, useState } from 'react'

import { DEFAULT_PRECISION } from '@/constants'
import { useTheme } from '@/context/themeProvider'
import { formatTime } from '@/utils'
import { numberFormatUnit } from '@/utils/number'

import { formatNum } from '../..'
import { showTypes } from './chartConfig'

type IProps = {
  data: CrmTrading.StatisticsDayItem[]
  // showType: { label: string; value: string; [key: string]: any }[] // 多选
  showType: string
}

function LineChart({ data, showType }: IProps) {
  const { theme } = useTheme()
  const isDark = theme === 'dark'
  const [options, setOptions] = useState<any>({})
  const instance = useRef<any>(null)
  const { sidebarCollapsed } = useModel('global')

  const keys = [showTypes?.[showType]?.value] // 单选
  const raw = showTypes?.[showType]?.raw

  const dataSource = useMemo(() => {
    return [...data].reverse()
  }, [data])

  // 找到 data 中最大的值
  const [maxValue, minValue, hasNegative, hasPositive, hasFloat] = useMemo(() => {
    let values: number[] = []
    keys.forEach((key) => {
      values.push(...dataSource.map((item) => Number(item[key] ?? 0)))
    })

    return [
      Math.max(...values),
      Math.min(...values),
      values.some((value) => value < 0),
      values.some((value) => value > 0),
      values.some((value) => value !== 0 && value !== Math.floor(value))
    ]
  }, [dataSource, keys])

  const series = useMemo(() => {
    return (
      // 多选
      // showType?.map((item) => ({
      //   name: item.label,
      //   type: 'line',
      //   stack: 'Total',
      //   smooth: true,
      //   showSymbol: false,
      //   data: dataSource.map((i) => i?.[item.value] ?? 0)
      // })) || []

      // 单选
      showType
        ? [
            {
              name: showTypes[showType].label,
              type: 'line',
              stack: 'Total',
              smooth: true,
              showSymbol: false,
              data: dataSource.map((i) => i?.[showTypes[showType].value] ?? 0),
              itemStyle: {
                color: '#5462F1'
              }
            }
          ]
        : []
    )
  }, [showType, dataSource])

  const hasShowType = useMemo(() => {
    return showType?.length > 0
  }, [showType])

  useEffect(() => {
    // 截取最近14条
    // const dataSource = [...data].reverse()

    setOptions({
      tooltip: {
        trigger: 'axis',
        backgroundColor: isDark ? '#162032' : '#ffffff',
        borderColor: isDark ? '#243247' : '#e2e8f0',
        borderWidth: 1,
        axisPointer: {
          type: 'shadow',
          snap: true, // Add snap to ensure the tooltip follows the mouse pointer
          z: 1, // Ensure the axisPointer is above the series
          width: 42 // Set the width of the axisPointer to 42
        },
        formatter: (params: any) => {
          const item = dataSource[params[0].dataIndex] as CrmTrading.StatisticsDayItem
          const value = params[0].value
          const textColor = isDark ? '#f1f5f9' : '#0f172a'
          const subColor = isDark ? '#94a3b8' : '#64748b'

          return `<div style="display:flex;flex-direction:column;align-items:start;width:180px;color:${textColor};gap:2px;padding:2px;">
            <span style="color:${subColor};font-size:12px;font-weight:500;">${item.showDateStr}</span>
            <div style="width:100%;display:flex;flex-direction:row;justify-content:space-between;align-items:center;">
              <span style="font-size:12px;font-weight:500;">${showTypes?.[showType]?.label}</span>
            </div>
               <span style="font-size:14px;font-weight:600; font-family: dingpro-medium;">
               ${
                 raw
                   ? formatNum(value, { precision: hasFloat ? DEFAULT_PRECISION : 0 })
                   : numberFormatUnit(value, {
                       precision: hasFloat ? DEFAULT_PRECISION : 0
                     })
               }
               </span>
          </div>`
        }
      },
      legend: {
        show: false
      },
      grid: {
        left: '3%',
        right: '3%',
        bottom: '2%',
        top: '2%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        axisLine: {
          lineStyle: {
            type: 'solid',
            color: isDark ? '#334155' : '#cbd5e1',
            width: '1'
          }
        },
        axisLabel: {
          textStyle: {
            color: isDark ? '#94a3b8' : '#64748b'
          }
        },
        data: dataSource.map((item) => formatTime(item.showDateStr, 'MM-DD'))
      },
      yAxis: {
        type: 'value',
        axisLabel: {
          color: isDark ? '#94a3b8' : '#64748b'
        },
        splitLine: {
          lineStyle: {
            color: isDark ? '#1e293b' : '#f0f0f0'
          }
        }
      },
      series: hasShowType ? series : [],
      graphic: !hasShowType
        ? {
            type: 'text',
            left: 'center',
            top: 'middle',
            style: {
              text: 'No Data Available',
              fontSize: 20,
              fill: isDark ? '#64748b' : '#aaa'
            }
          }
        : null
    })
  }, [sidebarCollapsed, series, dataSource, hasShowType, isDark])

  useEffect(() => {}, [options])

  // useEffect(() => {
  //   setTimeout(() => {
  //     // @ts-ignore
  //     const { width } = document.querySelector('.line-chart-wrapper')?.getBoundingClientRect() || {}

  //     if (width) {
  //       setWidth(width - 40)
  //     }
  //   }, 200)
  // }, [sidebarCollapsed])

  return (
    <div>
      <ReactECharts
        notMerge={true}
        lazyUpdate={true}
        option={options}
        ref={instance}
        style={{ height: 340, width: '100%', marginTop: 30 }}
      />
    </div>
  )
}

export default observer(LineChart)
