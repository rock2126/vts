import { PlusCircleOutlined } from '@ant-design/icons'
import { FormattedMessage, useIntl, useModel, useSearchParams } from '@umijs/max'
import { useCountDown } from 'ahooks'
import { Tooltip } from 'antd'
import classNames from 'classnames'
import { observer } from 'mobx-react'
import { MenuInfo } from 'rc-menu/lib/interface'
import { useEffect, useRef, useState } from 'react'

import MenuIcon from '@/components/Admin/MenuIcon'
import Modal from '@/components/Admin/Modal'
import PageContainer from '@/components/Admin/PageContainer'
import Button from '@/components/Base/Button'
import Dropdown from '@/components/Base/Dropdown'
import Empty from '@/components/Base/Empty'
import { useEnv } from '@/context/envProvider'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { formatNum } from '@/utils'
import { push } from '@/utils/navigator'

import { getEnv } from '@/env'
import useKycAuth from '@/hooks/useKycAuth'
import { getAccountSynopsisByLng } from '@/utils/business'
import Header from './comp/Header'
import RechargeSimulateModal from './comp/RechargeSimulateModal'
import RenameAccountModal from './comp/RenameAccountModal'

type IAccountItem = User.AccountItem & {
  isEyeOpen?: boolean
  isRefresh?: boolean
}

