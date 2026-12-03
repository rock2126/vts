import { DEFAULT_CURRENCY_DECIMAL } from '@/constants'
import { createTransferPreview } from '../../../packages/transfer-preview'
import { formatNum } from '.'

export { countHandingFee, depositExchangeRate, formatBankCard, withdrawExchangeRate } from '../../../packages/transfer-preview'

export const { transferHandlingFee, depositTransferCurr, withdrawCountTransferCurr, withdrawTransferCurr } = createTransferPreview(
  DEFAULT_CURRENCY_DECIMAL,
  (amount) => formatNum(amount, { precision: DEFAULT_CURRENCY_DECIMAL })
)
