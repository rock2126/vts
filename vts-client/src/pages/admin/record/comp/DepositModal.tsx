import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { paymentChannelLabel } from '@/utils/paymentFlow'
import { forwardRef, useImperativeHandle, useRef } from 'react'

import Modal from '@/components/Admin/Modal'
import Iconfont from '@/components/Base/Iconfont'
import { formatNum } from '@/utils'
import { cn } from '@/utils/cn'

import { getEnv } from '@/env'
import { getAccountSynopsisByLng } from '@/utils/business'
import { statusMapDeposit } from '..'

type IProps = {
  trigger?: JSX.Element
  item?: Wallet.depositOrderListItem
}

function DepositModal({ item }: IProps, ref: any) {
  const intl = useIntl()
  const modalRef = useRef<any>()

  const { initialState } = useModel('@@initialState')
  const accountList = initialState?.currentUser?.accountList || []

  useImperativeHandle(ref, () => {
    return modalRef.current
  })

  const synopsis = getAccountSynopsisByLng(accountList.find((v) => v.id === item?.tradeAccountId)?.synopsis)

  return (
    <Modal
      width={430}
      maskClosable
      title={
        <div className="flex items-center">
          <img src="/img/default-avatar.png" width={40} height={40} />
          <div className="pl-3">
            <div className="text-lg text-primary font-semibold flex flex-row items-center gap-3">
              {item?.type}
              {/* @ts-ignore */}
              <div className="text-sm flex items-center" style={{ color: statusMapDeposit[item?.status]?.color }}>
                <span
                  className={cn('w-[6px] h-[6px] rounded-full mr-1 mt-[1px]', item?.status === 'WAIT' && 'animate-pulse')}
                  // @ts-ignore
                  style={{ backgroundColor: statusMapDeposit[item?.status]?.color }}
                >
                  {/*  */}
                </span>
                {/* @ts-ignore */}
                {statusMapDeposit[item?.status]?.text}
              </div>
              {/*
              {item?.status === 'WAIT' && (
                <div
                  className="text-sm font-normal underline text-yellow-700 italic mr-1"
                  onClick={() => {
                    push(`/deposit/otc/${item?.id}`)
                  }}
                >
                  <FormattedMessage id="mt.shangchuanpingzheng" />
                </div>
              )} */}
            </div>
            <div className="text-xs text-secondary pt-1">
              <FormattedMessage id="mt.danhao" />:{item?.orderNo || '-'}
            </div>
          </div>
        </div>
      }
      footer={null}
      ref={modalRef}
    >
      <span className=" text-sm text-primary">{item?.createTime}</span>
      <div className="flex flex-row items-center justify-between flex-wrap gap-4 mt-[14px] text-sm">
        <div className="flex flex-col items-start gap-1">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.rujinwangluo" />
          </span>
          <div className="flex flex-row items-center gap-1">
            {item?.channelIcon && (
              <img src={`${getEnv().imgDomain}${item?.channelIcon}`} alt="" width={18} height={18} className="bg-gray-150 rounded-full" />
            )}
            <span>{paymentChannelLabel(item, intl.locale) || '[channelRevealName]'}</span>
          </div>
        </div>
        <Iconfont name="zhixiang" width={20} color="black" height={20} />

        <div className="flex flex-col items-start gap-1">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.shoukuanzhanghu" />
          </span>
          <div className="flex flex-row items-center gap-1 w-[150px] md:w-[196px] overflow-hidden flex-shrink ">
            <div className="flex h-5 min-w-[42px] items-center px-1 justify-center rounded bg-black text-xs font-normal text-white ">
              {synopsis?.abbr}
            </div>
            <span className="text-nowrap text-ellipsis overflow-hidden">{item?.tradeAccountId}</span>
          </div>
        </div>
      </div>

      <div className="h-[.5px] w-full bg-gray-250 my-6"></div>
      <div className="flex justify-between text-sm mb-3">
        <FormattedMessage id="mt.paymentRequested" defaultMessage="Requested deposit" />
        <span>
          {item?.baseOrderAmount !== null && item?.baseOrderAmount !== undefined && Number(item.baseOrderAmount) >= 0
            ? formatNum(item.baseOrderAmount)
            : '—'}{' '}
          {item?.baseCurrency}
        </span>
      </div>
      <div className="flex justify-between text-sm mb-5">
        <FormattedMessage id="mt.paymentActualCredit" defaultMessage="Actual account credit" />
        <span>
          {item?.status === 'SUCCESS' &&
          item?.baseReceiptAmount !== null &&
          item?.baseReceiptAmount !== undefined &&
          Number(item.baseReceiptAmount) >= 0
            ? formatNum(item.baseReceiptAmount)
            : '—'}{' '}
          {item?.baseCurrency}
        </span>
      </div>

      <div className="flex flex-row justify-between items-end">
        <div className="flex flex-col items-start gap-1">
          <div className=" min-w-[150px] text-base  md:text-xl font-bold">
            {item?.status === 'SUCCESS' && item?.receiptTime ? formatNum(item?.receiptAmount) : '—'} {item?.symbol}
          </div>

          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.zhuanrujine" />
          </span>
        </div>
        <div className="flex flex-row items-center">
          <span className="text-sm text-secondary">
            <FormattedMessage id="mt.shouxufei" />
            &nbsp;
          </span>
          <div className="text-sm text-primary">
            {formatNum(item?.baseHandlingFee)} {item?.baseCurrency}
          </div>
        </div>
      </div>

      {item?.status === 'FAIL' && item?.remark && (
        <>
          <div className="h-[.5px] w-full bg-gray-250 my-6"></div>
          <div className="text-sm text-primary mt-4 px-2">
            <FormattedMessage id="mt.beizhu" />
            :&nbsp;{item?.remark}
          </div>
        </>
      )}
    </Modal>
  )
}

export default forwardRef(DepositModal)
