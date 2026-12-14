import { countryName } from '@/utils/countryName'
import { getEnv } from '@/env'
import { push } from '@/utils/navigator'
import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { useRef } from 'react'
import KycApproveInfoModal from './comp/KycApproveInfoModal'
import ModifyPasswordModal from './comp/ModifyPasswordModal'
import AdvanceKycApproveInfoModal from './kycV2/AdvanceKycApproveInfoModal'
import BaseKycApproveInfoModal from './kycV2/BaseKycApproveInfoModal'
import BindContactModal from './kycV2/BindContactModal'
import KycRejectModal from './kycV2/KycRejectModal'
import KycStatus from './kycV2/KycStatus'
import KycWaitModal from './kycV2/KycWaitModal'

export default function Security() {
  const ENV = getEnv()
  const intl = useIntl()
  const kycSuccModalRef = useRef<any>()
  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const userInfo = currentUser?.userInfo
  const kycAuthInfo = currentUser?.kycAuth?.[0]
  const kycStatus = kycAuthInfo?.status as API.ApproveStatus
  const phone = userInfo?.phone
  const email = userInfo?.email
  const firstName = kycAuthInfo?.firstName
  const lastName = kycAuthInfo?.lastName
  const isKycAuth = currentUser?.isKycAuth
  const isFinished = isKycAuth && email && phone // 验证是否完成
  let finishedStep = 0 // 已完成步数

  const _phoneAreaCode = userInfo?.phoneAreaCode ? userInfo?.phoneAreaCode : ''
  const phoneAreaCode = _phoneAreaCode.replace('+', '')

  if (isFinished) {
    finishedStep = 2
  } else if (email && phone) {
    finishedStep = 1
  }

  // @ts-ignore
  const kycStatusName = {
    TODO: <FormattedMessage id="mt.daishenhe" />,
    CANCEL: <FormattedMessage id="mt.quxiao" />,
    DISALLOW: <FormattedMessage id="mt.shenheshibai" />
    // SUCCESS: <FormattedMessage id="mt.yirenzheng" />
  }[kycStatus]
  // 跳转kyc认证
  const handleJumpKycAuth = () => {
    if (!kycStatus || kycStatus === 'DISALLOW') {
      push('/setting/kyc')
      return
    }
    if (kycStatus === 'TODO') {
      // message.info(intl.formatMessage({ id: 'mt.shenfenrenzhengshenhezhong' }))
      push('/setting/kyc')
    } else if (kycStatus === 'SUCCESS') {
      // 认证成功弹窗
      handleKycSuccModal()
    }
  }

  // 实名认证成功弹窗
  const handleKycSuccModal = () => {
    kycSuccModalRef?.current?.show()
  }

  const informations = [
    {
      title: <FormattedMessage id="common.guojia" />,
      value: countryName(currentUser?.countryInfo, intl.locale)
    },
    {
      title: <FormattedMessage id="common.shoujihao" />,
      value: phone ? (
        <span className="font-mono">{'+' + phoneAreaCode + ' ' + phone}</span>
      ) : (
        <button
          type="button"
          className="inline-flex items-center px-3.5 py-1.5 rounded-lg border border-[#e2e8f0] bg-[#f8fafc] hover:bg-[#14171a] hover:text-[#baf640] hover:border-[#14171a] text-xs font-semibold text-[#111827] transition-all cursor-pointer"
        >
          <FormattedMessage id="common.bangding" />
        </button>
      ),
      onClick: () => {
        if (phone) {
          return
        }

        bindModal.current?.show()
      }
    },
    {
      title: <FormattedMessage id="common.dianziyouxiang" />,
      value: email || (
        <button
          type="button"
          className="inline-flex items-center px-3.5 py-1.5 rounded-lg border border-[#e2e8f0] bg-[#f8fafc] hover:bg-[#14171a] hover:text-[#baf640] hover:border-[#14171a] text-xs font-semibold text-[#111827] transition-all cursor-pointer"
        >
          <FormattedMessage id="common.bangding" />
        </button>
      ),
      onClick: () => {
        if (email) {
          return
        }

        bindModal.current?.show()
      }
    }
  ]

  const baseModal = useRef<any>()
  const advanceModal = useRef<any>()
  const bindModal = useRef<any>()
  const kycRejectModal = useRef<any>()
  const kycWaitModal = useRef<any>()
  const handleKycStatusClick = (status: number) => {
    if (!phone) {
      bindModal.current?.show()
      return
    }

    if (!email) {
      bindModal.current?.show()
      return
    }

    // TODO
    if (status === 0) {
      baseModal.current?.show()
    } else if (status === 4) {
      kycSuccModalRef.current?.show()
    } else if (status === 1) {
      advanceModal.current?.show()
    } else if (status === 3) {
      kycRejectModal.current?.show()
    } else if (status === 2) {
      kycWaitModal.current?.show()
    }
  }

  return (
    <div className="max-w-[960px] flex flex-col gap-7 pb-8">
      <div className="rounded-2xl border border-[#e2e8f0] dark:border-[#2b333d] bg-[#f8fafc] dark:bg-[#1b2026] px-6 py-5 shadow-[0_1px_2px_rgba(15,23,42,0.03)] flex items-center gap-4">
        <div className="w-12 h-12 rounded-xl bg-[#14171a] dark:bg-[#baf640] text-[#baf640] dark:text-[#111618] flex items-center justify-center shrink-0">
          <svg
            width="22"
            height="22"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="1.9"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <circle cx="12" cy="8" r="4" />
            <path d="M4.5 20a7.5 7.5 0 0 1 15 0" />
          </svg>
        </div>
        <div className="flex flex-col gap-1 min-w-0">
          <span className="font-bold text-xl text-[#111827] dark:text-[#f8fafc] tabular-nums leading-6">{userInfo?.account}</span>
          <span className="text-[#64748b] dark:text-[#94a3b8] text-xs tabular-nums">
            <FormattedMessage id="mt.zhuceshijian" />
            :&nbsp;{userInfo?.createTime}
          </span>
        </div>
      </div>

      <div>
        <div className="text-[15px] font-semibold text-[#111827] dark:text-[#f3f4f6] mb-3.5">
          <FormattedMessage id="mt.kyczhuangtai" />
        </div>
        <KycStatus onClick={handleKycStatusClick} />
      </div>

      <div>
        <div className="mb-3.5">
          <div className="text-[15px] font-semibold text-[#111827] dark:text-[#f3f4f6]">
            <FormattedMessage id="mt.xinxi" />
          </div>
          <div className="text-[#64748b] dark:text-[#94a3b8] text-xs mt-1">
            <FormattedMessage id="mt.shezhixinxifubiaoti" />
          </div>
        </div>
        <div className="rounded-2xl border border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] divide-y divide-[#f1f5f9] dark:divide-[#262c33] overflow-hidden shadow-[0_1px_2px_rgba(15,23,42,0.03)]">
          {informations.map((item, index) => (
            <div
              key={index}
              className="px-6 py-4 flex items-center justify-between gap-4 transition-colors hover:bg-[#f8fafc] dark:hover:bg-[#222830]"
            >
              <span className="text-sm font-medium text-[#64748b] dark:text-[#94a3b8]">{item.title}</span>
              <span className="text-sm font-semibold text-[#111827] dark:text-[#f3f4f6]" onClick={item?.onClick}>
                {item.value || '—'}
              </span>
            </div>
          ))}
        </div>
      </div>

      <div>
        <div className="mb-3.5">
          <div className="text-[15px] font-semibold text-[#111827] dark:text-[#f3f4f6]">
            <FormattedMessage id="mt.anquan" />
          </div>
          <div className="text-[#64748b] dark:text-[#94a3b8] text-xs mt-1">
            <FormattedMessage id="mt.anquanfubiaoti" />
          </div>
        </div>
        <div className="rounded-2xl border border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] overflow-hidden shadow-[0_1px_2px_rgba(15,23,42,0.03)]">
          <div className="px-6 py-4 flex items-center justify-between gap-4 transition-colors hover:bg-[#f8fafc] dark:hover:bg-[#222830]">
            <span className="text-sm font-medium text-[#64748b] dark:text-[#94a3b8]">
              <FormattedMessage id="mt.zhanghaomima" />
            </span>

            <ModifyPasswordModal
              trigger={
                <button
                  type="button"
                  className="inline-flex items-center px-3.5 py-1.5 rounded-lg border border-[#e2e8f0] dark:border-[#2f3844] bg-[#f8fafc] dark:bg-[#232a32] hover:bg-[#14171a] dark:hover:bg-[#baf640] hover:text-[#baf640] dark:hover:text-[#111618] hover:border-[#14171a] dark:hover:border-[#baf640] text-xs font-semibold text-[#111827] dark:text-[#f3f4f6] transition-all cursor-pointer"
                >
                  <FormattedMessage id="mt.xiugaimima" />
                </button>
              }
            />
          </div>
        </div>
      </div>
      {/* 实名认证成功弹窗 */}
      <KycApproveInfoModal ref={kycSuccModalRef} />
      <BaseKycApproveInfoModal
        ref={baseModal}
        onSuccess={() => {
          advanceModal.current?.show()
        }}
      />
      <AdvanceKycApproveInfoModal
        ref={advanceModal}
        onSuccess={() => {
          kycWaitModal.current?.show()
        }}
      />
      <BindContactModal ref={bindModal} />
      <KycWaitModal ref={kycWaitModal} />
      <KycRejectModal
        ref={kycRejectModal}
        onSuccess={() => {
          advanceModal.current?.show()
        }}
      />
    </div>
  )
}
