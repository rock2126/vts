import { CheckCircleFilled, CopyOutlined, ReloadOutlined, SafetyCertificateOutlined } from '@ant-design/icons'
import { FormattedMessage, useIntl, useModel } from '@umijs/max'
import { Popconfirm, Spin, Tag } from 'antd'
import { QRCodeCanvas } from 'qrcode.react'
import { useEffect, useState } from 'react'

import Modal from '@/components/Admin/Modal'
import Button from '@/components/Base/Button'
import CodeInput from '@/components/Base/CodeInput'
import useAuthenticator from '@/hooks/useAuthenticator'
import { copyContent } from '@/utils'

type IProps = {
  trigger?: JSX.Element
  open: boolean
  onClose: () => void
}

function GoogleAuthModal({ open, onClose }: IProps) {
  const intl = useIntl()
  const zh = intl.locale.startsWith('zh')
  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const userId = currentUser?.user_id as string
  const [code, setCode] = useState('')
  const [isOpen, setIsOpen] = useState(false)
  const { onSubmit, onCheckUserAuth, onRefreshScret, scretInfo, isBindGoogleAuth, loading, submitting, error, setError } = useAuthenticator(
    { code, requireUnbindCode: true }
  )

  const handleChangeCode = (value: string) => {
    setCode(value)
    if (error) setError(false)
  }

  const handleSubmit = async () => {
    const ok = await onSubmit()
    if (ok) {
      setCode('')
    }
  }

  useEffect(() => {
    if (isOpen) {
      setCode('')
      setError(false)
      onCheckUserAuth()
    }
  }, [isOpen, userId])

  useEffect(() => {
    setIsOpen(open)
  }, [open])

  return (
    <Modal
      open={isOpen}
      renderTitle={() => (
        <div className="w-full px-6 pb-4">
          <div className="flex items-center gap-2 text-lg text-primary font-semibold">
            <SafetyCertificateOutlined style={{ color: 'var(--color-brand-primary)' }} />
            <span>Google Authenticator</span>
            {isBindGoogleAuth && (
              <Tag color="success" icon={<CheckCircleFilled />} style={{ marginLeft: 4, borderRadius: 999 }}>
                <FormattedMessage id="mt.yiqiyong" />
              </Tag>
            )}
          </div>
          <div className="flex items-center justify-center pt-4">
            <img className="size-[68px]" src="/img/auth2.png" alt="Google Authenticator" />
          </div>
        </div>
      )}
      afterClose={() => {
        setCode('')
        setError(false)
        onClose?.()
      }}
      hiddenSubmitter
      width={500}
      showHeaderBg
    >
      <Spin spinning={loading}>
        <div className="w-full">
          {!isBindGoogleAuth ? (
            <>
              <div className="flex items-center justify-between mb-2">
                <span className="text-sm font-semibold text-primary">
                  <FormattedMessage id="mt.miyao" />
                </span>
                <button
                  type="button"
                  onClick={() => onRefreshScret()}
                  className="inline-flex items-center gap-1 text-xs cursor-pointer bg-transparent border-0"
                  style={{ color: 'var(--color-brand-primary)' }}
                >
                  <ReloadOutlined />
                  <span>{zh ? '刷新密钥' : 'Refresh key'}</span>
                </button>
              </div>
              <div
                className="flex items-center justify-between gap-3 px-3.5 py-2.5 rounded-lg mb-4 cursor-pointer"
                style={{
                  background: 'var(--crm-surface-subtle)',
                  border: '1px solid var(--crm-border)'
                }}
                onClick={() => {
                  if (scretInfo?.secret) {
                    copyContent(scretInfo.secret)
                  }
                }}
              >
                <span className="text-sm font-mono tracking-wider text-primary select-all">{scretInfo?.secret || '—'}</span>
                <CopyOutlined style={{ fontSize: 15, color: 'var(--color-brand-primary)', flexShrink: 0 }} />
              </div>

              <div className="text-sm font-semibold text-primary mb-3">
                <FormattedMessage id="mt.miyaoerweima" />
              </div>
              <div className="flex justify-center items-center mb-5">
                {scretInfo?.qrCode && (
                  <div
                    style={{
                      background: '#ffffff',
                      padding: 12,
                      borderRadius: 12,
                      border: '1px solid var(--crm-border)',
                      boxShadow: '0 2px 10px rgba(15, 23, 42, 0.08)',
                      lineHeight: 0
                    }}
                  >
                    <QRCodeCanvas value={scretInfo.qrCode} size={156} fgColor="#000000" bgColor="#ffffff" level="M" includeMargin />
                  </div>
                )}
              </div>

              <div
                className="rounded-lg px-3.5 py-3 mb-5 text-xs leading-relaxed text-secondary"
                style={{
                  background: 'var(--crm-surface-subtle)',
                  border: '1px solid var(--crm-border)'
                }}
              >
                <div className="mb-1">
                  <FormattedMessage id="mt.gugeyanzhengmatishi1" />
                </div>
                <div>
                  <FormattedMessage id="mt.gugeyanzhengmatishi2" />
                </div>
              </div>

              <div className="mb-5 flex items-center justify-center">
                <CodeInput value={code} onChange={handleChangeCode} status={error ? 'error' : ''} />
              </div>

              <Button
                type="primary"
                block
                loading={submitting}
                disabled={code.trim().length < 6}
                style={{ height: 42, fontWeight: 600, fontSize: 15 }}
                onClick={handleSubmit}
              >
                <FormattedMessage id="mt.bangdinggugeyanzhengma" />
              </Button>
            </>
          ) : (
            <>
              <div
                className="rounded-lg px-4 py-3.5 mb-5 text-sm text-secondary leading-relaxed"
                style={{
                  background: 'var(--crm-surface-subtle)',
                  border: '1px solid var(--crm-border)'
                }}
              >
                <div className="font-semibold text-primary mb-1">
                  {zh ? '当前账号已开启 Google Authenticator 二步验证' : 'Two-factor authentication is active'}
                </div>
                <div className="text-xs">
                  {zh
                    ? '为保障账号安全，解除绑定前请输入手机 Google Authenticator 当前显示的 6 位动态验证码。'
                    : 'Enter the current 6-digit code from your Google Authenticator app to unbind.'}
                </div>
              </div>

              <div className="mb-5 flex items-center justify-center">
                <CodeInput value={code} onChange={handleChangeCode} status={error ? 'error' : ''} />
              </div>

              <Popconfirm
                title={intl.formatMessage({ id: 'mt.querenjiechubangdingma' })}
                onConfirm={handleSubmit}
                disabled={code.trim().length < 6 || submitting}
              >
                <Button
                  danger
                  type="primary"
                  block
                  loading={submitting}
                  disabled={code.trim().length < 6}
                  style={{ height: 42, fontWeight: 600, fontSize: 15 }}
                >
                  <FormattedMessage id="mt.jiechubangding" />
                </Button>
              </Popconfirm>
            </>
          )}
        </div>
      </Spin>
    </Modal>
  )
}

export default GoogleAuthModal
