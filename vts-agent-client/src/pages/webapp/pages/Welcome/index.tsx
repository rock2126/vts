import type { ReactElement } from 'react'
import { useEffect, useLayoutEffect, useRef, useState } from 'react'

import { useTheme } from '@/context/themeProvider'

import { default as Icon, default as Iconfont } from '@/components/Base/Iconfont'

import { DEFAULT_AREA_CODE, MOBILE_LOGIN_PAGE } from '@/constants'
import { getEnv } from '@/env'
import { getAreaCode } from '@/services/api/common'
import { goKefu, replace } from '@/utils/navigator'
import { capitalizeFirstLetter } from '@/utils/str'
import { useLocation } from '@umijs/max'
import { MenuProps } from 'antd'
import Header from '../../components/Base/Header'
import { ModalRef } from '../../components/Base/SheetModal'
import { Text } from '../../components/Base/Text'
import { View } from '../../components/Base/View'
import { useI18n } from '../../hooks/useI18n'
import Basiclayout from '../../layouts/BasicLayout'
import { FooterForgotPassword, ForgotPasswordSection } from './ForgotPasswordSection'
import { ForgotVerifySection } from './ForgotVerifySection'
import LngSelectModal from './LngSelectModal'
import { LoginSection } from './LoginSection'
import RegisterSection from './RegisterSection'
import { FooterResetPassword, ResetPasswordSection } from './ResetPasswordSection'
import { VerifySection } from './VerifySection'

export const FOOTER_BOTTOM = 100

export type WELCOME_STEP_TYPES =
  // | 'server'
  | 'login'
  | 'register'
  | 'verify'
  | 'forgotPassword' // 忘記密碼
  | 'forgotVerify' // 忘記密碼驗證
  | 'resetPassword' // 重置密碼

interface SECTION_TYPE {
  // header: ReactElement
  section: ReactElement
}

type RecordType = {
  [key in WELCOME_STEP_TYPES]?: SECTION_TYPE // 假设值是字符串类型
}

export interface TypeSection {
  goback: () => void
  submit?: () => void
}

export interface SectionProps {
  setSection: any
  username: any
  setUsername: any
  password: any
  setSubTitle?: any
  startAnimation?: (toValue: number) => void
  areaCode?: string
  setAreaCode?: (areaCode: string) => void
  email?: string
  setEmail?: (email: string) => void
}

