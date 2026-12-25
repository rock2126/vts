import { SOURCE_CURRENCY } from '@/constants'
import { stores } from '@/context/mobxProvider'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { useMemo } from 'react'

export const useCondition = () => {
  const i18n = useI18n()

  const data = stores.agent.agentCountData

  // 升級条件
  const conditions = useMemo(() => {
    return [
      {
        value: data.levelConfigCountVO?.achievedTradeVolume,
        max: data.levelConfigCountVO?.tradeVolume,
        unit: i18n.t('mt.shou2'),
        label: i18n.t('a.jiaoyiliang'),
        done: (data.levelConfigCountVO?.achievedTradeVolume ?? -1) >= (data.levelConfigCountVO?.tradeVolume ?? 0)
      },
      {
        value: data.levelConfigCountVO?.achievedUserCount,
        max: data.levelConfigCountVO?.userCount,
        unit: i18n.t('a.ge'),
        label: i18n.t('a.jiaoyirenshu'),
        done: (data.levelConfigCountVO?.achievedUserCount ?? -1) >= (data.levelConfigCountVO?.userCount ?? 0)
      },
      {
        value: data.levelConfigCountVO?.achievedNetDeposit,
        max: data.levelConfigCountVO?.netDeposit,
        unit: SOURCE_CURRENCY,
        label: i18n.t('a.jinrujin'),
        done: (data.levelConfigCountVO?.achievedNetDeposit ?? -1) >= (data.levelConfigCountVO?.netDeposit ?? 0)
      },
      {
        value: data.levelConfigCountVO?.achievedNetValue,
        max: data.levelConfigCountVO?.netValue,
        unit: SOURCE_CURRENCY,
        label: i18n.t('a.jingzhi'),
        done: (data.levelConfigCountVO?.achievedNetValue ?? -1) >= (data.levelConfigCountVO?.netValue ?? 0)
      }
    ]
  }, [data, i18n])

  return { conditions }
}
