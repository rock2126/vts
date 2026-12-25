import { useRef } from 'react'
import { useLoading } from '@/context/loadingProvider'
import { useStores } from '@/context/mobxProvider'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { message } from '@/utils/message'
import { orderQuoteIssue } from '@/utils/quotePrices'
import { getCurrentQuote } from '@/utils/wsUtil'
import useOrderParams from './useOrderParams'
import useQuote from './useQoute'
import useSpSl from './useSpSl'

/**
 * 提交订单, 需要确保只有下单时候才会用单这个钩子函数
 */
export default function useSubmitOrder() {
  const { trade } = useStores()
  const { orderPrice, orderVolume, setOrderVolume, setOrderPrice, maxOpenVolume } = trade
  const { showLoading, hideLoading } = useLoading()
  const { t } = useI18n()

  const { vmin, isStopLossLimit, isLimit, symbol } = useQuote()
  const { slFlag, spFlag, sl, sp } = useSpSl()

  const orderParams = useOrderParams()

  const onSubmitEnd = () => {
    hideLoading()
  }

  // 提交订单之前校验
  const onCheckSubmit = () => {
    // A confirmation sheet can remain open after the session ends.
    const quote = getCurrentQuote(symbol)
    const issue = orderQuoteIssue(trade.isMarketOpen(symbol), quote.orderPriceData, Date.now(), quote.symbolConf?.quotationDelay)
    if (
      !orderParams.tradeAccountId ||
      orderParams.tradeAccountId !== trade.currentAccountInfo?.id ||
      orderParams.symbol !== (trade.recordModalItem.symbol || trade.activeSymbolName)
    ) {
      onSubmitEnd()
      message.error(t('mt.caozuoshibai'))
      return false
    }
    if (issue || trade.disabledTrade(symbol)) {
      onSubmitEnd()
      message.warning(t(issue || 'mt.zhanghubeijinyong'))
      return false
    }
    const count = Number(orderVolume)
    if (!count) {
      message.warning(t('pages.trade.Input Volume'))
      onSubmitEnd()
      return false
    }
    if (!Number(maxOpenVolume)) {
      onSubmitEnd()
      message.warning(t('pages.trade.Balance Not Enough'))
      return false
    }
    // 限价、停损单
    if ((isStopLossLimit || isLimit) && !orderPrice) {
      onSubmitEnd()
      message.warning(t('pages.trade.Input Price'))
      return false
    }

    const spSlErrorMsg = t('pages.trade.SpSl Set Error')

    if (slFlag && sl) {
      onSubmitEnd()
      message.warning(spSlErrorMsg)
      return false
    }
    if (spFlag && sp) {
      onSubmitEnd()
      message.warning(spSlErrorMsg)
      return false
    }
    return true
  }

  // 提交订单
  const submitting = useRef(false)
  const onSubmitOrder = async () => {
    if (submitting.current || !onCheckSubmit()) return
    submitting.current = true
    showLoading()

    try {
      const res = await trade.createOrder(orderParams)

      if (res.success) {
        // resetSpSl()
        setOrderVolume(vmin)
        setOrderPrice('')

        // 更新账户余额信息
        // await user.fetchUserInfo(true)
      }
    } catch {
      // The transport reports the failure. Do not log account or order data.
    } finally {
      submitting.current = false
      onSubmitEnd()
    }
  }

  return {
    onSubmitOrder,
    onCheckSubmit
  }
}
