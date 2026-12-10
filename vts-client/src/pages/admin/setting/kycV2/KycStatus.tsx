import { getKycStatus } from '@/hooks/useKycAuth'
import { cn } from '@/utils/cn'
import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { observer } from 'mobx-react'
import { useMemo } from 'react'

const KycStatus = ({ onClick }: { onClick: (status: number) => void }) => {
  const intl = useIntl()

  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const kycAuthInfo = currentUser?.kycAuth?.[0]
  const kycStatus = kycAuthInfo?.status as API.ApproveStatus
  const isBaseAuth = currentUser?.isBaseAuth || false
  const isKycAuth = currentUser?.isKycAuth || false
  const phone = currentUser?.userInfo?.phone || ''

  const status = useMemo(() => {
    return getKycStatus(kycStatus, isBaseAuth, isKycAuth)
  }, [kycStatus, isBaseAuth, isKycAuth])

  const statusLabels = [
    {
      label: <FormattedMessage id="mt.weiwanchengchujirenzheng" />,
      desc: <FormattedMessage id="mt.qingwanchengchujirenzheng" />,
      operation: <FormattedMessage id="mt.quchujirenzheng" />,
      color: 'text-red'
    },
    {
      label: <FormattedMessage id="mt.yiwanchengchujirenzheng" />,
      desc: <FormattedMessage id="mt.weifangbianchujin" />,
      operation: <FormattedMessage id="mt.qugaojirenzheng" />,
      color: 'text-green'
    },
    {
      label: <FormattedMessage id="mt.shenhezhong" />,
      desc: <FormattedMessage id="mt.qingnaixindenghoushenhe" />,
      operation: <FormattedMessage id="mt.chakanjindu" />,
      color: 'text-[#f8b400]'
    },
    {
      label: <FormattedMessage id="mt.gaojirenzhengbeijujue" />,
      desc: <FormattedMessage id="mt.qingzixianzhaoshuomingchongshi" />,
      operation: <FormattedMessage id="mt.zaishiyici" />,
      color: 'text-red'
    },
    {
      label: <FormattedMessage id="mt.yiwanchenggaojirenzheng" />,
      desc: <FormattedMessage id="mt.ninyiwanchengsuoyourenzheng" />,
      operation: <FormattedMessage id="mt.chakanxinxi" />,
      color: 'text-green'
    }
  ]

  return (
    <div className="rounded-2xl border border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] px-6 py-5 shadow-[0_1px_2px_rgba(15,23,42,0.03)] flex flex-wrap items-center justify-between gap-4">
      <div className="flex items-center gap-5">
        <img src={`/img/kyc-status-${status}.png`} width={60} height={60} className="w-[60px] h-[60px] shrink-0" />
        <div className="flex flex-col items-start justify-start gap-1">
          <span className="text-xs font-medium text-[#64748b] dark:text-[#94a3b8]">
            <FormattedMessage id="mt.yanzhengzhuangtai" />
          </span>
          <span className={cn('text-[17px] font-semibold leading-6', statusLabels[status].color)}>{statusLabels[status].label}</span>
          <span className="text-xs text-[#64748b] dark:text-[#94a3b8]">{statusLabels[status].desc}</span>
        </div>
      </div>
      <button
        type="button"
        onClick={() => onClick(status)}
        className="inline-flex items-center gap-2 px-4 py-2 rounded-xl border border-[#e2e8f0] dark:border-[#2f3844] bg-[#f8fafc] dark:bg-[#232a32] hover:bg-[#14171a] dark:hover:bg-[#baf640] hover:text-[#baf640] dark:hover:text-[#111618] hover:border-[#14171a] dark:hover:border-[#baf640] text-sm font-semibold text-[#111827] dark:text-[#f3f4f6] transition-all cursor-pointer"
      >
        <span>{statusLabels[status].operation}</span>
        <svg
          width="15"
          height="15"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="m9 6 6 6-6 6" />
        </svg>
      </button>
    </div>
  )
}

export default observer(KycStatus)
