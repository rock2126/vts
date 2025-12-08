import Popup from '@/components/UI/Popup'
import { TextField } from '@/pages/webapp/components/Base/Form/TextField'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { addRemark } from '@/services/api/agent'
import { zodResolver } from '@hookform/resolvers/zod'
import { FormattedMessage } from '@umijs/max'
import { forwardRef, useEffect, useImperativeHandle, useRef } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'

interface FormData {
  remark?: string
}

const PopupRemark = forwardRef(({ item, onSuccess }: { item: Agent.UsersInfo | null; onSuccess: () => void }, ref: any) => {
  const { t } = useI18n()
  const detailRef = useRef<any>(null)

  useImperativeHandle(ref, () => ({
    show: () => {
      detailRef.current?.show()
    },
    close: () => {
      detailRef.current?.close()
    }
  }))

  /** 表单控制 */
  const schema = z.object({
    remark: z.string().optional()
  })

  const {
    handleSubmit,
    setValue,
    watch,
    trigger,
    formState: { errors }
  } = useForm<FormData>({
    defaultValues: async () => ({
      remark: item?.remark || ''
    }),
    mode: 'all',
    resolver: zodResolver(schema)
  })

  const remark = watch('remark')

  useEffect(() => {
    setValue('remark', item?.remark || '')
  }, [item])

  const onConfirm = async (data: FormData) => {
    const res = await addRemark({ id: String(item?.id), remark: data.remark || '' })
    if (res.success) {
      onSuccess?.()
    }
  }

  return (
    <Popup
      height={300}
      ref={detailRef}
      showFooter
      title={<FormattedMessage id="common.edit" />}
      onConfirm={handleSubmit(onConfirm)}
      destroyOnClose
    >
      <div className="flex flex-col gap-[18px] px-5">
        <TextField
          value={remark}
          onChange={(val) => {
            setValue('remark', val)
          }}
          label={t('a.beizhu')}
          placeholder={t('common.pleaseInputContent')}
          height={50}
          autoCapitalize="none"
          autoComplete="off"
        />
      </div>
    </Popup>
  )
})

export default PopupRemark
