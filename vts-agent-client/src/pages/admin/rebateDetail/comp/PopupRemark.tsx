import Popup from '@/components/UI/Popup'
import { SOURCE_CURRENCY } from '@/constants'
import { TextField } from '@/pages/webapp/components/Base/Form/TextField'
import { Text } from '@/pages/webapp/components/Base/Text'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { getAgentRebateConfigUpdate } from '@/services/api/agent'
import { message } from '@/utils/message'
import { zodResolver } from '@hookform/resolvers/zod'
import { FormattedMessage, getIntl, useParams } from '@umijs/max'
import { forwardRef, useEffect, useImperativeHandle, useRef } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'

interface FormData {
  rebateValue?: string
}

const PopupRemark = forwardRef(
  (
    { item, onSuccess, standards }: { item: Agent.RebateConfigInfo | null; onSuccess: () => void; standards: Agent.LevelConfig },
    ref: any
  ) => {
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
      rebateValue: z
        .string()
        .refine((val) => !isNaN(Number(val)), { message: getIntl().formatMessage({ id: 'a.qingshuruzhengqueshuzhi' }) })
        .refine((val) => Number(val) > 0.01, { message: getIntl().formatMessage({ id: 'a.budexiaoyu' }, { value: 0.01 }) })
        .optional()
    })

    const {
      handleSubmit,
      setValue,
      watch,
      formState: { errors }
    } = useForm<FormData>({
      defaultValues: async () => ({
        rebateValue: item?.rebateValue?.toString()
      }),
      mode: 'all',
      resolver: zodResolver(schema)
    })

    const rebateValue = watch('rebateValue')

    useEffect(() => {
      setValue('rebateValue', item?.rebateValue?.toString())
    }, [item])

    const { uid } = useParams()

    const onConfirm = async (data: FormData) => {
      if (!uid) {
        message.info(getIntl().formatMessage({ id: 'a.idweikong' }))
        return
      }

      const res = await getAgentRebateConfigUpdate({
        userId: uid,
        levelId: standards?.levelId,
        multiLevelConfigDTOList: standards?.multiLevelConfigVOList?.map((i) => ({
          ...i,
          rebateValue: i.id === item?.id ? Number(data.rebateValue) : i.rebateValue
        }))
      })

      if (res.success) {
        message.info(getIntl().formatMessage({ id: 'mt.caozuochenggong' }))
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
        closeOnConfirm={false}
        destroyOnClose
      >
        <div className="flex flex-col gap-[18px] px-5">
          <TextField
            value={rebateValue}
            onChange={(val) => {
              setValue('rebateValue', val)
            }}
            RightAccessory={() => <span className="mr-2">{item?.rebateType === 'FIXED_AMOUNT' ? SOURCE_CURRENCY : '%'}</span>}
            label={t('a.zhi')}
            placeholder={t('a.qingshuru1', { value: t('a.zhi') })}
            height={50}
            autoCapitalize="none"
            autoComplete="off"
            status={errors.rebateValue ? 'error' : undefined}
          />
          {errors.rebateValue && (
            <Text className="-mt-2" color="red">
              {errors.rebateValue.message}
            </Text>
          )}
        </div>
      </Popup>
    )
  }
)

export default PopupRemark
