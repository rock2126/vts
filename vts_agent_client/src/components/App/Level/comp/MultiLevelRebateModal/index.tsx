import { FormattedMessage, useIntl } from '@umijs/max'
import { forwardRef, useImperativeHandle, useMemo, useRef, useState } from 'react'

import Modal from '@/components/Admin/Modal'
import { stores } from '@/context/mobxProvider'
import { EditableProTable } from '@ant-design/pro-components'
import { observer } from 'mobx-react'
import { getColumns } from './tableConfig'

type IProps = {
  trigger?: JSX.Element
}

function MultiLevelRebateModal({ trigger }: IProps, ref: any) {
  const modalRef = useRef<any>()
  const intl = useIntl()
  const { agent } = stores

  useImperativeHandle(ref, () => {
    return modalRef.current
  })

  const [editableKeys, setEditableRowKeys] = useState<React.Key[]>([])

  const data = agent.agentCountData

  const value = useMemo(() => {
    console.log('data', data.agentLevelConfigVO?.multiLevelConfigVOList)
    return data.agentLevelConfigVO?.multiLevelConfigVOList || []
  }, [data])

  return (
    <Modal
      onFinish={() => {
        modalRef.current?.close()
      }}
      okText={intl.formatMessage({ id: 'common.confirm' })}
      // title={<FormattedMessage id="a.duocengjimoshifanyong" />}
      contentStyle={{ padding: '0 0 14px 0' }}
      renderTitle={() => (
        <div className="w-64 relative pt-2">
          <div className=" top-2 left-0 absolute z-10">
            <div className="  text-lg font-medium">
              <FormattedMessage id="a.duocengjimoshifanyong" />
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
          <EditableProTable
            rowKey="dataIndex"
            cardProps={{
              className: '!rounded-0 border-0',
              bodyStyle: { padding: '0 14px 14px 14pxs' }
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
          />
        </div>
      </div>
    </Modal>
  )
}

export default observer(forwardRef(MultiLevelRebateModal))
