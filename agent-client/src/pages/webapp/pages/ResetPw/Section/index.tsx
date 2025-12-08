import { zodResolver } from '@hookform/resolvers/zod'
import type { ForwardRefRenderFunction } from 'react'
import { forwardRef, useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'

import Button from '@/components/Base/Button'
import { stores, useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'

import Icon from '@/components/Base/Iconfont'
import { setLocalUserInfo, STORAGE_GET_ACCOUNT_PASSWORD, STORAGE_SET_ACCOUNT_PASSWORD } from '@/utils/storage'
import type { TypeSection } from '..'

import Iconfont from '@/components/Base/Iconfont'
import { ModalLoading, ModalLoadingRef } from '@/components/Base/Lottie/Loading'
import { APP_MODAL_WIDTH, DEFAULT_AREA_CODE } from '@/constants'
import { TextField } from '@/pages/webapp/components/Base/Form/TextField'
import { Text } from '@/pages/webapp/components/Base/Text'
import { View } from '@/pages/webapp/components/Base/View'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { modifyPwd, sendCheckCode } from '@/services/api/agent'
import { login } from '@/services/api/user'
import { message } from '@/utils/message'
import { useModel } from '@umijs/max'
import { md5 } from 'js-md5'
import { observer } from 'mobx-react'
import SelectCountryModal, { ModalRef } from '../../UserCenter/Kyc/comp/SelectCountryModal'
import PasswordTips from './PasswordTips'

export interface FormData {
  phone?: string
  password: string
  confirmPassword: string
  areaCode: string
  checkCode: string
}

interface Props {
  startAnimation?: (toValue: number) => void
  countryList: Common.AreaCodeItem[]
  setSuccess: (success: boolean) => void
}

const CountDown = observer(({ onSendCode, defaultSeconds }: { onSendCode: () => void; defaultSeconds: number }) => {
  const { t } = useI18n()
  const { cn } = useTheme()
  const { global } = useStores()
  const [sendCode, setSendCode] = useState(false)

  const handleOnSendCode = () => {
    onSendCode()
    global.verifyCodeDown === -1 && global.countDownVerifyCode(defaultSeconds)
    setSendCode(true)
  }

  return (
    <View className={cn('flex flex-row mr-5 flex-wrap h-full items-center')}>
      {global.verifyCodeDown === -1 ? (
        !sendCode ? (
          <View onPress={handleOnSendCode}>
            <Text className={cn('text-start text-sm ml-1')}>{t('mt.huodeyanzhengma')}</Text>
          </View>
        ) : (
          <View onPress={handleOnSendCode}>
            <Text className={cn('text-start text-sm !text-blue-600 ml-1')}>{t('pages.login.Resend')}</Text>
          </View>
        )
      ) : (
        <Text className={cn('text-start text-sm text-weak')}>{t('a.miao', { value: Math.max(global.verifyCodeDown, 0) })}</Text>
      )}
    </View>
  )
})

const _Section: ForwardRefRenderFunction<TypeSection, Props> = ({ startAnimation, countryList, setSuccess }: Props, ref) => {
  const { t, locale } = useI18n()
  const { cn, theme } = useTheme()

  const user = useModel('user')

  useLayoutEffect(() => {
    startAnimation?.(24)
  }, [])

  const authPasswordInput = useRef<any>(null)

  const [isAuthPasswordHidden, setIsAuthPasswordHidden] = useState('password')
  const PasswordRightAccessory = useMemo(
    () =>
      function PasswordRightAccessory(props: any) {
        return (
          <Icon
            name={isAuthPasswordHidden === 'password' ? 'biyan' : 'chakanmima'}
            size={32}
            {...props}
            onClick={() => setIsAuthPasswordHidden(isAuthPasswordHidden === 'text' ? 'password' : 'text')}
          />
        )
      },
    [isAuthPasswordHidden]
  )

  const fetchUserInfo = async () => {
    const userInfo = await user.fetchUserInfo()
    return userInfo
  }

  const registerWay = stores.global.registerWay
  const loadingRef = useRef<ModalLoadingRef>(null)

  // 登录
  const onLogin = async (params: Partial<User.LoginParams & { email?: string; phone?: string; areaCode?: string }>) => {
    loadingRef.current?.show(() => {
      setTips(t('pages.login.Logining'))
    })

    const { phone, password, areaCode } = params

    try {
      const result = await login({
        username: phone?.trim(),
        phoneAreaCode: `+${areaCode}`,
        password: md5(password?.trim() as string),
        tenanId: '000000',
        type: 'account',
        // grant_type: 'captcha',
        grant_type: 'password',
        scope: 'all'
      })

      if (result?.success) {
        // message.info(t('msg.success.Login'))
        // 缓存用户信息
        await setLocalUserInfo(result as User.UserInfo)
        // 重新获取用户信息
        await user.handleLoginSuccess(result as User.UserInfo)

        await new Promise((resolve) => setTimeout(resolve, 1000))
      }
    } catch (error: any) {
    } finally {
      loadingRef.current?.close()
    }
  }

  const onSuccess = () => {}

  const onSubmit = async (values: any) => {
    try {
      loadingRef.current?.show()
      const result = await modifyPwd({
        phone: phone,
        password: md5(password as string),
        confirmPassword: md5(confirmPassword as string),
        checkCode: values.checkCode
      })

      if (result?.success) {
        setSuccess(true)
        stores.global.countDownVerifyCode(defaultSeconds)
        return
      }
    } catch (error: any) {
      message.info(error.message)
    } finally {
      loadingRef.current?.close()
    }
  }

  /** 表单控制 */
  const schema = z
    .object({
      areaCode: z.string().min(1, { message: t('pages.login.Residence Country is required') }),
      checkCode: z
        .string()
        .min(6, { message: t('a.pleaseInputCodePlaceholder') })
        .max(6, { message: t('a.pleaseInputCodePlaceholder') }),
      phone: z.string().min(1, { message: t('pages.login.Phone is required') }),
      password: z
        .string()
        .min(6, { message: t('pages.login.Password min', { count: 6 }) })
        .refine((value) => /[a-z]/.test(value), { message: t('pages.login.Password lowercase') })
        .refine((value) => /[A-Z]/.test(value), { message: t('pages.login.Password uppercase') })
        .refine((value) => /[\W_]/.test(value), { message: t('pages.login.Password symbol') }),
      confirmPassword: z.string().min(1, { message: t('a.qingshuru1', { value: t('a.querenmima') }) })
    })
    .refine((data) => data.password === data.confirmPassword, {
      message: t('mt.mimabuyizhi'),
      path: ['confirmPassword']
    })

  const {
    handleSubmit,
    setValue,
    watch,
    trigger,
    formState: { errors }
  } = useForm<FormData>({
    defaultValues: async () => ({
      email: (await STORAGE_GET_ACCOUNT_PASSWORD('email')) || '',
      phone: (await STORAGE_GET_ACCOUNT_PASSWORD('phone')) || '',
      password: (await STORAGE_GET_ACCOUNT_PASSWORD('password')) || '',
      confirmPassword: '',
      areaCode: (await STORAGE_GET_ACCOUNT_PASSWORD('areaCode')) || DEFAULT_AREA_CODE,
      checkCode: ''
    }),
    mode: 'all',
    resolver: zodResolver(schema)
  })

  const password = watch('password')
  const confirmPassword = watch('confirmPassword')
  const areaCode = watch('areaCode')
  const checkCode = watch('checkCode')
  const phone = watch('phone')

  useEffect(() => {
    /** 如果 remember 为 true，则账号密码变更时，将账号密码存储到本地 */
    const update = async () => {
      const stores = await STORAGE_GET_ACCOUNT_PASSWORD()
      if (stores?.remember) {
        STORAGE_SET_ACCOUNT_PASSWORD({
          tenanId: stores.tenanId,
          tenanName: stores.tenanName,
          username: stores.username,
          remember: stores.remember,
          email: stores.email,
          phone: phone || stores.phone,
          areaCode: areaCode || stores.areaCode,
          country: stores.country,
          password: password || stores.password
        })
      }
    }
    update()
  }, [password, phone, areaCode])

  const [disabled, setDisabled] = useState(false)

  const selectCountryModalRef = useRef<ModalRef>(null)

  const handleSelectCountry = (item?: Common.AreaCodeItem) => {
    if (item) {
      setValue('areaCode', item.areaCode)
      trigger('areaCode')
    }
  }

  const [pwt, setPwt] = useState(false)
  const [tips, setTips] = useState('')

  const defaultSeconds = 60

  const onSendCode = async () => {
    if (!phone || !areaCode) return

    loadingRef.current?.show(() => {
      setTips(t('pages.login.Sending'))
    })

    try {
      let result: API.Response<any> | undefined

      result = await sendCheckCode({
        phone: phone
      })

      if (result?.success) {
        stores.global.countDownVerifyCode(defaultSeconds)
      }
    } catch (error: any) {
    } finally {
      setTimeout(() => {
        loadingRef.current?.close()
      }, 1000)
    }
  }

  return (
    <View className={cn('flex-1 flex flex-col justify-between ')}>
      <View className={cn('flex flex-col gap-5 mb-5')}>
        <TextField
          value={phone}
          onChange={(val) => {
            // stores.global.verifyCodeDown = -1
            setValue('phone', val?.trim())
            trigger('phone')
          }}
          label={t('pages.login.Phone')}
          placeholder={t('pages.login.Phone placeholder')}
          height={50}
          autoCapitalize="none"
          LeftAccessory={() => (
            <View className={cn('pl-[15px]')} onPress={() => selectCountryModalRef.current?.show()}>
              <View className={cn('flex flex-row items-center gap-1')}>
                <Text>{areaCode ? `+${areaCode}` : t('components.select.PlacehodlerSim')}</Text>
                <Iconfont name="qiehuanzhanghu-xiala" size={24} />
              </View>
            </View>
          )}
        />
        {errors.phone && (
          <Text className="-mt-2" color="red">
            {errors.phone.message}
          </Text>
        )}
        <TextField
          value={checkCode}
          onChange={(val) => {
            setValue('checkCode', val?.trim())
            trigger('checkCode')
          }}
          label={t('a.yanzhengma')}
          placeholder={t('a.qingshuru1', { value: t('a.yanzhengma') })}
          height={50}
          autoCapitalize="none"
          RightAccessory={() => <CountDown onSendCode={onSendCode} defaultSeconds={defaultSeconds} />}
        />
        {errors.checkCode && (
          <Text className="-mt-2" color="red">
            {errors.checkCode.message}
          </Text>
        )}
        <TextField
          ref={authPasswordInput}
          value={password}
          onChange={(val) => {
            setValue('password', val?.trim())
            trigger('password')
          }}
          label={t('a.kehuzhongxindenglumima')}
          placeholder={t('a.qingshuru1', { value: t('a.kehuzhongxindenglumima') })}
          height={50}
          autoCapitalize="none"
          autoComplete="password"
          onFocus={() => {
            setPwt(true)
          }}
          onBlur={() => {
            setPwt(false)
          }}
          // autoCorrect={false}
          type={isAuthPasswordHidden}
          // onSubmitEditing={() => {}}
          RightAccessory={PasswordRightAccessory}
        />
        {errors.password && (
          <Text className="-mt-2" color="red">
            {errors.password.message}
          </Text>
        )}
        {pwt && (
          <PasswordTips
            pwd={password}
            setDisabledCallBack={(flag: boolean) => {
              setDisabled(flag)
            }}
          />
        )}
        <TextField
          value={confirmPassword}
          onChange={(val) => {
            setValue('confirmPassword', val?.trim())
            trigger('confirmPassword')
          }}
          label={t('a.querenmima')}
          placeholder={t('a.qingshuru1', { value: t('a.querenmima') })}
          height={50}
          autoCapitalize="none"
          autoComplete="password"
          type={isAuthPasswordHidden}
          RightAccessory={PasswordRightAccessory}
        />
        {errors.confirmPassword && (
          <Text className="-mt-2" color="red">
            {errors.confirmPassword.message}
          </Text>
        )}
      </View>

      <div className=" fixed bottom-[44px] left-[16px] right-[16px]">
        <Button
          type="primary"
          loading={false}
          height={48}
          className={cn('mt-4 w-full')}
          onPress={handleSubmit(onSubmit)}
          disabled={!!errors.phone || !!errors.password || !!errors.areaCode || !!errors.checkCode || !!errors.confirmPassword || disabled}
        >
          {t('a.queren')}
        </Button>
      </div>
      {/* <PrivacyPolicyService /> */}
      <SelectCountryModal ref={selectCountryModalRef} onPress={handleSelectCountry} />
      <ModalLoading width={APP_MODAL_WIDTH} ref={loadingRef} tips={tips} />
    </View>
  )
}

const RegisterSection = forwardRef(_Section)

export default observer(RegisterSection)
