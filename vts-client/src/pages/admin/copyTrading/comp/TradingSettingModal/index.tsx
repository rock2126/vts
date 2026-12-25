import './style.less'

import { ModalForm, PageLoading, ProForm } from '@ant-design/pro-components'
import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { Form, Tabs, TabsProps } from 'antd'
import { useEffect, useMemo, useRef, useState } from 'react'

import { ModalLoading } from '@/components/Base/Lottie/Loading'
import { CURRENCY } from '@/constants'
import { getTradeSocialFollowerDetail, postTradeSocialFollowerSave } from '@/services/api/tradeSocial/subscriber'
import { getTradeSocialLeadDetail } from '@/services/api/tradeSocial/lead'
import { formatNum } from '@/utils'
import { message } from '@/utils/message'

import { validateNonEmptyFields } from '@/utils/form'
import AccountSelector from './AccountSelector'
import FixedAmount from './FixedAmount'
import FixedRatio from './FixedRatio'

const waitTime = (time = 100) => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve(true)
    }, time)
  })
}

type IProps = {
  leadId: string
  open?: boolean
  onOpenChange?: ((open: boolean) => void) | undefined
  trigger?: JSX.Element
  onConfirm?: (values: any) => void
  followerId?: string
  readonly?: boolean // 如果有选中值，是否默认选中
}

const checkNumber = (e: React.ChangeEvent<HTMLInputElement>, cb: (value: number) => void) => {
  const { value: inputValue } = e.target
  const reg = /^-?\d*(\.\d*)?$/
  if (reg.test(inputValue) || inputValue === '' || inputValue === '-') {
    cb(Number(inputValue))
  } else {
    cb(0)
  }
}

