import { FormattedMessage, useIntl } from '@umijs/max'
import { forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react'

import Modal from '@/components/Admin/Modal'
import Tabs from '@/components/Admin/Tabs'
import { stores } from '@/context/mobxProvider'
import { useLevel } from '@/hooks/app/useLevel'
import { EditableProTable } from '@ant-design/pro-components'
import { Divider } from 'antd'
import { observer } from 'mobx-react'
import ConditionItems from '../ConditionItems'
import { getColumns } from './tableConfig'

type IProps = {
  trigger?: JSX.Element
}

function ProLevelRebateModal({ trigger }: IProps, ref: any) {
  const modalRef = useRef<any>()
  const intl = useIntl()
  const { agent } = stores

  useImperativeHandle(ref, () => {
    return modalRef.current
  })

  const { levels, zige, mode } = useLevel()

  const [tabKey, setTabKey] = useState<string>('1')
  const [modeKey, setModeKey] = useState<string>('1')

  // const dataSource: DataType[] = [
  //   {
  //     key: '1',
  //     name: '张三',
  //     type: '普通用户',
  //     range: '1-30天',
  //     value: '1000'
  //   }
  // ]

  const [value, setValue] = useState<ReadonlyArray<Agent.RebateConfigInfo>>([])

  const [editableKeys, setEditableRowKeys] = useState<React.Key[]>([])

  const data = agent.agentCountData

  useEffect(() => {
    if (modeKey === '1') {
      setValue(data.agentLevelConfigVO?.rebateConfigVOList || [])
    } else {
      setValue(data.agentLevelConfigVO?.multiLevelConfigVOList || [])
    }
  }, [data, modeKey])

  return (
    <Modal
      closeIconColor="white"
      onFinish={() => {
        modalRef.current?.close()
      }}
      okText={intl.formatMessage({ id: 'common.confirm' })}
      styles={{
        header: {
          background: 'linear-gradient(180deg, #161617 0%, #313131 100%)',
          backgroundSize: '100% 100%'
        }
      }}
      contentStyle={{ padding: '0 0 14px 0' }}
      renderTitle={() => (
        <div className="h-[244px] w-64 relative pt-2">
          <img src="/img/agent/05.png" className="absolute -top-16 -left-10" width={283} height={209} />

          <div className=" top-2 left-0 absolute z-10">
            <div className=" text-white text-lg font-medium">
              <FormattedMessage id="a.fanyongbiaozhun" />
            </div>
          </div>
          <div className="top-12 left-2 absolute z-10 flex flex-row items-center gap-[38px]">
            <div className="flex flex-col items-center gap-2.5">
              <img src={`/img/agent/l${data.levelConfigCountVO?.levelIndex || 1}.png`} alt="" className="w-[120px] h-[120px]" />
              <span className=" text-base text-white">
                {data.levelConfigCountVO?.levelName} LV {data.levelConfigCountVO?.levelIndex || 1}
              </span>
            </div>

            {/* <div className=" text-white text-lg font-medium mt-[22px] ">
                <FormattedMessage id="a.xingming" />: 張三
              </div>
              <div className="text-muted text-base mt-[15px] flex flex-row items-center ">
                <span className="w-20">
                  <FormattedMessage id="a.kehuleixing" />:
                </span>
                <Segmented
                  options={[
                    { label: <FormattedMessage id="a.putongyonghu" />, value: 1 },
                    { label: <FormattedMessage id="a.jigouyonghu" />, value: 2 }
                  ]}
                  value={customerType}
                  size="large"
                  onChange={(value) => setCustomerType(value as number)}
                />
              </div> */}
            <div className="grid grid-cols-2 gap-4 mt-7 w-[292px]">
              <ConditionItems />
            </div>
          </div>
        </div>
      )}
      trigger={trigger}
      width={544}
      //   footer={null}
      ref={modalRef}
    >
      <div className="flex items-center w-full flex-col gap-[22px] ">
        {/* <ATabs
          className="reverse-tabs"
          defaultActiveKey="1"
          items={levels}
          onChange={setTabKey}
          tabBarGutter={intl.locale === 'zh-TW' ? 68 : 38}
        /> */}
        <div className="w-full">
          {/* <div className=" text-[#051c2c] text-base font-medium mt-7 ml-2">
            <FormattedMessage id="a.zigeyaoqiu" />
          </div> */}
          {/* <div className="grid grid-cols-4 gap-2 mt-[18px] ">
            {zige.map((item) => (
              <div className="flex flex-col items-center justify-center gap-0.5 bg-gray-125 rounded-2xl h-[72px] w-full" key={item.key}>
                <div className="text-lg text-[#051c2c] font-medium ">{item.value}</div>
                <div className="text-xs text-[#051c2c] text-center ">{item.label}</div>
              </div>
            ))}
          </div> */}

          {/* <Tabs defaultActiveKey={modeKey} items={mode} onChange={setModeKey} tabBarGutter={28} /> */}
          <Tabs
            tabList={mode}
            activeKey={modeKey}
            tabBarGutter={28}
            tabBarStyle={{ fontWeight: 500 }}
            onChangeTab={(activeKey, activeLabel) => {
              setModeKey(activeKey)
            }}
          />
          <Divider style={{ margin: ' 0 0 14px 0', height: 1 }} />
          {/* <Table columns={getColumns()} dataSource={dataSource} pagination={false} /> */}
          <EditableProTable
            className="agent-table"
            rowKey="dataIndex"
            cardProps={{
              className: '!rounded-0 border-0',
              bodyStyle: { padding: '0 14px 14px 14px' }
            }}
            recordCreatorProps={{
              hidden: true,
              record: {
                key: '1',
                name: '张三',
                type: '普通用户',
                range: '1-30天',
                value: '1000'
              }
            }}
            scroll={{ x: '100%' }}
            editable={{
              type: 'multiple',
              editableKeys,
              onSave: async (rowKey, data, row) => {
                // data 是新的数据，row是旧的数据
                console.log(rowKey, data, row)
                // await waitTime(2000);
              },
              onChange: setEditableRowKeys,
              actionRender: (row, config, defaultDom) => {
                return [defaultDom.save, defaultDom.cancel]
              }
            }}
            columns={getColumns()}
            value={value}
            onChange={setValue}
          />
        </div>
      </div>
    </Modal>
  )
}

export default observer(forwardRef(ProLevelRebateModal))
