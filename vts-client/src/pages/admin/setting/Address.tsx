import './index.less'

import { FormattedMessage, getIntl, useIntl, useModel, useSearchParams } from '@umijs/max'
import classNames from 'classnames'
import { useEffect, useRef, useState } from 'react'

import { modifyWithdrawalAddress, modifyWithdrawalBank, removeWithdrawalAddress, removeWithdrawalBank } from '@/services/api/wallet'
import { message } from '@/utils/message'
import BankCard from './address/BankCard'
import CryptoAddress from './address/CryptoAddress'
import EditBankModal from './address/EditBankModal'
import EditModal from './address/EditModal'

export type IParams = {
  startTime?: string
  endTime?: string
  tradeAccountId?: any
  accountId?: any
}

type ITabKey = 'bankCard' | 'cryptoAddress'

type IStatusMap = {
  [key in Wallet.IOrderStatus]: {
    text: string
    color: string
    options?: {
      text: string
      fn: () => void
    }
  }
}

export default function Addresss() {
  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const accountList = currentUser?.accountList || []

  const [tabKey, setTabKey] = useState<ITabKey>('cryptoAddress')
  const intl = useIntl()
  const [params, setParams] = useState({} as IParams)
  const [searchParams] = useSearchParams()
  const searchKey = searchParams.get('subkey') as ITabKey

  useEffect(() => {
    setParams({ ...params, tradeAccountId: accountList?.[0]?.id })
  }, [accountList])

  useEffect(() => {
    console.log('searchKey', searchKey)
    if (searchKey) {
      setTabKey(searchKey)
    }
  }, [searchKey])

  const [selectedItem, setSelectedItem] = useState<Wallet.WithdrawalAddress | undefined>(undefined)
  const modalRef = useRef<any>()
  const modal2Ref = useRef<any>()

  const onSelectItem = (item: Wallet.WithdrawalAddress) => {
    setSelectedItem(item)
    modalRef.current.show()
  }

  const [selectedBankCard, setSelectedBankCard] = useState<Wallet.WithdrawalBank | undefined>(undefined)
  const onSelectBankCard = (item: Wallet.WithdrawalBank) => {
    setSelectedBankCard(item)
    modal2Ref.current.show()
  }

  const cryptoAddressRef = useRef<any>()
  const bankCardRef = useRef<any>()

  const onUpdateBankCard = async (values: any) => {
    if (values.id) {
      const res = await modifyWithdrawalBank({ id: values.id, remark: values.remark })
      if (res.success) {
        message.success(intl.formatMessage({ id: 'common.opSuccess' }))
        cryptoAddressRef.current?.onQuery()
        modalRef.current?.close()
      }
    }
  }

  const onUpdateItem = async (values: any) => {
    if (values.id) {
      const res = await modifyWithdrawalAddress({
        id: values.id,
        remark: values.remark
      })
      if (res.success) {
        message.info(res.msg)
        cryptoAddressRef.current?.onQuery()
        modalRef.current?.close()
      }
    }
  }

  const onDeleteItem = (item: Wallet.WithdrawalAddress) => {
    removeWithdrawalAddress({ id: item.id })
      .then((res) => {
        if (res.success) {
          message.success(getIntl().formatMessage({ id: 'mt.caozuochenggong' }))
          cryptoAddressRef.current?.onQuery()
        }
      })
      .catch((err) => {
        message.info(err.message)
      })
  }

  const onDeleteBankCard = (item: Wallet.WithdrawalBank) => {
    removeWithdrawalBank({ id: item?.id?.toString() ?? '' })
      .then((res) => {
        if (res.success) {
          message.success(getIntl().formatMessage({ id: 'mt.caozuochenggong' }))
          bankCardRef.current?.onQuery()
        }
      })
      .catch((err) => {
        message.info(err.message)
      })
  }

  return (
    <div className="max-w-[960px]">
      <div className="flex items-center justify-between mb-5 flex-wrap gap-y-3">
        <div className="vts-tab-bar" role="tablist">
          {(
            [
              { label: <FormattedMessage id="mt.shuziqianbao" />, value: 'cryptoAddress' },
              { label: <FormattedMessage id="mt.yinhangka" />, value: 'bankCard' }
            ] as { label: JSX.Element; value: ITabKey }[]
          ).map((option) => (
            <button
              key={option.value}
              type="button"
              role="tab"
              aria-selected={tabKey === option.value}
              className={classNames('vts-tab-btn', { 'is-active': tabKey === option.value })}
              onClick={() => setTabKey(option.value)}
            >
              {option.label}
            </button>
          ))}
        </div>
      </div>
      {tabKey === 'cryptoAddress' && (
        <CryptoAddress ref={cryptoAddressRef} params={params} onSelectItem={onSelectItem} onDeleteItem={onDeleteItem} />
      )}
      {tabKey === 'bankCard' && (
        <BankCard ref={bankCardRef} params={params} onSelectItem={onSelectBankCard} onDeleteItem={onDeleteBankCard} />
      )}
      {/* 消息弹窗 */}
      <EditModal ref={modalRef} item={selectedItem} onUpdateItem={onUpdateItem} />
      <EditBankModal ref={modal2Ref} item={selectedBankCard} onUpdateItem={onUpdateBankCard} />
    </div>
  )
}
