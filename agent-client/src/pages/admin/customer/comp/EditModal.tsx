import { FormattedMessage, useIntl } from '@umijs/max'
import { forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react'

import ProFormText from '@/components/Admin/Form/ProFormText'
import Modal from '@/components/Admin/Modal'
import { addRemark } from '@/services/api/agent'
import { observer } from 'mobx-react'

type IProps = {
  onSuccess: () => void
  record: Agent.UsersInfo | null
}

function EditModal({ onSuccess, record }: IProps, ref: any) {
  const modalRef = useRef<any>()
  const intl = useIntl()

  useImperativeHandle(ref, () => {
    return modalRef.current
  })

  const [remark, setRemark] = useState(record?.remark)

  useEffect(() => {
    setRemark(record?.remark)
  }, [record])

  const onConfirm = async (item: Agent.UsersInfo | null) => {
    const res = await addRemark({ id: String(item?.id), remark: item?.remark || '' })
    if (res.success) {
      onSuccess?.()
      modalRef.current?.close()
    }
  }
  return (
    <Modal
      // closeIconColor="white"
      // styles={{
      //   header: {
      //     background: 'linear-gradient(180deg, #161617 0%, #313131 100%)',
      //     backgroundSize: '100% 100%'
      //   }
      // }}
      contentStyle={{ padding: '0 22px' }}
      renderTitle={() => (
        // <div className="h-[147px] w-64 relative pt-2">
        //   <img src="/img/agent/05.png" className="absolute -top-16 -left-10" width={283} height={209} />
        //   <div className=" text-white text-lg font-medium top-2 left-0 absolute z-10">
        <FormattedMessage id="a.beizhu" />
        //   {/* </div>
        //   <img src="/img/agent/04.png" className="absolute top-4 right-0" width={128} height={128} />
        // </div> */}
      )}
      width={430}
      onFinish={() => {
        onConfirm({
          ...record,
          remark
        } as Agent.UsersInfo)
      }}
      okText={intl.formatMessage({ id: 'a.baocun' })}
      //   footer={null}
      ref={modalRef}
    >
      <div className="flex flex-col gap-[22px]">
        <div>
          <div className=" text-[#051c2c] text-base font-medium mt-1">
            <FormattedMessage id="a.ninkeyitianjiabeizhu" />
          </div>
          <div className="text-sm text-[#4a4a4a] font-medium mt-[22px] mb-3 w-full flex justify-between">
            <span>
              <FormattedMessage id="a.tianjiabeizhu" />
            </span>
            <span className=" text-muted">{remark?.length || 0}/100</span>
          </div>
          <ProFormText
            name="remark"
            fieldProps={{
              value: remark,
              onChange: (e) => {
                setRemark(e.target.value)
              },
              maxLength: 100,
              style: {
                width: '100%',
                marginBottom: '16px'
              }
            }}
            // style={{
            //   width: '100%'
            // }}
            placeholder={intl.formatMessage({ id: 'common.pleaseInputContent' })}
            rules={[
              {
                required: true,
                validator(rule, value, callback) {
                  return callback()
                }
              }
            ]}
          />
        </div>
      </div>
    </Modal>
  )
}

export default observer(forwardRef(EditModal))
