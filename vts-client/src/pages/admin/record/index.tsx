import './index.less'

import { ProFormDateRangePicker } from '@ant-design/pro-components'
import { useEmotionCss } from '@ant-design/use-emotion-css'
import { FormattedMessage, getIntl, useIntl, useModel, useSearchParams } from '@umijs/max'
import classNames from 'classnames'
import dayjs from 'dayjs'
import { useEffect, useMemo, useRef, useState } from 'react'

import ProFormSelect from '@/components/Admin/Form/ProFormSelect'
import PageContainer from '@/components/Admin/PageContainer'

import { getEnv } from '@/env'
import { FieldTimeOutlined } from '@ant-design/icons'
import Deposit from './comp/Deposit'
import DepositModal from './comp/DepositModal'
import InfoModal from './comp/InfoModal'
import Transfer from './comp/Transfer'
import Withdrawal from './comp/Withdrawal'

export type IParams = {
  startTime?: string
  endTime?: string
  tradeAccountId?: any
  accountId?: any
  firstTradeAccount?: any
}

type ITabKey = 'deposit' | 'withdrawal' | 'transfer'

type IStatusMap = {
  [key in Wallet.IWithdrawalOrderStatus]: {
    text: string
    color: string
    bg?: string
    options?: {
      text: string
      fn: () => void
    }
  }
}

export const statusMap: IStatusMap = {
  WAIT: {
    text: getIntl().formatMessage({ id: 'mt.daishenhe' }),
    color: '#475569',
    bg: '#f1f5f9'
  },
  SUCCESS: {
    text: getIntl().formatMessage({ id: 'mt.tongguo' }),
    color: '#047857',
    bg: '#ecfdf5'
  },
  RECEIPT: {
    text: getIntl().formatMessage({ id: 'mt.yidaozhang' }),
    color: '#047857',
    bg: '#ecfdf5'
  },
  REJECT: {
    text: getIntl().formatMessage({ id: 'mt.shenheshibai' }),
    color: '#b91c1c',
    bg: '#fef2f2'
  },
  FAIL: {
    text: getIntl().formatMessage({ id: 'mt.shibai' }),
    color: '#b91c1c',
    bg: '#fef2f2'
  },
  WITHDRAW: {
    text: getIntl().formatMessage({ id: 'mt.tixianzhong' }),
    color: '#b45309',
    bg: '#fffbeb'
  }
}

export const statusMapDeposit: IStatusMap = {
  WAIT: {
    text: getIntl().formatMessage({ id: 'mt.daizhifu' }),
    color: '#475569',
    bg: '#f1f5f9'
  },
  SUCCESS: {
    text: getIntl().formatMessage({ id: 'mt.tongguo' }),
    color: '#047857',
    bg: '#ecfdf5'
  },
  RECEIPT: {
    text: getIntl().formatMessage({ id: 'mt.yidaozhang' }),
    color: '#047857',
    bg: '#ecfdf5'
  },
  REJECT: {
    text: getIntl().formatMessage({ id: 'mt.shenheshibai' }),
    color: '#b91c1c',
    bg: '#fef2f2'
  },
  FAIL: {
    text: getIntl().formatMessage({ id: 'mt.shibai' }),
    color: '#b91c1c',
    bg: '#fef2f2'
  },
  WITHDRAW: {
    text: getIntl().formatMessage({ id: 'mt.tixianzhong' }),
    color: '#b45309',
    bg: '#fffbeb'
  }
}

