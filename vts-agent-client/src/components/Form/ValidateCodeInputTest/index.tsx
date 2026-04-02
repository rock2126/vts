import { FormattedMessage, useIntl } from '@umijs/max'
import { useCountDown } from 'ahooks'
import { FormInstance, message } from 'antd'
import { NamePath } from 'antd/es/form/interface'
import { forwardRef, useImperativeHandle, useState } from 'react'

import ProFormText from '@/components/Admin/Form/ProFormText'
import { sendCheckCode } from '@/services/api/agent'
import { regCode } from '@/utils'

export type Params = {
  /**手机或邮箱 */
  emailOrPhone: string
  /**手机区号 */
  phoneAreaCode?: string
}

export type ISendType = 'EMIAL' | 'PHONE'

type IProps = {
  /**手机或邮箱 */
  sendType: ISendType
  form?: FormInstance
  name?: NamePath
  style?: React.CSSProperties
  /**是否显示倒计时 */
  showCountDown?: boolean
  emailOrPhone?: string
  phoneAreaCode?: string
  disabled?: boolean
}

function ValidateCodeInput({ form, emailOrPhone, phoneAreaCode, showCountDown = true, disabled = false }: IProps, ref: any) {
  const [leftTime, setLeftTime] = useState<any>(0)
  const [params, setParams] = useState({} as Params)
  const isEmail = false
  const [showReSendBtn, setShowReSendBtn] = useState(false)

  // 关闭定时器
  const stopCountDown = () => {
    setLeftTime(undefined)
  }

  const [countDown] = useCountDown({
    leftTime,
    onEnd: () => {
      // 倒计时结束重置
      stopCountDown()
      setShowReSendBtn(true)
    }
  })
  const seconds = Math.round(countDown / 1000)

  // 发送手机、邮箱验证码
  const sendCode = async () => {
    const reqParams: any = {}
    // 邮箱
    if (isEmail) {
      reqParams.email = emailOrPhone
    }

    if (!phoneAreaCode || !emailOrPhone) {
      message.info(intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'common.shoujihaoma' }) }))
      form?.validateFields(['phone', 'phoneAreaCode'])
      return
    }

    // 手机
    if (!isEmail && phoneAreaCode && emailOrPhone) {
      reqParams.phone = emailOrPhone
      reqParams.phoneAreaCode = phoneAreaCode
    }

    const res = await sendCheckCode(reqParams)
    let success = res?.success
    if (success) {
      // 倒计时
      setLeftTime(60 * 1000)
    }

    return success
  }

  useImperativeHandle(ref, () => {
    return {
      sendCode: (params: Params) => {
        setParams(params)
        return sendCode()
      },
      stopCountDown,
      // @hack 校验验证码输入框组件是否都输入， antd Input.OTP不支持
      checkCodeInput: () => {
        return Array.from(document.querySelectorAll('#validateCode input')).every((item: any) => item.value)
      }
    }
  })

  const intl = useIntl()
  const Tips = ({ disabled }: { disabled: boolean }) => {
    return (
      <div className={`text-sm text-[#110e23] font-medium flex items-center ${disabled ? '!text-weak' : ''}`}>
        {seconds ? (
          <span className=" text-weak">
            <FormattedMessage id="a.miao" values={{ value: seconds }} />
          </span>
        ) : showReSendBtn ? (
          <span
            className="cursor-pointer"
            onClick={() => {
              sendCode()
            }}
          >
            <FormattedMessage id="common.chongxinfasong" />
          </span>
        ) : (
          <span
            className=" cursor-pointer "
            onClick={() => {
              sendCode()
            }}
          >
            <FormattedMessage id="mt.huoquyanzhengma" />
          </span>
        )}
      </div>
    )
  }

  return (
    <ProFormText
      name="checkCode"
      required={false}
      // disabled={disabled}
      label={intl.formatMessage({ id: 'a.yanzhengma' })}
      placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.yanzhengma' }) })}
      fieldProps={{
        suffix: <Tips disabled={disabled} />,
        style: {
          height: 42
        }
      }}
      rules={[
        {
          required: true,
          message: intl.formatMessage({ id: 'a.pleaseInputCodePlaceholder' }),
          pattern: regCode
        }
      ]}
    />
  )
}

export default forwardRef(ValidateCodeInput)
