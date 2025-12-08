import Popup from '@/components/UI/Popup'
import { LanuageTransformMap } from '@/constants/enum'
import { useTheme } from '@/context/themeProvider'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { LngList } from '@/pages/webapp/pages/UserCenter/Language'
import { forwardRef, useImperativeHandle, useRef } from 'react'

const PopupSelect = forwardRef(({}, ref: any) => {
  const { theme } = useTheme()
  const detailRef = useRef<any>(null)

  useImperativeHandle(ref, () => ({
    show: () => {
      detailRef.current?.show()
    }
  }))

  const i18n = useI18n()
  const { t } = i18n
  const currentList = Object.keys(LanuageTransformMap).map((item) => {
    return {
      title: i18n.t(`common.language.${item}`),
      value: item
    }
  })

  return (
    <Popup height={300} ref={detailRef} showFooter title={t('app.pageTitle.Language')} renderFooter={<></>} destroyOnClose>
      <div className="px-[14px] pb-4">
        <LngList list={currentList} />
      </div>
    </Popup>
  )
})

export default PopupSelect
