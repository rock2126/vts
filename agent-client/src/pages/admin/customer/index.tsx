import { ActionType, ProCard } from '@ant-design/pro-components'
import { FormattedMessage, getIntl, useIntl } from '@umijs/max'
import { Button, Divider } from 'antd'
import classNames from 'classnames'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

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
import { DEFAULT_CURRENCY_DECIMAL, SOURCE_CURRENCY } from '@/constants'
import { getEnum } from '@/constants/enum'
import { useEnv } from '@/context/envProvider'
import { useTheme } from '@/context/themeProvider'
import { View } from '@/pages/webapp/components/Base/View'
import { getAgentDataCount, getSubUserList, getUserPageList } from '@/services/api/agent'
import { PullToRefresh } from 'antd-mobile'
import BaseLevelRebateModal from './comp/BaseLevelRebateModal'
import EditModal from './comp/EditModal'
import { getColumns } from './tableConfig'

import { stores, useStores } from '@/context/mobxProvider'
import Empty from '@/pages/webapp/components/Base/List/Empty'
import End from '@/pages/webapp/components/Base/List/End'
import GetMore from '@/pages/webapp/components/Base/List/GetMore'
import { cn } from '@/utils/cn'
import { message } from '@/utils/message'
import { push } from '@/utils/navigator'
import { MinusCircleOutlined, PlusCircleOutlined } from '@ant-design/icons'
import { observer } from 'mobx-react'
import VirtualList from 'rc-virtual-list'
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

/**
 * 递归查找树中指定 id 的节点
 * @param data 树形数据
 * @param id 要查找的节点 id
 * @returns 找到的节点或 undefined
 */
export const findNodeById = <T extends { id: number; children?: T[] }>(data: T[], id: number): T | null => {
  for (const item of data) {
    if (item.id === id) {
      return item
    }

    if (item.children && item.children.length > 0) {
      const found = findNodeById(item.children, id)
      if (found) {
        return found
      }
    }
  }

  return null
}

