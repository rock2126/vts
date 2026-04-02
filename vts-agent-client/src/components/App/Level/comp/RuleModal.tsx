import { FormattedMessage } from '@umijs/max'
import { forwardRef, useImperativeHandle, useRef } from 'react'

import Modal from '@/components/Admin/Modal'
import { observer } from 'mobx-react'

type IProps = {
  trigger?: JSX.Element
}

function RuleModal({ trigger }: IProps, ref: any) {
  const modalRef = useRef<any>()

  useImperativeHandle(ref, () => {
    return modalRef.current
  })

  return (
    <Modal
      closeIconColor="white"
      styles={{
        header: {
          background: 'linear-gradient(180deg, #161617 0%, #313131 100%)',
          backgroundSize: '100% 100%'
        }
      }}
      contentStyle={{ padding: '32px 24px' }}
      renderTitle={() => (
        <div className="h-[147px] w-64 relative pt-2">
          <img src="/img/agent/05.png" className="absolute -top-16 -left-10" width={283} height={209} />
          <div className=" text-white text-lg font-medium top-2 left-0 absolute z-10">
            <FormattedMessage id="a.jinshengyujiangjiguize" />
          </div>
          <img src="/img/agent/04.png" className="absolute top-4 right-0" width={128} height={128} />
        </div>
      )}
      trigger={trigger}
      width={430}
      footer={null}
      ref={modalRef}
    >
      <div className="flex items-start flex-col gap-[22px]">
        <div>
          <div className=" text-[#051c2c] text-base font-medium">
            <FormattedMessage id="a.jinsheng" />
          </div>
          <div className=" text-weak text-sm mt-2">
            <FormattedMessage id="a.jinshengguize" />
          </div>
        </div>
        <div>
          <div className=" text-[#051c2c] text-base font-medium">
            <FormattedMessage id="a.jiangji" />
          </div>
          <div className=" text-weak text-sm mt-2">
            <FormattedMessage id="a.jiangjiguize" />
          </div>
        </div>
        <div>
          <div className=" text-[#051c2c] text-base font-medium">
            <FormattedMessage id="a.zuididengjibaohu" />
          </div>
          <div className=" text-weak text-sm mt-2">
            <FormattedMessage id="a.zuihouyigedengji" />
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default observer(forwardRef(RuleModal))
