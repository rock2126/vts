import Tabs from '@/components/Admin/Tabs'
import ConditionItems from '@/components/App/Level/comp/ConditionItems'
import Iconfont from '@/components/Base/Iconfont'
import ListItem from '@/components/UI/ListItem'
import { useLevel } from '@/hooks/app/useLevel'
import { push } from '@/utils/navigator'
import { FormattedMessage, useIntl } from '@umijs/max'
import { Tabs as ATabs, Divider, Segmented } from 'antd'
import { observer } from 'mobx-react'
import { useState } from 'react'

function Level() {
  const { levels: levelList, zige, mode } = useLevel()

  const levels = levelList.map((item) => ({
    label: <span className="text-sm">{item.label}</span>,
    key: item.key
  }))

  const intl = useIntl()

  const [tabKey, setTabKey] = useState<string>('1')
  const [modeKey, setModeKey] = useState<string>('1')
  const [customerType, setCustomerType] = useState<number>(1)

  const dataSource: any[] = [
    {
      key: '1',
      name: '张三',
      type: '普通用户',
      range: '1-30天',
      value: '1000'
    }
  ]

  const onEdit = (item: any) => {
    console.log(item)
  }

  return (
    <div
      style={{
        height: '100%',
        background: 'linear-gradient(180deg, #161617 0%, #5b5b5b 100%)',
        backgroundSize: '100% 100%',
        borderRadius: 28,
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

      <div className="px-5">
        <div className="flex justify-between items-center">
          <div className="flex gap-2 items-center">
            <div
              onClick={() => {
                // onBack()
                push('/admin/customer')
              }}
              className="bg-[rgba(94,94,94,0.7)] cursor-pointer w-[38px] h-[38px] rounded-full flex items-center justify-center"
            >
              <Iconfont name="a-bianji" color="white" size={20} />
            </div>
            <span className="text-base font-medium  text-white">
              <FormattedMessage id="a.hezuohuobandengji" />
            </span>
          </div>

          <Segmented
            options={[
              { label: <FormattedMessage id="a.putongyonghu" />, value: 1 },
              { label: <FormattedMessage id="a.jigouyonghu" />, value: 2 }
            ]}
            value={customerType}
            onChange={(value) => setCustomerType(value as number)}
          />
        </div>
        <div className="flex flex-row justify-center items-start gap-[38px] mt-[18px] ">
          <div className="flex flex-col items-center justify-start mr-2.5">
            <img src="/img/agent/03.png" alt="" className="w-[143px] h-[143px]" />
            <div className=" text-sm leading-5 text-white">张三</div>
            <div className=" text-sm leading-5 text-white mt-1">黃金 LV 3</div>
          </div>
          <div className="flex flex-col gap-4 mt-[5px]">
            <ConditionItems size="mobile" />
          </div>
        </div>
      </div>
      <ATabs
        className="reverse-tabs"
        defaultActiveKey="1"
        items={levels}
        onChange={setTabKey}
        tabBarGutter={intl.locale === 'zh-TW' ? 52 : 28}
      />
      <div className="w-full -mt-4 bg-white pt-4 ">
        <div className=" text-[#051c2c] text-base font-medium mx-3">
          <FormattedMessage id="a.zigeyaoqiu" />
        </div>
        <div className="grid grid-cols-2 gap-y-2.5 gap-x-3 mt-[18px] mx-3">
          {zige.map((item) => (
            <div className="flex flex-col items-center justify-center gap-0.5 bg-gray-125 rounded-2xl h-[72px] w-full" key={item.key}>
              <div className="text-lg text-[#051c2c] font-medium ">{item.value}</div>
              <div className="text-xs text-[#051c2c] text-center ">{item.label}</div>
            </div>
          ))}
        </div>

        {/* <Tabs defaultActiveKey={modeKey} items={mode} onChange={setModeKey} tabBarGutter={28} /> */}
        <Tabs
          tabList={mode}
          activeKey={modeKey}
          tabBarGutter={28}
          tabBarStyle={{ paddingLeft: 8, marginTop: 16 }}
          onChangeTab={(activeKey, activeLabel) => {
            setModeKey(activeKey)
          }}
        />

        <Divider style={{ marginTop: 0, marginBottom: 0 }} />
        <div className="pb-20">
          {dataSource.map((item) => (
            <div key={item.key} className="mx-3 rounded-2xl border border-[#efefef] p-4 mt-2.5">
              <ListItem
                style={{
                  gap: 12
                }}
                left={{
                  renderItem: () => {
                    return (
                      <div className="flex flex-col items-start gap-1.5 justify-center">
                        <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.zhanghuzu' })}</div>
                        <div className="text-sm text-[#051c2c] ">{item.type}</div>
                      </div>
                    )
                  }
                }}
                center={{
                  renderItem: () => {
                    return (
                      <div className="flex flex-col items-start gap-1.5 justify-center">
                        <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.jiaoyipinzhong' })}</div>
                        <div className="text-sm text-[#051c2c] ">{item.type}</div>
                      </div>
                    )
                  }
                }}
                right={{
                  renderItem: () => {
                    return (
                      <div className="flex flex-col items-end gap-1.5 justify-center">
                        <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.leixing' })}</div>
                        <div className="text-sm text-[#051c2c] ">{item.type}</div>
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
                        <div className="text-sm text-[#051c2c] ">{item.type}</div>
                      </div>
                    )
                  }
                }}
                center={{
                  renderItem: () => {
                    return (
                      <div className="flex flex-col items-start gap-1.5 justify-center">
                        <div className="text-sm text-[#051c2c] font-medium">{intl.formatMessage({ id: 'a.zhi' })}</div>
                        <div className="text-sm text-[#051c2c] ">{item.type}</div>
                      </div>
                    )
                  }
                }}
                right={{
                  renderItem: () => {
                    return (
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
                    )
                  }
                }}
              />
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}

export default observer(Level)
