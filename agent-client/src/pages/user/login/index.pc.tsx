/* eslint-disable simple-import-sort/imports */
import { LoginForm, ProFormText } from '@ant-design/pro-components'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { FormattedMessage, useIntl, useLocation, useModel } from '@umijs/max'
import { Form, Tooltip } from 'antd'
import classNames from 'classnames'
import { md5 } from 'js-md5'
import { useEffect, useRef, useState } from 'react'
import { flushSync } from 'react-dom'

import PhoneSelectFormItem from '@/components/Admin/Form/PhoneSelectFormItem'
import { ADMIN_HOME_PAGE, DEFAULT_AREA_CODE, WEB_HOME_PAGE } from '@/constants'
import { login, registerSubmitEmail, registerSubmitPhone } from '@/services/api/user'
import { goKefu, push } from '@/utils/navigator'
import { setLocalUserInfo } from '@/utils/storage'

import Logo from '@/components/Admin/Header/Logo'
import Iconfont from '@/components/Base/Iconfont'
import Loading from '@/components/Base/Lottie/Loading'
import SwitchLanguage from '@/components/SwitchLanguage'
import { useLang } from '@/context/languageProvider'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { getEnv } from '@/env'
import { regEmail, regPassword } from '@/utils'
import { message } from '@/utils/message'
import { observer } from 'mobx-react'
import RegisterValidateCode, { IValidateCodeType } from '../comp/RegisterValidateCode'

type ITabType = 'LOGIN' | 'REGISTER'

