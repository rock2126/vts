import { FormattedMessage, useIntl } from '@umijs/max'
import { forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react'

import Modal from '@/components/Admin/Modal'
import { getAgentRebateConfigUpdate, getRebateStandardsQuery } from '@/services/api/agent'
import { message } from '@/utils/message'
import { EditableProTable } from '@ant-design/pro-components'
import { observer } from 'mobx-react'
import { getColumns } from './tableConfig'

type IProps = {
  trigger?: JSX.Element
  item: Agent.UserInfo | null
}

function BaseLevelRebateModal({ trigger, item }: IProps, ref: any) {
  const modalRef = useRef<any>()
  const intl = useIntl()

  const [defaultCustomerType, setDefaultCustomerType] = useState<Agent.UserType>()
  const [customerType, setCustomerType] = useState<Agent.UserType>()
  const [editableKeys, setEditableRowKeys] = useState<React.Key[]>([])
  const [standards, setStandards] = useState<Agent.LevelConfig>({})
  const [value, setValue] = useState<ReadonlyArray<Agent.MultiLevelConfigInfo>>([])

  const disabled = editableKeys.length > 0
  const [open, setOpen] = useState(false)

  useEffect(() => {
    if (item) {
      setDefaultCustomerType(item?.userType || 'USER')
      setCustomerType(item?.userType || 'USER')
      getStandards()
    }
  }, [item])

  const getStandards = async () => {
    if (!item?.id) return

    const res = await getRebateStandardsQuery({
      userId: String(item?.id)
    })
    if (res.success && res.data) {
      setStandards(res.data)
      setValue(res.data.multiLevelConfigVOList || [])
    }
  }

  useImperativeHandle(ref, () => {
    return modalRef.current
  })

  const onFinish = async () => {
    if (!item?.id) return

    if (defaultCustomerType !== 'AGENT') {
      modalRef.current?.close()
      return
    }

    const res = await getAgentRebateConfigUpdate({
      userId: String(item?.id),
      levelId: item?.levelId,
      multiLevelConfigDTOList: value as Agent.MultiLevelConfigInfo[]
    })

    if (res.success) {
      message.info(intl.formatMessage({ id: 'mt.caozuochenggong' }))
      modalRef.current?.close()
    }
  }

  const actionRef = useRef<any>()

  return (
    <Modal
      closeIconColor="white"
      open={open}
      afterOpenChange={setOpen}
      onCancel={() => {
        setEditableRowKeys([])
      }}
      contentStyle={{ padding: '0 0 14px 0' }}
      styles={{
        header: {
          background: 'linear-gradient(180deg, #161617 0%, #313131 100%)',
          backgroundSize: '100% 100%'
        }
      }}
      onFinish={onFinish}
      renderTitle={() => (
        <div className="h-[132px] w-64 relative pt-2">
          <img src="/img/agent/05.png" className="absolute -top-16 -left-10" width={283} height={209} />
          <div className=" top-2 left-0 absolute z-10">
            <div className=" text-white text-lg font-medium">
              <FormattedMessage id="a.fanyongbiaozhun" />
            </div>
            <div className=" text-white text-lg font-medium mt-[22px] ">
              <FormattedMessage id="a.xingming" />: {item?.userName}
            </div>
            <div className=" text-muted text-base mt-[15px] flex flex-row items-center ">
              <span className="w-20">
                <FormattedMessage id="a.kehuleixing" />:
              </span>
              {/* <Segmented
                options={[
                  { label: <FormattedMessage id="a.putongyonghu" />, value: 'USER' },
                  { label: <FormattedMessage id="a.jigouyonghu" />, value: 'AGENT' }
                ]}
                value={customerType}
                size="large"
                // disabled={defaultCustomerType === 'AGENT'}
                disabled
                onChange={(value) => setCustomerType(value as Agent.UserType)}
              /> */}
              <div className=" bg-white rounded py-0.5 px-2.5 text-sm text-[#110e23]">
                {customerType === 'USER' ? <FormattedMessage id="a.putongyonghu" /> : <FormattedMessage id="a.jigouyonghu" />}
              </div>
            </div>
          </div>
        </div>
      )}
      trigger={trigger}
      width={640}
      disabledOk={disabled}
      okText={defaultCustomerType === 'AGENT' ? intl.formatMessage({ id: 'a.baocun' }) : intl.formatMessage({ id: 'common.confirm' })}
      //   footer={null}
      ref={modalRef}
    >
      <div className="flex items-center w-full flex-col gap-[22px] ">
        {/* <Tabs className="reverse-tabs" defaultActiveKey="1" items={tabList} onChange={setTabKey} tabBarGutter={68} /> */}

        <div className="w-full ">
          <div className=" text-[#051c2c] text-base font-medium mt-3 ml-[14px]">
            <FormattedMessage id="a.duoengjimoshi" />
          </div>
          {/* <Table columns={getColumns()} dataSource={dataSource} pagination={false} /> */}
          <EditableProTable
            actionRef={actionRef}
            rowKey="id"
            className="agent-table"
            cardProps={{
              className: '!rounded-0 border-0',
              bodyStyle: { padding: 14 }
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

                setValue(
                  value.map((item) => {
                    if (item.id === rowKey) {
                      return data
                    }
                    return item
                  })
                )
              },
              onChange: setEditableRowKeys,
              actionRender: (row, config, defaultDom) => {
                return [defaultDom.save, defaultDom.cancel]
              }
            }}
            columns={getColumns({ customerType: defaultCustomerType })}
            value={value}
            onChange={setValue}
          />
        </div>
      </div>
    </Modal>
  )
}

export default observer(forwardRef(BaseLevelRebateModal))
