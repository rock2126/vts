import { useModel } from '@umijs/max'
import { flushSync } from 'react-dom'

import { WEB_HOME_PAGE } from '@/constants'
import { stores } from '@/context/mobxProvider'
import { replace } from '@/utils/navigator'
import { STORAGE_SET_SHOW_PWA_ADD_MODAL, setLocalUserInfo } from '@/utils/storage'

export default function User() {
  const { setInitialState } = useModel('@@initialState')

  const lastUpdateTime = stores.global.lastUpdateTime
  const setLastUpdateTime = stores.global.setLastUpdateTime

  // 重新获取用户信息赋值
  const fetchUserInfo = async (refresh = false) => {
    const userInfo = await stores.agent.fetchUserInfo()

    if (userInfo) {
      flushSync(() => {
        setInitialState((s) => ({
          ...s,
          currentUser: userInfo
        }))
      })
    }

    // 记录最后一次更新时间
    setLastUpdateTime(Date.now().valueOf())
    return userInfo
  }

  const handleLoginSuccess = async (result: User.UserInfo) => {
    // 缓存用户信息
    setLocalUserInfo(result)

    // 标识弹窗
    STORAGE_SET_SHOW_PWA_ADD_MODAL(true)

    // 重新获取用户信息
    fetchUserInfo().then((res) => {
      replace(WEB_HOME_PAGE)
    })
  }

  return {
    fetchUserInfo,
    handleLoginSuccess,
    lastUpdateTime,
    setLastUpdateTime
  }
}
