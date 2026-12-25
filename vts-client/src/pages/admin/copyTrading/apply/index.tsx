import { ProForm, ProFormSelect, ProFormText, ProFormTextArea } from '@ant-design/pro-components'
import { FormattedMessage, getIntl, useIntl, useModel } from '@umijs/max'
import { Form, Radio, UploadFile } from 'antd'
import classNames from 'classnames'
import { useEffect, useMemo, useState } from 'react'

import Header from '@/components/Admin/Header'
import BubbleSpinner from '@/components/Base/BubbleSpinner'
import SelectSuffixIcon from '@/components/Base/SelectSuffixIcon'
import { SOURCE_CURRENCY } from '@/constants'
import { useStores } from '@/context/mobxProvider'
import { useTheme } from '@/context/themeProvider'
import { getEnv } from '@/env'
import { addTraadeFollowLead } from '@/services/api/tradeSocial/lead'
import { formatNum } from '@/utils'
import { validateNonEmptyFields } from '@/utils/form'
import { message } from '@/utils/message'
import { push } from '@/utils/navigator'

import { AvatarUpload } from './AvatarUpload'
import ContractUpload from './ContractUpload'

// 申请成为带单员
export default function Apply() {
  const ENV = getEnv()
  const brandName = !ENV.name || ENV.name === 'VTS' ? 'BayGold' : ENV.name
  const intl = useIntl()
  const placeholderName = intl.formatMessage({
    id: 'mt.mingcheng'
  })

  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const accountList = useMemo(() => currentUser?.accountList?.filter((item) => !item.isSimulate) || [], [currentUser?.accountList])

  const { trade } = useStores()
  const { theme } = useTheme()

  // 账户类型/交易账户组（仅真实账户，跟单不支持模拟账户）
  const accountTypes = useMemo(() => {
    const temp = [] as number[]

    return accountList.reduce((acc, item) => {
      if (item.accountGroupId && !temp.includes(item.accountGroupId)) {
        temp.push(item.accountGroupId)

        acc.push({
          label: item.groupName,
          value: item.accountGroupId
        })
      }
      return acc
    }, [] as any[])
  }, [accountList])

  const defaultRealAccount = useMemo(() => {
    if (trade.currentAccountInfo && !trade.currentAccountInfo.isSimulate) {
      const matched = accountList.find((item) => String(item.id) === String(trade.currentAccountInfo?.id))
      if (matched) return matched
    }
    return accountList[0]
  }, [accountList, trade.currentAccountInfo])

  const [read, setRead] = useState<number | undefined>(1)
  const [submitting, setSubmitting] = useState(false)

  const onClickRadio = () => {
    read === 1 ? setRead(undefined) : setRead(1)
  }

  const [form] = Form.useForm()
  const accountGroupId = Form.useWatch('accountGroupId', form)
  const tradeAccountId = Form.useWatch('tradeAccountId', form)

  // 选中账户余额
  const money = useMemo(() => {
    const item = accountList.find((item) => String(item.id) === String(tradeAccountId))
    return item?.money || 0
  }, [accountList, tradeAccountId])

  // 选择账户组后，可选的真实账户列表
  const accounts = useMemo(() => {
    return accountList
      .filter((i) => String(i.accountGroupId) === String(accountGroupId))
      .map((item) => ({
        ...item,
        money: item.money,
        value: item.id,
        label: `${item.name} #${item?.id}`
      }))
  }, [accountList, accountGroupId])

  // 默认自动选中真实账户类型与真实账户
  useEffect(() => {
    if (!accountGroupId && defaultRealAccount?.accountGroupId) {
      form.setFieldsValue({
        accountGroupId: defaultRealAccount.accountGroupId,
        tradeAccountId: defaultRealAccount.id
      })
    }
  }, [accountGroupId, defaultRealAccount, form])

  // 切换账户组时，确保当前选中的账户属于该分组
  useEffect(() => {
    if (!accountGroupId) return
    const exists = accounts.some((item) => String(item.id) === String(tradeAccountId))
    if (!exists) {
      form.setFieldValue('tradeAccountId', accounts[0]?.id)
    }
  }, [accountGroupId, accounts, tradeAccountId, form])

  const [openAccountGroup, setOpenAccountGroup] = useState(false)

  const onAvatarChange = (p: any) => {
    form.setFieldValue('imageUrl', p?.link || '')
    form.validateFields(['imageUrl'])
  }

  const maxCount = 3
  const onContractChange = (list: UploadFile[]) => {
    form.setFieldValue(
      'contractProof',
      list
        ?.map((i) => i.url)
        .filter(Boolean)
        .join(',') || ''
    )
    form.validateFields(['contractProof'])
  }

  const onFinish = async (values: any) => {
    if (read !== 1) {
      message.info(intl.formatMessage({ id: 'copy.acceptTerms' }))
      return false
    }

    const selectedAccount = accountList.find((item) => String(item.id) === String(values.tradeAccountId))
    const resolvedClientId = selectedAccount?.clientId || (currentUser as any)?.clientId

    if (!selectedAccount || !resolvedClientId) {
      message.info(intl.formatMessage({ id: 'copy.realAccount' }))
      return false
    }

    setSubmitting(true)
    try {
      const res = await addTraadeFollowLead({
        accountGroupId: values.accountGroupId || selectedAccount.accountGroupId,
        tradeAccountId: values.tradeAccountId,
        clientId: resolvedClientId,
        projectName: String(values.projectName || '').trim(),
        desc: String(values.desc || '').trim(),
        imageUrl: values.imageUrl,
        contractProof: values.contractProof || ''
      })
      if (res?.success) {
        message.success(getIntl().formatMessage({ id: 'common.opSuccess' }))
        push('/copy-trading')
        return true
      }
      if (res?.msg) {
        message.info(res.msg)
      }
    } catch (error: any) {
      message.error(error?.message || getIntl().formatMessage({ id: 'common.opFailed' }))
    } finally {
      setSubmitting(false)
    }
    return false
  }

  useEffect(() => {
    validateNonEmptyFields(form)
  }, [intl.locale])

  return (
    <div
      className="min-h-screen bg-[#f8fafc] dark:bg-[#161a1e] relative overflow-x-hidden"
      style={
        theme.isDark
          ? {
              backgroundImage: 'radial-gradient(680px 260px at 50% 0%, rgba(186, 246, 64, 0.1), transparent 72%)'
            }
          : undefined
      }
    >
      <Header
        classes="bg-white/90 dark:bg-[#161a1e]/90 backdrop-blur border-b border-[#e2e8f0] dark:border-[#262c33]"
        theme={theme.isDark ? 'white' : 'black'}
      />
      <div className="h-[57px]" />

      <div className="max-w-[660px] mx-auto px-4 sm:px-6 pt-7 pb-14">
        <button
          type="button"
          onClick={() => push('/copy-trading')}
          className="inline-flex items-center gap-2 mb-5 px-3 py-1.5 rounded-lg border border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] text-sm font-medium text-[#475569] dark:text-[#cbd5e1] hover:text-[#111827] dark:hover:text-white hover:border-[#cbd5e1] dark:hover:border-[#3c4654] transition-colors cursor-pointer"
        >
          <svg
            width="16"
            height="16"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <path d="m15 18-6-6 6-6" />
          </svg>
          <span>
            <FormattedMessage id="mt.fanhuigendan" />
          </span>
        </button>

        <ProForm onFinish={onFinish} submitter={false} form={form}>
          <div className="rounded-2xl border border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] shadow-[0_12px_32px_-16px_rgba(15,23,42,0.12)] overflow-hidden">
            {/* Card Header */}
            <div className="px-6 sm:px-8 py-6 border-b border-[#f1f5f9] dark:border-[#262c33] bg-[#fafbfc] dark:bg-[#161a1e] flex items-center gap-4">
              <div className="w-[52px] h-[52px] rounded-2xl bg-[#ecfccb] text-[#3f6212] border border-[#d9f99d] dark:bg-[#222830] dark:text-[#baf640] dark:border-[#303842] flex items-center justify-center shrink-0">
                <svg
                  width="24"
                  height="24"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="1.9"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                >
                  <path d="M12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2Z" />
                </svg>
              </div>
              <div className="flex flex-col gap-1 min-w-0">
                <span className="font-bold text-[#111827] dark:text-[#f8fafc] text-xl leading-7">
                  <FormattedMessage id="mt.daidanjiaoyiyuanshenqing" />
                </span>
                <span className="text-xs sm:text-sm text-[#64748b] dark:text-[#94a3b8]">
                  <FormattedMessage id="mt.liangbuwancheng" />
                </span>
              </div>
            </div>

            {/* Form Body */}
            <div className="px-6 sm:px-8 py-6 flex flex-col gap-5">
              {/* 头像 & 名称 */}
              <div className="flex flex-col sm:flex-row items-start gap-5">
                <div className="hide-form-item shrink-0">
                  <AvatarUpload onChange={onAvatarChange} />
                  <ProFormText
                    name="imageUrl"
                    rules={[
                      {
                        required: true,
                        message: intl.formatMessage({ id: 'mt.qingshangchuantouxiang' })
                      }
                    ]}
                  />
                </div>
                <div className="flex flex-col gap-2 flex-1 w-full">
                  <span className="text-sm font-medium text-[#111827] dark:text-[#f3f4f6]">
                    <FormattedMessage id="mt.mingcheng" />
                  </span>
                  <ProFormText
                    name="projectName"
                    allowClear={false}
                    fieldProps={{
                      size: 'large',
                      style: {
                        height: 42
                      },
                      count: {
                        show: true,
                        max: 10
                      },
                      placeholder: placeholderName
                    }}
                    rules={[
                      {
                        required: true,
                        message: intl.formatMessage({ id: 'common.qingshuru' })
                      },
                      {
                        pattern: /^.{1,10}$/,
                        message: intl.formatMessage({ id: 'mt.qingxianzhizaishigezifuyinei' })
                      }
                    ]}
                  />
                  <span className="text-xs text-[#64748b] dark:text-[#94a3b8]">
                    <FormattedMessage id="mt.touxiangdaxiao" />
                  </span>
                </div>
              </div>

              {/* 带单账户 */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 w-full">
                <div className="flex flex-col gap-2">
                  <span className="text-sm font-medium text-[#111827] dark:text-[#f3f4f6]">
                    <FormattedMessage id="mt.daidanzhanghuleixing" />
                  </span>
                  <ProFormSelect
                    name="accountGroupId"
                    placeholder={intl.formatMessage({ id: 'mt.xuanzezhuanruzhanghao' })}
                    options={accountTypes}
                    rules={[
                      {
                        required: true,
                        message: intl.formatMessage({ id: 'common.qingxuanze' })
                      }
                    ]}
                    fieldProps={{
                      style: {
                        height: 42
                      },
                      open: openAccountGroup,
                      onDropdownVisibleChange: (visible) => setOpenAccountGroup(visible),
                      suffixIcon: <SelectSuffixIcon opacity={0.5} />,
                      showSearch: false,
                      labelRender: (val) => (
                        <span className="flex flex-row items-center justify-between max-w-full">
                          <span className="text-sm !font-dingpro-medium">{val.label}</span>
                        </span>
                      ),
                      optionRender: (item) => (
                        <span className={classNames('flex flex-row items-center justify-between max-w-full')}>
                          <span className="text-sm !font-dingpro-medium">{item.label}</span>
                        </span>
                      ),
                      optionLabelProp: 'label'
                    }}
                  />
                </div>
                <div className="flex flex-col gap-2">
                  <span className="text-sm font-medium text-[#111827] dark:text-[#f3f4f6]">
                    <FormattedMessage id="mt.daidanzhanghu" />
                  </span>
                  <ProFormSelect
                    name="tradeAccountId"
                    rules={[
                      {
                        required: true,
                        message: intl.formatMessage({ id: 'common.qingxuanze' })
                      }
                    ]}
                    fieldProps={{
                      style: {
                        height: 42
                      },
                      suffixIcon: (
                        <div className="flex items-center gap-1.5">
                          <span className="w-[1px] h-[11px] bg-gray-260" />
                          <span className="text-primary text-xs sm:text-sm !font-dingpro-medium tabular-nums">
                            {formatNum(money, { precision: 2 })} {SOURCE_CURRENCY}
                          </span>
                        </div>
                      ),
                      labelRender: (val) => {
                        const item = accountList.find((item) => String(item.id) === String(val.value))

                        return (
                          <>
                            {item && (
                              <span className="flex flex-row items-center justify-between">
                                <span>{item.id}</span>
                              </span>
                            )}
                          </>
                        )
                      },
                      optionRender: (option) => {
                        const item = option?.data || {}

                        return (
                          <span className="flex flex-row items-center justify-between">
                            <span>{item.id}</span>
                            <div className="flex items-center gap-1.5">
                              <span className="w-[1px] h-[11px] bg-gray-260" />
                              <span className="text-sm !font-dingpro-medium tabular-nums">
                                {!Number(item.money) ? '0.00' : formatNum(item.money, { precision: 2 })} {SOURCE_CURRENCY}
                              </span>
                            </div>
                          </span>
                        )
                      }
                    }}
                    placeholder={`${intl.formatMessage({ id: 'common.qingxuanze' })}${intl.formatMessage({ id: 'mt.daidanzhanghu' })}`}
                    options={accounts}
                  />
                </div>
              </div>

              {/* 介绍 */}
              <div className="flex flex-col gap-2 w-full">
                <span className="text-sm font-medium text-[#111827] dark:text-[#f3f4f6]">
                  <FormattedMessage id="mt.jieshao" />
                </span>
                <ProFormTextArea
                  name="desc"
                  rules={[
                    {
                      required: true,
                      message: intl.formatMessage({ id: 'common.qingshuru' })
                    }
                  ]}
                  fieldProps={{
                    rows: 4,
                    maxLength: 200,
                    placeholder: intl.formatMessage({ id: 'common.qingshuru' }),
                    count: {
                      show: true,
                      max: 200
                    }
                  }}
                />
              </div>

              {/* 合约交易证明 */}
              <div className="hide-form-item flex flex-col gap-2 w-full">
                <span className="text-sm font-medium text-[#111827] dark:text-[#f3f4f6]">
                  <FormattedMessage id="mt.heyuejiaoyizhengming" />
                  <span className="text-[#64748b] dark:text-[#94a3b8] font-normal ml-1">
                    <FormattedMessage id="mt.kexuan" />
                  </span>
                </span>
                <ContractUpload onChange={(p) => onContractChange(p)} maxCount={maxCount} />
                <ProFormText name="contractProof" />
                <span className="text-xs text-[#64748b] dark:text-[#94a3b8]">
                  <FormattedMessage id="mt.heyuejiaoyizhengmingtishi" values={{ name: brandName }} />
                </span>
              </div>
            </div>

            {/* Card Footer */}
            <div className="px-6 sm:px-8 py-5 border-t border-[#f1f5f9] dark:border-[#262c33] bg-[#fafbfc] dark:bg-[#161a1e] flex flex-col gap-4">
              <Radio.Group value={read}>
                <Radio onClick={onClickRadio} value={1}>
                  <span className="text-xs sm:text-sm text-[#475569] dark:text-[#cbd5e1]">
                    <FormattedMessage
                      id="mt.yuedubingtingyu"
                      values={{
                        fuwu: (
                          <span
                            className="underline underline-offset-2 text-[#111827] dark:text-[#f8fafc] font-medium cursor-pointer"
                            onClick={(e) => {
                              e.preventDefault()
                            }}
                          >
                            <FormattedMessage id="mt.fuwutiaokuan" />
                          </span>
                        ),
                        yinsi: (
                          <span
                            className="underline underline-offset-2 text-[#111827] dark:text-[#f8fafc] font-medium cursor-pointer"
                            onClick={(e) => {
                              e.preventDefault()
                            }}
                          >
                            {brandName}
                            <FormattedMessage id="mt.yinsizhengceshengming" />
                          </span>
                        )
                      }}
                    />
                  </span>
                </Radio>
              </Radio.Group>
              <button
                type="submit"
                disabled={submitting}
                className="w-full h-12 rounded-xl border-0 bg-[#baf640] hover:bg-[#cbfa66] disabled:opacity-65 disabled:cursor-not-allowed text-[#111618] font-bold text-[15px] cursor-pointer shadow-[0_6px_16px_-6px_rgba(186,246,64,0.45)] transition-all flex items-center justify-center gap-2"
              >
                {submitting && <BubbleSpinner size={18} />}
                <FormattedMessage id="mt.tijiaoshenqing" />
              </button>
            </div>
          </div>
        </ProForm>
      </div>
    </div>
  )
}
