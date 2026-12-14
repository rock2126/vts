import { FormattedMessage } from '@umijs/max'

export type WebviewComponentProps = {
  onSuccess?: (params?: any) => void
  onDisabledChange?: (disabled: boolean) => void
}

export type WebviewComponentRef = {
  onSubmit: () => void
}

export default function WebviewPage() {
  return (
    <div>
      <FormattedMessage id="menu.withdrawal" />
    </div>
  )
}
