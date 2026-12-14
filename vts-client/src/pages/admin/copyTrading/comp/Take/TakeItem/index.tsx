import { FormattedMessage, getIntl } from '@umijs/max'
import classNames from 'classnames'

import Button from '@/components/Base/Button'
import Iconfont from '@/components/Base/Iconfont'
import StoredImage from '@/components/Base/StoredImage'
import { useTheme } from '@/context/themeProvider'
import { IOrderTakerProps } from '@/models/takers'
import { formatNum, getColorClass } from '@/utils'
import { message } from '@/utils/message'
import { push } from '@/utils/navigator'

import { AccountTag } from '../../AccountTag'

type IProps = IOrderTakerProps & {
  onClick?: (id: string) => void
  onTake?: (id: string) => void
}
export const TakeItem = ({ item, state, onClick, onTake }: IProps) => {
  const { leadId, tradeAccountId, imageUrl, projectName, groupName, groupCode } = item
  const { theme } = useTheme()
  const isDisabled = item.enabledFlag === 1
  const isPending = !isDisabled && item.openFlag === 0
  const actionDisabled = isDisabled || isPending

  return (
    <div
      onClick={() => {
        if (isDisabled) {
          message.info(getIntl().formatMessage({ id: 'mt.yibeijinyong' }))
          return
        }
        if (isPending) {
          message.info(getIntl().formatMessage({ id: 'copy.pending' }))
          return
        }
        push(`/copy-trading/take-detail/${leadId}`)
      }}
      className="border rounded-2xl border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] shadow-[0_1px_2px_rgba(15,23,42,0.03)] flex flex-col flex-1 w-full hover:border-[#cbd5e1] dark:hover:border-[#3c4654] hover:shadow-[0_10px_24px_-14px_rgba(15,23,42,0.14)] transition-all cursor-pointer overflow-hidden"
    >
      {/* header */}
      <div className="flex gap-3 py-3 px-4 items-center flex-wrap">
        <div className="w-7 h-7 rounded-full overflow-hidden border border-[#e2e8f0] dark:border-[#2b333d] shrink-0 flex items-center justify-center bg-[#f8fafc] dark:bg-[#161a1e]">
          {imageUrl ? (
            <StoredImage src={imageUrl} width={28} height={28} preview={false} className="w-full h-full object-cover" />
          ) : (
            <img src="/img/logo-only.png" width={28} height={28} className="w-full h-full object-cover" />
          )}
        </div>
        <span className="text-base font-bold text-[#111827] dark:text-[#f8fafc]">{projectName}</span>
        <span className="text-xs text-[#64748b] dark:text-[#94a3b8] tabular-nums">#{tradeAccountId}</span>
        <AccountTag size="auto" color={groupName} code={groupCode} />

        {isPending && (
          <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-medium bg-amber-500/15 text-amber-600 dark:text-amber-400 border border-amber-500/25">
            <span className="w-1.5 h-1.5 rounded-full bg-amber-500" />
            <FormattedMessage id="mt.shenhezhong" />
          </span>
        )}

        {isDisabled && (
          <AccountTag size="auto" color="darkGray">
            {getIntl().formatMessage({ id: 'mt.yibeijinyong' })}
          </AccountTag>
        )}
      </div>
      {/* footer */}
      <div className="border-t border-[#f1f5f9] dark:border-[#262c33] p-4 flex items-center justify-between md:gap-4 gap-2 flex-wrap">
        <div className="grid xl:grid-cols-7 md:grid-cols-4 sm:grid-cols-3 grid-cols-2 xl:gap-12 md:gap-10 gap-8">
          {/* 累計分潤 */}
          <div className="flex flex-col items-start gap-0.5">
            <span className={classNames('text-base !font-dingpro-regular', getColorClass(item.shareProfitTotal))}>
              {Number(item.shareProfitTotal) > 0 ? `+${item.shareProfitTotal}` : item.shareProfitTotal || 0}
            </span>
            <span className="text-xs font-normal text-[#64748b] dark:text-[#94a3b8]">
              <FormattedMessage id="mt.leijifenrun" />
              (USDT)
            </span>
          </div>
          {/* 今日分潤 */}
          <div className="flex flex-col items-start gap-0.5">
            <span className={classNames('text-base !font-dingpro-regular', getColorClass(item.shareProfitToday))}>
              {Number(item.shareProfitToday) > 0 ? `+${item.shareProfitToday}` : item.shareProfitToday || 0}
            </span>
            <span className="text-xs font-normal text-[#64748b] dark:text-[#94a3b8]">
              <FormattedMessage id="mt.jinrifenrun" />
              (USDT)
            </span>
          </div>
          {/* 當前跟隨人數 */}
          <div className="flex flex-col items-start gap-0.5">
            <span className="text-base !font-dingpro-regular text-[#111827] dark:text-[#f8fafc]">
              {formatNum(item.followerNumber, {
                precision: 0
              })}
            </span>
            <span className="text-xs font-normal text-[#64748b] dark:text-[#94a3b8]">
              <FormattedMessage id="mt.dangqiangensuirenshu" />
            </span>
          </div>
          {/* 入住天數 */}
          <div className="flex flex-col items-start gap-0.5">
            <span className="text-base !font-dingpro-regular text-[#111827] dark:text-[#f8fafc]">
              {formatNum(item.createDayTotal, {
                precision: 0
              })}
            </span>
            <span className="text-xs font-normal text-[#64748b] dark:text-[#94a3b8]">
              <FormattedMessage id="mt.ruzhutianshu" />
            </span>
          </div>
          {/* 帶單保證金餘額 */}
          <div className="flex flex-col items-start gap-0.5">
            <span className="text-base !font-dingpro-regular text-[#111827] dark:text-[#f8fafc]">
              {formatNum(item.remainingGuaranteedAmount, {
                precision: 2
              })}
            </span>
            <span className="text-xs font-normal text-[#64748b] dark:text-[#94a3b8]">
              <FormattedMessage id="mt.daidanbaozhengjinyue" />
            </span>
          </div>
          {/* 管理資產規模 */}
          <div className="flex flex-col items-start gap-0.5">
            <span className="text-base !font-dingpro-regular text-[#111827] dark:text-[#f8fafc]">{formatNum(item.assetScaleTotal)}</span>
            <span className="text-xs font-normal text-[#64748b] dark:text-[#94a3b8]">
              <FormattedMessage id="mt.guanlizichanguimo" />
            </span>
          </div>
          {/* 分潤比例 */}
          <div className="flex flex-col items-start gap-0.5">
            <span className="text-base !font-dingpro-regular text-[#111827] dark:text-[#f8fafc]">
              {Number(item.profitSharingRatio) >= 0 ? `${formatNum(item.profitSharingRatio)}%` : '--'}
            </span>
            <span className="text-xs font-normal text-[#64748b] dark:text-[#94a3b8]">
              <FormattedMessage id="mt.fenrunbili" />
            </span>
          </div>
        </div>

        <div className="flex items-center justify-end gap-3.5 md:flex-row flex-col">
          <Button
            height={44}
            type="primary"
            disabled={actionDisabled}
            style={{
              width: 124,
              borderRadius: 10
            }}
            onClick={(e) => {
              e.stopPropagation()
              onTake?.(tradeAccountId)
            }}
          >
            <div className="flex items-center text-sm font-semibold gap-1">
              <Iconfont name="daidan" width={18} color="white" height={18} />
              <FormattedMessage id="mt.daidan" />
            </div>
          </Button>
          <Button
            height={44}
            type="default"
            disabled={actionDisabled}
            style={{
              width: 124,
              borderRadius: 10
            }}
            onClick={(e) => {
              e.stopPropagation()
              onClick?.(leadId)
            }}
          >
            <div className="flex items-center text-sm font-semibold gap-1 align-middle">
              <Iconfont name="shezhi" width={18} color={actionDisabled ? 'gray' : theme.isDark ? '#f8fafc' : '#111827'} height={18} />
              <FormattedMessage id="mt.shezhi" />
            </div>
          </Button>
        </div>
      </div>
    </div>
  )
}
