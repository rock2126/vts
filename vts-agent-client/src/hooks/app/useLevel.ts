import { SOURCE_CURRENCY } from '@/constants'
import { stores } from '@/context/mobxProvider'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { useMemo, useState } from 'react'

export const useLevel = () => {
  const i18n = useI18n()

  const { agent } = stores
  const data = agent.agentCountData

  const [level, setLevel] = useState<string>('1')

  const levels = useMemo(() => {
    return (
      data.agentLevelConfigVO?.levelConfigVOList?.map((item: Agent.LevelConfig, index: number) => ({
        label: item.levelName || '',
        // key: item.levelIndex || index + 1
        key: `${index + 1}`
      })) || []
    )
  }, [data])

  const zige = useMemo(() => {
    const item = data.agentLevelConfigVO?.levelConfigVOList?.find((item: Agent.LevelConfig, index: number) => `${index + 1}` === level)

    return [
      {
        label: `${i18n.t('a.jiaoyiliang')}(${i18n.t('mt.shou2')})`,
        key: '1',
        value: '≥' + item?.tradeVolume
      },
      {
        label: `${i18n.t('a.rujin')}(${SOURCE_CURRENCY})`,
        key: '2',
        value: '≥' + item?.netDeposit
      },
      {
        label: `${i18n.t('a.jiaoyirenshu')}(${i18n.t('a.ge')})`,
        key: '3',
        value: '≥' + item?.userCount
      },
      {
        label: `${i18n.t('a.jingzhi')}(${SOURCE_CURRENCY})`,
        key: '4',
        value: '≥' + item?.netValue
      }
    ]
  }, [data, level])

  const mode = [
    // {
    //   label: i18n.t('a.dengjimoshifanyong'),
    //   key: 'rebateConfigVOList'
    // }
    {
      label: i18n.t('a.duocengjimoshifanyong'),
      key: 'multiLevelConfigVOList'
    }
  ]

  const guize = useMemo(() => {
    return (
      data.agentLevelConfigVO?.levelConfigVOList?.find((item: Agent.LevelConfig, index: number) => `${index + 1}` === level)
        ?.rebateConfigVOList || []
    )
  }, [data, level])

  return { levels, zige, mode, level, setLevel, guize }
}
