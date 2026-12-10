import './style.less'

import { FormattedMessage, history, useIntl } from '@umijs/max'
import classNames from 'classnames'
import _ from 'lodash'
import { useEffect, useMemo, useState } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import Hidden from '@/components/Base/Hidden'
import { useUpdateSocialStatus } from '@/hooks/useUpdateSocialStatus'
import { push } from '@/utils/navigator'

import CopyTrading from './comp/CopyTrading'
import Square from './comp/Square'
import Take from './comp/Take'

// 跟单管理
export default function copyTrading() {
  const intl = useIntl()
  const updateFollowStatus = useUpdateSocialStatus()
  const isZhTw = intl.locale === 'zh-TW'
  const isZh = intl.locale.startsWith('zh')

  // tab持久化
  const hash = history.location.hash?.replace(/^#/, '')

  const [tabKey, setTabKey] = useState(hash || 'square')

  const toSquare = () => {
    setTabKey('square')
  }

  const tabList = [
    {
      label: <FormattedMessage id="mt.gendanguangchang" />,
      key: 'square',
      icon: 'gendanguangchang', // 填写iconfont的name，不要icon-前缀
      iconWidth: 22,
      iconHeight: 22,
      component: <Square active={tabKey === 'square'} />
    },
    {
      label: <FormattedMessage id="mt.gendanguanli" />,
      key: 'copyTrading',
      icon: 'gendanguanli',
      iconWidth: 22,
      iconHeight: 22,
      component: <CopyTrading active={tabKey === 'copyTrading'} toSquare={toSquare} />
    },
    {
      label: <FormattedMessage id="mt.daidanguanli" />,
      key: 'take',
      icon: 'daidanguanli',
      iconWidth: 22,
      iconHeight: 22,
      component: <Take active={tabKey === 'take'} />
    }
  ]

  const [scrollY, setScrollY] = useState(0)
  const fadeHeight = 72 // 当滚动条向下移动 fadeHeight 的时候 banner 收起

  const hideBanner = useMemo(() => scrollY >= fadeHeight, [scrollY])

  const handleScroll = _.debounce(
    () => {
      // 获取滚动条距离视口顶部的高度
      const scrollTop = window.scrollY || document.documentElement.scrollTop
      setScrollY(scrollTop)
    },
    50,
    {
      leading: true,
      trailing: true
    }
  )

  useEffect(() => {
    // 绑定滚动事件
    window.addEventListener('scroll', handleScroll)

    // 更新賬號的跟單狀態
    updateFollowStatus()

    // 清除滚动事件监听器
    return () => {
      window.removeEventListener('scroll', handleScroll)
    }
  }, [])

  return (
    <PageContainer
      pageBgColorMode="white"
      fluidWidth
      tabList={tabList}
      tabPersistence={true}
      renderHeader={() => (
        <div
          className={classNames([
            'copy-trading-banner w-full mb-5.5 cursor-pointer min-h-[84px] px-5 md:px-7 py-4 flex items-center justify-between gap-4',
            hideBanner && 'animate-fade-out-up'
          ])}
          onClick={() => push('/copy-trading/apply')}
        >
          <div className="copy-trading-banner-glow" />
          <svg
            className="pointer-events-none absolute right-0 top-0 h-full w-[380px] opacity-20"
            viewBox="0 0 380 96"
            fill="none"
            preserveAspectRatio="none"
          >
            <path
              d="M20 84L96 52L162 64L244 26L302 38L372 8"
              stroke="#baf640"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
            <path d="M20 84L96 52L162 64L244 26L302 38L372 8V96H20V84Z" fill="url(#copyBannerArea)" />
            <defs>
              <linearGradient id="copyBannerArea" x1="196" y1="8" x2="196" y2="96" gradientUnits="userSpaceOnUse">
                <stop stopColor="#baf640" stopOpacity="0.45" />
                <stop offset="1" stopColor="#baf640" stopOpacity="0" />
              </linearGradient>
            </defs>
          </svg>

          <div className="relative z-10 flex items-center gap-4 min-w-0">
            <div className="w-12 h-12 rounded-2xl bg-[#baf640] text-[#111618] flex items-center justify-center shrink-0 shadow-[0_0_24px_rgba(186,246,64,0.35)]">
              <svg
                width="24"
                height="24"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2.1"
                strokeLinecap="round"
                strokeLinejoin="round"
              >
                <circle cx="12" cy="12" r="9" />
                <path d="M14.8 9.2c-.5-1-1.5-1.5-2.8-1.5-1.6 0-2.7.8-2.7 2 0 1.2.9 1.7 2.8 2.1 1.9.4 2.9 1 2.9 2.3 0 1.3-1.2 2.2-3 2.2-1.5 0-2.6-.6-3.1-1.6" />
                <path d="M12 6.2v11.6" />
              </svg>
            </div>

            <div className="flex flex-col gap-1 min-w-0">
              <div className="flex items-center gap-2">
                <span className="inline-flex items-center px-2 py-0.5 rounded-md bg-[rgba(186,246,64,0.14)] border border-[rgba(186,246,64,0.32)] text-[#baf640] text-[11px] font-semibold tracking-wide">
                  {isZhTw ? '百日激勵計劃' : isZh ? '百日激励计划' : 'PARTNER PROGRAM'}
                </span>
              </div>
              <div className="text-white text-[15px] md:text-[18px] font-bold leading-snug tracking-tight truncate">
                {isZhTw ? (
                  <>
                    代理人100日，百萬富翁計劃，最高獲得 <span className="text-[#baf640] font-extrabold">20,000U</span> 獎勵
                  </>
                ) : isZh ? (
                  <>
                    代理人100日，百万富翁计划，最高获得 <span className="text-[#baf640] font-extrabold">20,000U</span> 奖励
                  </>
                ) : (
                  <>
                    100-Day Partner Program — Earn up to <span className="text-[#baf640] font-extrabold">20,000 USDT</span> in Rewards
                  </>
                )}
              </div>
            </div>
          </div>

          <button
            type="button"
            className="copy-trading-banner-cta relative z-10"
            onClick={(e) => {
              e.stopPropagation()
              push('/copy-trading/apply')
            }}
          >
            <span>
              <FormattedMessage id="mt.lijicanjia" />
            </span>
            <svg
              className="copy-trading-banner-cta-arrow"
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2.3"
              strokeLinecap="round"
              strokeLinejoin="round"
            >
              <path d="M5 12h14" />
              <path d="m13 6 6 6-6 6" />
            </svg>
          </button>
        </div>
      )}
      headerWrapperStyle={{ height: hideBanner ? 50 : 160, transition: 'height 0.25s linear' }}
      onChangeTab={(activeKey) => {
        setTabKey(activeKey)
      }}
      tabActiveKey={tabKey}
    >
      <div className="pb-[26px]">
        {tabList.map((item, idx) => (
          <Hidden show={item.key === tabKey} key={idx}>
            {item.component}
          </Hidden>
        ))}
      </div>
    </PageContainer>
  )
}
