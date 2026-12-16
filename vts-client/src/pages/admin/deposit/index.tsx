import PaymentCategories from '@/components/Admin/Payment/PaymentCategories'
import { FormattedMessage, getIntl, useIntl, useModel, useSearchParams } from '@umijs/max'

import PageContainer from '@/components/Admin/PageContainer'
import Button from '@/components/Base/Button'
import { stores } from '@/context/mobxProvider'

import useKycAuth from '@/hooks/useKycAuth'
import { observer } from 'mobx-react'
import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import BaseKycApproveInfoModal from '../setting/kycV2/BaseKycApproveInfoModal'
import BindContactModal from '../setting/kycV2/BindContactModal'
import DepositMethod from './comp'

const Methods = observer(({ kycStatus }: { kycStatus?: boolean }) => {
  const intl = useIntl()
  const { notKycAuth, isKycAuth } = useKycAuth()
  const methods = stores.wallet.depositMethods

  const depositMethodInitialized = stores.wallet.depositMethodInitialized
  const [prevIntl, setPrevIntl] = useState(intl.locale) // 防止重复请求

  useLayoutEffect(() => {
    const now = Date.now().valueOf()
    if (prevIntl !== intl.locale || now - depositMethodInitialized > 1000 * 30) {
      const language = intl.locale.replace('-', '').replace('_', '').toUpperCase() as Wallet.Language
      stores.wallet.getDepositMethods({ language })

      setPrevIntl(intl.locale)
      return
    }
  }, [depositMethodInitialized, intl.locale])

  const [searchParams] = useSearchParams()
  const tradeAccountId = searchParams.get('tradeAccountId') as string

  return <PaymentCategories methods={methods} direction="deposit" unlocked={notKycAuth || !!kycStatus} accountId={tradeAccountId} />
})

function Deposit() {
  const intl = useIntl()

  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const kycAuthInfo = currentUser?.kycAuth?.[0]
  const kycStatus = kycAuthInfo?.status as API.ApproveStatus // kyc状态
  const isBaseAuth = currentUser?.isBaseAuth || false
  const phone = currentUser?.userInfo?.phone || ''
  const { fetchUserInfo } = useModel('user')
  const baseModal = useRef<any>()
  const bindModal = useRef<any>()
  const advanceModal = useRef<any>()
  const kycWaitModal = useRef<any>()
  const { notKycAuth, isKycAuth } = useKycAuth()

  useEffect(() => {
    // 刷新用户信息
    fetchUserInfo(false)
  }, [])

  return (
    <PageContainer pageBgColorMode="white" fluidWidth>
      <div className="text-primary font-bold text-[24px] mb-6">
        <FormattedMessage id="mt.rujin" />
      </div>
      <div className="vts-funding-page flex flex-col gap-7">
        {!isBaseAuth && !notKycAuth && (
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
                {intl.formatMessage({ id: 'mt.wanshanzhanghuziliao' }, { value: getIntl().formatMessage({ id: 'mt.shoucirujin' }) })}
              </div>
            </div>

            <Button
              type="primary"
              className="!rounded-lg !px-5 !font-medium !shadow-none"
              onClick={() => {
                if (!phone) {
                  bindModal.current?.show()
                  return
                }

                baseModal.current?.show()
              }}
            >
              {intl.formatMessage({ id: 'mt.wanshangerenziliao' })}
            </Button>
          </div>
        )}

        <div>
          <div className="flex flex-wrap items-center gap-2.5 mb-4">
            <span className="text-[15px] font-semibold text-[#111827] dark:text-[#f3f4f6]">
              {intl.formatMessage({ id: 'mt.rujinfangshi' })}
            </span>
            {!isBaseAuth && !notKycAuth && (
              <span className="inline-flex items-center px-2.5 py-0.5 rounded-full bg-[#fef3c7] text-[#92400e] text-xs font-medium">
                {intl.formatMessage({ id: 'mt.renzhenghoukaiqi' })}
              </span>
            )}
          </div>
          <Methods kycStatus={isBaseAuth} />
        </div>
      </div>

      {/* 基础认证弹窗 */}
      <BaseKycApproveInfoModal
        ref={baseModal}
        onSuccess={() => {
          advanceModal.current?.show()
        }}
      />

      <BindContactModal ref={bindModal} />

      {/* 高级认证弹窗 */}
      {/* <AdvanceKycApproveInfoModal
        ref={advanceModal}
        onSuccess={() => {
          kycWaitModal.current?.show()
        }}
      />
      <KycWaitModal ref={kycWaitModal} /> */}
    </PageContainer>
  )
}

export default observer(Deposit)
