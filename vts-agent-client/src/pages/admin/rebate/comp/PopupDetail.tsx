import ListItem from '@/components/UI/ListItem'
import Popup from '@/components/UI/Popup'
import { getEnum } from '@/constants/enum'
import { useTheme } from '@/context/themeProvider'
import { getCommissionRecordsPageList } from '@/services/api/agent'
import { formatNum } from '@/utils'
import { FormattedMessage } from '@umijs/max'
import { forwardRef, useCallback, useEffect, useImperativeHandle, useRef, useState } from 'react'

const PopupDetail = forwardRef(
  ({ item: _item, onConfirm }: { item: Agent.CommissionRecordsPageListItem | null; onConfirm: () => Promise<void> }, ref: any) => {
    const { theme } = useTheme()
    const detailRef = useRef<any>(null)

    useImperativeHandle(ref, () => ({
      show: () => {
        detailRef.current?.show()
      }
    }))

    const [item, setItem] = useState<Agent.CommissionRecordsPageListItem | null>(null)

    const getData = useCallback(() => {
      if (!_item) {
        return
      }

      getCommissionRecordsPageList({
        id: _item?.id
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

    return (
      <>
        <Popup
          height={520}
          ref={detailRef}
          showFooter={false}
          cancel={false}
          title={<FormattedMessage id="a.xiangxixinxi" />}
          // cancelText={<FormattedMessage id="a.tianjiabeizhu" />}
          onCancel={onRemark}
          // confirmText={<FormattedMessage id="a.fanyongmingxi" />}
          onConfirm={onConfirm}
          destroyOnClose
        >
          <div className="flex flex-col gap-[18px] px-5">
            <ListItem
              left={{
                formatValue: () => <span className=" text-sm">{item?.userName}</span>,
                label: <FormattedMessage id="a.xingming" />
              }}
              center={{
                formatValue: () => <span className=" text-sm">{formatNum(item?.userUid)}</span>,
                label: <FormattedMessage id="a.kehuUID" />
              }}
              right={{
                formatValue: () => <span className="text-sm">{item?.orderNo}</span>,
                label: <FormattedMessage id="a.dingdanhao" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => <span className=" text-sm">{item?.tradeAccountId}</span>,
                label: <FormattedMessage id="a.jiaoyizhanghu" />
              }}
              center={{
                formatValue: () => <span className=" text-sm">{item?.symbol}</span>,
                label: <FormattedMessage id="a.jiaoyipinzhong" />
              }}
              right={{
                formatValue: () => <span className="text-sm">{getEnum().Enum.TradeBuySell[item?.tradeDirection || '']?.text}</span>,
                label: <FormattedMessage id="a.jiaoyifangxiang" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => <span className="text-sm">{item?.tradeVolume}</span>,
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
                    {formatNum(item?.realizedProfitLoss)}
                  </span>
                ),
                label: <FormattedMessage id="a.yishixianyingkui" />
              }}
              right={{
                formatValue: () => <span className=" text-sm">{item?.rebateCustomer}</span>,
                label: <FormattedMessage id="a.huodefanyongkehu" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => <span className=" text-sm">{item?.rebateCommission}</span>,
                label: <FormattedMessage id="a.fanyongyongjin" />
              }}
              center={{
                formatValue: () => <span className=" text-sm">{getEnum().Enum.LevelMode[item?.levelMode || '']?.text}</span>,
                label: <FormattedMessage id="a.jianglileixing" />
              }}
              right={{
                formatValue: () => <span className=" text-sm">{getEnum().Enum.RebateType[item?.rebateType || '']?.text}</span>,
                label: <FormattedMessage id="a.jianglifangshi" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => <span className=" text-sm">{item?.openTime}</span>,
                label: <FormattedMessage id="a.kaicangshijian" />
              }}
              right={{
                formatValue: () => <span className=" text-sm">{item?.closeTime}</span>,
                label: <FormattedMessage id="a.pincangshijian" />
              }}
            />
            <ListItem
              left={{
                formatValue: () => <span className=" text-sm">{item?.settlementTime}</span>,
                label: <FormattedMessage id="a.jiesuanshijian" />
              }}
            />
          </div>
        </Popup>
      </>
    )
  }
)

export default PopupDetail