function Customer() {
  const { theme } = useTheme()
  const { isMobileOrIpad, isIpad, isMobile, isPc } = useEnv()
  const intl = useIntl()
  const actionRef = useRef<ActionType>()
  const userRef = useRef<any>(null)
  const [popupBreadcrumbItems, setPopupBreadcrumbItems] = useState<any>([])
  const [cardInfo, setCardInfo] = useState({} as Agent.UsersInfo)
  const [isViewItem, setIsViewItem] = useState(false)

  const [expandedRowKeys, setExpandedRowKeys] = useState<any>([])
  const [loadedChildren, setLoadedChildren] = useState<Record<string, any>>({})

  const [sta, seStatistic] = useState<Agent.AgentDataCountListItem>([])

  const [data, setData] = useState<Agent.UsersInfo[]>([])
  const [detailId, setDetailId] = useState<number>(-1)

  const detailData = useMemo(() => {
    return findNodeById(data, detailId)
  }, [data, detailId])

  const [total, setTotal] = useState(0)
  const [current, setCurrent] = useState(1)
  const size = useMemo(() => (isMobileOrIpad ? 5 : 10), [isMobileOrIpad])

  const updateDataSource = (targetId: string, newChildren: any) => {
    let newItem: Agent.UsersInfo = {
      id: -1
    }
    const traverse = (data: any) => {
      return data.map((item: any) => {
        if (item.id === targetId) {
          newItem = { ...item, children: newChildren }
          return newItem
        }
        if (item?.children) {
          return { ...item, children: traverse(item.children) }
        }
        return item
      })
    }
    setData(traverse(data))
    return newItem
  }

  const loadChildren = async (record: any) => {
    const _res = await getSubUserList({ userId: record.id })
    return updateDataSource(record.id, _res.data)
  }

  const onExpand = async (expanded: boolean, record: any) => {
    if (expanded && !loadedChildren[record.id]) {
      const newItem = await loadChildren(record)

      // 打开弹窗，并选中当前行
      isMobileOrIpad && handleOpenPopup(newItem)
    }

    setExpandedRowKeys(expanded ? [...expandedRowKeys, record.id] : expandedRowKeys.filter((k: any) => k !== record.id))
  }

  // 查询数据
  const onQuery = async (values: Agent.CustomerPageListParams) => {
    getUserPageList(values).then((res) => {
      if (res.success && res.data?.records) {
        setData(isMobileOrIpad ? data.concat(res.data.records) : res.data.records)
        setTotal(res?.data?.total || 0)
      }
    })
    getAgentDataCount(values).then((res) => {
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
        label: <FormattedMessage id="a.yiyaoqingkehushu" />,
        // value: cardInfo?.directAccountNum,
        value: sta?.numberOfInvited,
        noFormatValue: true,
        icon: <Iconfont name="kehu" size={40} />
      },
      {
        label: <FormattedMessage id="a.mingxiazongkehushu" />,
        value: sta?.numberOfCustomers,
        noFormatValue: true,
        icon: <Iconfont name="mingxia" size={40} />
      },
      {
        label: (
          <span>
            <FormattedMessage id="a.jiaoyiliang" />
            &nbsp;{SOURCE_CURRENCY}
          </span>
        ),
        value: <span className={cn('text-green', String(sta?.tradeVolume).length > 8 && 'text-base leading-5')}>{sta?.tradeVolume}</span>,
        noFormatValue: true,
        icon: <Iconfont name="jiaoyiliang" size={40} />
      },
      {
        label: (
          <span className=" whitespace-nowrap text-nowrap ">
            <FormattedMessage id="a.leijichanshengyongjin" />
            &nbsp;{SOURCE_CURRENCY}
          </span>
        ),
        noFormatValue: true,
        value: (
          <span
            className={cn(
              Number(sta?.accumulatedCommission) > 0 ? 'text-green' : Number(sta?.accumulatedCommission) < 0 ? 'text-red' : '',
              String(sta?.accumulatedCommission).length > 8 && 'text-base leading-5'
            )}
          >
            {formatNum(sta?.accumulatedCommission, { precision: DEFAULT_CURRENCY_DECIMAL })}
          </span>
        ),
        icon: <Iconfont name="yongjin" size={40} />
      },
      {
        label: (
          <span>
            <FormattedMessage id="a.zongrujin" />
            &nbsp;{SOURCE_CURRENCY}
          </span>
        ),
        value: (
          <span className={cn('text-green', String(sta?.totalDeposit).length > 8 && 'text-base leading-5')}>
            {formatNum(sta?.totalDeposit, { precision: DEFAULT_CURRENCY_DECIMAL })}
          </span>
        ),
        noFormatValue: true,
        icon: <Iconfont name="rujin" size={40} />
      },
      {
        label: (
          <span>
            <FormattedMessage id="a.zongchujin" />
            &nbsp;{SOURCE_CURRENCY}
          </span>
        ),
        value: (
          <span
            className={cn(
              Number(sta?.totalWithdrawal) > 0 ? 'text-green' : Number(sta?.totalWithdrawal) < 0 ? 'text-red' : '',
              String(sta?.totalWithdrawal).length > 8 && 'text-base leading-5'
            )}
          >
            {formatNum(sta?.totalWithdrawal, { precision: DEFAULT_CURRENCY_DECIMAL })}
          </span>
        ),
        noFormatValue: true,
        icon: <Iconfont name="chujin" size={40} />
      },
      {
        label: (
          <span>
            <FormattedMessage id="a.jingrujin" />
            &nbsp;{SOURCE_CURRENCY}
          </span>
        ),
        value: (
          <span
            className={cn(
              Number(sta?.netDeposit) > 0 ? 'text-green' : Number(sta?.netDeposit) < 0 ? 'text-red' : '',
              String(sta?.netDeposit).length > 8 && 'text-base leading-5'
            )}
          >
            {formatNum(sta?.netDeposit, { precision: DEFAULT_CURRENCY_DECIMAL })}
          </span>
        ),
        noFormatValue: true,
        icon: <Iconfont name="jingrujin" size={40} />
      }
    ]
  }, [sta, intl.locale, theme])

  const StatisticCardDOM = useMemo(() => {
    return (
      <>
        {!isMobileOrIpad && (
          <StatisticCard
            style={{ width: '100%', border: '1px solid #efefef' }}
            height={90}
            subCardProps={{ ghost: true }}
            items={staticCardItems}
            needFormatValue
          />
        )}
        {isMobileOrIpad && (
          <div style={{ borderRadius: 16, border: '1px solid #efefef', overflow: 'hidden' }}>
            <StatisticCard
              subCardProps={{
                style: { width: 94, height: 50, marginBottom: 4, marginTop: 4 },
                ghost: isMobileOrIpad
              }}
              cardProps={{
                bordered: false,
                bodyStyle: {
                  overflowX: 'initial',
                  alignItems: 'baseline',
                  backgroundColor: 'white'
                }
              }}
              needFormatValue
              items={[staticCardItems[0], staticCardItems[1], staticCardItems[2], staticCardItems[4]]}
            />
            <StatisticCard
              subCardProps={{ style: { width: 94, height: 50 }, ghost: isMobileOrIpad }}
              cardProps={{
                bordered: false,
                bodyStyle: { overflowX: 'initial', backgroundColor: 'white' }
              }}
              needFormatValue
              items={[staticCardItems[5], staticCardItems[6], staticCardItems[3]]}
            />
          </div>
        )}
      </>
    )
  }, [staticCardItems])

  const haneleOpenDetailPopup = (data: Agent.UsersInfo) => {
    setDetailId(data.id)
    detailRef.current?.show()
  }

  // 打开弹窗
  const handleOpenPopup = (data: Agent.UsersInfo) => {
    if (!data) {
      message.info(intl.formatMessage({ id: 'mt.shibai' }))
      return
    }

    if (popupBreadcrumbItems.every((v: any) => v.data.id !== data.id)) {
      popupBreadcrumbItems.push({
        title: data.userName,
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
    setIsViewItem(false)
    setPopupBreadcrumbItems([])
  }

  const renderListItem = (item: Agent.UsersInfo, children = true) => {
    return (
      <div className={classNames('pl-4 pr-3 pt-3 pb-3 ')}>
        <div className="flex justify-between items-center">
          <div
            className="flex items-center"
            onClick={() => {
              if (children && item?.hasChildren) {
                setDetailId(item.id)
                // 请求子节点
                onExpand(true, item)
                setIsViewItem(false)
              }
            }}
          >
            <span className="pr-1 text-main font-bold">{item?.userName || '--'}</span>
            {children && item?.hasChildren && <Iconfont name="a-bianzu4" size={16} />}
          </div>
          <div className="text-main">{getEnum().Enum.UserType?.[item?.userType ?? '']?.text ?? ''}</div>
        </div>
        <ListItem
          left={{
            formatValue: () => (
              <span
                className="text-sm font-medium"
                style={{ color: Number(item?.realizedProfitLoss) > 0 ? theme.colors.green.DEFAULT : 'black' }}
              >
                {Number(item?.realizedProfitLoss) > 0 ? '+' : ''}
                {formatNum(item?.realizedProfitLoss)}
              </span>
            ),
            label: <FormattedMessage id="a.yishixianyingkui" />
          }}
          center={{
            formatValue: () => (
              <span className="text-sm">
                {formatNum(item?.map?.tradeVolume, { precision: 0 })}&nbsp;
                {intl.formatMessage({ id: 'mt.shou2' })}
              </span>
            ),
            label: <FormattedMessage id="a.jiaoyishoushu" />
          }}
          right={{
            formatValue: () => (
              <span
                className="text-sm font-medium"
                style={{ color: Number(item?.generateCommission) > 0 ? theme.colors.green.DEFAULT : 'black' }}
              >
                {formatNum(item?.generateCommission)}
              </span>
            ),
            label: <FormattedMessage id="a.chanshengyongjin" />
          }}
        />
        <ListItem
          left={{
            style: {
              flexDirection: 'row',
              justifyContent: 'flex-start'
            },
            value: item?.map?.netincome,
            label: <FormattedMessage id="a.kehuUID" />,
            renderItem: () => {
              return (
                <div className="flex flex-row items-end gap-2.5">
                  <span className="text-xs text-weak">
                    <FormattedMessage id="a.kehuUID" />
                  </span>
                  <span className="text-main text-sm">{item?.userUid || '--'}</span>
                </div>
              )
            }
          }}
        />

        {/* {hasChild && ( */}
        <ListItem
          style={{
            gap: 12
          }}
          left={{
            renderItem: () => {
              return (
                <Button
                  style={{
                    width: '100%',
                    height: 30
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
          center={{
            renderItem: () => {
              return (
                <Button
                  style={{
                    width: '100%',
                    height: 30
                  }}
                  onClick={() => {
                    push(`/rebate/detail/${item?.id}`)
                  }}
                >
                  <span className=" text-sm font-semibold">
                    <FormattedMessage id="a.fanyongbiaozhun" />
                  </span>
                </Button>
              )
            }
          }}
          right={{
            renderItem: () => {
              return (
                <Button
                  type="primary"
                  style={{
                    width: '100%',
                    height: 30
                  }}
                  onClick={() => {
                    stores.search.setSearchParams({
                      userUid: item.userUid
                    })
                    push(`/rebate`)
                  }}
                >
                  <span className=" text-sm font-semibold">
                    <FormattedMessage id="a.fanyongmingxi" />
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

  const editModalRef = useRef<any>(null)
  const [editRecord, setEditRecord] = useState<Agent.UsersInfo | null>(null)
  const onEdit = (record: Agent.UsersInfo | null) => {
    setEditRecord(record)
    editModalRef.current?.show()
  }

  const baseLevelRebateModalRef = useRef<any>(null)

  const onCheckRebate = (record: Agent.UsersInfo | null) => {
    if (record?.id) {
      setDetailId(record.id)

      setTimeout(() => {
        baseLevelRebateModalRef.current?.show()
      }, 50)
    }
  }

  const { search } = useStores()
  const searchParams = search.searchParams
  const getDatas = useCallback(() => {
    onQuery({
      current,
      size,
      ...searchParams
    })
  }, [searchParams, current, size])

  useEffect(() => {
    isMobileOrIpad && getDatas()
  }, [isMobileOrIpad, getDatas])

  // 加载更多
  const onEndReached = useCallback(() => {
    if (data.length < total) {
      setCurrent(current + 1)
    }
    console.log('onEnd')
  }, [data.length, total])

  const onRefresh = async () => {
    setData([])
    setTotal(0)
    setCurrent(1)
  }

  const onRemark = () => {
    console.log('onRemark')
  }

  const onConfirm = async () => {
    console.log('onConfirm')
  }

  const onSuccess = () => {
    console.log('onSuccess')
    message.info(getIntl().formatMessage({ id: 'mt.caozuochenggong' }))
    getDatas()
  }

  const detailRef = useRef<any>(null)
  return (
    <PageContainer>
      <EditModal ref={editModalRef} record={editRecord} onSuccess={onSuccess} />
      <BaseLevelRebateModal ref={baseLevelRebateModalRef} item={detailData} />
      {/* <ProLevelRebateModal ref={proLevelRebateModalRef} /> */}
      <SwitchPcOrWapLayout
        pcComponent={
          <StandardTable<Agent.UsersInfo, API.PageParams & Agent.CustomerPageListParams>
            // title={() => <FormattedMessage id="a.mingxiakehuliebiao" />}
            pageSize={size}
            pagination={{
              pageSize: size,
              total: total
            }}
            className="agent-table"
            columns={getColumns({ onEdit, onCheck: onCheckRebate })}
            tableExtraRender={(props: any, dataSource: any) => {
              return (
                <div className="flex flex-col gap-[14px]">
                  {StatisticCardDOM}
                  <div className="flex flex-row items-center self-end text-sm ">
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
            dataSource={data}
            action={{
              query: onQuery
            }}
            expandable={{
              onExpand: onExpand,
              indentSize: 24,
              expandIcon: ({ expanded, onExpand, record }) => {
                if (record.hasChildren) {
                  // 根据业务逻辑判断是否有子节点
                  return expanded ? (
                    <MinusCircleOutlined onClick={(e) => onExpand(record, e)} className="mr-2" />
                  ) : (
                    <PlusCircleOutlined onClick={(e) => onExpand(record, e)} className="mr-2" />
                  )
                }
                return null
              }
            }}
            rowKey="id" // 注意key不能相同
          />
        }
        wapComponent={
          <div className="mt-2">
            <div className="flex justify-between items-center">
              <span className=" text-[#051c2c] text-base font-medium">
                <FormattedMessage id="a.mingxiakehuliebiao" />
              </span>

              <div
                className="flex flex-row items-center text-sm"
                onClick={() => {
                  push('/search/customer?redirect=/customer')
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

              <div className="flex flex-row items-center self-end text-sm pt-3 pb-2.5">
                <Iconfont name="biaoshi" size={14} />
                &nbsp;
                <span className="">
                  <FormattedMessage id="a.jiaoyishujujichudanwei" />
                  &nbsp;{SOURCE_CURRENCY}
                </span>
              </div>
              {data.length > 0 ? (
                <View
                  className={cn('pt-2 mb-[100px]')}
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
                    {(item: Agent.UsersInfo) => {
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
            {detailData?.username || detailData?.account}
            <FormattedMessage id="a.mingxiakehuliebiao" />
          </span>
        }
      >
        {/* 点击查看展开的数据 */}
        {isViewItem && detailData?.id && renderListItem(detailData, false)}
        {/* 点击用户列表查看子级列表 */}
        {detailData?.children?.length && !isViewItem && (
          <StandardTable<Agent.UsersInfo, API.PageParams>
            bordered={false}
            expandable={{
              onExpand: onExpand,
              indentSize: 24,
              expandIcon: ({ expanded, onExpand, record }) => {
                if (record.hasChildren) {
                  // 根据业务逻辑判断是否有子节点
                  return expanded ? (
                    <MinusCircleOutlined onClick={(e) => onExpand(record, e)} className="mr-2" />
                  ) : (
                    <PlusCircleOutlined onClick={(e) => onExpand(record, e)} className="mr-2" />
                  )
                }
                return null
              }
            }}
            columns={[
              {
                dataIndex: 'userName',
                hideInSearch: true, // 在 table的查询表单 中隐藏
                ellipsis: false,
                className: ' flex flex-row items-center',
                fieldProps: {
                  placeholder: ''
                },
                formItemProps: {
                  label: '' // 去掉form label
                },
                width: 100
              },
              {
                key: 'option',
                align: 'right',
                width: 80,
                fixed: 'right',
                render: (text, record: any, _, action) => (
                  <Button
                    className="justify-self-end"
                    onClick={() => {
                      setDetailId(record.id)
                      handleOpenPopup(record)
                      setIsViewItem(true)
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
            dataSource={detailData?.children || []}
            rowKey="id" // 注意key不能相同
          />
        )}
      </Popup>
      {/* 移动端： 详情信息 */}
      <PopupDetail ref={detailRef} item={detailData} onConfirm={onConfirm} onSuccess={onSuccess} />
    </PageContainer>
  )
}

export default observer(Customer)