export default function Record() {
  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const accountList = currentUser?.accountList || []

  const ENV = getEnv()

  const [tabKey, setTabKey] = useState<ITabKey>('deposit')
  const intl = useIntl()
  const [params, setParams] = useState({} as IParams)
  const [searchParams] = useSearchParams()
  const searchKey = searchParams.get('key') as ITabKey

  useEffect(() => {
    setParams({ ...params, tradeAccountId: '', firstTradeAccount: accountList[0]?.id })
  }, [accountList])

  useEffect(() => {
    if (searchKey) {
      setTabKey(searchKey)
    }
  }, [searchKey])

  const filterClassName = useEmotionCss(() => {
    return {
      '.ant-form-item': {
        marginBottom: '0 !important'
      },
      '.ant-select': {
        minWidth: 132
      },
      '.ant-select-selector, .ant-picker-range': {
        height: '40px !important',
        borderRadius: '10px !important',
        borderColor: 'var(--input-border, #e2e8f0) !important',
        backgroundColor: 'var(--input-bg, #ffffff) !important',
        transition: 'border-color 0.2s ease'
      },
      '.ant-select-selector:hover, .ant-picker-range:hover': {
        borderColor: 'var(--input-border-hover, #94a3b8) !important'
      },
      '.ant-select-focused .ant-select-selector, .ant-picker-focused': {
        borderColor: 'var(--color-text-primary, #14171a) !important',
        boxShadow: 'none !important'
      }
    }
  })

  const [selectedItem, setSelectedItem] = useState<Wallet.depositOrderListItem | Wallet.withdrawalOrderListItem | undefined>(undefined)
  const modalRef = useRef<any>()
  const modalRefD = useRef<any>()

  const onSelectItem = (item: Wallet.withdrawalOrderListItem) => {
    setSelectedItem(item)
    modalRef.current.show()
  }

  const onSelectItemD = (item: Wallet.depositOrderListItem) => {
    setSelectedItem(item)
    modalRefD.current.show()
  }

  const tabOptions: { label: JSX.Element; value: ITabKey }[] = [
    { label: <FormattedMessage id="mt.rujin" />, value: 'deposit' },
    { label: <FormattedMessage id="mt.chujin" />, value: 'withdrawal' },
    ...(!ENV.HIDE_CREATE_ACCOUNT ? [{ label: <FormattedMessage id="mt.huazhuan" />, value: 'transfer' as ITabKey }] : [])
  ]

  return (
    <PageContainer pageBgColorMode="white" fluidWidth>
      <div className="vts-record-page__title text-[24px] font-bold text-primary mb-6">
        <FormattedMessage id="mt.churujinjilu" />
      </div>

      <div className="vts-record-page__toolbar flex items-center justify-between mb-5 flex-wrap gap-3">
        <div className="record-tab-bar" role="tablist">
          {tabOptions.map((option) => (
            <button
              key={option.value}
              type="button"
              role="tab"
              aria-selected={tabKey === option.value}
              className={classNames('record-tab-btn', { 'is-active': tabKey === option.value })}
              onClick={() => setTabKey(option.value)}
            >
              {option.label}
            </button>
          ))}
        </div>
        <div className={classNames('flex items-center gap-3 flex-wrap', filterClassName)}>
          {useMemo(() => {
            return (
              <ProFormSelect
                options={[
                  ...(tabKey === 'transfer' ? [] : [{ value: '', label: <FormattedMessage id="common.all" /> }]),
                  ...accountList.filter((item) => !item.isSimulate).map((item) => ({ ...item, value: item.id, label: item.name }))
                ]}
                placeholder={intl.formatMessage({ id: 'mt.xuanzezhanghu' })}
                fieldProps={{
                  value: tabKey === 'transfer' ? params.tradeAccountId || params.firstTradeAccount : params.tradeAccountId,
                  allowClear: false,
                  size: 'middle',
                  onChange: (value: any) => {
                    setParams({
                      ...params,
                      tradeAccountId: value
                    })
                  }
                }}
              />
            )
          }, [accountList.length, params, tabKey])}
          <ProFormDateRangePicker
            fieldProps={{
              prefix: <FieldTimeOutlined style={{ fontSize: 15, color: '#94a3b8' }} />,
              onChange: (value) => {
                const startTime = value ? dayjs(value[0]).format('YYYY-MM-DD') + ' 00:00:00' : undefined
                const endTime = value ? dayjs(value[1]).format('YYYY-MM-DD') + ' 23:59:59' : undefined
                setParams({
                  ...params,
                  startTime,
                  endTime
                })
              }
            }}
          />
        </div>
      </div>
      {tabKey === 'deposit' && <Deposit params={params} onSelectItem={onSelectItemD} />}
      {tabKey === 'withdrawal' && <Withdrawal params={params} onSelectItem={onSelectItem} />}
      {tabKey === 'transfer' && <Transfer params={params} />}

      {/* 消息弹窗 */}
      <InfoModal ref={modalRef} item={selectedItem as Wallet.withdrawalOrderListItem | undefined} />
      <DepositModal ref={modalRefD} item={selectedItem as Wallet.depositOrderListItem | undefined} />
    </PageContainer>
  )
}
