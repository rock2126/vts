/* eslint-disable simple-import-sort/imports */
import { LoginForm, ProFormText } from '@ant-design/pro-components'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { FormattedMessage, getIntl, useIntl, useModel, useSearchParams } from '@umijs/max'
import { Form } from 'antd'
import classNames from 'classnames'
import { md5 } from 'js-md5'
import { useEffect, useMemo, useRef, useState } from 'react'
import { flushSync } from 'react-dom'

import PhoneSelectFormItem from '@/components/Admin/Form/PhoneSelectFormItem'
import Tabs from '@/components/Base/Tabs'
import PlatformLogo from '@/components/Base/PlatformLogo'
import { ADMIN_HOME_PAGE, DEFAULT_AREA_CODE, WEB_HOME_PAGE } from '@/constants'
import { login, registerSubmitEmail, registerSubmitPhone } from '@/services/api/user'
import { goHome, push } from '@/utils/navigator'
import { setLocalUserInfo } from '@/utils/storage'

import SelectCountryFormItem from '@/components/Admin/Form/SelectCountryFormItem'
import Loading from '@/components/Base/Lottie/Loading'
import PwdTips from '@/components/PwdTips'
import { getAppRegisterCode } from '@/constants/config'
import { useLang } from '@/context/languageProvider'
import { useStores } from '@/context/mobxProvider'
import { getEnv } from '@/env'
import { PrivacyPolicyService } from '@/pages/webapp/pages/Welcome/RegisterSection/PrivacyPolicyService'
import { regEmail, regPassword } from '@/utils'
import { validateNonEmptyFields } from '@/utils/form'
import { message } from '@/utils/message'
import { useTitle } from 'ahooks'
import { observer } from 'mobx-react'
import RegisterValidateCode, { IValidateCodeType } from '../comp/RegisterValidateCode'

type ITabType = 'LOGIN' | 'REGISTER'

const shouldSwitchToEmailMode = (value?: string) => {
  const trimmed = String(value || '').trim()
  if (!trimmed) return false
  // Match email-like input/autofill (contains '@' with non-whitespace chars), never matching digits or '+areaCode phone'
  return trimmed.includes('@') && !/\s/.test(trimmed)
}

