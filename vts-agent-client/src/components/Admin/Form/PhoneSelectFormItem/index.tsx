import { useEmotionCss } from '@ant-design/use-emotion-css'
import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { useCountDown } from 'ahooks'
import { Button, Form, FormInstance, Input } from 'antd'
import { InputProps } from 'antd/lib'
import { useEffect, useState } from 'react'

import AreaCodeSelect from '@/components/Form/AreaCodeSelect'
import { DEFAULT_AREA_CODE } from '@/constants'
import { regMobile } from '@/utils'

type IProps = {
  names: string[]
  form: FormInstance
  label?: React.ReactNode
  required?: boolean
  height?: number
  addonAfter?: React.ReactNode
  /**发送验证码 */
  onSend?: () => Promise<boolean>
  dropdownWidth?: number
  inputProps?: InputProps
  placeholder?: string
}

export default function PhoneSelectFormItem({
  form,
  label,
  required,
  names = [],
  height = 42,
  addonAfter,
  onSend,
  dropdownWidth = 410,
  placeholder,
  inputProps
}: IProps) {
  const intl = useIntl()
  const [loading, setLoading] = useState(false)
  const [leftTime, setLeftTime] = useState<any>(0)

  const [countDown] = useCountDown({
    leftTime,
    onEnd: () => {
      // 倒计时结束重置
      setLeftTime(undefined)
    }
  })
  const seconds = Math.round(countDown / 1000)

  const className = useEmotionCss(({ token }) => {
    return {
      '.ant-input-group-wrapper-status-error': {
        '.ant-input-wrapper': {
          border: '1px solid #ff4d4f'
        }
      },
      '.ant-input-wrapper': {
        height,
        border: '1px solid #efefef',
        borderRadius: 7,
        '&:hover': {
          borderColor: '#6a7073'
        },
        '.ant-input': {
          // height,
          height: 40,
          border: 'none !important',
          '&:focus-within': {
            boxShadow: 'none !important'
          }
        }
      },
      '.ant-input-group .ant-input-group-addon': {
        backgroundColor: '#fff !important',
        border: 'none !important'
      }
    }
  })

  const { list, run } = useModel('areaList')
  const defaultAreaCode = list?.find((item) => item.areaCode === DEFAULT_AREA_CODE)

  useEffect(() => {
    form.setFieldValue(names[1], `+${DEFAULT_AREA_CODE}`)
    form.setFieldValue(names[2], defaultAreaCode?.abbr || '')
  }, [defaultAreaCode])

  const handleSendCode = async () => {
    if (onSend) {
      setLoading(true)
      const success = await onSend()
      setLoading(false)
      if (success) {
        // 开始倒计时
        setLeftTime(60 * 1000)
      }
    }
  }

  return (
    <Form.Item
      name={names[0]}
      rootClassName={className}
      required={required}
      rules={[
        {
          required,
          validateTrigger: 'onChange',
          validator(rule, value, callback) {
            if (!value) {
              return Promise.reject(intl.formatMessage({ id: 'mt.shurushoujihaoma' }))
            } else if (!regMobile.test(value)) {
              return Promise.reject(intl.formatMessage({ id: 'mt.shoujihaobuzhengque' }))
            } else if (!form.getFieldValue('phoneAreaCode')) {
              return Promise.reject(intl.formatMessage({ id: 'mt.xuanzequhao' }))
            } else {
              return Promise.resolve()
            }
          }
        }
      ]}
      className="phoneSelect"
      label={label}
    >
      <Input
        size="large"
        addonBefore={
          <AreaCodeSelect
            name={names[1]}
            form={form}
            // valueKey="areaCode"
            onChange={(value, option = {}) => {
              // 重新验证input表单错误提示
              form.validateFields([names[0]])
              // 设置区号
              form.setFieldValue(names[1], option.areaCode)
              // 设置国家
              form.setFieldValue(names[2], option.abbr || '')
            }}
            selectProps={{
              fieldProps: {
                allowClear: false,
                bordered: false,
                style: { height: 30, width: 'auto', textAlign: 'left', paddingRight: 10, backgroundColor: '#fff', borderRadius: 12 },
                dropdownStyle: { width: dropdownWidth }
              },
              showSearch: true,
              filedConfig: { style: { marginBottom: 0 }, noStyle: true }
            }}
            pickerProps={{
              wrapperStyle: { padding: 0, margin: 0, border: 'none', width: 80 }
            }}
          />
        }
        placeholder={placeholder || intl.formatMessage({ id: 'mt.shurudianhua' })}
        style={{ width: '100%', height }}
        autoComplete="off"
        addonAfter={
          addonAfter || onSend ? (
            <>
              {seconds ? (
                <span className="text-primary text-sm cursor-pointer">
                  <FormattedMessage id="mt.codeDownload" values={{ count: seconds }} />
                </span>
              ) : (
                <Button className="!text-primary text-sm cursor-pointer" onClick={handleSendCode} type="link" loading={loading}>
                  <FormattedMessage id="mt.fasongyanzhengma" />
                </Button>
              )}
            </>
          ) : undefined
        }
        {...inputProps}
      />
    </Form.Item>
  )
}
