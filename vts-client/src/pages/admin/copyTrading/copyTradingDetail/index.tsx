import { PageLoading } from '@ant-design/pro-components'
import { FormattedMessage, useIntl, useLocation, useModel, useParams } from '@umijs/max'
import { useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react'

import Button from '@/components/Base/Button'
import Iconfont from '@/components/Base/Iconfont'
import { ModalLoading } from '@/components/Base/Lottie/Loading'
import { CURRENCY } from '@/constants'
import { useStores } from '@/context/mobxProvider'
import { useUpdateSocialStatus } from '@/hooks/useUpdateSocialStatus'
import { IOrderTakerState } from '@/models/takers'
import { getTradeSocialFollowerDetail, postTradeSocialFollowerClose } from '@/services/api/tradeSocial/subscriber'
import { getTradeSocialLeadDetail } from '@/services/api/tradeSocial/lead'
import { colorTextPrimary } from '@/theme/theme.config'
import { message } from '@/utils/message'
import { push } from '@/utils/navigator'

import AccountSelectFull from '../comp/AccountSelectFull'
import { CardContainer } from '../comp/CardContainer'
import Cumulative from '../comp/CardContainer/Cumulative'
import { Performance } from '../comp/CardContainer/Performance'
import Preferences from '../comp/CardContainer/Preferences'
import CopyTradingDatas from '../comp/CopyTradingDatas'
import { Introduction } from '../comp/Introduction'
import NoAccountModal from '../comp/NoAccountModal'
import TabsTable from '../comp/TabsTable'
import TradingSettingModal from '../comp/TradingSettingModal'
import EndModal from './EndModal'
import { defaultTaker, mockNotifications } from './mock'
import { useOverview } from './useOverview'
import { useTabsConfig } from './useTabsConfig'

export default function copyTradingDetail() {
  const intl = useIntl()
  const { setPageBgColor } = useModel('global')

  const updateFollowStatus = useUpdateSocialStatus()

  useLayoutEffect(() => {
    updateFollowStatus()
  }, [])

  const { trade } = useStores()
  const currentAccountInfo = trade.currentAccountInfo

  const params = useParams()
  const { id } = params
  const location = useLocation()
  const loadingRef = useRef<any>()

  const [loading, setLoading] = useState(false)

  useEffect(() => {
    const query = new URLSearchParams(location.search)
    // query.get('state') && setTakeState(Number(query.get('state')) as IOrderTakerState)
    const followerId = query.get('followerId')
    followerId && setFollowerId(followerId)
  }, [location])

  const [takeState, setTakeState] = useState<IOrderTakerState>(1)
  const [taker, setTaker] = useState<TradeSocialLead.LeadDetailItem | null>(defaultTaker)
  const [followerId, setFollowerId] = useState<string | undefined>(undefined)
  const [trader, setTrader] = useState<TradeSocialFollower.FollowDetailItem | null>(null)

  useEffect(() => {
    if (followerId) {
      setLoading(true)
      getTradeSocialFollowerDetail({
        followerId
      })
        .then((res) => {
          if (res.success) {
            setTrader(res.data as TradeSocialFollower.FollowDetailItem)
          }
        })
        .finally(() => {
          setLoading(false)
        })
    }
  }, [followerId])

  useEffect(() => {
    if (trader && !trader.endTime) {
      setTakeState(3)
    }
  }, [trader])

  useEffect(() => {
    // 得到 takeId 之后去请求后端数据
    // setTaker(defaultTaker)

    getTradeSocialLeadDetail({
      leadId: String(id)
    }).then((res) => {
      // @ts-ignore
      if (res.success) setTaker(res.data)
    })
  }, [])

  useEffect(() => {
    // 设置当前页背景颜色
    setPageBgColor('#fff')
  }, [])

  const handleSelectAccount = (value: string) => {
    console.log(`selected ${value}`)
  }

  // 系統通知
  const notifications = mockNotifications

  const {
    items: tabs,
    items2: tabs2,
    onChange
  } = useTabsConfig({
    leadId: String(id),
    followerId: String(followerId || trader?.followerId || ''),
    defaultTabKey: takeState === 3 ? '1' : '2'
  })

  const tab = useMemo(() => (takeState === 3 ? tabs : tabs2), [takeState, tabs2, tabs])

  // 无账号提示弹窗
  const [openTips, setOpenTips] = useState(false)
  const onOpenChangeTips = (val: boolean) => setOpenTips(val)

  // 跟单配置弹窗
  const [openSetting, setOpenSetting] = useState(false)
  const onOpenChangeSetting = (val: boolean) => setOpenSetting(val)

  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const ableList = useMemo(
    () => currentUser?.accountList?.filter((item) => item.status === 'ENABLE').filter((item) => item.groupName === taker?.groupName) || [],
    [currentUser, taker?.groupName]
  )
  const onFollow = (takerState: IOrderTakerState, readonly?: boolean) => {
    if (readonly !== undefined) setReadonly(readonly)

    if (takerState === 1 || takerState === 3) {
      if (!readonly && ableList.length === 0) {
        setOpenTips(true)
        return
      }

      setOpenSetting(true)
    }
  }

  const {
    statistics,
    profitStatistics: { earningRates, profitAmounts },
    symbolStatistics,
    dateRange1,
    setDateRange1,
    dateRange2,
    setDateRange2,
    dateRange3,
    setDateRange3,
    timeRangeOptions
  } = useOverview({ id })

  const onEnd = (followerId: string | undefined) => {
    // todo 跳转
    loadingRef.current?.show()

    if (!followerId) {
      message.error(intl.formatMessage({ id: 'mt.caozuoshibai' }))
      return
    }

    setTimeout(() => {
      postTradeSocialFollowerClose({
        followerId
      })
        .then((res) => {
          if (res.success) {
            message.success(intl.formatMessage({ id: 'mt.caozuochenggong' }))
            // 刷新页面
            window.location.reload()
          }
        })
        .finally(() => {
          loadingRef.current?.close()
        })
    }, 300)
  }

  const [readonly, setReadonly] = useState(false)

  const onConfirm = (res: Record<string, any>) => {
    onOpenChangeSetting(false)
    // 刷新账号列表的跟单状态
    updateFollowStatus(true)
    push(`/copy-trading/detail/${res.leadId}?followerId=${res.followerId}`)
  }

  return (
    <div style={{ background: 'linear-gradient(180deg, #F7FDFF 0%, #FFFFFF 25%, #FFFFFF 100%)' }} className="min-h-screen">
      {loading && (
        <div className=" flex justify-center items-center h-full w-full absolute top-0 left-0">
          <PageLoading />
        </div>
      )}
      <div className="max-w-[1332px] px-4 mx-auto mt-6">
        <div className="flex items-center">
          <div className="flex items-center w-full gap-x-5">
            <Button
              height={56}
              type="default"
              style={{
                width: 148,
                borderRadius: 12
              }}
              onClick={() => history.back()}
            >
              <div className="flex items-center">
                <img src="/img/uc/arrow-left.png" width={40} height={40} />
                <Iconfont name="daidan" width={22} height={22} hoverColor={colorTextPrimary} />
                <div className="text-[20px] font-bold">
                  <FormattedMessage id="mt.gendan" />
                </div>
              </div>
            </Button>

            <AccountSelectFull
              leadId={String(id)}
              onClick={(item) => {
                push(`/copy-trading/detail/${item.leadId}`)
              }}
            />
          </div>
        </div>
        <div className="mt-10">
          {/* 头部 */}
          <div className="flex items-start justify-between md:gap-4 gap-2">
            <div className="flex flex-col gap-9">
              {/* 帶單人信息 */}
              <div className="flex flex-col gap-6">
                <div className="flex flex-col items-start gap-5">
                  {/* 介绍 */}
                  <Introduction avatar={taker?.imageUrl} name={taker?.projectName} introduction={taker?.desc} tags={taker?.tags} />
                  <CopyTradingDatas
                    datas={{
                      followerNumber: taker?.followNumber || 0,
                      createDayTotal: taker?.createDayTotal || 0,
                      profitTotal: taker?.profitTotal || 0,
                      profitSharingRatio: taker?.profitSharingRatio || 0,
                      assetRequirement: taker?.assetRequirement || 0,
                      remainingGuaranteedAmount: taker?.remainingGuaranteedAmount || 0
                    }}
                    gap="gap-18"
                  />
                </div>
              </div>
            </div>
            {/* 操作区 */}

            {taker?.openFlag === 1 ? (
              <div className="flex flex-col gap-3.5">
                {followerId && trader?.leadId === id ? (
                  <>
                    <EndModal
                      id={followerId}
                      onConfirm={onEnd}
                      trigger={
                        <Button
                          height={42}
                          type="primary"
                          danger
                          style={{
                            width: 158,
                            borderRadius: 8
                          }}
                        >
                          <div className=" flex items-center gap-1">
                            <Iconfont name="jieshudaidan" width={20} color="white" height={20} hoverColor={colorTextPrimary} />
                            <span className=" font-semibold text-base ">
                              <FormattedMessage id="mt.jieshugendan" />
                            </span>
                          </div>
                        </Button>
                      }
                    />
                    <Button
                      height={42}
                      type="primary"
                      style={{
                        width: 158,
                        borderRadius: 8,
                        backgroundColor: 'black'
                      }}
                      onClick={() => onFollow(3, true)}
                    >
                      <div className=" flex items-center gap-1">
                        <Iconfont name="gendanguanli" width={20} color="white" height={20} hoverColor={colorTextPrimary} />
                        <span className=" font-semibold text-base text-white ">
                          <FormattedMessage id="mt.shezhi" />
                        </span>
                      </div>
                    </Button>
                  </>
                ) : (
                  taker.openFlag === 1 && (
                    <Button
                      height={42}
                      type="primary"
                      style={{
                        width: 158,
                        borderRadius: 8
                      }}
                      className={`daidanzhuangtai${taker.status}`}
                      disabled={taker.status === 0}
                      onClick={() => onFollow(taker.status, false)}
                    >
                      <div className=" flex items-center font-semibold gap-1 text-base">
                        {taker.status === 2 && <Iconfont name="fire" width={15} color="white" height={20} hoverColor={colorTextPrimary} />}
                        <FormattedMessage id={`mt.daidanzhuangtai${taker.status}`} />
                      </div>
                    </Button>
                  )
                )}
              </div>
            ) : (
              <div>
                <Button
                  height={42}
                  type="primary"
                  disabled
                  style={{
                    width: 158,
                    borderRadius: 8
                  }}
                >
                  <div className=" flex items-center gap-1">
                    <span className=" font-semibold text-base ">
                      <FormattedMessage id="mt.yijieshu" />
                    </span>
                  </div>
                </Button>
              </div>
            )}
          </div>
          {/* 通知 */}
          {/* <div className="mt-7.5 mb-7">
            <Carousel dotPosition="left" items={notifications}></Carousel>
          </div> */}
          {/* 帶單表現，累計盈虧，交易偏好 */}
          <div className=" grid xl:grid-cols-3 sm:grid-cols-1 items-start gap-5 mt-7.5  ">
            <CardContainer
              title={<FormattedMessage id="mt.daidanbiaoxian" />}
              defaultValue={dateRange1}
              onChange={setDateRange1}
              options={timeRangeOptions}
            >
              <Performance datas={statistics} />
            </CardContainer>
            <CardContainer
              title={
                <>
                  <FormattedMessage id="mt.leijiyingkui" />({CURRENCY})
                </>
              }
              defaultValue={dateRange2}
              onChange={setDateRange2}
              options={timeRangeOptions}
            >
              <Cumulative
                earningRates={earningRates?.map((i) => ({
                  date: i.date,
                  value: i.earningRate
                }))}
                profitAmounts={profitAmounts?.map((i) => ({
                  date: i.date,
                  value: i.profitAmount
                }))}
              />
            </CardContainer>
            <CardContainer
              title={<FormattedMessage id="mt.jiaoyipianhao" />}
              defaultValue={dateRange3}
              onChange={setDateRange3}
              options={timeRangeOptions}
            >
              <Preferences datas={symbolStatistics} />
            </CardContainer>
          </div>
          {/* 表格数据 */}
          <div className="mt-9 border border-gray-150 rounded-2xl px-5 bg-white">
            <TabsTable items={tab} onChange={onChange} />
          </div>
        </div>
      </div>
      {/* <Footer /> */}
      <NoAccountModal open={openTips} onOpenChange={onOpenChangeTips} />
      <TradingSettingModal
        leadId={String(id)}
        followerId={followerId}
        open={openSetting}
        readonly={readonly}
        onOpenChange={onOpenChangeSetting}
        onConfirm={onConfirm}
      />

      <ModalLoading
        ref={loadingRef}
        title={intl.formatMessage({ id: 'mt.jieshugendan' })}
        tips={intl.formatMessage({ id: 'mt.jieshugendanzhong' })}
      />
    </div>
  )
}
