// @ts-nocheck
import { AudioMutedOutlined, SoundOutlined } from '@ant-design/icons'
import { FormattedMessage } from '@umijs/max'
import { useNetwork, useScroll } from 'ahooks'
import { Button, Tooltip } from 'antd'
import { observer } from 'mobx-react'
import { useEffect, useRef, useState } from 'react'
import Marquee from 'react-fast-marquee'

import SignalIcon from '@/components/Base/Svg/SignalIcon'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { useSwitchSymbol } from '@/pages/webapp/hooks/useSwitchSymbol'
import { STORAGE_GET_TRADE_SOUND_MUTED, STORAGE_SET_TRADE_SOUND_MUTED } from '@/utils/storage'
import PriceItem from './PriceItem'

// 底部浮动条
function Footer() {
  const { theme } = useTheme()
  const { isDark } = theme
  const networkState = useNetwork()
  const { ws, trade, kline } = useStores()
  const { switchSymbol } = useSwitchSymbol()
  let readyState = ws.socket?.readyState || ws.readyState || 0
  const isOnline = networkState.online
  const [openTips, setOpenTips] = useState<any>(false)
  const [soundMuted, setSoundMuted] = useState<boolean>(() => STORAGE_GET_TRADE_SOUND_MUTED() === true)
  const disConnected = !isOnline || readyState === 3
  const scroll = useScroll(document)
  const isRefreshRef = useRef(false)

  const toggleSoundMuted = () => {
    setSoundMuted((prev) => {
      const next = !prev
      STORAGE_SET_TRADE_SOUND_MUTED(next)
      return next
    })
  }

  const handleRefresh = () => {
    // 行情重新建立新的连接
    ws.connect()
    // 强制刷新tradingview实例
    kline.setRefreshKlineCount()
  }

  useEffect(() => {
    // readyState 0 表示连接中 3 表示连接失败
    setOpenTips(!isOnline || readyState === 3)
  }, [isOnline])

  useEffect(() => {
    if (scroll?.top > 100) {
      setOpenTips(false)
    }
  }, [scroll])

  useEffect(() => {
    if (openTips) {
      setTimeout(() => {
        setOpenTips(false)
      }, 5000)
    }
  }, [openTips])

  useEffect(() => {
    if (disConnected && !isRefreshRef.current) {
      isRefreshRef.current = true
      // 自动刷新连接状态
      handleRefresh()
    }
  }, [disConnected])

  const CLOSED: any = {
    title: <FormattedMessage id="mt.duankailianjie" />,
    desc: <FormattedMessage id="mt.hangqingyiduankaitips" />,
    color: '--color-red-600',
    status: 3
  }

  let connectedStatusMap = isOnline
    ? {
        0: {
          title: <FormattedMessage id="mt.lianjiezhong" />,
          desc: <FormattedMessage id="mt.hangqinglianjiezhongtips" />,
          color: '--color-yellow-500',
          status: 0
        },
        1: {
          title: <FormattedMessage id="mt.lianjiezhengchang" />,
          desc: <FormattedMessage id="mt.hangqinglianjiezhengchengtips" />,
          color: '--color-green-700',
          status: 1
        },
        2: {
          title: <FormattedMessage id="mt.lianjieguanbizhong" />,
          desc: <FormattedMessage id="mt.hangqinglianjieguanbizhong" />,
          color: '--color-red-600',
          status: 2
        },
        3: CLOSED
      }[readyState]
    : CLOSED

  return (
    <div className="trade-terminal__status-bar fixed bottom-0 left-0 flex h-[26px] w-full items-center bg-primary px-5 pb-2 pt-2 border-t border-gray-60 dark:border-[var(--border-primary-color)] z-40">
      <Tooltip
        placement="topLeft"
        title={
          <span>
            {connectedStatusMap?.desc}
            {disConnected && (
              <Button type="link" onClick={handleRefresh}>
                <FormattedMessage id="common.shuaxin" />
              </Button>
            )}
          </span>
        }
        open={openTips}
        onOpenChange={(value) => {
          setOpenTips(value)
        }}
      >
        <div className="flex items-center border-r border-r-gray-200 dark:border-r-gray-700 pr-3">
          <div className="flex items-center">
            {disConnected ? (
              <img src="/img/duankailianjie.png" width={16} height={14} />
            ) : (
              <SignalIcon color={`var(${connectedStatusMap?.color})`} />
            )}
            <span className="pl-1 text-xs font-normal text-weak">{connectedStatusMap?.title}</span>
          </div>
          {/* 没有行情数据推送 */}
          {/* {!isQuotePushing && (
            <div className="flex items-center">
              <SignalIcon color={`var(--color-yellow-500)`} />
              <span className="pl-1 text-xs font-normal text-weak">
                <FormattedMessage id="mt.lianjiezhengchang" />
              </span>
            </div>
          )} */}
        </div>
      </Tooltip>
      <Tooltip title={<FormattedMessage id={soundMuted ? 'mt.tongzhishengyin_off' : 'mt.tongzhishengyin_on'} />} placement="topLeft">
        <button
          type="button"
          onClick={toggleSoundMuted}
          className="flex h-full items-center border-r border-r-gray-200 dark:border-r-gray-700 px-3 text-weak hover:text-primary bg-transparent border-0 cursor-pointer transition-colors"
          aria-label="Toggle trade notification sound"
        >
          {soundMuted ? <AudioMutedOutlined style={{ fontSize: 13 }} /> : <SoundOutlined style={{ fontSize: 13 }} />}
        </button>
      </Tooltip>
      <div className="flex h-full flex-1 items-center overflow-x-auto overflow-y-hidden">
        <Marquee pauseOnHover speed={30} gradient={isDark ? false : true}>
          {trade.symbolListAll.map((item, idx) => {
            return (
              <div key={idx} className="h-full w-[160px] flex items-center justify-center border-r border-r-gray-200 dark:border-gray-700">
                <div
                  className="flex cursor-pointer items-center"
                  onClick={() => {
                    // 切换品种
                    switchSymbol(item.symbol)
                  }}
                >
                  <div className="text-wrap text-xs font-medium text-primary py-1">{item.alias}</div>
                  <PriceItem symbol={item.symbol} />
                </div>
              </div>
            )
          })}
        </Marquee>
      </div>
    </div>
  )
}

export default observer(Footer)
