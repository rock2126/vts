import { FormattedMessage } from '@umijs/max'
import { Button, Result } from 'antd'
import React from 'react'

import { useEnv } from '@/context/envProvider'
import { push } from '@/utils/navigator'

const NoFoundPage: React.FC = () => {
  const { isPc } = useEnv()
  return (
    <Result
      status="404"
      title="404"
      subTitle={<FormattedMessage id="ui.notFound" />}
      extra={
        <Button
          type="primary"
          onClick={() => {
            // @ts-ignore
            if (window.ReactNativeWebView) {
              // @ts-ignore
              window.ReactNativeWebView.postMessage(
                JSON.stringify({
                  type: 'home'
                })
              )
            } else {
              push(isPc ? '/' : '/app/quote')
            }
          }}
        >
          <FormattedMessage id="ui.home" />
        </Button>
      }
    />
  )
}

export default NoFoundPage
