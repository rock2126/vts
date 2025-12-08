import { FormattedMessage, useIntl } from '@umijs/max'
import { forwardRef, useImperativeHandle, useRef, useState } from 'react'

import Modal from '@/components/Admin/Modal'
import { stores } from '@/context/mobxProvider'
import { useLevel } from '@/hooks/app/useLevel'
import { EditableProTable } from '@ant-design/pro-components'
import { Tabs as ATabs } from 'antd'
import { observer } from 'mobx-react'
import { getColumns } from './tableConfig'

type IProps = {
  trigger?: JSX.Element
}

function AllLevelRebateModal({ trigger }: IProps, ref: any) {
  const modalRef = useRef<any>()
  const intl = useIntl()
  const { agent } = stores

  useImperativeHandle(ref, () => {
    return modalRef.current
  })

  const { levels, zige, mode, level, setLevel, guize } = useLevel()

  // const [tabKey, setTabKey] = useState<string>('1')

  // const [value, setValue] = useState<ReadonlyArray<Agent.RebateConfigInfo>>([])

  const [editableKeys, setEditableRowKeys] = useState<React.Key[]>([])

  return (
    <Modal
      closeIconColor="white"
      onFinish={() => {
        modalRef.current?.close()
      }}
      styles={{
        header: {
          background: 'linear-gradient(180deg, #161617 0%, #313131 100%)',
          backgroundSize: '100% 100%'
        }
      }}
      contentStyle={{ padding: '0 14px 24px 14px' }}
      renderTitle={() => (
        <div className="h-[249px] w-64 relative pt-2">
          <img src="/img/agent/05.png" className="absolute -top-16 -left-10" width={283} height={209} />

          <div className=" top-2 left-0 absolute z-10">
            <div className=" text-white text-lg font-medium">
              <FormattedMessage id="a.hezuohuobandengji" />
            </div>
          </div>

          <div className="top-6 left-[180px] absolute z-10 flex flex-end items-end gap-[38px]">
            <div className="flex flex-col items-center gap-2.5">
              <img src={`/img/agent/l${level || 1}.png`} alt="" className="w-[120px] h-[120px]" />
              <span className=" text-base text-white">
                {/* {data.levelConfigCountVO?.levelName} LV {data.levelConfigCountVO?.levelIndex || 1} */}
                {levels.find((item) => item.key === level)?.label} LV {level}
              </span>
            </div>
          </div>
        </div>
      )}
      trigger={trigger}
      width={544}
      okText={intl.formatMessage({ id: 'common.confirm' })}
      //   footer={null}
      ref={modalRef}
    >
      <div className="flex items-center w-full flex-col gap-[22px] -mt-14">
        <ATabs
          className="reverse-tabs"
          defaultActiveKey={level}
          items={levels}
          onChange={setLevel}
          tabBarGutter={intl.locale === 'zh-TW' ? 68 : 38}
        />
        <div className="w-full -mt-[58px]">
          <div className=" text-[#051c2c] text-base font-medium mt-7 ml-2">
            <FormattedMessage id="a.zigeyaoqiu" />
          </div>
          <div className="grid grid-cols-4 gap-2 mt-[18px] ">
            {zige.map((item) => (
              <div className="flex flex-col items-center justify-center gap-0.5 bg-gray-125 rounded-2xl h-[72px] w-full" key={item.key}>
                <div className="text-lg text-[#051c2c] font-medium ">{item.value}</div>
                <div className="text-xs text-[#051c2c] text-center ">{item.label}</div>
              </div>
            ))}
          </div>

          {/* <Tabs
            tabList={mode}
            activeKey={modeKey}
            tabBarGutter={28}
            tabBarStyle={{ paddingLeft: 8, marginTop: 16 }}
            onChangeTab={(activeKey, activeLabel) => {
              setModeKey(activeKey)
            }}
          /> */}
          <EditableProTable
            rowKey="dataIndex"
            cardProps={{
              className: '!rounded-0 border-0 mt-5',
              bodyStyle: { padding: 0 }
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
            value={guize}
            // onChange={setValue}
          />
        </div>
      </div>
    </Modal>
  )
}

export default observer(forwardRef(AllLevelRebateModal))
