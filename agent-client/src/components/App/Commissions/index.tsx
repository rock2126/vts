import { useEnv } from '@/context/envProvider'
import { stores } from '@/context/mobxProvider'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { getCommissionCount, getInvitesCount } from '@/services/api/agent'
import { formatNum } from '@/utils'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { FormattedMessage } from '@umijs/max'
import { Segmented } from 'antd'
import { observer } from 'mobx-react'
import { useEffect, useMemo, useState } from 'react'
import LineChat from './comp/LineChart'
import { StatisticItem } from './comp/StatisticItem'

function Commissions() {
  const i18n = useI18n()

  const data = stores.agent.agentCountData

  const { isMobileOrIpad } = useEnv()

  const items = useMemo(() => {
    return [
      {
        label: `${i18n.t('a.xinzengyongjin')}(${i18n.t('a.jinri')})`,
        value: formatNum(data.invitationCountVO?.todayNewCommission || 0) as string
      },
      ...(isMobileOrIpad
        ? []
        : [
            {
              label: i18n.t('a.zonghuodeyongjin'),
              value: formatNum(data.invitationCountVO?.totalEarnedCommission || 0) as string
            }
          ])
    ]
  }, [data, isMobileOrIpad])
  const items2 = useMemo(() => {
    return [
      {
        label: `${i18n.t('a.yaoqingchenggongrenshu')}(${i18n.t('a.jinri')})`,
        value: `${data.invitationCountVO?.todaySuccessfulInvitations || 0}`,
        unit: i18n.t('a.ren')
      },
      ...(isMobileOrIpad
        ? []
        : [
            {
              label: i18n.t('a.zongyaoqingchegngongrenshu'),
              value: `${data.invitationCountVO?.totalSuccessfulInvitations || 0}`,
              unit: i18n.t('a.ren')
            }
          ])
    ]
  }, [data, isMobileOrIpad])

  const [countTimeType, setCountTimeType] = useState<Agent.CountTimeType>('WEEK')

  const [datas1, setDatas1] = useState<
    {
      date: string
      value: number
    }[]
  >([])

  const [datas2, setDatas2] = useState<
    {
      date: string
      value: number
    }[]
  >([])
  useEffect(() => {
    getCommissionCount({
      countTimeType
    }).then((res) => {
      if (res.success && res.data) {
        setDatas1(
          res.data
            .map((item) => ({
              date: item.date || '',
              value: item.amount || 0
            }))
            .reverse() || []
        )
      }
    })

    getInvitesCount({
      countTimeType
    }).then((res) => {
      if (res.success && res.data) {
        setDatas2(
          res.data
            .map((item) => ({
              date: item.date || '',
              value: item.number || 0
            }))
            .reverse() || []
        )
      }
    })
  }, [countTimeType])

  const SegmentedClassName = useEmotionCss(({ token }) => {
    return {
      backgroundColor: '#f4f4f4 !important',
      // width: '100% !important',
      height: '32px !important',
      padding: '2px !important',
      borderRadius: '26px !important',
      '.ant-segmented-item': {
        height: '26px !important',
        margin: '1px !important',
        padding: '1px 10px !important',
        borderRadius: '26px !important',
        flex: '1 !important',
        textAlign: 'center !important',
        fontSize: '14px !important',
        '.ant-segmented-item-label': {
          height: '26px !important',
          lineHeight: '28px !important',
          fontSize: '14px !important',
          fontWeight: '500 !important'
        }
      },
      '.ant-segmented-item-selected': {
        backgroundColor: 'black !important',
        color: 'white !important'
      }
    }
  })

  const itemsMobile = [
    {
      label: i18n.t('a.zonghuodeyongjin'),
      value: formatNum(data.invitationCountVO?.totalEarnedCommission || 0) as string,
      noFormatValue: true
    },
    {
      label: i18n.t('a.zongyaoqingchegngongrenshu'),
      value: `${data.invitationCountVO?.totalSuccessfulInvitations || 0}`,
      unit: i18n.t('a.ren'),
      noFormatValue: true
    }
  ]

  const SegmentedClassNameMobile = useEmotionCss(({ token }) => {
    return {
      backgroundColor: '#f7f7f7 !important',
      width: '100% !important',
      height: '42px !important',
      padding: '3px !important',
      borderRadius: '26px !important',
      marginBottom: '20px !important',
      '.ant-segmented-item': {
        height: '34px !important',
        margin: '1px !important',
        padding: '1px 10px !important',
        borderRadius: '26px !important',
        flex: '1 !important',
        textAlign: 'center !important',
        fontSize: '14px !important',
        '.ant-segmented-item-label': {
          height: '34px !important',
          lineHeight: '32px !important',
          fontSize: '14px !important',
          fontWeight: '500 !important'
        }
      },
      '.ant-segmented-item-selected': {
        backgroundColor: 'black !important',
        color: 'white !important'
      }
    }
  })

  return (
    <>
      {isMobileOrIpad && (
        <div className="w-full bg-white rounded-2xl py-[18px] px-4 flex flex-col gap-4">
          <span className="text-base font-medium">
            <FormattedMessage id="a.shujuhuizong" />
          </span>
          <div className="flex flex-row gap-10">
            {itemsMobile.map((item) => (
              <div className="min-w-[100px]" key={item.label}>
                <StatisticItem key={item.label} label={item.label} value={item.value} />
              </div>
            ))}
          </div>
        </div>
      )}

      <div
        style={{
          width: '100%',
          position: 'relative'
        }}
        className="aspect-auto md:aspect-[956/544] md:bg-white rounded-[16px] md:rounded-[28px]"
      >
        <div className="w-full grid md:grid-cols-2 grid-cols-1 grid-rows-2 md:grid-rows-1 md:h-full gap-4 md:gap-0 mt-2 md:mt-0 pb-20 md:pb-0">
          <div className="flex flex-col border-r h-full md:p-5 p-2.5 border-gray-bg bg-white rounded-2xl">
            {isMobileOrIpad && (
              <Segmented
                className={SegmentedClassNameMobile}
                onChange={(value: any) => {
                  setCountTimeType(value as Agent.CountTimeType)
                }}
                value={countTimeType}
                options={[
                  { label: <FormattedMessage id="a.yizhou" />, value: 'WEEK' },
                  { label: <FormattedMessage id="a.banyue" />, value: 'HALFMONTH' },
                  { label: <FormattedMessage id="a.yiyue" />, value: 'MONTH' }
                ]}
              />
            )}
            <span className="text-lg font-medium mb-[18px]">
              <FormattedMessage id="a.yongjinshuju" />
            </span>
            <div className=" bg-gray-bg h-[1px] w-full mb-[18px]">{/*  */}</div>
            <div className="flex flex-row gap-8 mb-[18px]">
              {items.map((item) => (
                <StatisticItem key={item.label} label={item.label} value={item.value} />
              ))}
            </div>
            <div className=" bg-gray-bg h-[1px] w-full mb-[22px]">{/*  */}</div>

            <div className="flex flex-col items-start">
              <div className=" text-lg font-medium mb-6">
                <FormattedMessage id="a.tubiaoshuju" />
              </div>
              <div className="flex flex-col gap-2 w-full items-start">
                <div className="flex justify-center items-center">
                  <div style={{ border: '2px solid #051C2C', width: 10, height: 10, borderRadius: 5, marginRight: 5 }} />
                  <span>
                    <FormattedMessage id="a.xinzengyongjin" />
                  </span>
                </div>
                <div className="h-[250px] w-full">
                  <LineChat datas={datas1} name={i18n.t('a.yongjin')} />
                </div>
              </div>
            </div>
          </div>
          <div className="flex flex-col h-full p-5 bg-white rounded-2xl">
            <span className="text-lg font-medium mb-[18px]">
              <FormattedMessage id="a.yaoqingchenggongrenshushuju" />
            </span>
            <div className=" bg-gray-bg h-[1px] w-full mb-[18px]">{/*  */}</div>
            <div className="flex flex-row gap-8 mb-[18px]">
              {items2.map((item) => (
                <StatisticItem key={item.label} label={item.label} value={item.value} unit={item.unit} position="right" />
              ))}
            </div>
            <div className=" bg-gray-bg h-[1px] w-full mb-[22px]">{/*  */}</div>
            <div className="flex flex-col items-start">
              <div className="flex flex-row justify-between mb-6 -mt-1 items-start w-full">
                <div className=" text-lg font-medium text-nowrap">{/* <FormattedMessage id="a.tubiaoshuju" /> */}</div>

                {!isMobileOrIpad && (
                  <Segmented
                    className={SegmentedClassName}
                    options={[
                      { label: <FormattedMessage id="a.yizhou" />, value: 'WEEK' },
                      { label: <FormattedMessage id="a.banyue" />, value: 'HALFMONTH' },
                      { label: <FormattedMessage id="a.yiyue" />, value: 'MONTH' }
                    ]}
                    value={countTimeType}
                    size="small"
                    onChange={(value) => setCountTimeType(value as Agent.CountTimeType)}
                  />
                )}
              </div>
              <div className="flex flex-col gap-2 w-full items-start">
                <div className="flex justify-center items-center">
                  <div style={{ border: '2px solid #051C2C', width: 10, height: 10, borderRadius: 5, marginRight: 5 }} />
                  <span>
                    <FormattedMessage id="a.chenggongyaoqingrenshu" />
                  </span>
                </div>
                <div className="h-[250px] w-full">
                  <LineChat datas={datas2} name={i18n.t('a.renshu')} />
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  )
}

export default observer(Commissions)