function Login() {
  const intl = useIntl()
  const { global } = useStores()
  const { initialState, setInitialState } = useModel('@@initialState')
  const [tabActiveKey, setTabActiveKey] = useState<ITabType>('LOGIN') // 登录、注册
  const [form] = Form.useForm()
  const ENV = getEnv()
  const [isEmailTab, setIsEmailTab] = useState(true) // 邮箱和手机选项切换
  const [loading, setLoading] = useState(false)
  const [showValidateCodeInput, setShowValidateCodeInput] = useState(false) // 打开验证码输入框
  const [validateCodeType, setValidateCodeType] = useState<IValidateCodeType>('REGISTER') // 验证码类型 忘记密码、注册

  const isLoginTab = tabActiveKey === 'LOGIN'

  const [query] = useSearchParams()
  const registerType = query.get('registerType') as string
  const userType = query.get('userType') as string
  const registerWay = registerType ?? global.registerWay
  const oneWay = registerType || userType === '5'

  useEffect(() => {
    const activeKey = query.get('activeKey') as string
    if (activeKey) {
      setTabActiveKey(activeKey as ITabType)
    }
  }, [query])

  const tabs = useMemo(
    () => [
      {
        key: 'LOGIN',
        label: (
          <span className="text-primary font-medium text-lg">
            <FormattedMessage id="mt.denglu" />
          </span>
        )
      },
      ...(oneWay
        ? []
        : [
            {
              key: 'REGISTER',
              label: (
                <span className="text-secondary text-lg font-medium hover:text-primary">
                  <FormattedMessage id="mt.kailixinzhanghu" />
                </span>
              )
            }
          ])
    ],
    [oneWay]
  )

  const username = Form.useWatch('username', form)
  const password = Form.useWatch('password', form)
  const phoneAreaCode = Form.useWatch('phoneAreaCode', form) || `+${DEFAULT_AREA_CODE}` // 默认香港区号

  const validateCodeRef = useRef<any>() // 注册、重置密码验证码
  const pwdTipsRef = useRef<any>()
  const pendingFormRef = useRef<{ password?: string; username?: string; phoneAreaCode?: string; country?: string }>({}) // 注册时暂存表单值，防止表单卸载后丢失

  const [captchaInfo, setCaptchaInfo] = useState({} as User.Captcha)

  const handleCaptcha = async () => {
    // const res = await getCaptcha()
    // setCaptchaInfo(res)
  }

  useEffect(() => {
    handleCaptcha()
  }, [])

  useEffect(() => {
    // 确定用哪种方式登录或注册（若登录模式下表单已有邮箱值则不被异步 registerWay 覆盖）
    const currentUsername = form.getFieldValue('username')
    if (isLoginTab && shouldSwitchToEmailMode(currentUsername)) {
      setIsEmailTab(true)
      return
    }
    setIsEmailTab(registerWay === 'EMAIL')
  }, [registerWay, isLoginTab, form])

  // 当浏览器自动填充或用户输入邮箱到手机号输入框时，自动平滑切换到邮箱模式且保留已填邮箱与密码
  const switchToEmailPreservingValues = (rawValue: string) => {
    if (!isLoginTab || oneWay || isEmailTab || !shouldSwitchToEmailMode(rawValue)) return false
    const trimmed = rawValue.trim()
    const currentPassword = form.getFieldValue('password')
    flushSync(() => {
      setIsEmailTab(true)
    })
    form.setFieldsValue({
      username: trimmed,
      ...(currentPassword !== undefined ? { password: currentPassword } : {})
    })
    if (regEmail.test(trimmed)) {
      form.validateFields(['username']).catch(() => {})
    }
    return true
  }

  // 检测监听到的 username 值变化（含表单赋值 / 受控输入）
  useEffect(() => {
    if (isLoginTab && !oneWay && !isEmailTab && shouldSwitchToEmailMode(username)) {
      switchToEmailPreservingValues(String(username))
    }
  }, [username, isLoginTab, oneWay, isEmailTab])

  // 兜底检测浏览器自动填充（Chrome/Safari 可能在挂载早期或无焦点时填充 DOM 而不立即触发 React onChange）
  useEffect(() => {
    if (!isLoginTab || oneWay || isEmailTab || loading) return
    const checkAutofilledDom = () => {
      const input = document.querySelector<HTMLInputElement>('input[name="username"], .phoneSelect input.ant-input')
      const domValue = input?.value || ''
      if (shouldSwitchToEmailMode(domValue)) {
        switchToEmailPreservingValues(domValue)
        return true
      }
      return false
    }
    if (checkAutofilledDom()) return
    const t1 = window.setTimeout(checkAutofilledDom, 150)
    const t2 = window.setTimeout(checkAutofilledDom, 500)
    const t3 = window.setTimeout(checkAutofilledDom, 1200)
    const handleAnimationStart = (e: AnimationEvent) => {
      if (e.target instanceof HTMLInputElement) {
        if (shouldSwitchToEmailMode(e.target.value)) {
          switchToEmailPreservingValues(e.target.value)
        } else {
          checkAutofilledDom()
        }
      }
    }
    document.addEventListener('animationstart', handleAnimationStart, true)
    return () => {
      window.clearTimeout(t1)
      window.clearTimeout(t2)
      window.clearTimeout(t3)
      document.removeEventListener('animationstart', handleAnimationStart, true)
    }
  }, [isLoginTab, oneWay, isEmailTab, loading])

  const className = useEmotionCss(({ token }) => {
    return {
      position: 'relative',
      '.ant-form-item': {
        marginBottom: 30
      }
    }
  })

  const rootClassName = useEmotionCss(({ token }) => {
    return {
      '.ant-pro-form-login-main': {
        position: 'relative',
        '&::after': {
          position: 'absolute',
          right: 0,
          left: 0,
          top: 58,
          borderBottom: '1px solid #f0f0f0',
          content: "''"
        }
      },
      '.ant-input-affix-wrapper-lg': {
        paddingTop: '13px !important',
        paddingBottom: '13px !important'
      },
      '.ant-tabs': {
        marginBottom: 24
      },
      '.ant-form-item .ant-form-item-label >label': {
        fontSize: 14,
        color: '#9c9c9c',
        width: '100%'
      },
      '.ant-btn-primary:disabled': {
        background: 'rgba(156, 156, 156, .5) !important'
      }
    }
  })

  const fetchUserInfo = async () => {
    const userInfo = await initialState?.fetchUserInfo?.()
    if (userInfo) {
      flushSync(() => {
        setInitialState((s) => ({
          ...s,
          currentUser: userInfo
        }))
      })
    }
    return userInfo
  }

  // 登录
  const handleSubmitLogin = async (values: User.LoginParams) => {
    try {
      setLoading(true)
      const resolvedUsername = values.username?.trim()
      const useEmailLogin = isEmailTab || shouldSwitchToEmailMode(resolvedUsername)
      const result = await login(
        {
          username: resolvedUsername,
          password: md5(values.password as string),
          phoneAreaCode: useEmailLogin ? '' : phoneAreaCode,
          tenanId: '000000',
          type: 'account',
          // grant_type: 'captcha',
          grant_type: 'password',
          scope: 'all'
        }
        // {
        //   headers: {
        //     'Captcha-Code': values.captchaCode,
        //     'Captcha-Key': captchaInfo.key
        //   }
        // }
      )

      if (result?.success) {
        // 缓存用户信息
        setLocalUserInfo(result as User.UserInfo)

        // 重新获取用户信息
        const currentUser = await fetchUserInfo()
        // @ts-ignore
        const hasAccount = currentUser?.accountList?.filter((item) => !item.isSimulate)?.length > 0
        const jumpPath = hasAccount ? WEB_HOME_PAGE : ADMIN_HOME_PAGE
        // const jumpPath = ADMIN_HOME_PAGE // 直接跳转到个人中心
        setTimeout(() => {
          setLoading(false)
          push(jumpPath)
        }, 2000)

        return
      } else {
        // 刷新验证码
        handleCaptcha()
        setLoading(false)
      }
    } catch (error: any) {
      message.info(error.message)
      setLoading(false)
    }
  }

  // 获取六位数验证码
  const handleSendValidateCode = async () => {
    // 在表单可能因 loading 卸载前，先保存所有需要的表单值
    const formValues = form.getFieldsValue()
    pendingFormRef.current = {
      password: formValues.password || password,
      username: formValues.username || username,
      phoneAreaCode: formValues.phoneAreaCode || phoneAreaCode,
      country: formValues.country
    }
    setShowValidateCodeInput(true)
    setValidateCodeType('REGISTER')
    setTimeout(() => {
      validateCodeRef.current?.sendCode({
        emailOrPhone: username,
        phoneAreaCode
      })
    }, 300)
  }

  // 注册-输入验证码后回退调用
  const handleSubmitRegister = async () => {
    setLoading(true)
    const formData = form.getFieldsValue() // 注册表单数据
    const validateCodeFormData = validateCodeRef.current?.form?.getFieldsValue?.() || {} // 验证码表单数据
    const values = {
      ...formData,
      ...validateCodeFormData
    }
    // console.log('values===', values)
    const reqFn = isEmailTab ? registerSubmitEmail : registerSubmitPhone
    const pending = pendingFormRef.current
    const rawPassword = pending.password || password || values.password
    if (!rawPassword) {
      message.error(intl.formatMessage({ id: 'common.opFailed' }))
      setLoading(false)
      return
    }
    const hashedPassword = md5(rawPassword)
    const resolvedUsername = pending.username || username || values.username
    const resolvedPhoneAreaCode = pending.phoneAreaCode || phoneAreaCode || values.phoneAreaCode
    const resolvedCountry = pending.country || values.country
    const params = {
      emailOrPhone: resolvedUsername,
      validateCode: values.validateCode,
      password: hashedPassword,
      country: resolvedCountry,
      code: getAppRegisterCode(),
      phoneAreaCode: resolvedPhoneAreaCode
    } as User.RegisterParams

    if (!isEmailTab) {
      params.phoneAreaCode = resolvedPhoneAreaCode
    }
    const res = await reqFn(params)
    setLoading(false)
    if (res.success) {
      // 关闭定时器
      validateCodeRef.current?.stopCountDown?.()
      setTabActiveKey('LOGIN')
      message.success(intl.formatMessage({ id: 'mt.zhucechenggong' }))

      // 自动登录(无需验证码方式)
      const result = await login({
        username: resolvedUsername,
        password: hashedPassword,
        phoneAreaCode: resolvedPhoneAreaCode,
        tenanId: '000000',
        type: 'account',
        grant_type: 'password',
        scope: 'all'
      })

      if (result?.success) {
        // 缓存用户信息
        setLocalUserInfo(result)

        // 重新获取用户信息
        const currentUser = await fetchUserInfo()
        // @ts-ignore
        const hasAccount = currentUser?.accountList?.filter((item) => !item.isSimulate)?.length > 0
        const jumpPath = hasAccount ? WEB_HOME_PAGE : ADMIN_HOME_PAGE
        push(jumpPath)
        // 直接跳转到账户选择页面
        // push(ADMIN_HOME_PAGE)
      }
    }
  }

  const renderLoginContent = () => {
    const { list, run } = useModel('areaList')
    const { lng } = useLang()

    const defaultAreaCode = list?.find((item) => item.areaCode === DEFAULT_AREA_CODE)

    useEffect(() => {
      validateNonEmptyFields(form)
    }, [lng])

    return (
      <div
        className={classNames('flex items-center justify-center mt-10 flex-1 h-full', rootClassName)}
        style={{ display: showValidateCodeInput || validateCodeType === 'RESET_PWD' ? 'none' : 'flex' }}
      >
        {!loading && (
          <LoginForm
            title={
              <div className="mb-8 cursor-pointer" onClick={goHome}>
                <PlatformLogo placement="auth" />
              </div>
            }
            rootClassName={className}
            contentStyle={{
              width: 490,
              padding: '6px 40px 40px',
              borderRadius: 8,
              marginTop: 24,
              background: '#fff'
            }}
            submitter={{
              searchConfig: {
                submitText: isLoginTab ? intl.formatMessage({ id: 'mt.denglu' }) : <span>{intl.formatMessage({ id: 'mt.lijizhuce' })}</span>
              },
              submitButtonProps: {
                style: { height: 48, width: '100%' }
              }
            }}
            onFinish={async (values) => {
              if (isLoginTab) {
                handleSubmitLogin(values as User.LoginParams)
              } else {
                handleSendValidateCode()
              }
            }}
            form={form}
            initialValues={{
              phoneAreaCode: `+${DEFAULT_AREA_CODE}`
            }}
            actions={
              <>
                {isLoginTab && (
                  <div
                    className="text-gray-500 text-sm text-center cursor-pointer"
                    onClick={() => {
                      setValidateCodeType('RESET_PWD')
                    }}
                  >
                    <FormattedMessage id="mt.wangjimima" />
                  </div>
                )}
                {!isLoginTab && (
                  <div>
                    {/* <FormattedHTMLMessage id="mt.zhucetips" /> */}
                    <PrivacyPolicyService isPC />
                  </div>
                )}
              </>
            }
          >
            <Tabs
              activeKey={tabActiveKey}
              onChange={(key: any) => {
                setTabActiveKey(key)

                // if (key === 'LOGIN') {
                //   form.validateFields(['password'])
                // }
              }}
              centered
              tabBarGutter={130}
              hiddenBottomLine
              items={tabs}
            />
            {/* 选择国家地区 */}
            {!isLoginTab && <SelectCountryFormItem form={form} defaultAreaCode={defaultAreaCode} />}

            {/* 电子邮箱 */}
            {isEmailTab && (
              <ProFormText
                name="username"
                fieldProps={{
                  size: 'large',
                  type: 'email',
                  autoComplete: 'username'
                }}
                placeholder={intl.formatMessage({ id: 'mt.shurudianziyouxiang' })}
                required={false}
                label={
                  !oneWay ? (
                    <div className="flex items-center justify-between w-full">
                      <FormattedMessage id="common.dianziyouxiang" />
                      <span
                        className="cursor-pointer text-sm font-normal"
                        style={{ color: '#f0a500' }}
                        onClick={() => {
                          setIsEmailTab(false)
                          form.resetFields(['username'])
                        }}
                      >
                        <FormattedMessage id="common.shoujihaoma" />
                      </span>
                    </div>
                  ) : (
                    <FormattedMessage id="common.dianziyouxiang" />
                  )
                }
                rules={[
                  {
                    required: true,
                    message: intl.formatMessage({ id: 'mt.youxianggeshibuzhengque' }),
                    pattern: regEmail
                  }
                ]}
              />
            )}

            {/* 手机号码 */}
            {!isEmailTab && (
              <PhoneSelectFormItem
                names={['username', 'phoneAreaCode']}
                form={form}
                inputProps={{
                  autoComplete: isLoginTab ? 'username' : 'tel-national',
                  onChange: (e) => {
                    const nextValue = e.target.value
                    if (isLoginTab && !oneWay && shouldSwitchToEmailMode(nextValue)) {
                      switchToEmailPreservingValues(nextValue)
                    }
                  },
                  onInput: (e) => {
                    const nextValue = (e.target as HTMLInputElement).value
                    if (isLoginTab && !oneWay && shouldSwitchToEmailMode(nextValue)) {
                      switchToEmailPreservingValues(nextValue)
                    }
                  }
                }}
                label={
                  !oneWay ? (
                    <div className="flex items-center justify-between w-full">
                      <FormattedMessage id="common.shoujihaoma" />
                      <span
                        className="cursor-pointer text-sm font-normal"
                        style={{ color: '#f0a500' }}
                        onClick={() => {
                          setIsEmailTab(true)
                          form.resetFields(['username', 'phoneAreaCode'])
                        }}
                      >
                        <FormattedMessage id="common.dianziyouxiang" />
                      </span>
                    </div>
                  ) : (
                    <FormattedMessage id="common.shoujihaoma" />
                  )
                }
              />
            )}
            <ProFormText.Password
              name="password"
              required={false}
              label={intl.formatMessage({ id: 'common.mima' })}
              placeholder={intl.formatMessage({ id: 'mt.shurumima' })}
              fieldProps={{
                size: 'large',
                autoComplete: isLoginTab ? 'current-password' : 'new-password',
                onFocus: () => {
                  pwdTipsRef?.current?.show()
                },
                onBlur: () => {
                  pwdTipsRef?.current?.hide()
                }
              }}
              rules={[
                {
                  required: true,
                  message: isLoginTab
                    ? intl.formatMessage({ id: 'mt.qingshurumima' })
                    : intl.formatMessage({ id: 'mt.pleaseInputPwdPlaceholder' }),
                  pattern: isLoginTab ? undefined : regPassword
                }
              ]}
            />
            {!isLoginTab && (
              <div className="mb-4">
                <PwdTips pwd={password} ref={pwdTipsRef} />
              </div>
            )}
          </LoginForm>
        )}

        {loading && (
          <div className="bg-white rounded-lg w-[490px] h-[520px] flex items-center justify-center flex-col">
            <div>
              <Loading />
            </div>
            <div className="flex flex-col items-center justify-center relative -top-5 px-6">
              <div className="text-lg text-primary font-semibold">
                <FormattedMessage id="mt.dengluzhong" />
              </div>
              <div className="pt-4 text-sm text-secondary">
                <FormattedMessage id="mt.loginTips" />
              </div>
            </div>
          </div>
        )}
      </div>
    )
  }

  oneWay && useTitle(getIntl().formatMessage({ id: 'mt.denglu' }))

  return (
    <>
      {/* 登录、注册切换 */}
      {renderLoginContent()}
      {/* 发送注册验证码组件、忘记密码 */}
      <RegisterValidateCode
        sendType={isEmailTab ? 'EMIAL' : 'PHONE'}
        ref={validateCodeRef}
        onConfirm={handleSubmitRegister}
        onBack={() => {
          // 返回重置
          setValidateCodeType('REGISTER')
          setShowValidateCodeInput(false)
        }}
        // 注册验证码、重置密码
        type={validateCodeType}
        open={showValidateCodeInput}
      />
    </>
  )
}

export default observer(Login)
