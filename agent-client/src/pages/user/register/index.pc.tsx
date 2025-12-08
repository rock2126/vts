/* eslint-disable simple-import-sort/imports */
import { ProForm, ProFormCheckbox, ProFormText } from '@ant-design/pro-components'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { FormattedMessage, useIntl, useLocation, useModel, useSearchParams } from '@umijs/max'
import { Form, Tooltip } from 'antd'
import classNames from 'classnames'
import { useEffect, useMemo, useRef, useState } from 'react'
import { flushSync } from 'react-dom'

import PhoneSelectFormItem from '@/components/Admin/Form/PhoneSelectFormItem'
import { DEFAULT_AREA_CODE, WEB_HOME_PAGE } from '@/constants'
import { goKefu, push } from '@/utils/navigator'

import ProFormSelect from '@/components/Admin/Form/ProFormSelect'
import Logo from '@/components/Admin/Header/Logo'
import Button from '@/components/Base/Button'
import Iconfont from '@/components/Base/Iconfont'
import Loading from '@/components/Base/Lottie/Loading'
import ValidateCodeInputTest from '@/components/Form/ValidateCodeInputTest'
import PwdTips from '@/components/PwdTips'
import SwitchLanguage from '@/components/SwitchLanguage'
import { useEnv } from '@/context/envProvider'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { getEnv } from '@/env'
import { agentReg, userReg } from '@/services/api/agent'
import { login } from '@/services/api/user'
import { regEmail, regPassword } from '@/utils'
import { cn } from '@/utils/cn'
import { message } from '@/utils/message'
import { setLocalUserInfo } from '@/utils/storage'
import { md5 } from 'js-md5'
import { observer } from 'mobx-react'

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
  const [logging, setLogin] = useState(false)
  const [step, setStep] = useState(1)

  const [searchParams] = useSearchParams()
  const accountGroupName = searchParams.get('accountGroupName')
  const invitationCode = searchParams.get('invitationCode')

  const isAgent = useMemo(() => !accountGroupName, [accountGroupName])

  useEffect(() => {
    if (isAgent) {
      form.setFieldsValue({
        accountType: 'AGENT_ACCOUNT'
      })
    } else {
      form.setFieldsValue({
        platformEnumType: 'STELLUX',
        accountType: accountGroupName
      })
    }
    form.setFieldsValue({
      currency: 'USD'
    })
  }, [isAgent])

  const isLoginTab = tabActiveKey === 'LOGIN'
  const registerWay = global.registerWay

  const phone = Form.useWatch('phone', form)
  const password = Form.useWatch('password', form)
  const platformEnumType = Form.useWatch('platformEnumType', form)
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
        paddingTop: '7px !important',
        paddingBottom: '7px !important',
        lineHeight: '14px !important'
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

  const onSuccess = () => {
    setStep(2)

    setTimeout(() => {
      setStep(3)
    }, 500)
  }

  // 注册-输入验证码后回退调用
  const handleSubmitRegister = async () => {
    // setLoading(true)
    const formData = form.getFieldsValue() // 注册表单数据
    const { read, password, confirmPassword, ...data } = formData
    const params = {
      ...data,
      invitationCode,
      password: md5(password),
      confirmPassword: md5(confirmPassword)
    }

    const reqFn = isAgent ? agentReg : userReg
    const res = await reqFn(params)

    setLoading(false)
    if (res.success) {
      onSuccess()
    }
  }

  const { isMobileOrIpad } = useEnv()
  const renderLoginContent = (step: number) => {
    const { list, run } = useModel('areaList')

    const defaultAreaCode = list?.find((item) => item.areaCode === DEFAULT_AREA_CODE)

    return (
      <div className={classNames('flex items-center justify-center flex-1 h-full', step === 3 && 'hidden', rootClassName)}>
        {!loading && (
          <ProForm
            // title={
            //   <div className="mb-8 cursor-pointer" onClick={goHome}>
            //     <img src="/platform/img/pc-logo.svg" alt="logo" className="h-[68px] w-[242px]" />
            //   </div>
            // }
            disabled={step !== 1}
            onFinish={handleSubmitRegister}
            rootClassName={className}
            style={{
              width: 798,
              // height: 852,
              padding: '48px 32px 32px 32px',
              borderRadius: 32,
              background: '#fff',
              maxWidth: '100%',
              margin: 'auto'
            }}
            submitter={false}
            form={form}
            initialValues={{
              phoneAreaCode: `+${DEFAULT_AREA_CODE}`,
              country: defaultAreaCode?.abbr || ''
            }}
          >
            <div className="flex gap-[22px] items-start">
              <div>
                <Logo />
                <div className="mt-[62px]">
                  <div className="flex flex-col gap-[15px]">
                    <div className="text-lg leading-[18px] text-[#051c2c] flex flex-row items-center gap-[18px] h-[38px]">
                      <div className="w-[38px] h-[38px] rounded-full bg-[#051c2c] text-white flex items-center justify-center">1</div>
                      <span className=" font-medium">{intl.formatMessage({ id: 'a.jibenziliao' })}</span>
                    </div>
                    <div className="flex flex-col gap-1 ml-[18px]">
                      <div className="w-[1px] h-1 bg-[#051c2c]"></div>
                      <div className="w-[1px] h-1 bg-[#051c2c]"></div>
                      <div className="w-[1px] h-1 bg-[#051c2c]"></div>
                      <div className="w-[1px] h-1 bg-[#051c2c]"></div>
                      <div className="w-[1px] h-1 bg-[#051c2c]"></div>
                    </div>
                    <div
                      className={cn('text-lg leading-[18px] text-[#051c2c] flex flex-row items-center gap-[18px] h-[38px]', {
                        'text-[#9c9c9c]': step !== 2
                      })}
                    >
                      <div
                        className={cn('w-[38px] h-[38px] rounded-full bg-[#051c2c] text-white flex items-center justify-center', {
                          'bg-white border border-[#9c9c9c] text-[#9c9c9c]': step !== 2
                        })}
                      >
                        2
                      </div>
                      <span className=" font-medium">{intl.formatMessage({ id: 'a.wanchengzhuce' })}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div>
                <div className="text-[38px] leading-[44px] font-extrabold text-[#051c2c]">
                  {isAgent ? <FormattedMessage id="a.shenqingdailizhanghu" /> : <FormattedMessage id="a.shenqingzhenshizhanghu" />}
                </div>
                <div className="h-[30px]"></div>
                {/* 选择国家地区 */}
                <div className="grid-cols-2 grid gap-x-[18px]">
                  {/* 手机号码 */}
                  <PhoneSelectFormItem
                    names={['phone', 'phoneAreaCode', 'country']}
                    form={form}
                    label={<FormattedMessage id="common.shoujihaoma" />}
                    required={true}
                  />
                  <Form.Item name="country" hidden></Form.Item>

                  <ValidateCodeInputTest
                    form={form}
                    sendType="PHONE"
                    emailOrPhone={phone}
                    phoneAreaCode={phoneAreaCode}
                    showCountDown={false}
                  />
                </div>
                {/* 电子邮箱 */}
                <ProFormText
                  name="email"
                  fieldProps={{
                    style: {
                      height: 42
                    }
                  }}
                  placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'common.dianziyouxiang' }) })}
                  required={true}
                  label={<FormattedMessage id="common.dianziyouxiang" />}
                  rules={[
                    {
                      required: true,
                      message: intl.formatMessage({ id: 'mt.youxianggeshibuzhengque' }),
                      pattern: regEmail
                    }
                  ]}
                />
                <ProFormText.Password
                  name="password"
                  required={true}
                  label={intl.formatMessage({ id: 'a.kehuzhongxindenglumima' })}
                  placeholder={intl.formatMessage(
                    { id: 'a.qingshuru1' },
                    { value: intl.formatMessage({ id: 'a.kehuzhongxindenglumima' }) }
                  )}
                  fieldProps={{
                    style: {
                      height: 42
                    },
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

                <div className="mb-4">
                  <PwdTips pwd={password} ref={pwdTipsRef} />
                </div>
                <ProFormText.Password
                  name="confirmPassword"
                  required={true}
                  label={intl.formatMessage({ id: 'a.querenmima' })}
                  placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.querenmima' }) })}
                  fieldProps={{
                    style: {
                      height: 42
                    }
                  }}
                  rules={[
                    // {
                    //   required: true,
                    //   message: intl.formatMessage({ id: 'mt.qingshurumima' }),
                    //   pattern: regPassword
                    // },
                    {
                      validator: (_, value) => {
                        if (value && value !== form.getFieldValue('password')) {
                          return Promise.reject(new Error(intl.formatMessage({ id: 'mt.mimabuyizhi' })))
                        }
                        return Promise.resolve()
                      }
                    }
                  ]}
                />

                {!isAgent && (
                  <ProFormText
                    name="platformEnumType"
                    fieldProps={{
                      style: {
                        height: 42
                      }
                    }}
                    label={<FormattedMessage id="a.jiaoyipintai" />}
                    placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.jiaoyipintai' }) })}
                    required={false}
                    disabled
                  />
                )}

                {!isAgent && (
                  <ProFormText
                    name="accountType"
                    fieldProps={{
                      style: {
                        height: 42
                      }
                    }}
                    label={<FormattedMessage id="a.zhanghuleixing" />}
                    placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.zhanghuleixing' }) })}
                    required={false}
                    disabled
                  />
                )}

                {isAgent && (
                  <ProFormSelect
                    name="accountType"
                    fieldProps={{
                      style: {
                        height: 42
                      },
                      value: 'AGENT_ACCOUNT',
                      defaultValue: 'AGENT_ACCOUNT'
                    }}
                    options={[
                      {
                        label: intl.formatMessage({ id: 'a.dailizhanghu' }),
                        value: 'AGENT_ACCOUNT'
                      }
                    ]}
                    label={<FormattedMessage id="a.zhanghuleixing" />}
                    placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.zhanghuleixing' }) })}
                    required={false}
                    disabled
                  />
                )}

                <ProFormText
                  name="currency"
                  fieldProps={{
                    style: {
                      height: 42
                    },
                    value: 'USD',
                    defaultValue: 'USD'
                  }}
                  label={<FormattedMessage id="a.zhanghuhuobi" />}
                  placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.zhanghuhuobi' }) })}
                  required={false}
                  disabled
                />
                <ProFormCheckbox.Group
                  name="read"
                  options={[intl.formatMessage({ id: 'a.zhuceshengming' })]}
                  required={true}
                  rules={[
                    {
                      required: true,
                      message: intl.formatMessage({ id: 'a.qingyuedushengming' })
                    }
                  ]}
                />
                <div className="flex flex-row gap-[18px]">
                  <Button
                    className="flex-1"
                    type="default"
                    height={isMobileOrIpad ? 46 : 42}
                    onClick={() => {
                      push('/user/login')
                    }}
                  >
                    <span className="text-base leading-4 font-medium">{intl.formatMessage({ id: 'a.yiyouzhanghulijidenglu' })}</span>
                  </Button>

                  <Button className="flex-1" type="primary" htmlType="submit" height={isMobileOrIpad ? 46 : 42}>
                    <span className="text-base leading-4 font-medium">{intl.formatMessage({ id: 'common.tijiao' })}</span>
                  </Button>
                </div>
              </div>
            </div>
          </ProForm>
        )}

        {loading && (
          <div className="bg-white rounded-lg w-[490px] h-[520px] flex items-center justify-center flex-col">
            <div>
              <Loading />
            </div>
            <div className="flex flex-col items-center justify-center relative -top-5 px-6">
              <div className="text-lg text-primary font-semibold">
                <FormattedMessage id="a.zhucezhong" />
              </div>
            </div>
          </div>
        )}

        {logging && (
          <div className="bg-white rounded-lg w-[490px] h-[520px] flex items-center justify-center flex-col">
            <div>
              <Loading />
            </div>
            <div className="flex flex-col items-center justify-center relative -top-5 px-6">
              <div className="text-lg text-primary font-semibold">
                <FormattedMessage id="a.dengluzhong" />
              </div>
            </div>
          </div>
        )}
      </div>
    )
  }

  // 登录
  const handleSubmitLogin = async (values: User.LoginParams) => {
    try {
      setLogin(true)

      if (!values.username || !values.password) {
        return
      }

      const result = await login({
        username: values.username?.trim(),
        password: md5(values.password as string),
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

        setTimeout(() => {
          setLogin(false)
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

  const renderSuccessContent = () => {
    return (
      <div
        className={classNames(
          'flex flex-col items-start justify-center mt-[156px] max-w-[798px] mx-auto bg-white px-[68px] pt-[48px] pb-[56px] rounded-[32px]',
          rootClassName
        )}
      >
        <Logo />
        <span className=" text-3xl font-bold mt-[32px]">
          <FormattedMessage id="a.huanyinlaidao" values={{ value: platformEnumType }} />
        </span>
        <span className="text-xl text-[#051c2c] mt-[14px]">
          <FormattedMessage id="a.gongxininkaishelexinzhanghu" />
        </span>
        <span className=" text-base text-[#6a7073] mt-[14px]">
          <FormattedMessage id="a.dengrunindezhanghubintansuo" />
        </span>

        <Button
          className="w-[250px] mt-[28px]"
          type="primary"
          height={isMobileOrIpad ? 46 : 42}
          onClick={() => {
            if (isAgent) {
              handleSubmitLogin({
                username: phone,
                password
              })
            } else {
              window.open(getEnv().client, '_blank')
            }
          }}
        >
          <span className="text-base leading-4 font-medium">{intl.formatMessage({ id: 'a.qianwangyonghuzhongxin' })}</span>
        </Button>
      </div>
    )
  }

  return (
    <>
      {/* 登录、注册切换 */}
      {renderLoginContent(step)}
      {step === 3 && renderSuccessContent()}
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
    <div className="flex flex-col bg-[url(/img/agent/bg-p.png)] bg-no-repeat bg-[size:100%_100%] h-full overflow-hidden bg-gray-50 overflow-y-auto">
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
