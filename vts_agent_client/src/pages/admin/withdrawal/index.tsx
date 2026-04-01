import { ActionType } from '@ant-design/pro-components'
import { FormattedMessage, useIntl } from '@umijs/max'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import StandardTable from '@/components/Admin/StandardTable'
import SwitchPcOrWapLayout from '@/layouts/SwitchPcOrWapLayout'
// import { exportSubordinateUserData, getDailiSubordinateUserData, getSubordinateUserDataList } from '@/services/api/agent/userStatistics'
// import { ThemeConst } from '@/theme/themeConfig'

import StatisticCard from '@/components/Admin/StatisticCard'
import Iconfont from '@/components/Base/Iconfont'
import { SOURCE_CURRENCY } from '@/constants'
import { useEnv } from '@/context/envProvider'
import { useTheme } from '@/context/themeProvider'
import { getWithdrawalRecordPageList } from '@/services/api/agent'
import { getColumns } from './tableConfig'

import Balance from '@/components/App/Balance'
import { useStores } from '@/context/mobxProvider'
import { observer } from 'mobx-react'
import PopupTips from './comp/PopupTips'
import Records from './comp/Records'

// 时间字段
export const dateFileds = ['createTime', 'endTime']

const Dot = observer(() => {
  const { search } = useStores()
  const searchParams = search.searchParams
  const show = useMemo(() => {
    return Object.entries(searchParams).some(([key, value]) => !!value)
  }, [searchParams])

  useEffect(() => {
    console.log('searchParams', searchParams)
    console.log('show', show)
  }, [show])
  return <>{show && <div className="absolute top-0 right-0 w-2 h-2 rounded-full bg-red"></div>}</>
})