export default ({ leadId, trigger, open, onOpenChange, onConfirm, followerId, readonly = false }: IProps) => {
  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const ableList = useMemo(() => currentUser?.accountList?.filter((item) => item.status === 'ENABLE') || [], [currentUser])

  const [form] = Form.useForm<TradeSocialFollower.SaveParams>()
  const intl = useIntl()
  const title = intl.formatMessage({ id: 'mt.gendanpeizhi' })

  const [tabKey, setTabKey] = useState<string>('10')

  const [lead, setLead] = useState<TradeSocialLead.LeadDetailItem | null>(null)
  const [trader, setTrader] = useState<TradeSocialFollower.FollowDetailItem | null>(null)

  const loadingRef = useRef<any>()

  useEffect(() => {
    setLead(null)
    if (open && leadId) {
      setLoading(true)
      getTradeSocialLeadDetail({
        leadId
      })
        .then((res) => {
          if (res.code === 200) {
            setLead(res.data as TradeSocialLead.LeadDetailItem)
          }
        })
        .finally(() => {
          setLoading(false)
        })
    }
  }, [leadId, open])

  const [loading, setLoading] = useState(false)
  useEffect(() => {
    setTrader(null)
    if (open && followerId) {
      setLoading(true)
      getTradeSocialFollowerDetail({
        followerId
      })
        .then((res) => {
          if (res.success) {
            setTrader(res.data as TradeSocialFollower.FollowDetailItem)
            if (readonly) {
              setTabKey(res.data?.type as string)
            }
          }
        })
        .finally(() => {
          setLoading(false)
        })
    }
  }, [followerId, open])

  const items: TabsProps['items'] = useMemo(
    () =>
      [
        {
          key: '10',
          label: intl.formatMessage({ id: 'mt.gudingjine' }),
          children: (
            <>
              {tabKey === '10' && (
                <FixedAmount
                  readonly={readonly}
                  trader={trader}
                  onConfirm={(values) => {
                    form.submit()
                    // onConfirm?.(values)
                  }}
                  form={form}
                >
                  <AccountSelector form={form} lead={lead} trader={trader} readonly={readonly} />
                </FixedAmount>
              )}
            </>
          )
        },
        {
          key: '20',
          label: intl.formatMessage({ id: 'mt.gudingbili' }),
          children: (
            <>
              {tabKey === '20' && (
                <FixedRatio
                  readonly={readonly}
                  trader={trader}
                  onConfirm={(values) => {
                    form.submit()
                    // onConfirm?.(values)
                  }}
                  form={form}
                >
                  <AccountSelector form={form} lead={lead} trader={trader} readonly={readonly} />
                </FixedRatio>
              )}
            </>
          )
        }
      ].filter((item) => !readonly || !trader || item.key === trader.type),
    [trader, intl, lead, tabKey]
  )

  const onFinish = async (values: any) => {
    loadingRef.current?.show()
    const params = {
      leadId,
      type: tabKey,
      ...values,
      guaranteedAmountRatio: values.guaranteedAmountRatio
    }
    try {
      const res = await postTradeSocialFollowerSave(params)
      if (res.success) {
        onOpenChange?.(false)
        onConfirm?.({
          leadId: leadId,
          followerId: res.data?.followerId
        })
      } else {
        message.error(res.msg || res.message || intl.formatMessage({ id: 'common.opFailed' }))
      }
    } catch (err: any) {
      message.error(err?.message || intl.formatMessage({ id: 'common.opFailed' }))
    } finally {
      loadingRef.current?.close()
    }
  }

  useEffect(() => {
    if (readonly && trader) {
      if (trader.guaranteedAmount !== null && trader.guaranteedAmount !== undefined && Number(trader.guaranteedAmount) > 0) {
        form.setFieldValue('guaranteedAmount', trader.guaranteedAmount)
      }

      if (trader.guaranteedAmountRatio !== null && trader.guaranteedAmountRatio !== undefined && Number(trader.guaranteedAmountRatio) > 0) {
        form.setFieldValue('guaranteedAmountRatio', Number(trader.guaranteedAmountRatio))
      }

      if (trader.stopLossRatio !== null && trader.stopLossRatio !== undefined && Number(trader.stopLossRatio) > 0) {
        form.setFieldValue('stopLossRatio', Number(trader.stopLossRatio))
      }

      if (trader.profitRatio !== null && trader.profitRatio !== undefined && Number(trader.profitRatio) > 0) {
        form.setFieldValue('profitRatio', Number(trader.profitRatio))
      }
    }
  }, [form, trader, readonly])

  useEffect(() => {
    validateNonEmptyFields(form)
  }, [intl.locale])

  return (
    <div>
      <ModalForm<TradeSocialFollower.SaveParams>
        title={title}
        trigger={trigger}
        form={form}
        width={430}
        open={open}
        onOpenChange={onOpenChange}
        autoFocusFirstInput
        modalProps={{
          centered: true,
          className: 'custom',
          destroyOnClose: true,
          onCancel: () => console.log('run')
        }}
        submitTimeout={2000}
        submitter={{
          render: (props, defaultDoms) => {
            return []
          }
        }}
      >
        <ProForm onFinish={onFinish} submitter={false} form={form}>
          <div className="flex flex-col items-center relative">
            {loading && (
              <div className=" flex justify-center items-center h-full w-full absolute top-0 left-0">
                <PageLoading />
              </div>
            )}
            <div className=" w-[227px] h-[202px] bg-[url('/img/modal-bg.png')] bg-[length:100%_100%] flex items-center justify-center -mt-2">
              <div className=" flex flex-col items-center gap-1">
                <img src="/img/social-icon.png" width={188} height={150} className="-mt-14" />
                <div className="flex flex-row justify-between gap-20">
                  <div className="flex flex-col gap-2 w-24 items-center">
                    <span className=" text-lg leading-5 !font-dingpro-medium text-primary">
                      {formatNum(Number(lead?.profitSharingRatio ?? 0) >= 0 ? lead?.profitSharingRatio : 0)}%
                    </span>
                    <span className=" text-xs text-gray-600">
                      <FormattedMessage id="mt.lirunfenchengbili" />
                    </span>
                  </div>
                  <div className="flex flex-col gap-2 w-24 items-center">
                    <span className=" text-lg leading-5 !font-dingpro-medium text-primary">
                      {formatNum(Number(lead?.assetRequirement ?? 0) >= 0 ? lead?.assetRequirement : 0)}
                    </span>
                    <span className=" text-xs text-gray-600">
                      <FormattedMessage id="mt.zichanyaoqiu" />
                      {CURRENCY}
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <Tabs items={items} activeKey={tabKey} onChange={setTabKey} className="flex-1  w-full flex-grow !-mt-3.5" />
          </div>
        </ProForm>
      </ModalForm>
      <ModalLoading
        ref={loadingRef}
        title={intl.formatMessage({ id: 'mt.gendanpeizhi' })}
        tips={intl.formatMessage({ id: 'common.qingqiuzhong' })}
      />
    </div>
  )
}
