import Popup from '@/components/UI/Popup'
import { useTheme } from '@/context/themeProvider'
import { FormattedMessage } from '@umijs/max'
import { forwardRef, useImperativeHandle, useRef } from 'react'

const PopupTips = forwardRef(({}, ref: any) => {
  const { theme } = useTheme()
  const detailRef = useRef<any>(null)

  useImperativeHandle(ref, () => ({
    show: () => {
      detailRef.current?.show()
    }
  }))

  return (
    <>
      <Popup height={300} ref={detailRef} showFooter={false} cancel={false} title={<FormattedMessage id="a.wenxintishi" />} destroyOnClose>
        <div className=" text-sm text-weak leading-8 px-5">
          <p>
            <FormattedMessage id="a.wenxintishi1" /> <br />
            <FormattedMessage id="a.wenxintishi2" /> <br />
            <FormattedMessage id="a.wenxintishi21" />
            <br />
            <FormattedMessage id="a.wenxintishi22" />
            <br />
            <FormattedMessage id="a.wenxintishi23" />
          </p>
        </div>
      </Popup>
    </>
  )
})

export default PopupTips
