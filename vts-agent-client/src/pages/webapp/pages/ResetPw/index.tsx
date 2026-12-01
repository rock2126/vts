import type { ReactElement } from 'react'
import { useEffect, useLayoutEffect, useRef, useState } from 'react'

import { useTheme } from '@/context/themeProvider'

import { default as Iconfont } from '@/components/Base/Iconfont'

import { MOBILE_LOGIN_PAGE } from '@/constants'
import { getEnv } from '@/env'
import { getAreaCode } from '@/services/api/common'
import { goKefu, push, replace } from '@/utils/navigator'
import { useLocation } from '@umijs/max'
import Button from '../../components/Base/Button'
import Header from '../../components/Base/Header'
import { ModalRef } from '../../components/Base/SheetModal'
import { View } from '../../components/Base/View'
import { useI18n } from '../../hooks/useI18n'
import Basiclayout from '../../layouts/BasicLayout'
import LngSelectModal from './LngSelectModal'
import Section from './Section'

export const FOOTER_BOTTOM = 100

export type WELCOME_STEP_TYPES = 'register'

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

  const _section = 'register'
  // TODO: 缓存
  // const current = useCurrentAccount()

  const [section, _setSection] = useState<WELCOME_STEP_TYPES>(_section as WELCOME_STEP_TYPES)

  const setSection = (section: WELCOME_STEP_TYPES) => {
    replace(MOBILE_LOGIN_PAGE + '#' + section)
    _setSection(section)
  }

  const [isLoading, setIsLoading] = useState(false)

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

  const [success, setSuccess] = useState(false)
  const sections: Record<WELCOME_STEP_TYPES, ReactElement> = {
    register: <Section ref={sectionRef} startAnimation={startAnimation} countryList={countryList} setSuccess={setSuccess} />
  }

  const lngSelectModalRef = useRef<ModalRef>(null)

  return (
    <Basiclayout
      // scrollY
      fixedHeight
      scrollY={true}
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
    >
      <View
        style={{
          position: 'fixed',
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
      ></View>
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
          <View className={cn('mt-16 px-2 flex flex-col items-start gap-2 bg-transparent', success ? 'mt-[124px]' : '')}>
            <img
              style={{
                width: 192,
                height: 54,
                left: -12
              }}
              src={'/platform/img/logo-text.png'}
            />

            <div className={cn('flex flex-col gap-[5px]')}>
              <div className={cn(' text-2xl font-bold')}>{success ? t('a.mimaxiugaichenggong') : t('a.chongzhimima')}</div>
            </div>
          </View>

          <View
            style={{
              marginTop: 26,
              /** 主體內容左右邊距 */
              marginLeft: 8,
              marginRight: 8,
              flex: 1
            }}
          >
            {success ? (
              <div>
                <div className=" text-[#051c2c] text-lg">{t('a.chengongxiugaimima')}</div>

                <div className=" fixed bottom-[44px] left-[16px] right-[16px]">
                  <Button
                    type="primary"
                    loading={false}
                    height={48}
                    className={cn('mt-4 w-full')}
                    onClick={() => {
                      push('/user/login')
                    }}
                  >
                    {t('a.qianwangdenglu')}
                  </Button>
                </div>
              </div>
            ) : (
              (sections?.[section] ?? null)
            )}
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
    </Basiclayout>
  )
}
