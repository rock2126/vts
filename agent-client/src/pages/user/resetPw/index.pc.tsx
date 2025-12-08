/* eslint-disable simple-import-sort/imports */
import { LoginForm, ProFormText } from '@ant-design/pro-components'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { FormattedMessage, useIntl, useLocation, useModel } from '@umijs/max'
import { Form, Tooltip } from 'antd'
import classNames from 'classnames'
import { md5 } from 'js-md5'
import { useEffect, useRef, useState } from 'react'

import PhoneSelectFormItem from '@/components/Admin/Form/PhoneSelectFormItem'
import { DEFAULT_AREA_CODE } from '@/constants'
import { goKefu, push } from '@/utils/navigator'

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
import { modifyPwd } from '@/services/api/agent'
import { regMobile, regPassword } from '@/utils'
import { message } from '@/utils/message'
import { observer } from 'mobx-react'
import { IValidateCodeType } from '../comp/RegisterValidateCode'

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

  const password = Form.useWatch('password', form)
  const confirmPassword = Form.useWatch('confirmPassword', form)
  const phone = Form.useWatch('phone', form)
  const phoneAreaCode = Form.useWatch('phoneAreaCode', form) || `+${DEFAULT_AREA_CODE}` // 默认香港区号

  const pwdTipsRef = useRef<any>()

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
        paddingBottom: '7px !important'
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

  const [success, setSuccess] = useState(false)
  const handleSubmit = async (values: any) => {
    try {
      setLoading(true)
      const result = await modifyPwd({
        phone: phone,
        password: md5(password as string),
        confirmPassword: md5(confirmPassword as string),
        checkCode: values.checkCode
      })

      setLoading(false)
      if (result?.success) {
        setSuccess(true)
        // push('/user/login')
        return
      }
    } catch (error: any) {
      message.info(error.message)
      setLoading(false)
    }
  }

  const renderLoginContent = () => {
    const { list, run } = useModel('areaList')

    const defaultAreaCode = list?.find((item) => item.areaCode === DEFAULT_AREA_CODE)

    return (
      <div
        className={classNames('flex items-center flex-1 h-full', rootClassName, success ? '!hidden' : '')}
        style={{ display: showValidateCodeInput || validateCodeType === 'RESET_PWD' ? 'none' : 'flex' }}
      >
        {!loading && (
          <LoginForm
            rootClassName={className}
            containerStyle={{
              padding: 0
            }}
            contentStyle={{
              width: 530,
              // height: 554,
              padding: '48px 50px 56px 50px',
              borderRadius: 8,
              margin: 'auto',
              background: '#fff'
            }}
            submitter={{
              searchConfig: {
                submitText: intl.formatMessage({ id: 'a.queren' })
              },
              submitButtonProps: {
                style: { height: 48, width: '100%' },
                disabled: !phone || !phoneAreaCode || !password || !confirmPassword
              }
            }}
            onFinish={async (values) => {
              handleSubmit(values as User.LoginParams)
            }}
            form={form}
            initialValues={{
              phoneAreaCode: `+${DEFAULT_AREA_CODE}`,
              country: defaultAreaCode?.abbr || ''
            }}
          >
            <Logo />
            <div className="text-[38px] leading-[44px] font-extrabold text-[#051c2c] mt-6">
              <FormattedMessage id="a.chongzhimima" />
            </div>

            <div className="h-[30px]"></div>
            {/* 手机号码 */}
            <PhoneSelectFormItem
              names={['phone', 'phoneAreaCode', 'country']}
              form={form}
              label={<FormattedMessage id="common.shoujihaoma" />}
              required={true}
            />
            <Form.Item name="country" hidden></Form.Item>

            <ValidateCodeInputTest
              disabled={!regMobile.test(phone)}
              form={form}
              sendType="PHONE"
              emailOrPhone={phone}
              phoneAreaCode={phoneAreaCode}
              showCountDown={false}
            />
            <ProFormText.Password
              name="password"
              required={true}
              label={intl.formatMessage({ id: 'a.xinmima' })}
              placeholder={intl.formatMessage({ id: 'a.qingshuru1' }, { value: intl.formatMessage({ id: 'a.xinmima' }) })}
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
          </LoginForm>
        )}

        {loading && (
          <div className="bg-white rounded-lg m-auto w-[490px] h-[520px] flex items-center self-center justify-center flex-col">
            <div>
              <Loading />
            </div>
            <div className="flex flex-col items-center justify-center relative -top-5 px-6">
              <div className="text-lg text-primary font-semibold">
                <FormattedMessage id="a.xiugaizhong" />
              </div>
            </div>
          </div>
        )}
      </div>
    )
  }

  const { isMobileOrIpad } = useEnv()
  const renderSuccessContent = () => {
    return (
      <div
        className={classNames(
          'flex flex-col items-start justify-center mt-[156px] max-w-[798px] mx-auto bg-white px-[50px] pt-[48px] pb-[36px] rounded-[32px]',
          rootClassName
        )}
      >
        <Logo />
        <span className=" text-3xl font-bold mt-[32px]">
          <FormattedMessage id="a.mimaxiugaichenggong" />
        </span>
        <span className="text-xl text-[#051c2c] mt-[14px]">
          <FormattedMessage id="a.chengongxiugaimima" />
        </span>

        <div style={{ height: isMobileOrIpad ? 46 + 28 : 42 + 28, flexGrow: 1, paddingTop: 28 }}>
          <Button
            className="w-[454px] flex-shrink-0"
            type="primary"
            height={isMobileOrIpad ? 46 : 42}
            onClick={() => {
              push('/user/login')
            }}
          >
            <span className="text-base leading-4 font-medium">{intl.formatMessage({ id: 'a.qianwangdenglu' })}</span>
          </Button>
        </div>
      </div>
    )
  }

  return (
    <>
      {/* 登录、注册切换 */}
      {renderLoginContent()}
      {success && renderSuccessContent()}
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
