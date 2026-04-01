import PageContainer from '@/components/Admin/PageContainer'
import Iconfont from '@/components/Base/Iconfont'
import { stores } from '@/context/mobxProvider'
import SwitchPcOrWapLayout from '@/layouts/SwitchPcOrWapLayout'
import { copyToClipboard } from '@/utils'
import { FormattedMessage, useIntl } from '@umijs/max'
import { observer } from 'mobx-react'
import { useEffect } from 'react'

function Link() {
  const intl = useIntl()
  const { agent } = stores

  useEffect(() => {
    agent.fetchLinkList()
  }, [])

  return (
    <PageContainer contentClassNames="block md:flex px-0 h-screen md:h-auto">
      <SwitchPcOrWapLayout
        pcComponent={
          <div className="flex flex-col bg-white rounded-[28px] px-10 pt-12 pb-10 ">
            <span className=" text-[#051c2c] text-xl font-semibold">{intl.formatMessage({ id: 'a.hezuohuobandengji' })}</span>
            <span className=" text-[#110e23] text-lg font-medium mt-9">{intl.formatMessage({ id: 'a.yaoqingdaililianjie' })}</span>
            <div className="md:w-[1460px] max-w-full flex flex-row rounded-xl border-[#efefef] border h-[148px] overflow-hidden bg-white mt-5">
              <div
                className="bg-primary  h-full flex justify-start items-end px-[22px] py-6 flex-1 relative"
                style={{
                  backgroundImage: 'url(/img/agent/bg-daili.png)',
                  backgroundSize: '100% 100%',
                  backgroundPosition: 'center',
                  backgroundRepeat: 'no-repeat'
                }}
              >
                <img
                  src="/img/agent/bg-top.png"
                  alt=""
                  style={{
                    position: 'absolute',
                    width: 64,
                    height: 23,
                    top: 26,
                    left: 22
                  }}
                />
                <img
                  src="/img/agent/bg-right.png"
                  alt=""
                  style={{
                    position: 'absolute',
                    width: 66,
                    height: 66,
                    top: 26,
                    right: 22
                  }}
                />
                <span className=" text-3xl text-white font-semibold">{intl.formatMessage({ id: 'a.daili' })}</span>
              </div>
              <div className=" text-primary px-[38px] py-[28px] grid grid-cols-8 gap-y-3  items-center">
                <div className="w-[110px] text-base leading-6">{intl.formatMessage({ id: 'a.leixing' })}</div>
                <div className=" col-span-7 text-base leading-6">{intl.formatMessage({ id: 'a.tuiguanglianjie' })}</div>
                {agent.agentLink.map((item) => (
                  <>
                    <div className=" text-base leading-7 font-semibold">{intl.formatMessage({ id: 'a.daili' })}</div>
                    <div className=" col-span-7 min-w-[600px] text-primary h-[44px] text-sm leading-5 rounded-lg bg-[#f7f7f8] border border-[#efefef] pr-2 pl-6  flex items-center justify-between">
                      <span>{`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`}</span>
                      <span
                        className=" flex items-center cursor-pointer"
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
                  </>
                ))}
              </div>
            </div>

            <span className=" text-[#110e23] text-lg font-medium mt-9">{intl.formatMessage({ id: 'a.yaoqingputongyonghu' })}</span>
            <div className="md:w-[1460px] max-w-full flex flex-row rounded-xl border-[#efefef] border overflow-hidden bg-white mt-5">
              <div
                className="bg-primary   flex justify-start items-end px-[22px] py-6 flex-1 relative"
                style={{
                  backgroundImage: 'url(/img/agent/bg-putong.png)',
                  backgroundSize: '100% 100%',
                  backgroundPosition: 'center',
                  backgroundRepeat: 'no-repeat'
                }}
              >
                <img
                  src="/img/agent/bg-top.png"
                  alt=""
                  style={{
                    position: 'absolute',
                    width: 64,
                    height: 23,
                    top: 26,
                    left: 22
                  }}
                />
                <img
                  src="/img/agent/bg-right.png"
                  alt=""
                  style={{
                    position: 'absolute',
                    width: 66,
                    height: 66,
                    top: 26,
                    right: 22
                  }}
                />
                <span className=" text-3xl text-white font-semibold">{intl.formatMessage({ id: 'a.putongyonghu' })}</span>
              </div>
              <div className=" text-primary px-[38px] py-[28px] grid grid-cols-8 gap-y-3  items-center">
                <div className="w-[110px] text-base leading-6">{intl.formatMessage({ id: 'a.leixing' })}</div>
                <div className=" col-span-7 text-base leading-6">{intl.formatMessage({ id: 'a.tuiguanglianjie' })}</div>
                {agent.userLink.map((item) => (
                  <>
                    <div className=" text-base leading-7 font-semibold">{item.accountGroupName}</div>
                    <div className=" col-span-7 min-w-[600px] text-primary h-[44px] text-sm leading-5 rounded-lg bg-[#f7f7f8] border border-[#efefef] pr-2 pl-6  flex items-center justify-between">
                      <span>{`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`}</span>
                      <span
                        className=" flex items-center cursor-pointer"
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
                  </>
                ))}
              </div>
            </div>
          </div>
        }
        wapComponent={
          <div className="flex flex-col bg-white h-full flex-grow flex-1 rounded-[12px] px-3 py-4">
            <div className="flex gap-2 items-center">
              <div
                onClick={() => {
                  history.back()
                }}
                className=" cursor-pointer w-[38px] h-[38px] rounded-full flex items-center justify-center"
              >
                <Iconfont name="a-bianzu11" color="black" size={26} />
              </div>
              <span className=" text-[#051c2c] text-xl font-semibold">{intl.formatMessage({ id: 'a.hezuohuobandengji' })}</span>
            </div>
            <span className=" text-[#110e23] text-base font-medium mt-[18px]">{intl.formatMessage({ id: 'a.yaoqingdaililianjie' })}</span>
            <div className="max-w-full flex flex-col rounded-xl border-[#efefef] border  overflow-hidden bg-white mt-2.5">
              <div
                className="bg-primary h-[156px]  p-4 flex-1"
                style={{
                  backgroundImage: 'url(/img/agent/bg-daili.png)',
                  backgroundSize: '100% 100%',
                  backgroundPosition: 'center',
                  backgroundRepeat: 'no-repeat'
                }}
              >
                <div className="flex flex-row justify-between items-start w-full">
                  <img
                    src="/img/agent/bg-top.png"
                    alt=""
                    style={{
                      width: 64,
                      height: 23,
                      marginTop: 4
                    }}
                  />
                  <img
                    src="/img/agent/bg-right.png"
                    alt=""
                    style={{
                      width: 66,
                      height: 66,
                      marginTop: 4,
                      marginRight: 6
                    }}
                  />
                </div>
                <div className=" text-lg text-white font-semibold -mt-3">{intl.formatMessage({ id: 'a.daili' })}</div>
              </div>
              <div className=" p-3 flex flex-col gap-3">
                {agent.agentLink.map((item) => (
                  <div
                    key={item.id}
                    className="text-primary h-[44px] text-sm leading-5 rounded-lg bg-[#f7f7f8] border border-[#efefef] pr-2 pl-3  flex items-center justify-between"
                  >
                    <span className="text-nowrap text-ellipsis overflow-hidden flex-shrink">
                      <span className=" font-medium text-primary"> {intl.formatMessage({ id: 'a.daili' })}:&nbsp;</span>
                      <span className=" text-secondary">{`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`}</span>
                    </span>
                    <span
                      className=" flex items-center cursor-pointer flex-1 flex-shrink-0 text-nowrap"
                      onClick={() => copyToClipboard(`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`)}
                    >
                      <Iconfont name="fuzhi" color="black" size={30} />
                    </span>
                  </div>
                ))}
              </div>
            </div>

            <span className=" text-[#110e23] text-base font-medium mt-[22px]">{intl.formatMessage({ id: 'a.yaoqingputongyonghu' })}</span>
            <div className="max-w-full flex flex-col rounded-xl border-[#efefef] border  overflow-hidden bg-white mt-2.5">
              <div
                className="bg-primary h-[156px]  p-4 flex-1"
                style={{
                  backgroundImage: 'url(/img/agent/bg-daili.png)',
                  backgroundSize: '100% 100%',
                  backgroundPosition: 'center',
                  backgroundRepeat: 'no-repeat'
                }}
              >
                <div className="flex flex-row justify-between items-start w-full">
                  <img
                    src="/img/agent/bg-top.png"
                    alt=""
                    style={{
                      width: 64,
                      height: 23,
                      marginTop: 4
                    }}
                  />
                  <img
                    src="/img/agent/bg-right.png"
                    alt=""
                    style={{
                      width: 66,
                      height: 66,
                      marginTop: 4,
                      marginRight: 6
                    }}
                  />
                </div>
                <div className=" text-lg text-white font-semibold -mt-3">{intl.formatMessage({ id: 'a.putongyonghu' })}</div>
              </div>
              <div className=" p-3 flex flex-col gap-3">
                {agent.userLink.map((item) => (
                  <div
                    key={item.id}
                    className="text-primary h-[44px] text-sm leading-5 rounded-lg bg-[#f7f7f8] border border-[#efefef] pr-2 pl-3  flex items-center justify-between"
                  >
                    <span className="text-nowrap text-ellipsis overflow-hidden flex-shrink">
                      <span className=" font-medium text-primary"> {item.accountGroupName}:&nbsp;</span>
                      <span className=" text-secondary">{`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`}</span>
                    </span>
                    <span
                      className=" flex items-center cursor-pointer flex-1 flex-shrink-0 text-nowrap"
                      onClick={() => copyToClipboard(`${window.location.origin}/${intl.locale}/user/register${item.invitationLink}`)}
                    >
                      <Iconfont name="fuzhi" color="black" size={30} />
                    </span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        }
      />
    </PageContainer>
  )
}

export default observer(Link)
