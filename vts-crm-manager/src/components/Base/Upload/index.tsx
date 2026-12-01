import { Upload as AntdUpload, UploadProps } from 'antd'
import { Base64 } from 'js-base64'
import React from 'react'

import { getEnv } from '@/env'
import { imageUploadRequest, storedImageSource } from '@/utils/imageUpload'
import { STORAGE_GET_TOKEN, STORAGE_GET_USER_INFO } from '@/utils/storage'

type IProps = UploadProps & {
  children?: React.ReactNode
}

export default function Upload({ children, ...res }: IProps) {
  const userInfo = STORAGE_GET_USER_INFO() as User.UserInfo
  const token = STORAGE_GET_TOKEN() || ''
  const ENV = getEnv()

  return (
    <AntdUpload
      customRequest={imageUploadRequest}
      headers={{
        Authorization: `Basic ${Base64.encode(`${ENV.CLIENT_ID}:${ENV.CLIENT_SECRET}`)}`,
        'Blade-Auth': `${userInfo.token_type} ${token}`
      }}
      accept="image/png, image/jpeg, image/jpg, image/gif,image/webp"
      {...res}
      onChange={async (info) => {
        if (info.file.status === 'done' && info.file.response?.data?.name) {
          try {
            const source = `${ENV.imgDomain}${info.file.response.data.name}`
            const url = await storedImageSource(source)
            info.file.url = url
            info.file.thumbUrl = url
          } catch {
            info.file.status = 'error'
          }
        }
        res.onChange?.(info)
      }}
    >
      {children}
    </AntdUpload>
  )
}
