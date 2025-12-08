import { FormattedMessage, useIntl, useParams, useSearchParams } from '@umijs/max'
import { Form } from 'antd'

// import { exportSubordinateUserData, getDailiSubordinateUserData, getSubordinateUserDataList } from '@/services/api/agent/userStatistics'
// import { ThemeConst } from '@/theme/themeConfig'

import ProFormSelect from '@/components/Admin/Form/ProFormSelect'
import ProFormText from '@/components/Admin/Form/ProFormText'
import Button from '@/components/Base/Button'
import Iconfont from '@/components/Base/Iconfont'
import { getEnum } from '@/constants/enum'
import { useEnv } from '@/context/envProvider'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import DateRangePickerSheetModal from '@/pages/webapp/components/Base/DatePickerSheetModal/DateRangePickerSheetModal'
import { ModalRef } from '@/pages/webapp/components/Base/SheetModal'
import { push } from '@/utils/navigator'
import { zodResolver } from '@hookform/resolvers/zod'
import dayjs from 'dayjs'
import { observer } from 'mobx-react'
import { useRef } from 'react'
import { FieldValues, Path, PathValue, useForm } from 'react-hook-form'
import { z } from 'zod'

interface SearchFormValues extends FieldValues {
  startTime?: string
  endTime?: string
  userName?: string
  userUid?: string
  symbol?: string
  levelMode?: string
  rebateType?: string
  status?: string
}

