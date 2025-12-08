import Tabs from '@/components/Admin/Tabs'
import Iconfont from '@/components/Base/Iconfont'
import ListItem from '@/components/UI/ListItem'
import { SOURCE_CURRENCY } from '@/constants'
import { getEnum } from '@/constants/enum'
import { useLevel } from '@/hooks/app/useLevel'
import { View } from '@/pages/webapp/components/Base/View'
import { getRebateStandardsQuery } from '@/services/api/agent'
import { formatNum } from '@/utils'
import { cn } from '@/utils/cn'
import { FormattedMessage, useIntl, useParams } from '@umijs/max'
import { Divider, Empty } from 'antd'
import { PullToRefresh } from 'antd-mobile'
import { observer } from 'mobx-react'
import VirtualList from 'rc-virtual-list'
import { useCallback, useEffect, useRef, useState } from 'react'
import PopupRemark from './comp/PopupRemark'

function RebateDetail({ editable = false }: { editable?: boolean }) {
  const { mode } = useLevel()

  const intl = useIntl()

  const [tabKey, setTabKey] = useState<string>('1')
  const [modeKey, setModeKey] = useState<'rebateConfigVOList' | 'multiLevelConfigVOList'>('multiLevelConfigVOList')
  const [customerType, setCustomerType] = useState<Agent.UserType>('USER')

  const [standards, setStandards] = useState<Agent.LevelConfig>({})
  const [value, setValue] = useState<Agent.RebateConfigInfo[]>([])

  const { uid } = useParams()

  const onQuery = useCallback(async () => {
    if (!uid) {
      return
    }
    getRebateStandardsQuery({ userId: uid }).then((res) => {
      if (res.success && res.data) {
        setStandards(res.data)

        setValue(res.data[modeKey] || [])
        setCustomerType(res.data.userType || 'USER')
      }
    })
  }, [uid])

  useEffect(() => {
    onQuery()
  }, [onQuery])

  const onEdit = (item: any) => {
    console.log(item)
  }

  const renderListItem = (item: Agent.RebateConfigInfo) => {
    return (
      <div
        key={item.key}
        className="mx-3 rounded-2xl border border-[#efefef] p-4 mt-[14px]"
        onClick={() => {
          setItem(item)

          if (customerType === 'AGENT') {
            remarkRef.current?.show()
          }
        }}
      >
        <ListItem
          style={{
            gap: 12
          }}
          left={{
            renderItem: () => {
              return (
                <div className="flex flex-col items-start gap-1.5 justify-center">
                  <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.zhanghuzu' })}</div>
                  <div className="text-sm text-[#051c2c] ">{item.accountGroupName}</div>
                </div>
              )
            }
          }}
          center={{
            renderItem: () => {
              return (
                <div className="flex flex-col items-start gap-1.5 justify-center">
                  <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.jiaoyipinzhong' })}</div>
                  <div className="text-sm text-[#051c2c] ">{item.symbol}</div>
                </div>
              )
            }
          }}
          right={{
            renderItem: () => {
              return (
                <div className="flex flex-col items-end gap-1.5 justify-center">
                  <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.leixing' })}</div>
                  <div className="text-sm text-[#051c2c] ">{getEnum().Enum.RebateType?.[item.rebateType ?? '']?.text}</div>
                </div>
              )
            }
          }}
        />
        <ListItem
          style={{
            gap: 12,
            marginTop: 16
          }}
          left={{
            renderItem: () => {
              return (
                <div className="flex flex-col items-start gap-1.5 justify-center">
                  <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.tongjizhouqi' })}</div>
                  <div className="text-sm text-[#051c2c] ">{getEnum().Enum.StatisticPeriod?.[item.statisticPeriod ?? '']?.text}</div>
                </div>
              )
            }
          }}
          center={{
            renderItem: () => {
              return editable ? (
                <div className="flex flex-col items-start gap-1.5 justify-center">
                  <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.zhi' })}</div>
                  <div className="text-sm text-[#051c2c] ">
                    {formatNum(item.rebateValue)}&nbsp;
                    {item?.rebateType === 'FIXED_AMOUNT' ? SOURCE_CURRENCY : '%'}
                  </div>
                </div>
              ) : (
                <></>
              )
            }
          }}
          right={{
            renderItem: () => {
              return editable ? (
                <div className="flex flex-col items-end gap-1.5 justify-center">
                  <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.beizhu' })}</div>
                  <div className="text-sm text-[#051c2c] ">
                    <>
                      {item?.remark ? (
                        item?.remark
                      ) : (
                        <div
                          className="flex flex-row items-center justify-center text-green "
                          onClick={() => {
                            onEdit(item)
                            // action?.startEditable?.(record?.key)
                          }}
                        >
                          {item?.remark ?? <FormattedMessage id="common.add" />}
                        </div>
                      )}
                    </>
                  </div>
                </div>
              ) : (
                <div className="flex flex-col items-end gap-1.5 justify-center">
                  <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.zhi' })}</div>
                  <div className="text-sm text-[#051c2c] ">
                    {formatNum(item.rebateValue)}&nbsp;
                    {item?.rebateType === 'FIXED_AMOUNT' ? SOURCE_CURRENCY : '%'}
                  </div>
                </div>
              )
            }
          }}
        />
      </div>
    )
  }

  const remarkRef = useRef<any>(null)
  const [item, setItem] = useState<Agent.RebateConfigInfo | null>(null)

  const handleOnSuccess = () => {
    remarkRef.current?.close()
    onQuery()
  }

  return (
    <div
      className=" md:rounded-[28px] rounded-2xl"
      style={{
        height: '100%',
        background: 'linear-gradient(180deg, #161617 0%, #5b5b5b 100%)',
        backgroundSize: '100% 100%',
        aspectRatio: 416 / 834,
        paddingTop: 20,
        position: 'relative',
        overflow: 'hidden'
      }}
    >
      <div
        style={{
          position: 'absolute',
          top: -73,
          left: -20,
          width: '300px',
          height: '300px',
          backgroundImage: 'url(/img/agent/02.png)',
          backgroundSize: '100% 100%',
          backgroundRepeat: 'no-repeat'
        }}
      ></div>
      <div className=" h-[150px]"></div>
      <div className="px-5 absolute top-5 left-0 right-0 z-10">
        <div className="flex justify-between items-center pb-28">
          <div className="flex gap-2 items-center">
            <div
              onClick={() => {
                history.back()
              }}
              className="bg-[rgba(94,94,94,0.7)] cursor-pointer w-[38px] h-[38px] rounded-full flex items-center justify-center"
            >
              <Iconfont name="a-bianzu11" color="white" size={26} />
            </div>
            <span className="text-base font-medium  text-white">
              <FormattedMessage id="a.duocengjimoshifanyong" />
            </span>
          </div>

          <div className="bg-white rounded text-sm leading-5 text-[#110e23] px-2.5 py-0.5 h-6 align-middle">
            {getEnum().Enum.UserType[customerType].text}
          </div>
        </div>
        {/* <div className="flex flex-row justify-center items-start gap-[38px] mt-[18px] ">
          <div className="flex flex-col items-center justify-start mr-2.5">
            <img src="/img/agent/03.png" alt="" className="w-[143px] h-[143px]" />
            <div className=" text-sm leading-5 text-white">张三</div>
            <div className=" text-sm leading-5 text-white mt-1">黃金 LV 3</div>
          </div>
          <div className="flex flex-col gap-4 mt-[5px]">
            <ConditionItems size="mobile" />
          </div>
        </div> */}
      </div>
      {/* <ATabs
        className="reverse-tabs"
        defaultActiveKey="1"
        items={levels}
        onChange={setTabKey}
        tabBarGutter={intl.locale === 'zh-TW' ? 52 : 28}
      /> */}
      <div className="w-full bg-white pb-[14px] overflow-y-auto h-full">
        {/* <div className=" text-[#051c2c] text-base font-medium mx-3">
          <FormattedMessage id="a.zigeyaoqiu" />
        </div> */}
        <Tabs
          tabList={mode}
          activeKey={modeKey}
          tabBarGutter={28}
          tabBarStyle={{ paddingLeft: 8 }}
          onChangeTab={(activeKey, activeLabel) => {
            setModeKey(activeKey as 'rebateConfigVOList' | 'multiLevelConfigVOList')
          }}
        />

        <Divider style={{ marginTop: 0, marginBottom: 0 }} />

        <PullToRefresh onRefresh={onQuery}>
          {value.length > 0 ? (
            <View
              className={cn('pt-2 pb-[160px]')}
              style={{
                backgroundColor: 'white',
                borderRadius: 8,
                paddingTop: 10
              }}
            >
              <VirtualList
                itemKey="id"
                data={value}
                // extraRender={() => <View>{data.length < total ? <GetMore onClick={onEndReached} /> : <End />}</View>}
              >
                {(item: Agent.RebateConfigInfo) => {
                  return renderListItem(item)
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

      {/* 移动端： 备注 */}
      <PopupRemark ref={remarkRef} item={item} onSuccess={handleOnSuccess} standards={standards} />
    </div>
  )
}

export default observer(RebateDetail)
