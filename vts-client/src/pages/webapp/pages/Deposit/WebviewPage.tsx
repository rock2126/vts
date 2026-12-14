import { FormattedMessage } from '@umijs/max'

export type WebviewComponentProps = {
  onSuccess?: (params?: any) => void
  onDisabledChange?: (disabled: boolean) => void
}

export type WebviewComponentRef = {
  onSubmit: () => void
  onUpload: () => void
  onCancel: () => void
  download: () => void
}

export default function WebviewPage() {
  return (
    <div>
      <FormattedMessage id="menu.deposit" />
    </div>
  )
}
