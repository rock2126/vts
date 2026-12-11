import { useIntl, useModel } from '@umijs/max'
import { useState } from 'react'

import { createGoogleScret, isBindGoogleAuthCode, resetMchGoogle, verifyGoogleScret } from '@/services/api/crm/manager'
import { message } from '@/utils/message'

type IProps = {
  userId?: string
  code?: string
  /** 本人解绑需要二次验证当前 6 位动态码；超级管理员代他人重置可关闭 */
  requireUnbindCode?: boolean
}

/**
 * 谷歌验证码授权
 */
export default function useAuthenticator(props?: IProps) {
  const intl = useIntl()
  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const userId = (props?.userId || currentUser?.user_id) as string
  const code = props?.code as string
  const requireUnbindCode = props?.requireUnbindCode ?? true
  const [isBindGoogleAuth, setIsBindGoogleAuth] = useState(false)
  const [loading, setLoading] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState(false)
  const [scretInfo, setScretInfo] = useState({} as Manager.createGoogleScretRes)

  // 刷新谷歌授权码信息
  const onRefreshScret = async () => {
    setLoading(true)
    try {
      const data = await createGoogleScret({
        userId
      })
      setScretInfo((data?.data || {}) as Manager.createGoogleScretRes)
    } finally {
      setTimeout(() => {
        setLoading(false)
      }, 200)
    }
  }

  // 查询是否绑定谷歌验证器
  const onQueryIsBindGoogleAuth = async (id?: string) => {
    const res = await isBindGoogleAuthCode({ userId: id || userId })
    const isBind = !!res.success && !!res.data
    setIsBindGoogleAuth(isBind)
    return isBind
  }

  // 校验用户是否绑定谷歌授权码，然后刷新秘钥信息
  const onCheckUserAuth = async () => {
    const isBind = await onQueryIsBindGoogleAuth()
    // 未绑定 创建/获取谷歌验证秘钥
    if (!isBind) {
      await onRefreshScret()
    }
  }

  // 绑定谷歌授权
  const onVerifyGoogleScret = async (verifyCode: string) => {
    if (!verifyCode || verifyCode.trim().length < 6) {
      message.info(intl.formatMessage({ id: 'mt.yanzhengmabunengweikong' }))
      return false
    }
    setSubmitting(true)
    try {
      const res = await verifyGoogleScret({
        googleCode: verifyCode.trim(),
        secret: scretInfo?.secret as string,
        userId
      })
      if (res.success) {
        setError(false)
        message.info(intl.formatMessage({ id: 'common.opSuccess' }))
        setIsBindGoogleAuth(true)
        return true
      }
      setError(true)
      return false
    } finally {
      setSubmitting(false)
    }
  }

  // 解除绑定谷歌授权
  const onReset = async (verifyCode?: string) => {
    const trimmedCode = (verifyCode ?? code ?? '').trim()
    if (requireUnbindCode && trimmedCode.length < 6) {
      message.info(intl.formatMessage({ id: 'mt.yanzhengmabunengweikong' }))
      setError(true)
      return false
    }
    setSubmitting(true)
    try {
      const res = await resetMchGoogle({
        userId,
        ...(requireUnbindCode ? { googleCode: trimmedCode } : {})
      })
      if (res.success) {
        setError(false)
        message.info(intl.formatMessage({ id: 'common.opSuccess' }))
        setIsBindGoogleAuth(false)
        await onRefreshScret()
        return true
      }
      setError(true)
      return false
    } finally {
      setSubmitting(false)
    }
  }

  const onSubmit = async () => {
    if (isBindGoogleAuth) {
      return onReset(code)
    }
    return onVerifyGoogleScret(code)
  }

  return {
    onCheckUserAuth,
    onRefreshScret,
    onQueryIsBindGoogleAuth,
    onVerifyGoogleScret,
    onReset,
    onSubmit,

    scretInfo,
    isBindGoogleAuth,
    setIsBindGoogleAuth,
    loading,
    submitting,
    error,
    setError
  }
}
