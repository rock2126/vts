import ListItem from '@/components/UI/ListItem'
import Popup from '@/components/UI/Popup'
import { DEFAULT_CURRENCY_DECIMAL } from '@/constants'
import { getEnum } from '@/constants/enum'
import { useTheme } from '@/context/themeProvider'
import { getUserPageList } from '@/services/api/agent'
import { formatNum } from '@/utils'
import { FormattedMessage } from '@umijs/max'
import dayjs from 'dayjs'
import { forwardRef, useCallback, useEffect, useImperativeHandle, useRef, useState } from 'react'
import PopupRemark from './PopupRemark'

const PopupDetail = forwardRef(
  (
    { item: _item, onConfirm, onSuccess }: { item: Agent.UsersInfo | null; onConfirm: () => Promise<void>; onSuccess: () => void },
    ref: any
  ) => {
    const { theme } = useTheme()
    const detailRef = useRef<any>(null)

    useImperativeHandle(ref, () => ({
      show: () => {
        detailRef.current?.show()
      }
    }))

    const [item, setItem] = useState<Agent.UsersInfo | null>(null)

    const getData = useCallback(() => {
      getUserPageList({
        userUid: _item?.userUid
      }).then((res) => {
        if (res.success && res.data?.records && res.data.records.length > 0) {
          setItem(res.data.records[0])
        }
      })
    }, [_item])

    useEffect(getData, [getData])

    const remarkRef = useRef<any>(null)

    const onRemark = () => {
      remarkRef.current?.show()
    }

    const handleOnSuccess = () => {
      onSuccess?.()
      remarkRef.current?.close()
      getData()
    }

    return (
      <>
        <Popup
          height={586}
          ref={detailRef}
          showFooter
          title={<FormattedMessage id="a.xiangxixinxi" />}
          cancelText={<FormattedMessage id="a.tianjiabeizhu" />}
          onCancel={onRemark}
          confirmText={<FormattedMessage id="a.fanyongmingxi" />}
          onConfirm={onConfirm}
          destroyOnClose
        >
          <div className="flex flex-col gap-[18px] px-5">
            <ListItem
              left={{
                formatValue: () => <span className=" text-sm">{formatNum(item?.userName)}</span>,
                label: <FormattedMessage id="a.xingming" />
              }}
              center={{
                formatValue: () => <span className=" text-sm">{item?.userUid}</span>,
                label: <FormattedMessage id="a.kehuUID" />
              }}
              right={{
                formatValue: () => <span className="text-sm">{getEnum().Enum.UserType?.[item?.userType ?? '']?.text ?? ''}</span>,
                label: <FormattedMessage id="a.kehuleixing" />
              }}
            />
            <ListItem
              left={{
                style: { flexShrink: 1 },
                formatValue: () => <span className=" text-sm">{dayjs(item?.createTime).format('YYYY-MM-DD')}</span>,
                label: <FormattedMessage id="a.kaihushijian" />
              }}
              center={{
                // formatValue: () => <span className=" text-sm">{dayjs(item?.bindTime).format('YYYY-MM-DD')}</span>,
                // label: <FormattedMessage id="a.bangdingshijian" />
                formatValue: () => <span className=" text-sm">{`${item?.phoneAreaCode}${item?.phone}`}</span>,
                label: <FormattedMessage id="mt.shoujihao" />
              }}
              right={{
                style: { width: 140 },
                formatValue: () => <span className=" text-sm">{item?.email}</span>,
                label: <FormattedMessage id="mt.youxiang" />
                // formatValue: () => <span className="text-sm">{item?.numberOfCustomers}</span>,
                // label: <FormattedMessage id="a.mingxiakehushu" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => (
                  <span className=" text-sm">{formatNum(item?.totalDeposit, { precision: DEFAULT_CURRENCY_DECIMAL })}</span>
                ),
                label: <FormattedMessage id="a.zongrujin" />
              }}
              center={{
                formatValue: () => (
                  <span className=" text-sm">{formatNum(item?.totalWithdrawal, { precision: DEFAULT_CURRENCY_DECIMAL })}</span>
                ),
                label: <FormattedMessage id="a.zongchujin" />
              }}
              right={{
                formatValue: () => <span className="text-sm">{formatNum(item?.netDeposit, { precision: DEFAULT_CURRENCY_DECIMAL })}</span>,
                label: <FormattedMessage id="a.jinrujin" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => <span className=" text-sm">{item?.tradeVolume}</span>,
                label: <FormattedMessage id="a.jiaoyishoushu" />
              }}
              center={{
                formatValue: () => (
                  <span
                    className="text-sm"
                    style={{
                      color:
                        Number(item?.realizedProfitLoss) > 0
                          ? theme.colors.green.DEFAULT
                          : Number(item?.realizedProfitLoss) === 0
                            ? 'black'
                            : theme.colors.red.DEFAULT
                    }}
                  >
                    {Number(item?.realizedProfitLoss) > 0 && '+'}{' '}
                    {formatNum(item?.realizedProfitLoss, { precision: DEFAULT_CURRENCY_DECIMAL })}
                  </span>
                ),
                label: <FormattedMessage id="a.yishixianyingkui" />
              }}
              right={{
                formatValue: () => (
                  <span
                    className="text-sm"
                    style={{
                      color:
                        Number(item?.generateCommission) > 0
                          ? theme.colors.green.DEFAULT
                          : Number(item?.generateCommission) === 0
                            ? 'black'
                            : theme.colors.red.DEFAULT
                    }}
                  >
                    {Number(item?.generateCommission) > 0 && '+'}
                    {formatNum(item?.generateCommission)}
                  </span>
                ),
                label: <FormattedMessage id="a.chanshengyongjin" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => (
                  <span
                    className="text-sm"
                    style={{
                      color:
                        Number(item?.earnCommission) > 0
                          ? theme.colors.green.DEFAULT
                          : Number(item?.earnCommission) === 0
                            ? 'black'
                            : theme.colors.red.DEFAULT
                    }}
                  >
                    {Number(item?.earnCommission) > 0 && '+'} {formatNum(item?.earnCommission)}
                    {/* {SOURCE_CURRENCY} */}
                  </span>
                ),
                label: <FormattedMessage id="a.huodeyongjin" />
              }}
              center={{
                formatValue: () => <span className="text-sm">{item?.numberOfCustomers}</span>,
                label: <FormattedMessage id="a.mingxiakehushu" />
              }}
              right={{
                formatValue: () => (
                  <span
                    className="text-sm"
                    style={{
                      color:
                        Number(item?.accumulatedCommission) > 0
                          ? theme.colors.green.DEFAULT
                          : Number(item?.accumulatedCommission) === 0
                            ? 'black'
                            : theme.colors.red.DEFAULT
                    }}
                  >
                    {formatNum(item?.accumulatedCommission)}
                  </span>
                ),
                label: <FormattedMessage id="a.mingxiakehuleijichanshengyongjin" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => <span className="text-sm">{formatNum(item?.map?.handlingFee)}</span>,
                label: <FormattedMessage id="a.jiaoyishouxufei" />
              }}
              center={{
                formatValue: () => <span className=" text-sm">{formatNum(item?.walletBalance)}</span>,
                label: <FormattedMessage id="a.fanyongqianbaoyue" />
              }}
              right={{
                formatValue: () => <span className=" text-sm">{formatNum(item?.unsettledRebateBalance)}</span>,
                label: <FormattedMessage id="a.weijiesuanfanyongyue" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => <span className=" text-sm">{item?.remark}</span>,
                label: <FormattedMessage id="a.beizhu" />
              }}
            />
          </div>
        </Popup>
        {/* 移动端： 备注 */}
        <PopupRemark ref={remarkRef} item={item} onSuccess={handleOnSuccess} />
      </>
    )
  }
)

export default PopupDetail