export default function userDataStatistics() {
  const { theme } = useTheme()
  const { isMobileOrIpad, isIpad, isMobile, isPc } = useEnv()
  const intl = useIntl()
  const actionRef = useRef<ActionType>()
  const userRef = useRef<any>(null)
  const [popupData, setPopupData] = useState<any>({})
  const [popupBreadcrumbItems, setPopupBreadcrumbItems] = useState<any>([])
  const [isViewUserList, setIsViewUserList] = useState(false)

  const [sta, seStatistic] = useState<Agent.CommissionRecordsCount>([])
  const [data, setData] = useState<Agent.WithdrawalRecordPageListItem[]>([])
  const [total, setTotal] = useState(0)
  const [current, setCurrent] = useState(1)
  const size = useMemo(() => (isMobileOrIpad ? 5 : 10), [isMobileOrIpad])

  const [modeKey, setModeKey] = useState<'UNSETTLED' | 'SETTLED'>('SETTLED')

  // 查询数据
  const onQuery = async (values: Agent.CustomerPageListParams) => {
    getWithdrawalRecordPageList({
      ...values
    }).then((res) => {
      if (res.success && res.data?.records) {
        setData(isMobileOrIpad ? data.concat(res.data.records) : res.data.records)
        setTotal(res?.data?.total || 0)
      }
    })
    return []
  }

  // 导出
  const onExport = async (values: any) => {
    // return exportSubordinateUserData(formatAgentParams(values, dateFileds, true))
  }

  const staticCardItems = useMemo(() => {
    return [
      {
        label: (
          <span>
            <FormattedMessage id="a.jiesuanyongjin" />
            &nbsp;{SOURCE_CURRENCY}
          </span>
        ),
        // value: cardInfo?.directAccountNum,
        value: sta?.settledCommission,
        noFormatValue: true,
        icon: <Iconfont name="kehu" size={40} />
      },
      {
        label: (
          <span>
            <FormattedMessage id="a.weijiesuanyongjin" />
            &nbsp;{SOURCE_CURRENCY}
          </span>
        ),
        value: sta?.unsettledCommission,
        noFormatValue: true,
        icon: <Iconfont name="mingxia" size={40} />
      }
    ]
  }, [sta, intl.locale, theme])

  const StatisticCardDOM = useMemo(() => {
    return (
      <>
        {!isMobileOrIpad && (
          <StatisticCard style={{ width: 506 }} height={90} subCardProps={{ ghost: true }} items={staticCardItems} needFormatValue />
        )}
        {isMobileOrIpad && (
          <>
            <StatisticCard
              subCardProps={{
                style: { width: 'auto', height: isMobileOrIpad ? 50 : 66, marginBottom: 4, marginTop: 4 },
                ghost: isMobileOrIpad
              }}
              cardProps={{
                bordered: false,
                bodyStyle: { width: '100%', overflowX: 'initial', alignItems: 'baseline', backgroundColor: isMobileOrIpad ? 'white' : '' }
              }}
              needFormatValue
              items={[staticCardItems[0], staticCardItems[1]]}
            />
          </>
        )}
      </>
    )
  }, [staticCardItems])

  // 打开弹窗
  const handleOpenPopup = (data: Agent.WithdrawalRecordPageListItem) => {
    if (!popupBreadcrumbItems.some((v: any) => v.data.id === data.id)) {
      setPopupData(data)
      popupBreadcrumbItems.push({
        title: data.username || data.account,
        data
      })
      setPopupBreadcrumbItems(popupBreadcrumbItems)
    }

    // 避免重复打开弹窗
    if (!userRef?.current.isOpen) {
      userRef?.current.show()
    }
  }

  // 关闭弹窗
  const handleClosePopup = () => {
    userRef?.current.close()
    setIsViewUserList(false)
    setPopupData({})
    setPopupBreadcrumbItems([])
  }

  const { search } = useStores()
  const searchParams = search.searchParams
  const getDatas = useCallback(() => {
    onQuery({
      size,
      current,
      ...searchParams
    })
  }, [searchParams, modeKey, size, current])

  useEffect(() => {
    isMobileOrIpad && getDatas()
  }, [isMobileOrIpad, getDatas])

  // 加载更多
  const onEndReached = useCallback(() => {
    if (data.length < total) {
      setCurrent(current + 1)
    }
  }, [data.length, total])

  const onRefresh = async () => {
    setData([])
    setTotal(0)
    setCurrent(1)
  }

  const popupTipsRef = useRef<any>(null)
  return (
    <PageContainer contentClassNames="block md:flex">
      <SwitchPcOrWapLayout
        pcComponent={
          <div className="flex flex-row gap-[50px] rounded-[28px] p-[28px] bg-white ">
            <div className="flex flex-col gap-[24px] w-[445px] flex-shrink-0">
              <div className="text-xl leading-[22px] font-semibold">
                <FormattedMessage id="a.qianbaoliushui" />
              </div>
              <div className="h-[267px]">
                <Balance />
              </div>
              <div className="flex flex-col gap-2">
                <div className="text-base font-semibold">
                  <FormattedMessage id="a.wenxintishi" />
                </div>
                <div className=" text-sm text-weak">
                  <p>
                    <FormattedMessage id="a.wenxintishi1" /> <br />
                    <FormattedMessage id="a.wenxintishi2" /> <br />
                    <FormattedMessage id="a.wenxintishi21" />
                    <br />
                    <FormattedMessage id="a.wenxintishi22" />
                    <br />
                    <FormattedMessage id="a.wenxintishi23" />
                  </p>
                </div>
              </div>
            </div>
            <StandardTable<Agent.WithdrawalRecordPageListItem, API.PageParams & Agent.CustomerPageListParams>
              wrapper={false}
              style={{
                width: 1025
              }}
              // title={() => (
              //   <div className="mb-6">
              //     <FormattedMessage id="a.qianbaoliushui" />
              //   </div>
              // )}
              pageSize={size}
              className="agent-table"
              dataSource={data}
              action={{
                query: (params) => {
                  onQuery({
                    ...params,
                    size,
                    current
                  })
                }
              }}
              pagination={{
                pageSize: size,
                total: total
              }}
              columns={getColumns()}
              tableExtraRender={(props: any, dataSource: any) => {
                return (
                  <div className="flex flex-col gap-[14px]">
                    <div className="flex flex-row items-center text-sm ">
                      <Iconfont name="biaoshi" size={14} />
                      &nbsp;
                      <span className="">
                        <FormattedMessage id="a.jiaoyishujujichudanwei" />
                        &nbsp;{SOURCE_CURRENCY}
                      </span>
                    </div>
                  </div>
                )
              }}
              actionRef={actionRef}
              onExport={(values) => {
                return onExport(values)
              }}
              rowKey="id" // 注意key不能相同
            />
          </div>
        }
        wapComponent={
          <div className="mt-2">
            <div className="flex justify-between items-center">
              <span className=" text-[#051c2c] text-base font-medium">
                <FormattedMessage id="menu.withdrawal" />
              </span>
              <span className=" text-green text-base font-medium" onClick={() => popupTipsRef.current.show()}>
                <FormattedMessage id="a.wenxintishi" />
              </span>
            </div>

            <Balance style={{ aspectRatio: 351 / 248, backgroundSize: '100% 100%', marginTop: 12 }} />

            <Records onEndReached={onEndReached} onRefresh={onRefresh} total={total} data={data} />
          </div>
        }
      />
      <PopupTips ref={popupTipsRef} />
    </PageContainer>
  )
}
