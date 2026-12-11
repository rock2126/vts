/* eslint-disable simple-import-sort/imports */
import { platformAssetUrl } from '@/utils/platformAsset'
import { LoginForm, ProFormText } from '@ant-design/pro-components'
import {
  ArrowLeftOutlined,
  ArrowRightOutlined,
  BankOutlined,
  LockOutlined,
  SafetyCertificateOutlined,
  SwapOutlined,
  TeamOutlined,
  UserOutlined
} from '@ant-design/icons'
import { FormattedMessage, useIntl, useModel, useSearchParams } from '@umijs/max'
import { md5 } from 'js-md5'
import { useEffect, useState } from 'react'
import { flushSync } from 'react-dom'

import { stores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { getEnv } from '@/env'
import useAuthenticator from '@/hooks/useAuthenticator'
import { getCaptcha, login } from '@/services/api/user'
import { message } from '@/utils/message'
import { onLogout, push } from '@/utils/navigator'
import { setLocalUserInfo, STORAGE_GET_PENDING_2FA, STORAGE_REMOVE_PENDING_2FA, STORAGE_SET_PENDING_2FA } from '@/utils/storage'
import { observer } from 'mobx-react'
import GoogleAuth from './GoogleAuth'
import LanguageSelect from './LanguageSelect'
import styles from './login.module.less'

function Login() {
  const ENV = getEnv()
  const isLex = /^(vts|lex)$/i.test(ENV.name || '')
  const brand = isLex ? 'LEX' : ENV.name
  const intl = useIntl()
  const { theme, setTheme } = useTheme()
  const isDark = theme === 'dark'
  const { setInitialState } = useModel('@@initialState')
  const [captchaInfo, setCaptchaInfo] = useState({} as User.Captcha)
  const { isBindGoogleAuth, onQueryIsBindGoogleAuth, setIsBindGoogleAuth } = useAuthenticator()
  const [searchParams] = useSearchParams()
  const bindKey = searchParams.get('bindKey')

  const handleCaptcha = async () => {
    const res = await getCaptcha()
    setCaptchaInfo(res)
  }

  useEffect(() => {
    handleCaptcha()
  }, [])

  useEffect(() => {
    if (bindKey || STORAGE_GET_PENDING_2FA()) {
      setIsBindGoogleAuth(true)
    }
  }, [bindKey])

  const fetchUserInfo = async () => {
    const userInfo = await stores.global.fetchUserInfo()
    if (userInfo) {
      flushSync(() => {
        setInitialState((s) => ({
          ...s,
          ...userInfo
        }))
      })
    }
    return userInfo
  }

  const handleSubmit = async (values: User.LoginParams) => {
    try {
      // 登录
      const result = await login(
        {
          username: values.username?.trim(),
          password: md5(values.password as string),
          tenanId: '000000',
          type: 'account',
          grant_type: 'captcha',
          scope: 'all'
        },
        {
          headers: {
            'Captcha-Code': values.captchaCode,
            'Captcha-Key': captchaInfo.key
          }
        }
      )

      // @ts-ignore
      if (result?.success) {
        // 缓存登录令牌
        setLocalUserInfo(result as User.UserInfo)

        // 先检查是否需要完成 Google Authenticator 二次验证（后端已强制拦截未验码令牌）
        const tokenRequires2FA = Boolean((result as any)?.google_auth_required)
        const needGoogleAuth = tokenRequires2FA || (await onQueryIsBindGoogleAuth((result as any)?.user_id))

        if (needGoogleAuth) {
          STORAGE_SET_PENDING_2FA(true)
          setIsBindGoogleAuth(true)
          return
        }

        STORAGE_REMOVE_PENDING_2FA()
        // 无需 2FA 时再拉取用户信息与菜单
        const userInfo = await fetchUserInfo()

        if (userInfo) {
          message.info(intl.formatMessage({ id: 'mt.dengluchenggong' }))
          // 设置默认首页为返回的菜单第一项，不同角色看到的菜单不一样
          const firstItem = userInfo?.menuData?.[0] as User.MenuItem
          // 如果有二级菜单，展示二级菜单的第一项路径，否则展示一级菜单路径
          const defaultHomePath = firstItem?.children?.length ? firstItem?.children[0]?.path : firstItem?.path
          stores.global.setHomePagePath(defaultHomePath)
          push(defaultHomePath || '')
        }

        return
      } else {
        // 刷新验证码
        handleCaptcha()
      }
    } catch (error: any) {
      message.info(error.message)
    }
  }

  return (
    <main className={styles.page} lang={intl.locale}>
      <div className={styles.shell}>
        <aside className={styles.brandPanel}>
          <div className={styles.brandHeader}>
            <img src={platformAssetUrl('img/pc-logo-dark.svg')} alt={brand} />
            <span>CRM</span>
          </div>
          <div className={styles.brandContent}>
            <div className={styles.eyebrow}>YOUR BUSINESS, CONNECTED</div>
            <h2>
              <FormattedMessage id="mt.login.heroTitle" />
              <span>
                <FormattedMessage id="mt.login.heroAccent" />
              </span>
            </h2>
            <p>
              <FormattedMessage id="mt.login.heroDescription" />
            </p>
            <div className={styles.workspaceArt} aria-hidden="true">
              <div className={styles.artHeader}>
                <span className={styles.artDots}>
                  <i />
                  <i />
                  <i />
                </span>
                <span>{brand} WORKSPACE</span>
                <span className={styles.artDot} />
              </div>
              <div className={styles.artBody}>
                <div className={styles.artRail}>
                  <span className={styles.artRailActive}>
                    <TeamOutlined />
                  </span>
                  <span>
                    <SwapOutlined />
                  </span>
                  <span>
                    <BankOutlined />
                  </span>
                  <span className={styles.artRailLine} />
                  <span className={styles.artAvatar} />
                </div>
                <div className={styles.artCanvas}>
                  <div className={styles.artSummary}>
                    <span />
                    <span />
                  </div>
                  <div className={styles.artCards}>
                    <i />
                    <i />
                    <i />
                  </div>
                  <div className={styles.artChart}>
                    <svg viewBox="0 0 300 96" fill="none" preserveAspectRatio="none">
                      <defs>
                        <linearGradient id="login-chart-fill" x1="0" y1="0" x2="0" y2="1">
                          <stop stopColor="#77aaff" stopOpacity=".22" />
                          <stop offset="1" stopColor="#77aaff" stopOpacity="0" />
                        </linearGradient>
                      </defs>
                      <path
                        d="M0 82 L34 64 L67 70 L100 42 L134 51 L167 25 L200 38 L233 16 L266 23 L300 4 V96 H0Z"
                        fill="url(#login-chart-fill)"
                      />
                      <path
                        d="M0 82 L34 64 L67 70 L100 42 L134 51 L167 25 L200 38 L233 16 L266 23 L300 4"
                        stroke="#89b4ff"
                        strokeWidth="2.5"
                        strokeLinejoin="round"
                      />
                    </svg>
                  </div>
                  <div className={styles.artRows}>
                    <span />
                    <span />
                    <span />
                  </div>
                </div>
              </div>
              <div className={styles.artBadge}>
                <TeamOutlined />
                <FormattedMessage id="mt.login.connectedWorkspace" />
              </div>
            </div>
          </div>
          <div className={styles.brandFooter}>
            <span>
              <TeamOutlined />
              <FormattedMessage id="menu.workspace.customers" />
            </span>
            <span>
              <SwapOutlined />
              <FormattedMessage id="menu.workspace.trading" />
            </span>
            <span>
              <BankOutlined />
              <FormattedMessage id="menu.workspace.funds" />
            </span>
          </div>
        </aside>
        <section className={styles.panel} aria-label={intl.formatMessage({ id: 'mt.loginSubTitle' }, { name: brand })}>
          <header className={styles.toolbar}>
            <img className={styles.compactLogo} src={platformAssetUrl(isDark ? 'img/pc-logo-dark.svg' : 'img/pc-logo.svg')} alt={brand} />
            <button
              type="button"
              className={styles.themeToggle}
              aria-label={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
              onClick={() => setTheme(isDark ? 'light' : 'dark')}
            >
              {isDark ? (
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <circle cx="12" cy="12" r="4.6" />
                  <path d="M12 1.8v2.4M12 19.8v2.4M4.79 4.79l1.7 1.7M17.51 17.51l1.7 1.7M1.8 12h2.4M19.8 12h2.4M4.79 19.21l1.7-1.7M17.51 6.49l1.7-1.7" />
                </svg>
              ) : (
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M21 12.79A9 9 0 1 1 11.21 3a7 7 0 0 0 9.79 9.79Z" />
                </svg>
              )}
            </button>
            <LanguageSelect />
          </header>
          <div className={styles.form}>
            {isBindGoogleAuth && (
              <button
                type="button"
                className={styles.back}
                onClick={async () => {
                  await onLogout()
                  setIsBindGoogleAuth(false)
                  push('/user/login')
                }}
              >
                <ArrowLeftOutlined />
                <FormattedMessage id="mt.fanhuidenglu" />
              </button>
            )}
            <div className={styles.intro}>
              <div className={styles.formEyebrow}>{brand} CRM</div>
              <h1>{intl.formatMessage({ id: isBindGoogleAuth ? 'mt.login.verifyTitle' : 'mt.loginTitle' })}</h1>
              <p>{intl.formatMessage({ id: 'mt.loginSubTitle' }, { name: brand })}</p>
            </div>
            <LoginForm
              layout="vertical"
              contentStyle={{ width: '100%', minWidth: 0 }}
              submitter={
                isBindGoogleAuth
                  ? false
                  : {
                      searchConfig: { submitText: intl.formatMessage({ id: 'mt.denglu' }) },
                      submitButtonProps: {
                        block: true,
                        size: 'large',
                        className: styles.submitButton,
                        icon: <ArrowRightOutlined />,
                        iconPosition: 'end'
                      }
                    }
              }
              onFinish={async (values) => {
                await handleSubmit(values as User.LoginParams)
              }}
            >
              {/* 未绑定谷歌授权的不需要验证谷歌验证码 */}
              {!isBindGoogleAuth && (
                <>
                  <ProFormText
                    name="username"
                    fieldProps={{
                      size: 'large',
                      prefix: <UserOutlined />,
                      autoComplete: 'username'
                    }}
                    label={intl.formatMessage({ id: 'common.yonghuming' })}
                    placeholder={intl.formatMessage({ id: 'mt.shuruyonghuming' })}
                    required={false}
                    rules={[
                      {
                        required: true,
                        message: intl.formatMessage({ id: 'mt.shuruyonghuming' })
                      }
                    ]}
                  />
                  <ProFormText.Password
                    name="password"
                    fieldProps={{
                      size: 'large',
                      prefix: <LockOutlined />,
                      autoComplete: 'current-password'
                    }}
                    required={false}
                    label={intl.formatMessage({ id: 'common.mima' })}
                    placeholder={intl.formatMessage({ id: 'mt.shurumima' })}
                    rules={[
                      {
                        required: true,
                        message: intl.formatMessage({ id: 'mt.shurumima' })
                      }
                    ]}
                  />
                  <div className={styles.captchaRow}>
                    <ProFormText
                      name="captchaCode"
                      fieldProps={{
                        size: 'large',
                        prefix: <SafetyCertificateOutlined />,
                        autoComplete: 'off',
                        spellCheck: false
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
                    <button
                      type="button"
                      className={styles.captchaImage}
                      onClick={handleCaptcha}
                      aria-label={intl.formatMessage({ id: 'mt.login.refreshCaptcha' })}
                      title={intl.formatMessage({ id: 'mt.login.refreshCaptcha' })}
                    >
                      {captchaInfo.image && <img src={captchaInfo.image} alt={intl.formatMessage({ id: 'mt.tuxingyanzhengma' })} />}
                    </button>
                  </div>
                </>
              )}
              {/* 登录成功后验证谷歌验证码 进行双重验证 */}
              {isBindGoogleAuth && <GoogleAuth />}
            </LoginForm>
            <p className={styles.accessHint}>
              <LockOutlined />
              <FormattedMessage id="mt.login.accessHint" />
            </p>
          </div>
          <footer className={styles.footer}>
            {intl.formatMessage({ id: 'mt.baoquanxinxi' }, { name: isLex ? 'Lex' : brand, year: new Date().getFullYear() })}
          </footer>
        </section>
      </div>
    </main>
  )
}

export default observer(Login)
