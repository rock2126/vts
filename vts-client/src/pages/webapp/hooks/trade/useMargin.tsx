import { useStores } from '@/context/mobxProvider'
import { formatNum } from '@/utils'
import { useDebounceFn } from 'ahooks'
import { useCallback, useEffect, useState } from 'react'
import useOrderParams from './useOrderParams'

export default function useMargin() {
  const { trade } = useStores()
  const orderParams = useOrderParams()
  const accountGroupPrecision = trade.currentAccountInfo?.currencyDecimal || 2

  // ===== 使用接口计算预估保证金
  const [expectedMargin, setExpectedMargin] = useState<any>('')

  // 仅在订单参数变化时请求保证金
  const getExpectedMargin = useCallback(() => {
    if (!orderParams.orderVolume) return
    if (orderParams.limitPrice && Number(orderParams.limitPrice) <= 0) return

    if (Number(orderParams.orderVolume) > 0) {
      trade.calcMargin(orderParams).then((res: any) => {
        setExpectedMargin(formatNum(res, { precision: accountGroupPrecision }))
      })
    }
  }, [orderParams])

  const { run: debouncedGetExpectedMargin } = useDebounceFn(getExpectedMargin, {
    wait: 200
  })

  useEffect(debouncedGetExpectedMargin, [debouncedGetExpectedMargin])

  return expectedMargin
}
