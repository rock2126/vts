import PaymentCategories from '@/components/Admin/Payment/PaymentCategories'
import { FormattedMessage, getIntl, useIntl, useModel, useSearchParams } from '@umijs/max'

import PageContainer from '@/components/Admin/PageContainer'
import Button from '@/components/Base/Button'
import { stores } from '@/context/mobxProvider'

import useKycAuth from '@/hooks/useKycAuth'
import { observer } from 'mobx-react'
import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import KycApproveInfoModal from '../setting/comp/KycApproveInfoModal'
import AdvanceKycApproveInfoModal from '../setting/kycV2/AdvanceKycApproveInfoModal'
import BaseKycApproveInfoModal from '../setting/kycV2/BaseKycApproveInfoModal'
import BindContactModal from '../setting/kycV2/BindContactModal'
import KycRejectModal from '../setting/kycV2/KycRejectModal'
import KycWaitModal from '../setting/kycV2/KycWaitModal'
import WithdrawalMethod from './comp'

const Methods = observer(({ kycStatus }: { kycStatus: boolean }) => {
  const intl = useIntl()

  const methods = stores.wallet.withdrawalMethods

  const withdrawalMethodInitialized = stores.wallet.withdrawalMethodInitialized
  const [prevIntl, setPrevIntl] = useState(intl.locale) // 防止重复请求

  const { notKycAuth } = useKycAuth()

  useLayoutEffect(() => {
    const now = Date.now().valueOf()
    if (prevIntl !== intl.locale || now - withdrawalMethodInitialized > 1000 * 30) {
      const language = intl.locale.replace('-', '').replace('_', '').toUpperCase() as Wallet.Language
      stores.wallet.getWithdrawalMethods({ language })

      setPrevIntl(intl.locale)
      return
    }
  }, [withdrawalMethodInitialized, intl.locale])

  const [searchParams] = useSearchParams()
  const tradeAccountId = searchParams.get('tradeAccountId') as string

  return <PaymentCategories methods={methods} direction="withdrawal" unlocked={notKycAuth || !!kycStatus} accountId={tradeAccountId} />
})

function Withdrawal() {
  const intl = useIntl()

  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const kycAuthInfo = currentUser?.kycAuth?.[0]
  const kycStatus = kycAuthInfo?.status as API.ApproveStatus // kyc状态
  const isKycAuth = currentUser?.isKycAuth
  const isBaseAuth = currentUser?.isBaseAuth
  const { fetchUserInfo } = useModel('user')
  const baseModal = useRef<any>()
  const advanceModal = useRef<any>()
  const kycRejectModal = useRef<any>()
  const kycWaitModal = useRef<any>()
  const kycSuccModalRef = useRef<any>()
  const { notKycAuth } = useKycAuth()
  const { status, operation, phone } = useKycAuth()
  const bindModal = useRef<any>()

  useEffect(() => {
    // 刷新用户信息
    fetchUserInfo(false)
  }, [])

  const handleKycStatusClick = (status: number) => {
    if (!phone) {
      bindModal.current?.show()
      return
    }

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
    <PageContainer pageBgColorMode="white" fluidWidth>
      <div className="text-primary font-bold text-[24px] mb-6">
        <FormattedMessage id="mt.chujin" />
      </div>
      <div className="vts-funding-page flex flex-col gap-7">
        {!isKycAuth && !notKycAuth && (
          <div className="vts-funding-banner max-w-[960px] rounded-2xl border border-[#e2e8f0] dark:border-[#2b333d] bg-[#f8fafc] dark:bg-[#1b2026] px-6 py-4 flex flex-wrap items-center justify-between gap-4 shadow-[0_1px_2px_rgba(15,23,42,0.03)]">
            <div className="flex flex-row items-center gap-4">
              <div className="w-11 h-11 rounded-xl bg-[#ecfccb] text-[#3f6212] border border-[#d9f99d] dark:bg-[#222830] dark:text-[#baf640] dark:border-[#303842] flex items-center justify-center shrink-0">
                <svg
                  width="20"
                  height="20"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="1.9"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                >
                  <path d="M12 3 5 6v6c0 4.5 3 7.8 7 9 4-1.2 7-4.5 7-9V6l-7-3Z" />
                  <path d="m9.5 12 1.8 1.8 3.7-3.8" />
                </svg>
              </div>
              <div className="text-[15px] font-semibold text-[#111827] dark:text-[#f3f4f6]">
                {intl.formatMessage({ id: 'mt.wanshanzhanghuziliao' }, { value: getIntl().formatMessage({ id: 'mt.shoucichujin' }) })}
              </div>
            </div>

            <Button
              type="primary"
              className="!rounded-lg !px-5 !font-medium !shadow-none"
              onClick={() => {
                // push('/setting')
                handleKycStatusClick(status)
              }}
            >
              {operation}
            </Button>
          </div>
        )}

        <div>
          <div className="flex flex-wrap items-center gap-2.5 mb-4">
            <span className="text-[15px] font-semibold text-[#111827] dark:text-[#f3f4f6]">
              {intl.formatMessage({ id: 'mt.chujinfangshi' })}
            </span>
            {!isKycAuth && !notKycAuth && (
              <span className="inline-flex items-center px-2.5 py-0.5 rounded-full bg-[#fef3c7] text-[#92400e] text-xs font-medium">
                {intl.formatMessage({ id: 'mt.renzhenghoukaiqi' })}
              </span>
            )}
          </div>

          <Methods kycStatus={isKycAuth || false} />
        </div>
      </div>
      {/* 基础认证弹窗 */}
      <BaseKycApproveInfoModal
        ref={baseModal}
        onSuccess={() => {
          advanceModal.current?.show()
        }}
      />
      {/* 高级认证弹窗 */}
      <AdvanceKycApproveInfoModal
        ref={advanceModal}
        onSuccess={() => {
          kycWaitModal.current?.show()
        }}
      />
      <KycWaitModal ref={kycWaitModal} />
      <KycApproveInfoModal ref={kycSuccModalRef} />
      <KycRejectModal
        ref={kycRejectModal}
        onSuccess={() => {
          advanceModal.current?.show()
        }}
      />

      <BindContactModal ref={bindModal} />
    </PageContainer>
  )
}

export default observer(Withdrawal)