export default function WelcomeScreen() {
  const ENV = getEnv()
  const { cn, theme } = useTheme()
  const { t, loadLocale, locale } = useI18n()
  const location = useLocation()
  const hash = location.hash.replace('#', '')

  const _section = ['login', 'register', 'verify', 'forgotPassword', 'forgotVerify', 'resetPassword'].includes(hash) ? hash : 'login'

  // TODO: 缓存
  // const current = useCurrentAccount()

  const [section, _setSection] = useState<WELCOME_STEP_TYPES>(_section as WELCOME_STEP_TYPES)

  const setSection = (section: WELCOME_STEP_TYPES) => {
    replace(MOBILE_LOGIN_PAGE + '#' + section)
    _setSection(section)
  }

  const [isLoading, setIsLoading] = useState(false)

  const [tenanId, setTenanId] = useState<string>()
  const [tenanName, setTenanName] = useState<string>('')
  const [email, setEmail] = useState<string>()
  const [phone, setPhone] = useState<string>()
  const [areaCode, setAreaCode] = useState<string>(DEFAULT_AREA_CODE)
  const [password, setPassword] = useState<string>()
  const [validateCode, setValidateCode] = useState<string>()

  // 获取国家列表
  const [countryList, setCountryList] = useState<Common.AreaCodeItem[]>([])
  const getCountryList = async () => {
    try {
      const res = await getAreaCode()
      const list = res.data?.filter((item) => item.areaCode !== '0')
      setCountryList(list || [])
    } catch (error) {
      console.error(error)
    }
  }

  useLayoutEffect(() => {
    getCountryList()
  }, [])

  const sectionRef = useRef<TypeSection | null>(null)
  const gobackHandler = (e: any) => {
    sectionRef.current?.goback()
    return true
  }

  useEffect(() => {
    window.addEventListener('popstate', gobackHandler)
    return () => window.removeEventListener('popstate', gobackHandler)
  }, [])

  // TODO: 版本更新的方法， 不允许打包进发布版本中

  //  背景动画
  // const [scrollY, setScrollY] = useState(new Value(0))

  // // 定义动画函数
  const startAnimation = (toValue: number) => {
    // timing(scrollY, {
    //   toValue, // 动画结束时的值
    //   duration: 180, // 动画持续时间，单位为毫秒
    //   easing: Easing.out(Easing.quad), // 先快后慢的缓动效果
    //   useNativeDriver: false // 如果动画作用于非样式属性，比如数值，useNativeDriver必须为false
    // }).start()
  }

  // const coverMov = scrollY.interpolate({
  //   inputRange: [0, 100],
  //   outputRange: [0, -100]
  // })

  // const opacity = scrollY.interpolate({
  //   inputRange: [0, 10, 100],
  //   outputRange: [1, 1, 0]
  // })

  // const opacityReverse = scrollY.interpolate({
  //   inputRange: [0, 10, 100],
  //   outputRange: [0, 1, 1]
  // })

  const actions = [
    { key: 'en-US', text: t('common.language.en-US') },
    { key: 'zh-TW', text: t('common.language.zh-TW') },
    { key: 'vi-VN', text: t('common.language.vi-VN') }
  ]

  const handleSubmit = () => {
    sectionRef.current?.submit?.()
  }

  const [disabled, setDisabled] = useState(false)

  const footers = {
    // login: getEnv().REGISTER_MODULE && <Footer setSection={setSection} />,
    forgotPassword: <FooterForgotPassword handleSubmit={handleSubmit} disabled={disabled} />,
    resetPassword: <FooterResetPassword handleSubmit={handleSubmit} disabled={disabled} />
  }

  const sections: Record<WELCOME_STEP_TYPES, ReactElement> = {
    login: (
      <LoginSection
        ref={sectionRef}
        tenanId={tenanId}
        setTenanId={setTenanId}
        tenanName={tenanName}
        setTenanName={setTenanName}
        setSection={setSection}
        startAnimation={startAnimation}
        email={email}
        setEmail={setEmail}
        phone={phone}
        setPhone={setPhone}
        areaCode={areaCode}
        setAreaCode={setAreaCode}
      />
    ),
    // server: (
    //   <ServerSection
    //     tenanId={tenanId}
    //     setTenanId={setTenanId}
    //     tenanName={tenanName}
    //     setTenanName={setTenanName}
    //     setSection={setSection}
    //     startAnimation={startAnimation}
    //   />
    // ),
    register: (
      <RegisterSection
        ref={sectionRef}
        setSection={setSection}
        startAnimation={startAnimation}
        email={email}
        setEmail={setEmail}
        phone={phone}
        setPhone={setPhone}
        areaCode={areaCode}
        setAreaCode={setAreaCode}
        setPassword={setPassword}
        countryList={countryList}
      />
    ),
    verify: (
      <VerifySection
        ref={sectionRef}
        setSection={setSection}
        startAnimation={startAnimation}
        email={email}
        phone={phone}
        password={password}
        countryList={countryList}
        areaCode={areaCode}
      />
    ),
    forgotPassword: (
      <ForgotPasswordSection
        ref={sectionRef}
        setSection={setSection}
        startAnimation={startAnimation}
        email={email}
        setEmail={setEmail}
        phone={phone}
        setPhone={setPhone}
        areaCode={areaCode}
        setAreaCode={setAreaCode}
        setDisabled={setDisabled}
      />
    ),
    forgotVerify: (
      <ForgotVerifySection
        ref={sectionRef}
        setSection={setSection}
        startAnimation={startAnimation}
        email={email}
        phone={phone}
        setValidateCode={setValidateCode}
        areaCode={areaCode}
      />
    ),
    resetPassword: (
      <ResetPasswordSection
        ref={sectionRef}
        setSection={setSection}
        startAnimation={startAnimation}
        email={email}
        phone={phone}
        areaCode={areaCode}
        validateCode={validateCode}
        setDisabled={setDisabled}
      />
    )
  }

  const items: MenuProps['items'] = [
    {
      key: 'en-US',
      label: t('common.language.en-US')
    },
    {
      key: 'zh-TW',
      label: t('common.language.zh-TW')
    },
    {
      key: 'vi-VN',
      label: t('common.language.vi-VN')
    }
  ]

  const lngSelectModalRef = useRef<ModalRef>(null)

  return (
    <Basiclayout
      // scrollY
      fixedHeight
      scrollY={section === 'register'}
      style={{
        paddingTop: 20,
        backgroundSize: '100% 100%',
        backgroundRepeat: 'no-repeat',
        backgroundPosition: 'center'
      }}
      header={
        <Header
          style={{
            zIndex: 100,
            paddingLeft: 14,
            paddingRight: 14,
            paddingTop: 10,
            paddingBottom: 10,
            backgroundColor: 'transparent'
          }}
          left={
            <>
              {section !== 'verify' && section !== 'login' ? (
                <View onPress={() => gobackHandler(null)}>
                  <Icon name="fanhui" size={36} />
                </View>
              ) : null}
            </>
          }
          right={
            <div className="flex flex-row justify-end items-center gap-2">
              <div onClick={() => lngSelectModalRef.current?.show()}>
                <Iconfont name="yuyan" size={30} />
              </div>
              <div onClick={() => goKefu()}>
                <Iconfont name="kefu" size={30} />
              </div>
            </div>
          }
        />
      }
      // footer={
      //   <>
      //     {
      //       // @ts-ignore
      //       footers?.[section] ?? null
      //     }
      //     <View className={cn('w-full items-center mb-1 text-center flex justify-center')}>
      //       <Text color="weak" size="sm">
      //         {capitalizeFirstLetter(ENV.name)} Ⓒ 2024Cookie Preferences
      //       </Text>
      //     </View>
      //   </>
      // }
    >
      <View
        style={{
          position: 'absolute',
          top: 0,
          left: 0,
          right: 0,
          height: '100%',
          width: '100%',
          backgroundImage: 'url(/img/agent/bg-h.png)',
          backgroundSize: '100% 100%',
          backgroundRepeat: 'no-repeat',
          backgroundPosition: 'center'
          // transform: [{ translateY: coverMov }]
        }}
      >
        {/* <img
          src="/img/webapp/login-bg.png"
          style={{
            width: '100%',
            height: 188,
            borderTopRightRadius: 6,
            borderTopLeftRadius: 6,
            overflow: 'hidden'
          }}
        /> */}
      </View>
      {section && (
        <View
          style={{
            // flex: 1,
            paddingLeft: 14,
            paddingRight: 14,
            marginTop: 10,
            position: 'relative'
          }}
        >
          <View
            style={
              {
                // transform: { translateY: coverMov }
              }
            }
            className={cn('mt-16 px-2 flex flex-col items-start gap-2 bg-transparent')}
          >
            <img
              style={{
                width: 192,
                height: 54,
                left: -12
              }}
              src={'/platform/img/logo-text.png'}
            />
            {/* <View style={{ display: section === 'server' ? 'flex' : 'none' }}>
              <Text size="xl" color="primary" className={cn('font-bold')}>
                {t('pages.login.Server Title')}
              </Text>
            </View> */}
            <div className={cn('flex flex-col gap-[5px]', section === 'login' ? 'flex' : 'none')}>
              <div className={cn(' text-2xl font-bold')}>{t('a.huanyinlaidao', { value: getEnv().name })}</div>
              <div className=" text-sm text-[#5c5c5c] ">{t('a.logintotheenterprise')}</div>
            </div>
            <View style={{ display: section === 'register' ? 'flex' : 'none' }}>
              <Text size="xl" color="primary" className={cn('font-bold')}>
                {t('pages.login.Register new account')}
              </Text>
            </View>
            <View style={{ display: section === 'verify' ? 'flex' : 'none' }}>
              <Text size="xl" color="primary" className={cn('font-bold')}>
                {t('pages.login.Verification Code')}
              </Text>
            </View>
            <View style={{ display: section === 'forgotPassword' ? 'flex' : 'none' }}>
              <Text size="xl" color="primary" className={cn('font-bold')}>
                {t('pages.login.Reset password')}
              </Text>
            </View>

            <View style={{ display: section === 'forgotVerify' ? 'flex' : 'none' }}>
              <Text size="xl" color="primary" className={cn('font-bold')}>
                {t('pages.login.Verification Code')}
              </Text>
            </View>
            <View style={{ display: section === 'resetPassword' ? 'flex' : 'none' }}>
              <Text size="xl" color="primary" className={cn('font-bold')}>
                {t('pages.login.Reset password')}
              </Text>
            </View>
          </View>

          <View
            style={{
              marginTop: 26,
              /** 主體內容左右邊距 */
              marginLeft: 8,
              marginRight: 8,
              flex: 1
              // transform: [{ translateY: coverMov }]
            }}
          >
            {sections?.[section] ?? null}
          </View>
        </View>
      )}
      {isLoading ? (
        <View
          style={{
            position: 'absolute',
            width: '100%',
            height: '100%',
            backgroundColor: 'rgba(0,0,0,0.01)'
          }}
        >
          <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}>
            <Iconfont name="loading" size={36} color="white" />
          </View>
        </View>
      ) : null}
      <LngSelectModal ref={lngSelectModalRef} />
      <div
        style={{
          position: 'fixed',
          bottom: 0,
          left: 0,
          right: 0,
          paddingInline: 14,
          paddingTop: 10
        }}
      >
        {
          // @ts-ignore
          footers?.[section] ?? null
        }
        <View className={cn('w-full items-center mb-1 text-center flex justify-center')}>
          <Text color="weak" size="sm">
            {capitalizeFirstLetter(ENV.name)} Ⓒ 2024Cookie Preferences
          </Text>
        </View>
      </div>
    </Basiclayout>
  )
}
