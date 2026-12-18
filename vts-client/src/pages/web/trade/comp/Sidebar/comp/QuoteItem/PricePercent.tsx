import { formatQuotePercent } from '@/utils/quotePrices'
import { useTheme } from '@/context/themeProvider'
import { useCurrentQuote } from '@/hooks/useCurrentQuote'
import { gray } from '@/theme/theme.config'
import { formatNum } from '@/utils'
import { Col } from 'antd'
import dayjs from 'dayjs'
import { observer } from 'mobx-react'
import { Fragment, useEffect, useRef } from 'react'

type IProps = {
  symbol: string
  closed: boolean
}

function OptimizedPricePercent({ symbol, closed }: IProps) {
  const { theme } = useTheme()
  const { isDark, up: upColor, down: downColor } = theme
  const res = useCurrentQuote(symbol)

  const bid = closed ? res?.closingQuote?.bid : res?.bid
  const ask = closed ? res?.closingQuote?.ask : res?.ask
  const time = closed && res?.closingQuote ? dayjs(res.closingQuote.time).format('YYYY-MM-DD HH:mm:ss') : undefined
  const percent = closed ? res?.closedMarket.percent : res?.percent

  // 使用ref来控制动画，而不是重创建DOM
  const bidRef = useRef<HTMLDivElement>(null)
  const askRef = useRef<HTMLDivElement>(null)

  // 计算状态（休市时冻结为中性灰态，不触发红绿跳动）
  let bidColor: 'up' | 'down' | 'same' | 'closed' = closed ? 'closed' : 'same'
  let askColor: 'up' | 'down' | 'same' | 'closed' = closed ? 'closed' : 'same'

  if (!closed && res?.hasQuote && res?.quotes?.size > 0) {
    bidColor = res?.bidDiff === 0 ? 'same' : res?.bidDiff > 0 ? 'up' : 'down'
    askColor = res?.askDiff === 0 ? 'same' : res?.askDiff > 0 ? 'up' : 'down'
  }

  // 使用effect来触发动画，而不是通过重创建组件
  useEffect(() => {
    if (!closed && bidRef.current && bidColor !== 'same' && bidColor !== 'closed') {
      bidRef.current.style.animation = 'none'
      // 强制重排
      bidRef.current.offsetHeight
      bidRef.current.style.animation = `flash${bidColor === 'up' ? 'Up' : 'Down'} 800ms ease-out`
    }
  }, [closed, res?.bidDiff, bidColor])

  useEffect(() => {
    if (!closed && askRef.current && askColor !== 'same' && askColor !== 'closed') {
      askRef.current.style.animation = 'none'
      askRef.current.offsetHeight
      askRef.current.style.animation = `flash${askColor === 'up' ? 'Up' : 'Down'} 800ms ease-out`
    }
  }, [closed, res?.askDiff, askColor])

  const getBoxStyle = (colorType: 'up' | 'down' | 'same' | 'closed') => {
    const baseStyle = {
      borderRadius: '4px',
      overflow: 'hidden',
      fontSize: '13px',
      lineHeight: '16px',
      padding: '2px 6px',
      width: '74px',
      height: '22px',
      display: 'flex',
      alignItems: 'center',
      fontWeight: 500
    }

    switch (colorType) {
      case 'closed':
        return {
          ...baseStyle,
          backgroundColor: isDark ? '#252a32' : '#eef0f3',
          color: isDark ? '#b2bfcc' : '#596472',
          border: `1px solid ${isDark ? '#333a45' : '#e2e5ea'}`
        }
      case 'up':
        return {
          ...baseStyle,
          backgroundColor: upColor,
          color: 'white'
        }
      case 'down':
        return {
          ...baseStyle,
          backgroundColor: downColor,
          color: 'white'
        }
      default:
        return {
          ...baseStyle,
          backgroundColor: isDark ? gray[720] : gray[50],
          color: 'var(--color-text-primary)',
          border: `1px solid ${isDark ? gray[575] : gray[130]}`
        }
    }
  }

  return (
    <Fragment>
      <Col className="flex pl-2" span={6}>
        <div ref={bidRef} title={time} style={getBoxStyle(bidColor)}>
          {bid ? formatNum(bid) : '--'}
        </div>
      </Col>
      <Col className="flex" span={6}>
        <div ref={askRef} title={time} style={getBoxStyle(askColor)}>
          {ask ? formatNum(ask) : '--'}
        </div>
      </Col>
      <Col span={4} className="flex flex-col items-end pr-2">
        <div
          style={
            closed
              ? {
                  fontSize: '11.5px',
                  fontWeight: 500,
                  textAlign: 'center',
                  lineHeight: '18px',
                  padding: '1px 6px',
                  borderRadius: '4px',
                  backgroundColor: isDark ? '#2d333d' : '#eef0f3',
                  color: isDark ? '#cbd5e1' : '#596472'
                }
              : {
                  fontSize: '12px',
                  fontWeight: 500,
                  textAlign: 'right',
                  color: Number(percent) > 0 ? upColor : Number(percent) < 0 ? downColor : 'var(--color-text-primary)'
                }
          }
        >
          {formatQuotePercent(percent)}
        </div>
      </Col>
    </Fragment>
  )
}

export default observer(OptimizedPricePercent)