function Content() {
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
  const registerWay = global.registerWay

  const username = Form.useWatch('username', form)
  const password = Form.useWatch('password', form)
  const phoneAreaCode = Form.useWatch('phoneAreaCode', form) || `+${DEFAULT_AREA_CODE}` // 默认香港区号

  const validateCodeRef = useRef<any>() // 注册、重置密码验证码
  const pwdTipsRef = useRef<any>()

  const [captchaInfo, setCaptchaInfo] = useState({} as User.Captcha)

  const handleCaptcha = async () => {
    // const res = await getCaptcha()
    // setCaptchaInfo(res)
  }

  useEffect(() => {
    handleCaptcha()
  }, [])

  useEffect(() => {
    // 确定用哪种方式登录或注册
    setIsEmailTab(registerWay === 'EMAIL')
  }, [registerWay])

  const className = useEmotionCss(({ token }) => {
    return {
      position: 'relative',
      '.ant-form-item': {
        marginBottom: 26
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
      const result = await login({
        username: values.username?.trim(),
        password: md5(values.password?.trim() as string),
        phoneAreaCode,
        tenanId: '000000',
        type: 'account',
        // grant_type: 'captcha',
        grant_type: 'password',
        scope: 'all'
      })

      if (result?.success) {
        // 缓存用户信息
        setLocalUserInfo(result as User.UserInfo)

        // 重新获取用户信息
        // @ts-ignore
        // const hasAccount = currentUser?.accountList?.filter((item) => !item.isSimulate)?.length > 0
        // const jumpPath = hasAccount ? WEB_HOME_PAGE : ADMIN_HOME_PAGE
        // const jumpPath = ADMIN_HOME_PAGE // 直接跳转到个人中心
        setTimeout(() => {
          setLoading(false)
          // push(jumpPath)
          push(WEB_HOME_PAGE)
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
    const params = {
      emailOrPhone: username,
      validateCode: values.validateCode,
      password: md5(values.password as string),
      country: values.country,
      code: ENV.REGISTER_APP_CODE,
      phoneAreaCode: values.phoneAreaCode
    } as User.RegisterParams

    if (!isEmailTab) {
      params.phoneAreaCode = phoneAreaCode
    }
    const res = await reqFn(params)
    setLoading(false)
    if (res.success) {
      // 关闭定时器
      validateCodeRef.current?.stopCountDown?.()
      setTabActiveKey('LOGIN')
      message.info(intl.formatMessage({ id: 'mt.zhucechenggong' }))

      // 自动登录(无需验证码方式)
      const result = await login({
        username,
        password: md5(values.password as string),
        phoneAreaCode,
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

    return (
      <div
        className={classNames('flex items-center justify-center flex-1 h-full', rootClassName)}
        style={{ display: showValidateCodeInput || validateCodeType === 'RESET_PWD' ? 'none' : 'flex' }}
      >
        {!loading && (
          <LoginForm
            // title={
            //   <div className="mb-8 cursor-pointer" onClick={goHome}>
            //     <img src="/platform/img/pc-logo.svg" alt="logo" className="h-[68px] w-[242px]" />
            //   </div>
            // }
            rootClassName={className}
            containerStyle={{
              padding: 0
            }}
            contentStyle={{
              width: 530,
              height: 554,
              padding: '48px 50px 56px 50px',
              borderRadius: 8,
              margin: 'auto',
              background: '#fff'
            }}
            submitter={{
              searchConfig: {
                submitText: isLoginTab ? intl.formatMessage({ id: 'mt.denglu' }) : <span>{intl.formatMessage({ id: 'mt.lijizhuce' })}</span>
              },
              submitButtonProps: {
                style: { height: 48, width: '100%' },
                disabled: !username || !password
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
              phoneAreaCode: `+${DEFAULT_AREA_CODE}`,
              country: defaultAreaCode?.abbr || ''
            }}
          >
            <Logo />
            <div className="text-[38px] leading-[44px] font-extrabold text-[#051c2c] mt-6">
              <FormattedMessage id="a.welcomeback" values={{ value: getEnv().name }} />
            </div>

            <div className="text-lg leading-[26px] text-[#5c5c5c] mt-2">
              <FormattedMessage id="a.logintotheenterprise" />
            </div>

            <div className="h-[30px]"></div>

            {/* 电子邮箱 */}
            {isEmailTab && (
              <ProFormText
                name="username"
                fieldProps={{
                  size: 'large'
                }}
                placeholder={intl.formatMessage({ id: 'mt.shurudianziyouxiang' })}
                required={false}
                label={<FormattedMessage id="common.dianziyouxiang" />}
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
                names={['username', 'phoneAreaCode', 'country']}
                form={form}
                label={<FormattedMessage id="common.shoujihaoma" />}
                // required={false}
              />
            )}
            <ProFormText.Password
              name="password"
              required={false}
              label={intl.formatMessage({ id: 'common.mima' })}
              placeholder={intl.formatMessage({ id: 'mt.shurumima' })}
              fieldProps={{
                size: 'large',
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

            {ENV.FORGOT_PASSWORD_MODULE && (
              <div className="text-gray-500 text-sm  cursor-pointer -mt-[14px] mb-[22px]">
                <FormattedMessage id="a.wangjimima" />
                <span
                  className="text-primary"
                  onClick={() => {
                    push('/user/reset')
                  }}
                >
                  <FormattedMessage id="a.zhaohuimima" />
                </span>
              </div>
            )}
            {/* {isLoginTab && (
              <div className="flex items-center gap-2">
                <ProFormText
                  name="captchaCode"
                  fieldProps={{
                    size: 'large'
                  }}
                  label={intl.formatMessage({ id: 'mt.tuxingyanzhengma' })}
                  placeholder={intl.formatMessage({ id: 'mt.shuruyanzhengma' })}
                  required={false}
                  rules={[
                    {
                      required: true,
                      message: intl.formatMessage({ id: 'mt.shuruyanzhengma' })
                    }
                  ]}
                  formItemProps={{ style: { width: '100%' } }}
                />
                <div className="border-gray-220 border rounded-lg cursor-pointer w-auto overflow-hidden h-[49px]" onClick={handleCaptcha}>
                  <img src={captchaInfo.image} className="w-full h-full" />
                </div>
              </div>
            )} */}
          </LoginForm>
        )}

        {loading && (
          <div className="bg-white rounded-lg w-[490px] h-[520px] flex items-center self-center justify-center flex-col">
            <div>
              <Loading />
            </div>
            <div className="flex flex-col items-center justify-center relative -top-5 px-6">
              <div className="text-lg text-primary font-semibold">
                <FormattedMessage id="mt.dengluzhong" />
              </div>
              <div className="pt-4 text-sm text-secondary">{/* <FormattedMessage id="mt.loginTips" /> */}</div>
            </div>
          </div>
        )}
      </div>
    )
  }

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

function Login() {
  const { pathname } = useLocation()
  const { setMode } = useTheme()
  const ENV = getEnv()

  // @TODO 临时设置切换主题，后面删除
  useEffect(() => {
    if (pathname !== '/trade') {
      setMode('light')
    }
  }, [pathname])

  const { theme } = useTheme()

  return (
    <div className="flex flex-col bg-[url(/img/agent/bg-p.png)] bg-no-repeat bg-[size:100%_100%] h-full overflow-hidden bg-gray-50">
      <div className="flex gap-x-4 justify-between items-center px-8 pt-6">
        <Logo />
        <div className="flex gap-x-4 items-center">
          <SwitchLanguage isAdmin={false} />
          <Tooltip title={<FormattedMessage id="mt.zaixiankefu" />} placement="bottom">
            <div className=" cursor-pointer md:bg-gray-bg2 md:h-[52px] md:w-[52px] flex items-center justify-center rounded-full hover:bg-white">
              <Iconfont name="kefu" width={32} height={32} color={theme} onClick={goKefu} />
            </div>
          </Tooltip>
        </div>
        {/* <div className="cursor-pointer relative -top-[1px]" onClick={goKefu}>
          <img src="/img/uc/kefu.png" width={28} height={28} />
        </div> */}
      </div>
      <div className="flex-1 flex flex-col">
        <Content />
      </div>
      <div className="flex mb-7 justify-center">
        <div className="md:w-[1200px] flex flex-col items-center justify-center">
          {/* <div className="mb-5">
            {links.map((item, idx) => {
              return (
                <a target="_blank" key={idx} className="inline-block p-4 mr-5">
                  <img src={item.icon} width={28} height={28} />
                </a>
              )
            })}
          </div> */}
          <div className="text-center text-xs mb-2 text-gray-380">
            <FormattedMessage id="mt.fengxianjinggao" />
            :Digital asset trading is an emerging industry with bright prospects, but it also co
            <br />
            <span>{ENV.name} © 2023Cookie Preferences</span>
          </div>
        </div>
      </div>
    </div>
  )
}

export default observer(Login)
