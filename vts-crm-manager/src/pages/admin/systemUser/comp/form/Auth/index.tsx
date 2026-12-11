import { CopyOutlined } from '@ant-design/icons'
import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { Form, Popconfirm, Spin } from 'antd'
import { QRCodeCanvas } from 'qrcode.react'
import { forwardRef, useEffect, useImperativeHandle, useState } from 'react'

import Button from '@/components/Base/Button'
import CodeInput from '@/components/Base/CodeInput'
import useAuthenticator from '@/hooks/useAuthenticator'
import { copyContent } from '@/utils'

type IProps = {
  style?: React.CSSProperties
  onFieldsChange?: (changedFields: any, allFields: any) => void
  onValuesChange?: (values: any) => void
  initialValues?: Manager.ListItem
}

export default forwardRef(({ style, onFieldsChange, onValuesChange, initialValues }: IProps, ref) => {
  const intl = useIntl()
  const { initialState } = useModel('@@initialState')
  const [formData, setFormData] = useState<any>({})
  const [form] = Form.useForm()
  const [code, setCode] = useState('')
  const id = initialValues?.id
  const isAdd = !id
  const userId = initialValues?.userId as string
  const isSelf = !userId || String(userId) === String(initialState?.currentUser?.user_id || '')

  const { onSubmit, onCheckUserAuth, scretInfo, isBindGoogleAuth, loading, submitting, error } = useAuthenticator({
    userId,
    code,
    requireUnbindCode: isSelf
  })

  useImperativeHandle(ref, () => {
    return form
  })

  useEffect(() => {
    // 创建谷歌验证码
    // 是否已绑定谷歌验证码
    if (userId) {
      onCheckUserAuth()
    }
  }, [userId])

  const handleChangeCode = (value: string) => {
    setCode(value)
  }

  return (
    <Form
      onFinish={async (values) => {
        // console.log('onFinish values', values)
      }}
      onFinishFailed={(errorInfo) => {
        // console.log('onFinishFailed', errorInfo)
      }}
      onValuesChange={async (values) => {
        const newValues = { ...formData, ...values }
        setFormData(newValues)
        onValuesChange?.(newValues)
      }}
      onFieldsChange={(changedFields, allFields) => {
        onFieldsChange?.(changedFields, allFields)
      }}
      initialValues={initialValues}
      form={form}
      layout="vertical"
      style={style}
    >
      <Spin spinning={loading}>
        <div className="flex flex-row gap-x-[50px] w-full items-center">
          <img src="/img/auth2.png" className="size-[78px]" />
          <div className="w-full">
            {!isBindGoogleAuth && (
              <>
                <div
                  className="mb-2 cursor-pointer"
                  onClick={() => {
                    // 复制秘钥
                    copyContent(scretInfo?.secret as string)
                  }}
                >
                  <span className="pr-1 text-base font-pf-bold">
                    <FormattedMessage id="mt.miyao" />
                  </span>
                  <CopyOutlined style={{ fontSize: 16 }} />
                </div>
                <div className="text-sm">{scretInfo?.secret}</div>
                <div className="text-base font-pf-bold py-3">
                  <FormattedMessage id="mt.miyaoerweima" />
                </div>
              </>
            )}
            <div className="flex items-end justify-between gap-6">
              {!isBindGoogleAuth && scretInfo?.qrCode && (
                <div
                  style={{
                    background: '#ffffff',
                    padding: 10,
                    borderRadius: 12,
                    border: '1px solid var(--crm-border)',
                    lineHeight: 0
                  }}
                >
                  <QRCodeCanvas value={scretInfo.qrCode} size={142} fgColor="#000000" bgColor="#ffffff" level="M" includeMargin />
                </div>
              )}
              <div>
                {(!isBindGoogleAuth || isSelf) && (
                  <div className="my-6 flex items-center justify-center">
                    <CodeInput value={code} onChange={handleChangeCode} status={error ? 'error' : ''} />
                  </div>
                )}

                {isBindGoogleAuth ? (
                  <Popconfirm
                    title={intl.formatMessage({ id: 'mt.querenjiechubangdingma' })}
                    onConfirm={async () => {
                      const ok = await onSubmit()
                      if (ok) setCode('')
                    }}
                  >
                    <Button
                      danger
                      type="primary"
                      block
                      loading={submitting}
                      disabled={isSelf && code.trim().length < 6}
                      style={{ height: 40, fontWeight: 600, fontSize: 15 }}
                    >
                      <FormattedMessage id="mt.jiechubangding" />
                    </Button>
                  </Popconfirm>
                ) : (
                  <Button
                    type="primary"
                    block
                    loading={submitting}
                    disabled={code.trim().length < 6}
                    style={{ height: 40, fontWeight: 600, fontSize: 15 }}
                    onClick={async () => {
                      const ok = await onSubmit()
                      if (ok) setCode('')
                    }}
                  >
                    <FormattedMessage id="mt.bangdinggugeyanzhengma" />
                  </Button>
                )}
              </div>
            </div>
          </div>
        </div>
      </Spin>
    </Form>
  )
})
