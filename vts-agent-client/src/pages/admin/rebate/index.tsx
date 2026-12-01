import { ActionType, ProCard } from '@ant-design/pro-components'
import { FormattedMessage, useIntl, useSearchParams } from '@umijs/max'
import { Button, Divider } from 'antd'
import classNames from 'classnames'
import { useCallback, useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import StandardTable from '@/components/Admin/StandardTable'
import ListItem from '@/components/UI/ListItem'
import Popup from '@/components/UI/Popup'
import SwitchPcOrWapLayout from '@/layouts/SwitchPcOrWapLayout'
// import { exportSubordinateUserData, getDailiSubordinateUserData, getSubordinateUserDataList } from '@/services/api/agent/userStatistics'
// import { ThemeConst } from '@/theme/themeConfig'
import { formatNum } from '@/utils'

import StatisticCard from '@/components/Admin/StatisticCard'
import Iconfont from '@/components/Base/Iconfont'
import { SOURCE_CURRENCY } from '@/constants'
import { getEnum } from '@/constants/enum'
import { useEnv } from '@/context/envProvider'
import { useTheme } from '@/context/themeProvider'
import { View } from '@/pages/webapp/components/Base/View'
import { getCommissionRecordsCount, getCommissionRecordsPageList } from '@/services/api/agent'
import { PullToRefresh } from 'antd-mobile'
import { getColumns } from './tableConfig'

import Tabs from '@/components/Admin/Tabs'
import { useStores } from '@/context/mobxProvider'
import Empty from '@/pages/webapp/components/Base/List/Empty'
import End from '@/pages/webapp/components/Base/List/End'
import GetMore from '@/pages/webapp/components/Base/List/GetMore'
import { cn } from '@/utils/cn'
import { push } from '@/utils/navigator'
import { observer } from 'mobx-react'
import VirtualList from 'rc-virtual-list'
import { findNodeById } from '../customer'
import PopupDetail from './comp/PopupDetail'

// 时间字段
export const dateFileds = ['createTime', 'endTime']

const Dot = observer(() => {
  const { search } = useStores()
  const searchParams = search.searchParams
  const show = useMemo(() => {
    return Object.entries(searchParams).some(([key, value]) => !!value)
  }, [searchParams])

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
  const [data, setData] = useState<Agent.CommissionRecordsPageListItem[]>([])
  const [total, setTotal] = useState(0)
  const [current, setCurrent] = useState(1)
  const size = useMemo(() => (isMobileOrIpad ? 5 : 10), [isMobileOrIpad])

  const [detailId, setDetailId] = useState<number>(-1)

  const detailData = useMemo(() => {
    return findNodeById(data, detailId)
  }, [data, detailId])

  const [searchParamsPc] = useSearchParams()
  const userUid = searchParamsPc.get('userUid')
  const formRef = useRef<any>(null)

  useLayoutEffect(() => {
    if (userUid) {
      formRef.current?.setFieldsValue({
        userUid
      })
    }
  }, [userUid])

  const mode = [
    {
      label: (
        <div className="w-[84px] text-center text-base">
          <FormattedMessage id="a.jiesuanyongjin" />
        </div>
      ),
      key: 'SETTLED'
    },
    {
      label: (
        <div className="w-[84px] text-center text-base">
          <FormattedMessage id="a.weijiesuanyongjin" />
        </div>
      ),
      key: 'UNSETTLED'
    }
  ]
  const [modeKey, setModeKey] = useState<'UNSETTLED' | 'SETTLED'>('SETTLED')

  // 查询数据
  const onQuery = async (values: Agent.CustomerPageListParams) => {
    getCommissionRecordsPageList({
      ...values,
      settlementStatus: modeKey
    }).then((res) => {
      if (res.success && res.data?.records) {
        setData(isMobileOrIpad ? data.concat(res.data.records) : res.data.records)
        setTotal(res?.data?.total || 0)
      }
    })
    getCommissionRecordsCount({ ...values, settlementStatus: modeKey }).then((res) => {
      if (res.success && res.data) {
        seStatistic(res.data)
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
          <StatisticCard
            style={{ width: 506, border: '1px solid #efefef' }}
            height={90}
            subCardProps={{ ghost: true }}
            items={staticCardItems}
            needFormatValue
          />
        )}
        {isMobileOrIpad && (
          <>
            <StatisticCard
              subCardProps={{
                style: { width: 'auto', height: 50, marginBottom: 4, marginTop: 4 },
                ghost: isMobileOrIpad
              }}
              cardProps={{
                bordered: false,
                bodyStyle: {
                  width: '100%',
                  overflowX: 'initial',
                  alignItems: 'baseline',
                  backgroundColor: 'white',
                  borderRadius: 16,
                  border: '1px solid #efefef'
                }
              }}
              needFormatValue
              items={[staticCardItems[0], staticCardItems[1]]}
            />
          </>
        )}
      </>
    )
  }, [staticCardItems])

  const haneleOpenDetailPopup = (data: Agent.UsersInfo) => {
    setDetailId(data.id)
    detailRef.current?.show()
  }

  // 打开弹窗
  const handleOpenPopup = (data: Agent.CommissionRecordsPageListItem) => {
    if (!popupBreadcrumbItems.some((v: any) => v.data.id === data.id)) {
      setPopupData(data)
      popupBreadcrumbItems.push({
        title: data.userName || data.account,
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

  const renderListItem = (item: Agent.CommissionRecordsPageListItem) => {
    return (
      <div className={classNames('px-3 pt-2.5 pb-3 ')}>
        <div className="flex justify-between items-center">
          <div>
            <span className="pr-1 text-main font-bold">{item?.userName || '--'}</span>
          </div>
          <div className={cn('text-main', item.settlementStatus === 'SETTLED' ? 'text-green' : 'text-red')}>
            {getEnum().Enum.SettlementStatus?.[item.settlementStatus || '']?.text ?? ''}
          </div>
        </div>
        <ListItem
          left={{
            formatValue: () => <span className=" text-sm">{getEnum().Enum.LevelMode?.[item.levelMode || '']?.text ?? ''}</span>,
            label: <FormattedMessage id="a.jianglileixing" />
          }}
          center={{
            formatValue: () => <span className="text-sm">{getEnum().Enum.RebateType?.[item.rebateType || '']?.text ?? ''}</span>,
            label: <FormattedMessage id="a.jianglifangshi" />
          }}
          right={{
            formatValue: () => (
              <span
                style={{
                  fontSize: 14,
                  lineHeight: '16px',
                  color:
                    Number(item?.rebateCommission) > 0
                      ? theme.colors.green.DEFAULT
                      : Number(item?.rebateCommission) < 0
                        ? theme.colors.red.DEFAULT
                        : ''
                }}
              >
                {formatNum(item?.rebateCommission)}
              </span>
            ),
            label: <FormattedMessage id="a.fanyongyongjin" />
          }}
        />
        <ListItem
          left={{
            style: {
              flexDirection: 'row',
              justifyContent: 'flex-start'
            },
            renderItem: () => {
              return (
                <div className="flex flex-row items-center gap-2.5">
                  <span className="text-xs text-weak">
                    <FormattedMessage id="a.jiesuanshijian" />
                  </span>
                  <span className="text-main text-xs">{item?.settlementTime || '--'}</span>
                </div>
              )
            }
          }}
        />

        {/* {hasChild && ( */}
        <ListItem
          left={{
            style: {
              flexDirection: 'row',
              justifyContent: 'flex-start'
            },
            renderItem: () => {
              return (
                <Button
                  style={{
                    width: '100%'
                  }}
                  onClick={() => {
                    haneleOpenDetailPopup(item)
                  }}
                >
                  <span className=" text-sm font-semibold">
                    <FormattedMessage id="a.xiangxixinxi" />
                  </span>
                </Button>
              )
            }
          }}
        />
        {/* )} */}
      </div>
    )
  }

  const { search } = useStores()
  const searchParams = search.searchParams
  const getDatas = useCallback(() => {
    onQuery({
      size,
      current,
      settlementStatus: modeKey,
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

  const onConfirm = async () => {
    console.log('onConfirm')
  }

  const detailRef = useRef<any>(null)
  return (
    <PageContainer contentClassNames="block md:flex">
      <SwitchPcOrWapLayout
        pcComponent={
          <StandardTable<Agent.CommissionRecordsPageListItem, API.PageParams & Agent.CustomerPageListParams>
            // title={() => <FormattedMessage id="a.mingxiakehuliebiao" />}
            search={{
              span: 3,
              submitterColSpanProps: { span: 2 }
            }}
            pageSize={size}
            pagination={{
              pageSize: size,
              total: total
            }}
            className="agent-table"
            columns={getColumns()}
            formRef={formRef}
            tableExtraRender={(props: any, dataSource: any) => {
              return (
                <div className="flex flex-col gap-[6px]">
                  {StatisticCardDOM}
                  <div className="flex flex-row justify-between items-end border-b border-[#ececec]">
                    <Tabs
                      tabList={mode}
                      activeKey={modeKey}
                      tabBarGutter={28}
                      className="rebate"
                      tabBarStyle={{ paddingLeft: 0 }}
                      onChangeTab={(activeKey, activeLabel) => {
                        console.log('activeKey', activeKey)
                        setModeKey(activeKey as 'UNSETTLED' | 'SETTLED')
                      }}
                    />

                    <div className="text-sm text-nowrap mb-3">
                      <Iconfont name="biaoshi" size={14} />
                      &nbsp;
                      <span className="">
                        <FormattedMessage id="a.jiaoyishujujichudanwei" />
                        &nbsp;{SOURCE_CURRENCY}
                      </span>
                    </div>
                  </div>
                </div>
              )
            }}
            actionRef={actionRef}
            onExport={(values) => {
              return onExport(values)
            }}
            dataSource={data}
            action={{
              query: (params: API.PageParams & Agent.CustomerPageListParams) => {
                onQuery({
                  ...params,
                  size,
                  current,
                  settlementStatus: modeKey
                })
              }
            }}
            rowKey="id" // 注意key不能相同
          />
        }
        wapComponent={
          <div className="mt-2 mb-20">
            <div className="flex justify-between items-center">
              <span className=" text-[#051c2c] text-base font-medium">
                <FormattedMessage id="menu.rebate" />
              </span>

              <div
                className="flex flex-row items-center text-sm"
                onClick={() => {
                  push('/search/rebate?redirect=/rebate')
                }}
              >
                <div className=" relative">
                  <Dot />
                  <Iconfont name="a-bianzu3" size={20} />
                </div>
                <FormattedMessage id="a.shaixuantiaojian" />
              </div>
            </div>

            <PullToRefresh onRefresh={onRefresh}>
              <ProCard direction="column" ghost layout="center" style={{ overflowX: 'auto', marginTop: 14 }} className="pro-scroll-x">
                {StatisticCardDOM}
              </ProCard>

              <div className="flex flex-row items-center self-end text-sm pt-3 ">
                <Iconfont name="biaoshi" size={14} />
                &nbsp;
                <span className="">
                  <FormattedMessage id="a.jiaoyishujujichudanwei" />
                  &nbsp;{SOURCE_CURRENCY}
                </span>
              </div>

              <Tabs
                tabList={mode}
                activeKey={modeKey}
                tabBarGutter={28}
                className="rebate"
                tabBarStyle={{ paddingLeft: 0 }}
                onChangeTab={(activeKey, activeLabel) => {
                  console.log('activeKey', activeKey)
                  setModeKey(activeKey as 'UNSETTLED' | 'SETTLED')
                }}
              />

              <Divider style={{ marginTop: 0, marginBottom: 8 }} />
              {data.length > 0 ? (
                <View
                  className={cn('pt-2')}
                  style={{
                    backgroundColor: 'white',
                    borderRadius: 8,
                    paddingTop: 10
                  }}
                >
                  <VirtualList
                    itemKey="index"
                    data={data}
                    extraRender={() => <View>{data.length < total ? <GetMore onClick={onEndReached} /> : <End />}</View>}
                  >
                    {(item: Agent.CommissionRecordsPageListItem) => {
                      return (
                        <div>
                          {renderListItem(item)}
                          <Divider style={{ marginTop: 0, marginBottom: 0 }} />
                        </div>
                      )
                    }}
                  </VirtualList>
                </View>
              ) : (
                <View className={cn('flex flex-col items-center justify-center h-80')}>
                  <Empty />
                </View>
              )}
            </PullToRefresh>
          </div>
        }
      />
      {/* 移动端：查看用户列表子节点多级展开 */}
      <Popup
        height={'45vh'}
        ref={userRef}
        afterClose={handleClosePopup}
        title={
          <span>
            {popupData.userName || popupData.account}
            <FormattedMessage id="a.mingxiakehuliebiao" />
          </span>
        }
      >
        {/* 点击查看展开的数据 */}
        {isViewUserList && popupData.account && renderListItem(popupData)}
        {/* 点击用户列表查看子级列表 */}
        {popupData?.children?.length && !isViewUserList && (
          <StandardTable<Agent.CommissionRecordsPageListItem, API.PageParams>
            bordered={false}
            columns={[
              {
                dataIndex: 'username',
                hideInSearch: true, // 在 table的查询表单 中隐藏
                ellipsis: false,
                fieldProps: {
                  placeholder: ''
                },
                formItemProps: {
                  label: '' // 去掉form label
                },
                renderText(text, record, index, action) {
                  return record?.userName || record.account
                }
              },
              {
                key: 'option',
                align: 'right',
                width: 80,
                // fixed: 'right',
                render: (text, record: any, _, action) => (
                  <Button
                    onClick={() => {
                      handleOpenPopup(record)
                      setIsViewUserList(true)
                    }}
                    style={{ height: 28, width: 70, display: 'flex', alignItems: 'center', justifyContent: 'center' }}
                  >
                    <FormattedMessage id="common.chakan" />
                  </Button>
                )
              }
            ]}
            hideSearch
            showHeader={false}
            pagination={false}
            scroll={{ x: 300 }}
            ghost
            className="px-1 no-border"
            wrapper={false}
            dataSource={popupData?.children || []}
            rowKey="account" // 注意key不能相同
            expandable={{
              defaultExpandAllRows: false
            }}
          />
        )}
      </Popup>
      {/* 移动端： 详情信息 */}
      <PopupDetail ref={detailRef} item={detailData} onConfirm={onConfirm} />
    </PageContainer>
  )
}
