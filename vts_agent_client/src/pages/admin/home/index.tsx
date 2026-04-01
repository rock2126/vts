import SwitchPcOrWapLayout from '@/layouts/SwitchPcOrWapLayout'

import { stores } from '@/context/mobxProvider'
import { getAgentCountData } from '@/services/api/agent'
import { useEffect, useLayoutEffect } from 'react'
import PCIndex from './index.pc'
import WapIndex from './index.wap'

export default () => {
  useLayoutEffect(() => {
    stores.agent.fetchAccountList()
  }, [])

  const init = async () => {
    try {
      const res = await getAgentCountData()
      if (res.success && res.data) {
        stores.agent.setAgentCountData(res.data)
      }
    } catch (error) {
      console.log(error)
    }
  }

  useEffect(() => {
    init()
  }, [])

  return <SwitchPcOrWapLayout pcComponent={<PCIndex />} wapComponent={<WapIndex />} />
}