function SearchPage<T extends SearchFormValues>() {
  const { theme } = useTheme()
  const { isMobileOrIpad, isIpad, isMobile, isPc } = useEnv()
  const intl = useIntl()
  const { search } = useStores()

  const { title } = useParams()

  const titleMap: Record<any, any> = {
    customer: {
      startTime: true,
      endTime: true,
      userName: true,
      userUid: true
    },
    rebate: {
      startTime: true,
      endTime: true,
      userName: true,
      userUid: true,
      symbol: true,
      levelMode: true,
      rebateType: true
    },
    withdrawal: {
      startTime: true,
      endTime: true,
      userName: true,
      status: true
    }
  }

  /** 表单控制 */
  const schema = z.object({
    startTime: z.string().optional(),
    endTime: z.string().optional(),
    userName: z.string().optional(),
    userUid: z.string().optional(),
    symbol: z.string().optional(),
    levelMode: z.string().optional(),
    rebateType: z.string().optional(),
    status: z.string().optional()
  })

  const {
    handleSubmit,
    setValue,
    watch,
    trigger,
    formState: { errors }
  } = useForm<T>({
    defaultValues: async () => {
      return search.getSearchParams()
    },
    mode: 'all',
    resolver: zodResolver(schema)
  })

  const startTime = watch('startTime' as Path<T>)
  const endTime = watch('endTime' as Path<T>)
  const userName = watch('userName' as Path<T>)
  const userUid = watch('userUid' as Path<T>)
  const symbol = watch('symbol' as Path<T>)
  const levelMode = watch('levelMode' as Path<T>)
  const rebateType = watch('rebateType' as Path<T>)
  const status = watch('status' as Path<T>)

  const onReset = () => {
    search.setSearchParams({})

    setValue('startTime' as Path<T>, undefined as PathValue<T, Path<T>>)
    setValue('endTime' as Path<T>, undefined as PathValue<T, Path<T>>)
    setValue('userName' as Path<T>, undefined as PathValue<T, Path<T>>)
    setValue('userUid' as Path<T>, undefined as PathValue<T, Path<T>>)
    setValue('symbol' as Path<T>, undefined as PathValue<T, Path<T>>)
    setValue('levelMode' as Path<T>, undefined as PathValue<T, Path<T>>)
    setValue('rebateType' as Path<T>, undefined as PathValue<T, Path<T>>)
    setValue('status' as Path<T>, undefined as PathValue<T, Path<T>>)
  }

  const [searchParams] = useSearchParams()
  const redirect = searchParams.get('redirect')
  const onSubmit = (values: T) => {
    search.setSearchParams(values)
    push(redirect || '')
  }

  const dateRangePickerRef = useRef<ModalRef>(null)

  const onDateRangeConfirm = (startDate: Date, endDate: Date) => {
    setValue('startTime' as Path<T>, dayjs(startDate).format('YYYY-MM-DD') as PathValue<T, Path<T>>)
    setValue('endTime' as Path<T>, dayjs(endDate).format('YYYY-MM-DD') as PathValue<T, Path<T>>)
  }

  return (
    <div className="bg-white w-full h-full rounded-t-xl pt-3 px-3 flex flex-col gap-4">
      <DateRangePickerSheetModal ref={dateRangePickerRef} onConfirm={onDateRangeConfirm} />
      <div className="flex flex-row items-center justify-between mb-2">
        <div
          onClick={() => {
            history.back()
          }}
          className="cursor-pointer w-[38px] h-[38px] rounded-full flex items-center justify-center"
        >
          <Iconfont name="a-bianzu11" color="black" size={26} />
        </div>
        <div className="text-sm font-medium">
          <FormattedMessage id={`menu.${title}`} />
        </div>
        <div className="text-sm font-medium w-[38px]"></div>
      </div>

      <Form layout="vertical" onFinish={handleSubmit(onSubmit)}>
        {titleMap[title || '']?.startTime && (
          <div
            tabIndex={0}
            onClick={() => {
              dateRangePickerRef.current?.show()
            }}
            className="flex flex-row justify-center gap-4 border border-[#efefef] rounded items-center text-sm h-10 mb-4 focus:border-black focus:outline-none"
          >
            <div className="w-[112px] text-center">
              {startTime ? (
                startTime
              ) : (
                <div className="text-secondary">
                  <FormattedMessage id="a.kaishiriqi" />
                </div>
              )}
            </div>
            <span className="text-primary">
              <FormattedMessage id="a.zhi2" />
            </span>
            <div className="w-[112px] text-center">
              {endTime ? (
                endTime
              ) : (
                <div className="text-secondary">
                  <FormattedMessage id="a.jieshuriqi" />
                </div>
              )}
            </div>
          </div>
        )}

        {titleMap[title || '']?.userName && (
          <Form.Item label={<FormattedMessage id="a.xingming" />}>
            <ProFormText
              name="userName"
              fieldProps={{
                value: userName,
                onChange: (e) => {
                  setValue('userName' as Path<T>, e.target.value as PathValue<T, Path<T>>)
                },
                maxLength: 100,
                style: {
                  width: '100%',
                  marginBottom: '16px'
                }
              }}
              placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.xingming' }) })}
              rules={[
                {
                  required: true,
                  validator(rule, value, callback) {
                    return callback()
                  }
                }
              ]}
            />
          </Form.Item>
        )}

        {titleMap[title || '']?.userUid && (
          <Form.Item label={<FormattedMessage id="a.kehuUID" />}>
            <ProFormText
              name="userUid"
              fieldProps={{
                value: userUid,
                onChange: (e) => {
                  setValue('userUid' as Path<T>, e.target.value as PathValue<T, Path<T>>)
                },
                maxLength: 100,
                style: {
                  width: '100%',
                  marginBottom: '16px'
                }
              }}
              placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.kehuUID' }) })}
              rules={[
                {
                  required: true,
                  validator(rule, value, callback) {
                    return callback()
                  }
                }
              ]}
            />
          </Form.Item>
        )}

        {titleMap[title || '']?.status && (
          <Form.Item label={<FormattedMessage id="a.zhuangtai" />}>
            <ProFormSelect
              options={getEnum().enumToOptions('WithdrawalStatus', undefined, true)}
              placeholder={intl.formatMessage({ id: 'a.qingxuanze1' }, { value: intl.formatMessage({ id: 'a.zhuangtai' }) })}
              fieldProps={{
                value: status,
                allowClear: false,
                style: {
                  height: 40,
                  marginBottom: 16
                },
                onChange: (value: any) => {
                  setValue('status' as Path<T>, value as PathValue<T, Path<T>>)
                }
              }}
            />
          </Form.Item>
        )}

        {titleMap[title || '']?.symbol && (
          <Form.Item label={<FormattedMessage id="a.jiaoyipinzhong" />}>
            <ProFormText
              name="symbol"
              fieldProps={{
                value: symbol,
                onChange: (e) => {
                  setValue('symbol' as Path<T>, e.target.value as PathValue<T, Path<T>>)
                },
                maxLength: 100,
                style: {
                  width: '100%',
                  marginBottom: '16px'
                }
              }}
              placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.jiaoyipinzhong' }) })}
              rules={[
                {
                  required: true,
                  validator(rule, value, callback) {
                    return callback()
                  }
                }
              ]}
            />
          </Form.Item>
        )}

        {titleMap[title || '']?.levelMode && (
          <Form.Item label={<FormattedMessage id="a.jianglileixing" />}>
            <ProFormSelect
              options={getEnum().enumToOptions('LevelMode', undefined, true)}
              placeholder={intl.formatMessage({ id: 'a.qingxuanze1' }, { value: intl.formatMessage({ id: 'a.jianglileixing' }) })}
              fieldProps={{
                value: levelMode,
                allowClear: false,
                style: {
                  height: 40,
                  marginBottom: 16
                },
                onChange: (value: any) => {
                  setValue('levelMode' as Path<T>, value as PathValue<T, Path<T>>)
                }
              }}
            />
          </Form.Item>
        )}

        {titleMap[title || '']?.rebateType && (
          <Form.Item label={<FormattedMessage id="a.jianglifangshi" />}>
            <ProFormSelect
              options={getEnum().enumToOptions('RebateType', undefined, true)}
              placeholder={intl.formatMessage({ id: 'a.qingxuanze1' }, { value: intl.formatMessage({ id: 'a.jianglifangshi' }) })}
              fieldProps={{
                value: rebateType,
                allowClear: false,
                style: {
                  height: 40
                },
                onChange: (value: any) => {
                  setValue('rebateType' as Path<T>, value as PathValue<T, Path<T>>)
                }
              }}
              style={{ paddingRight: 8 }}
            />
          </Form.Item>
        )}
        <div className="fixed bottom-0 pb-[58px] left-3 right-3 bg-white p-3 flex justify-between gap-5 ">
          <Button
            type="default"
            size="large"
            className="flex-1"
            style={{ borderRadius: 8 }}
            onClick={onReset}
            height={isMobileOrIpad ? 46 : 42}
          >
            <FormattedMessage id="a.chongzhi" />
          </Button>
          <Button
            type="primary"
            htmlType="submit"
            size="large"
            className="flex-1 "
            style={{ borderRadius: 8 }}
            height={isMobileOrIpad ? 46 : 42}
          >
            <FormattedMessage id="a.chaxun" />
          </Button>
        </div>
      </Form>
    </div>
  )
}

export default observer(SearchPage)
