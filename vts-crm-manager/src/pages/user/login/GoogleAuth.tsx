import { SafetyCertificateOutlined } from '@ant-design/icons'
import { FormattedMessage, useModel } from '@umijs/max'
import { Spin } from 'antd'
import { useState } from 'react'
import { flushSync } from 'react-dom'

import CodeInput from '@/components/Base/CodeInput'
import { stores } from '@/context/mobxProvider'
import { checkGoogleCode } from '@/services/api/crm/manager'
import { push } from '@/utils/navigator'
import { STORAGE_REMOVE_PENDING_2FA } from '@/utils/storage'

import styles from './login.module.less'

function GoogleAuth() {
  const { setInitialState } = useModel('@@initialState')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(false)
  const [code, setCode] = useState('')

  const handleLogin = (menuData?: User.MenuItem[]) => {
    // 设置默认首页为返回的菜单第一项，不同角色看到的菜单不一样
    const firstItem = menuData?.[0] as User.MenuItem
    // 如果有二级菜单，展示二级菜单的第一项路径，否则展示一级菜单路径
    const defaultHomePath = firstItem?.children?.length ? firstItem?.children[0]?.path : firstItem?.path
    stores.global.setHomePagePath(defaultHomePath)
    push(defaultHomePath || '')
  }

  const handleChange = async (value: string) => {
    setCode(value)
    if (value.trim().length < 6) {
      return
    }
    setLoading(true)
    try {
      // 登录成功验证谷歌验证码（后端校验通过后解锁当前令牌）
      const res = await checkGoogleCode({ googleCode: value.trim() })
      if (res.success) {
        STORAGE_REMOVE_PENDING_2FA()
        const userInfo = await stores.global.fetchUserInfo()
        if (userInfo) {
          flushSync(() => {
            setInitialState((s) => ({
              ...s,
              ...userInfo
            }))
          })
        }
        setError(false)
        handleLogin(userInfo?.menuData)
      } else {
        setError(true)
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className={styles.authPanel}>
      <span className={styles.authIcon}>
        <SafetyCertificateOutlined />
      </span>
      <h2>Google Authenticator</h2>
      <p>
        <FormattedMessage id="mt.qingshuruyanzhengma" />
      </p>
      <Spin spinning={loading}>
        <CodeInput value={code} onChange={handleChange} status={error ? 'error' : ''} />
      </Spin>
    </div>
  )
}

export default GoogleAuth
