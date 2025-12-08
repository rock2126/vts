import Button from '@/components/Base/Button'
import Iconfont from '@/components/Base/Iconfont'
import { SOURCE_CURRENCY } from '@/constants'
import { useEnv } from '@/context/envProvider'
import { stores } from '@/context/mobxProvider'
import { useCondition } from '@/hooks/app/useCondition'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { copyToClipboard, formatNum } from '@/utils'
import { cn } from '@/utils/cn'
import { push } from '@/utils/navigator'
import { FormattedMessage, useIntl } from '@umijs/max'
import { observer } from 'mobx-react'
import { useCallback, useEffect, useRef } from 'react'
import AllLevelRebateModal from './comp/AllLevelRebateModal'
import BarChart from './comp/BarChart'
import ConditionItems from './comp/ConditionItems'
import MultiLevelRebateModal from './comp/MultiLevelRebateModal'
import ProLevelRebateModal from './comp/ProLevelRebateModal'
import RuleModal from './comp/RuleModal'

function Level() {
  const i18n = useI18n()
  const intl = useIntl()

  const { agent } = stores
  const data = agent.agentCountData

  const ruleModalRef = useRef<any>(null)
  const proLevelRebateModalRef = useRef<any>(null)
  const allLevelRebateModalRef = useRef<any>(null)
  const multiLevelRebateModalRef = useRef<any>(null)
  const { conditions } = useCondition()
  const { isMobileOrIpad } = useEnv()

  const onCheckRebate = useCallback(() => {
    if (isMobileOrIpad) {
      push(`/rebate/detail/${agent?.info?.id}`)
    } else {
      multiLevelRebateModalRef.current?.show()
    }
  }, [isMobileOrIpad])

  useEffect(() => {
    agent.fetchLinkList()
  }, [])

  return (
    <div
      className="aspect-auto md:aspect-[416/834] md:rounded-[28px] rounded-[16px]"
      style={{
        height: '100%',
        background: 'linear-gradient(180deg, #161617 0%, #5b5b5b 100%)',
        backgroundSize: '100% 100%',
        aspectRatio: 416 / 834,
        paddingTop: 30,
        position: 'relative',
        overflow: 'hidden'
      }}
    >
      <div
        style={{
          position: 'absolute',
          top: -73,
          left: -20,
          width: '300px',
          height: '300px',
          backgroundImage: 'url(/img/agent/02.png)',
          backgroundSize: '100% 100%',
          backgroundRepeat: 'no-repeat'
        }}
      ></div>

      {agent?.info?.levelMode === 'single,multiple' ? (
        // 20250428：登记模式暂不使用
        <>
          <div className="px-6">
            <span className="text-lg font-medium  text-white">
              <FormattedMessage id="a.hezuohuobandengji" />
            </span>

            <div className="flex flex-row justify-between mt-5">
              <div className="flex flex-col gap-4">
                <ConditionItems />
                <div className="flex flex-col items-start gap-[3px]">
                  <span className=" text-white text-xs">{i18n.t('a.dangqianjieguo')}</span>
                  <div className="flex flex-row text-white text-xs items-center gap-1">
                    <BarChart value={conditions.filter((condition) => condition.done).length} max={conditions.length} />
                    <span className="">
                      {conditions.filter((condition) => condition.done).length}/{conditions.length}
                    </span>
                  </div>
                </div>
              </div>
              <div className="flex flex-col-reverse items-center -mt-11">
                <Button
                  onClick={() => allLevelRebateModalRef.current?.show()}
                  variant="outlined"
                  ghost
                  style={{
                    width: 110,
                    marginTop: 30,
                    backgroundColor: 'rgba(255, 255, 255, 0.1)'
                  }}
                >
                  <span className=" text-white text-sm">
                    <FormattedMessage id="a.dengjiquanyi" />
                  </span>
                </Button>
                <span className=" text-lg text-white">
                  {data.levelConfigCountVO?.levelName} LV {data.levelConfigCountVO?.levelIndex || 1}
                </span>
                <img src={`/img/agent/l${agent?.info?.levelIndex || 1}.png`} alt="" className="w-[206px] h-[206px]" />
              </div>
            </div>
          </div>

          <div className="flex flex-col pt-9 px-6 bg-black rounded-t-[28px] mt-7 pb-[55px]">
            <div className="flex flex-row justify-between items-center">
              <span className=" text-muted">
                <FormattedMessage id="a.tongjizhouqi" />
                :&nbsp;&nbsp;
                <span className=" text-white">
                  <FormattedMessage id="a.shengyutianshu" values={{ value: data.levelConfigCountVO?.remainingDays || 0 }} />
                </span>
              </span>
              <span className=" text-white text-base font-medium cursor-pointer" onClick={() => ruleModalRef.current?.show()}>
                <FormattedMessage id="a.dengjiguize" />
              </span>
            </div>
            <span className=" text-[#d7d7d7] text-xs leading-[22px] mt-2.5">
              <FormattedMessage id="a.zaizigeqixian" />
            </span>
            <Button
              type="default"
              size="large"
              style={{
                width: '100%',
                marginTop: 20,
                height: 42,
                borderRadius: isMobileOrIpad ? 14 : 4
              }}
              onClick={() => proLevelRebateModalRef.current?.show()}
            >
              <span className=" text-base font-medium ">
                <FormattedMessage id="a.chakanfanyongpeizhi" />
              </span>
            </Button>
          </div>
        </>
      ) : (
        <>
          <div className="px-6">
            <span className="text-lg font-medium  text-white">
              <FormattedMessage id="a.hezuohuopanxinxi" />
            </span>

            <div className=" grid grid-cols-2 mt-5 md:mt-[50px] gap-x-[38px] gap-y-10 text-white items-start">
              <div className="flex items-center gap-2 w-[135px] h-11">
                <Iconfont name="kehu" color="white" size={isMobileOrIpad ? 36 : 40} />
                <div className="flex flex-col">
                  <span className={cn('font-bold text-lg md:text-xl', isMobileOrIpad ? 'text-lg' : '')}>
                    {formatNum(data.agentMultiLevelVO?.numberOfInvitedClients || 0)}
                  </span>
                  <span className=" text-xs mt-0.5">
                    <FormattedMessage id="a.yiyaoqingkehu" />
                  </span>
                </div>
              </div>{' '}
              <div className="flex items-center gap-2 w-[135px] h-11">
                <Iconfont name="mingxia" color="white" size={isMobileOrIpad ? 36 : 40} />
                <div className="flex flex-col">
                  <span className=" font-bold text-lg md:text-xl">{formatNum(data.agentMultiLevelVO?.totalNumberOfClients || 0)}</span>
                  <span className=" text-xs mt-0.5">
                    <FormattedMessage id="a.mingxiazongkehushu" />
                  </span>
                </div>
              </div>{' '}
              <div className="flex items-center gap-2 w-[135px] h-11">
                <Iconfont name="jiaoyiliang" color="white" size={isMobileOrIpad ? 36 : 40} />
                <div className="flex flex-col">
                  <span className=" font-bold text-lg md:text-xl">{formatNum(data.agentMultiLevelVO?.totalTradeVolume || 0)} </span>
                  <span className=" text-xs mt-0.5">
                    <FormattedMessage id="a.jiaoyiliang" />
                    &nbsp;{SOURCE_CURRENCY}
                  </span>
                </div>
              </div>{' '}
              <div className="flex items-center gap-2 w-[135px] h-11">
                <Iconfont name="yongjin" color="white" size={isMobileOrIpad ? 36 : 40} />
                <div className="flex flex-col">
                  <span className=" font-bold text-lg md:text-xl">
                    {formatNum(data.agentMultiLevelVO?.totalAccumulatedCommission || 0)}
                  </span>
                  <span className=" text-xs mt-0.5">
                    <FormattedMessage id="a.leijichanshengyongjin" />
                    &nbsp;{SOURCE_CURRENCY}
                  </span>
                </div>
              </div>{' '}
              <div className="flex items-center gap-2 w-[135px] h-11">
                <Iconfont name="rujin" color="white" size={isMobileOrIpad ? 36 : 40} />
                <div className="flex flex-col">
                  <span className=" font-bold text-lg md:text-xl">{formatNum(data.agentMultiLevelVO?.totalDeposit || 0)}</span>
                  <span className=" text-xs mt-0.5">
                    <FormattedMessage id="a.zongrujin" />
                    &nbsp;{SOURCE_CURRENCY}
                  </span>
                </div>
              </div>{' '}
              <div className="flex items-center gap-2 w-[135px] h-11">
                <Iconfont name="chujin" color="white" size={isMobileOrIpad ? 36 : 40} />
                <div className="flex flex-col">
                  <span className=" font-bold text-lg md:text-xl">{formatNum(data.agentMultiLevelVO?.totalWithdrawal || 0)} </span>
                  <span className=" text-xs mt-0.5">
                    <FormattedMessage id="a.zongchujin" />
                    &nbsp;{SOURCE_CURRENCY}
                  </span>
                </div>
              </div>{' '}
              <div className="flex items-center gap-2 w-[135px] h-11">
                <Iconfont name="jingrujin" color="white" size={isMobileOrIpad ? 36 : 40} />
                <div className="flex flex-col">
                  <span className=" font-bold text-lg md:text-xl">{formatNum(data.agentMultiLevelVO?.netDeposit || 0)}</span>
                  <span className=" text-xs mt-0.5">
                    <FormattedMessage id="a.jingrujin" />
                    &nbsp;{SOURCE_CURRENCY}
                  </span>
                </div>
              </div>
            </div>

            <Button
              type="default"
              // size="large"
              style={{
                width: '100%',
                marginTop: 32,
                height: 42,
                marginBottom: 32,
                borderRadius: isMobileOrIpad ? 14 : 4
              }}
              onClick={onCheckRebate}
            >
              <span className=" text-base font-medium ">
                <FormattedMessage id="a.chakanfanyongpeizhi" />
              </span>
            </Button>
          </div>
        </>
      )}

      <div className="flex flex-col pt-7 px-5 bg-white rounded-t-[28px] pb-[300px]">
        <div className="flex flex-row justify-between">
          <span className="text-lg font-medium ">
            <FormattedMessage id="a.nindehezuohuobanlianjie" />
          </span>
          <span
            className=" text-base font-medium text-primary flex flex-row items-center gap-1 cursor-pointer"
            onClick={() => {
              push('/link')
            }}
          >
            <span>
              <FormattedMessage id="common.more" />
            </span>
            <Iconfont name="a-bianzu25" color="primary" size={22} />
          </span>
        </div>
        <span className=" mt-4 text-[4a4a4a]">
          <FormattedMessage id="a.yaoqingdaililianjie" values={{ value: 10 }} />
        </span>
        {agent.agentLink.map((item) => (
          <div
            key={item.id}
            className=" mt-2.5 text-primary h-[44px] text-sm leading-5 rounded-lg bg-[#f7f7f8] border border-[#efefef] pr-2 pl-3  flex items-center justify-between"
          >
            <span className="text-nowrap text-ellipsis overflow-hidden flex-shrink">
              {intl.formatMessage({ id: 'a.daili' })}:&nbsp;
              <span className=" text-secondary ">{`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`}</span>
            </span>
            <span
              className=" flex items-center cursor-pointer flex-1 flex-shrink-0 text-nowrap"
              onClick={() => copyToClipboard(`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`)}
            >
              <span
                style={{
                  background: 'black',
                  width: 1,
                  height: 9,
                  marginRight: 8
                }}
              ></span>
              <span className=" text-sm ">
                <FormattedMessage id="a.fuzhilianjie" />
              </span>
              <Iconfont name="fuzhi" color="black" size={30} />
            </span>
          </div>
        ))}

        <span className=" mt-4 text-[4a4a4a]">
          <FormattedMessage id="a.yaoqingputongyonghu" values={{ value: 10 }} />
        </span>
        {agent.userLink.map((item) => (
          <div
            key={item.id}
            className=" mt-2.5 text-primary h-[44px] text-sm leading-5 rounded-lg bg-[#f7f7f8] border border-[#efefef] pr-2 pl-3  flex items-center justify-between"
          >
            <span className="text-nowrap text-ellipsis overflow-hidden flex-shrink">
              {item.accountGroupName}:&nbsp;
              <span className=" text-secondary">{`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`}</span>
            </span>
            <span
              className=" flex items-center cursor-pointer flex-1 flex-shrink-0 text-nowrap"
              onClick={() => copyToClipboard(`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`)}
            >
              <span
                style={{
                  background: 'black',
                  width: 1,
                  height: 9,
                  marginRight: 8
                }}
              ></span>
              <span className=" text-sm ">
                <FormattedMessage id="a.fuzhilianjie" />
              </span>
              <Iconfont name="fuzhi" color="black" size={30} />
            </span>
          </div>
        ))}
      </div>

      {/* 等级规则 */}
      <RuleModal ref={ruleModalRef} />

      {/* 多类型返佣配置 */}
      <ProLevelRebateModal ref={proLevelRebateModalRef} />
      {/* 等级权益 */}
      <AllLevelRebateModal ref={allLevelRebateModalRef} />

      {/* 多级返佣配置 */}
      <MultiLevelRebateModal ref={multiLevelRebateModalRef} />
    </div>
  )
}

export default observer(Level)