function Account() {
  const { isPc } = useEnv()
  const { initialState } = useModel('@@initialState')
  const { fetchUserInfo } = useModel('user')
  const intl = useIntl()
  const { trade } = useStores()
  const [accountTabActiveKey, setAccountTabActiveKey] = useState<'REAL' | 'DEMO'>('REAL')
  const [leftTime, setLeftTime] = useState<any>(0)
  const modalRef = useRef<any>()
  const [modalInfo, setModalInfo] = useState({} as User.AccountItem)
  const { setMode } = useTheme()
  const ENV = getEnv()

  const [searchParams] = useSearchParams()
  const searchKey = searchParams.get('key') as any

  const [currentAccountList, setCurrentAccountList] = useState<IAccountItem[]>([])
  const currentUser = initialState?.currentUser
  const accountList = currentUser?.accountList || []
  const isKycAuth = currentUser?.isKycAuth
  const precision = trade.currentAccountInfo.currencyDecimal

  const transferModalRef = useRef<any>(null)

  const { notKycAuth } = useKycAuth()

  const [countDown] = useCountDown({
    leftTime,
    onEnd: () => {
      // 倒计时结束重置
      setLeftTime(undefined)
    }
  })
  const countDownSeconds = Math.round(countDown / 1000)

  const getCurrentAccountList = (accountList: IAccountItem[]) => {
    const list = accountList
      .filter((item) => (accountTabActiveKey === 'DEMO' ? item.isSimulate : !item.isSimulate))
      .map((item) => ({
        ...item,
        isRefresh: false
      }))

    return list
  }

  useEffect(() => {
    trade.getAccountGroupList()

    // 刷新用户信息
    fetchUserInfo(false)
  }, [])

  useEffect(() => {
    if (accountList?.length) {
      setLeftTime(5 * 1000)
    }
  }, [accountList])

  useEffect(() => {
    // 切换真实模拟账户列表
    const list = getCurrentAccountList(accountList)
    setCurrentAccountList(list)
  }, [accountTabActiveKey, currentUser])

  useEffect(() => {
    if (searchKey) {
      setAccountTabActiveKey(searchKey.toUpperCase())
    }
  }, [searchKey])

  return (
    <PageContainer pageBgColorMode="white" renderHeader={() => <Header />}>
      <div className="vts-account-toolbar flex items-center justify-between mt-2">
        <div className="vts-tab-bar" role="tablist">
          {(
            [
              { label: <FormattedMessage id="mt.zhenshizhanghao" />, value: 'REAL' },
              { label: <FormattedMessage id="mt.monizhanghu" />, value: 'DEMO' }
            ] as { label: JSX.Element; value: 'REAL' | 'DEMO' }[]
          ).map((option) => (
            <button
              key={option.value}
              type="button"
              role="tab"
              aria-selected={accountTabActiveKey === option.value}
              className={classNames('vts-tab-btn', { 'is-active': accountTabActiveKey === option.value })}
              onClick={() => setAccountTabActiveKey(option.value)}
            >
              {option.label}
            </button>
          ))}
        </div>
        {!ENV.HIDE_CREATE_ACCOUNT && accountTabActiveKey === 'REAL' && (
          <Button
            className="!rounded-xl !border-[#e2e8f0] dark:!border-[#2b333d]"
            icon={<PlusCircleOutlined style={{ fontSize: 16 }} />}
            onClick={() => {
              push(`/account/type`)
            }}
          >
            <FormattedMessage id="mt.chuangjianxinzhanghu" />
          </Button>
        )}
      </div>
      <div className="pt-6">
        {currentAccountList.map((item, idx) => {
          const isSimulate = item.isSimulate
          const synopsis = getAccountSynopsisByLng(item.synopsis)
          return (
            <div
              className="vts-account-card flex items-center flex-wrap gap-4 justify-between py-5 px-6 rounded-2xl border border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] shadow-[0_1px_2px_rgba(15,23,42,0.03)] hover:border-[#cbd5e1] dark:hover:border-[#3c4654] hover:shadow-[0_10px_24px_-14px_rgba(15,23,42,0.14)] transition-all mb-4"
              key={idx}
            >
              <div className="flex flex-col">
                <div className="flex flex-col">
                  <div className="flex items-center">
                    <div className="text-sm font-bold text-primary">
                      {item.name} / {item.id}
                    </div>
                    <div className="ml-[10px] flex px-1 items-center">
                      <div
                        className={classNames(
                          'flex h-5 min-w-[42px] items-center justify-center rounded px-1 text-xs font-normal text-white',
                          isSimulate ? 'bg-green' : 'bg-brand'
                        )}
                      >
                        {isSimulate ? <FormattedMessage id="mt.moni" /> : <FormattedMessage id="mt.zhenshi" />}
                      </div>
                      {synopsis?.abbr && (
                        <div className="ml-[6px] flex h-5 min-w-[42px] items-center justify-center rounded bg-black text-xs px-1 font-normal text-white">
                          {synopsis?.abbr}
                        </div>
                      )}
                      <div className="pl-[6px] flex items-center">
                        <div
                          className="py-[2px] px-[3px] hover:bg-gray-80 rounded-[10px]"
                          onClick={() => {
                            setCurrentAccountList(
                              currentAccountList.map((v) => ({ ...v, isEyeOpen: v.id === item.id ? !v.isEyeOpen : v.isEyeOpen }))
                            )
                          }}
                        >
                          <span className="w-7 h-7 rounded-lg flex items-center justify-center text-[#64748b] dark:text-[#94a3b8] hover:text-[#111827] dark:hover:text-[#f8fafc] hover:bg-[#f1f5f9] dark:hover:bg-[#262c33] cursor-pointer transition-colors">
                            {!item.isEyeOpen ? (
                              <svg
                                width="17"
                                height="17"
                                viewBox="0 0 24 24"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="1.8"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                              >
                                <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z" />
                                <circle cx="12" cy="12" r="3" />
                              </svg>
                            ) : (
                              <svg
                                width="17"
                                height="17"
                                viewBox="0 0 24 24"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="1.8"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                              >
                                <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24" />
                                <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c6.5 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68" />
                                <path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3.5 7 10 7a9.74 9.74 0 0 0 5.39-1.61" />
                                <line x1="2" x2="22" y1="2" y2="22" />
                              </svg>
                            )}
                          </span>
                        </div>
                        <div
                          className="w-7 h-7 rounded-lg flex items-center justify-center text-[#64748b] dark:text-[#94a3b8] hover:text-[#111827] dark:hover:text-[#f8fafc] hover:bg-[#f1f5f9] dark:hover:bg-[#262c33] cursor-pointer transition-colors"
                          onClick={() => {
                            setCurrentAccountList(currentAccountList.map((v) => ({ ...v, isRefresh: v.id === item.id })))
                            fetchUserInfo(false).then((res) => {
                              setTimeout(() => {
                                // @ts-ignore
                                setCurrentAccountList(getCurrentAccountList(res?.accountList || []))
                              }, 2000)
                            })
                          }}
                        >
                          <svg
                            width="16"
                            height="16"
                            viewBox="0 0 24 24"
                            fill="none"
                            stroke="currentColor"
                            strokeWidth="1.8"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                            className={classNames({
                              rotate: item.isRefresh
                            })}
                          >
                            <path d="M21 12a9 9 0 0 0-9-9 9.75 9.75 0 0 0-6.74 2.74L3 8" />
                            <path d="M3 3v5h5" />
                            <path d="M3 12a9 9 0 0 0 9 9 9.75 9.75 0 0 0 6.74-2.74L21 16" />
                            <path d="M16 16h5v5" />
                          </svg>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                <div className="flex items-baseline">
                  <span className="text-[30px] !font-dingpro-medium text-primary">
                    {!item.isEyeOpen ? (!Number(item.money) ? '0.00' : formatNum(item.money, { precision: item.currencyDecimal })) : '∗∗∗∗'}
                  </span>
                  <span className="pl-[6px] text-sm text-secondary">USD</span>
                </div>
              </div>
              <div className="flex items-center gap-x-3">
                <Tooltip
                  overlayClassName="tooltipBoxDeposit"
                  zIndex={100}
                  open={Number(item.money) <= 0 && countDownSeconds > 0}
                  placement={isPc ? 'left' : 'bottomRight'}
                  title={
                    <div className="contentBox">
                      <FormattedMessage id="mt.cunruzijinkaishijiaoyi" />
                      <img src="/img/tips_icon.png" />
                    </div>
                  }
                >
                  {isSimulate ? (
                    <RechargeSimulateModal
                      trigger={
                        <Button
                          className="!rounded-xl !border-[#e2e8f0]"
                          style={{ height: 44, width: 108 }}
                          icon={<MenuIcon name="deposit" size={18} />}
                        >
                          <span className="font-pf-bold">
                            <FormattedMessage id="mt.rujin" />
                          </span>
                        </Button>
                      }
                      info={item}
                    />
                  ) : (
                    <>
                      {/* @TODO 真实账户暂时不支持入金 */}
                      <Button
                        className="!rounded-xl !border-[#e2e8f0] dark:!border-[#2b333d]"
                        onClick={() => {
                          push(`/deposit?tradeAccountId=${item.id}`)
                        }}
                        style={{ height: 44, width: 108 }}
                        icon={<MenuIcon name="deposit" size={18} />}
                      >
                        <FormattedMessage id="mt.rujin" />
                      </Button>
                    </>
                  )}
                </Tooltip>
                {/* @TODO 真实账户暂时不支持出金 */}
                {!isSimulate && (
                  <Button
                    className="!rounded-xl !border-[#e2e8f0] dark:!border-[#2b333d]"
                    onClick={() => {
                      push(`/withdrawal?tradeAccountId=${item.id}`)
                    }}
                    style={{ height: 44, width: 108 }}
                    icon={<MenuIcon name="withdrawal" size={18} />}
                  >
                    <FormattedMessage id="mt.chujin" />
                  </Button>
                )}
                <Button
                  type="primary"
                  className="!rounded-xl"
                  style={{ height: 44, width: 108 }}
                  onClick={() => {
                    trade.setCurrentAccountInfo(item)
                    trade.jumpTrade()
                  }}
                  disabled={trade.disabledConect(item)}
                >
                  <span className="font-pf-bold">
                    <FormattedMessage id="common.jiaoyi" />
                  </span>
                </Button>
                {!ENV.HIDE_ACCOUNT_RENAME && !ENV.HIDE_ACCOUNT_TRANSFER && (
                  <Dropdown
                    menu={{
                      onClick: (event: MenuInfo) => {
                        const { key } = event
                        console.log('key', key)
                        if (key === 'transfer') {
                          if (!isKycAuth && !notKycAuth) {
                            transferModalRef.current.show()
                            return
                          }
                          push(`/account/transfer?from=${item.id}`)
                        } else if (key === 'rename') {
                          setModalInfo(item)
                          modalRef.current.setOpen(true)
                        }
                      },
                      items: [
                        // @ts-ignore
                        !isSimulate &&
                          !ENV.HIDE_ACCOUNT_TRANSFER && {
                            key: 'transfer',
                            label: (
                              <span className="text-sm text-secondary hover:text-primary">
                                <FormattedMessage id="common.zhuanzhang" />
                              </span>
                            )
                          },
                        // @ts-ignore
                        !ENV.HIDE_ACCOUNT_RENAME && {
                          key: 'rename',
                          label: (
                            <span className="text-sm text-secondary hover:text-primary">
                              <FormattedMessage id="mt.zhanghuchongmingming" />
                            </span>
                          )
                        }
                        // {
                        //   key: 'editPwd',
                        //   label: (
                        //     <span className="text-sm text-secondary hover:text-primary">
                        //       <FormattedMessage id="mt.genggaijiaoyimima" />
                        //     </span>
                        //   )
                        // }
                      ]
                    }}
                  >
                    <div className="hover:bg-gray-50 flex items-center justify-center p-3 rounded-full w-[46px] h-[46px] cursor-pointer">
                      <img src="/img/dian.png" width={4} height={22} />
                    </div>
                  </Dropdown>
                )}
              </div>
            </div>
          )
        })}
        {currentAccountList.length === 0 && <Empty />}
      </div>
      <RenameAccountModal ref={modalRef} info={modalInfo} />
      <Modal
        title={<FormattedMessage id="common.wenxintishi" />}
        width={380}
        okText={<FormattedMessage id="mt.qurenzheng" />}
        onFinish={() => {
          push('/setting')
        }}
        ref={transferModalRef}
      >
        <div className="text-base text-primary">
          <FormattedMessage id="mt.qingxianwanshankycrenzheng" />
        </div>
      </Modal>
    </PageContainer>
  )
}

export default observer(Account)
