import { getIntl } from '@umijs/max'
import { useHover } from 'ahooks'
import { GetProp, message, Upload, UploadProps } from 'antd'
import classNames from 'classnames'
import { useEffect, useRef, useState } from 'react'

import BubbleSpinner from '@/components/Base/BubbleSpinner'
import StoredImage from '@/components/Base/StoredImage'
import { imageUploadRequest } from '@/utils/imageUpload'

type FileType = Parameters<GetProp<UploadProps, 'beforeUpload'>>[0]

const beforeUpload = (file: FileType) => {
  const isAllowedImage = ['image/jpeg', 'image/png', 'image/jpg', 'image/webp'].includes(file.type)
  if (!isAllowedImage) {
    message.error(getIntl().formatMessage({ id: 'copy.imageFormat' }))
    return Upload.LIST_IGNORE
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    message.error(getIntl().formatMessage({ id: 'copy.imageSize' }, { size: 2 }))
    return Upload.LIST_IGNORE
  }
  return true
}

export const AvatarUpload = ({
  defaultImageUrl,
  onChange,
  width = 112,
  height = 113
}: {
  defaultImageUrl?: string
  onChange: (p: any) => void
  width?: number
  height?: number
}) => {
  const [loading, setLoading] = useState(false)
  const [imageUrl, setImageUrl] = useState<string>(defaultImageUrl || '')

  useEffect(() => {
    setImageUrl(defaultImageUrl || '')
  }, [defaultImageUrl])

  const handleChange: UploadProps['onChange'] = (info) => {
    if (info.file.status === 'uploading') {
      setLoading(true)
      return
    }
    if (info.file.status === 'done') {
      setLoading(false)
      const data = info.file.response?.data
      if (data?.link) {
        setImageUrl(data.link)
        onChange?.(data)
      } else {
        message.error(getIntl().formatMessage({ id: 'common.shangchuanshibai' }))
      }
      return
    }
    if (info.file.status === 'error') {
      setLoading(false)
      message.error(info.file.error?.message || getIntl().formatMessage({ id: 'common.shangchuanshibai' }))
    }
  }

  const hoverRef = useRef(null)
  const isHovering = useHover(hoverRef)

  return (
    <Upload
      name="file"
      accept="image/png,image/jpeg,image/jpg,image/webp"
      showUploadList={false}
      customRequest={imageUploadRequest}
      beforeUpload={beforeUpload}
      onChange={handleChange}
    >
      <div className="flex relative items-center justify-center cursor-pointer" ref={hoverRef}>
        <div
          className={classNames(
            'relative flex items-center justify-center rounded-2xl bg-[#f8fafc] dark:bg-[#161a1e] border overflow-hidden transition-colors',
            imageUrl ? 'border-[#e2e8f0] dark:border-[#2f3844]' : 'border-dashed border-[#cbd5e1] dark:border-[#333c49]',
            isHovering && 'border-[#14171a] dark:border-[#baf640]'
          )}
          style={{
            width,
            height
          }}
        >
          {imageUrl && (
            <StoredImage src={imageUrl} alt="avatar" preview={false} width={width} height={height} className="object-cover w-full h-full" />
          )}

          {(loading || isHovering || !imageUrl) && (
            <div
              className={classNames(
                'absolute inset-0 flex flex-col items-center justify-center gap-1.5 transition-opacity',
                imageUrl
                  ? 'bg-black/50 text-white opacity-100'
                  : 'bg-transparent text-[#64748b] dark:text-[#94a3b8] hover:text-[#111827] dark:hover:text-[#f8fafc]'
              )}
            >
              {loading ? (
                <BubbleSpinner size={26} />
              ) : (
                <>
                  <svg
                    width="22"
                    height="22"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  >
                    <path d="M12 16V4" />
                    <path d="m7 9 5-5 5 5" />
                    <path d="M4 16v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-2" />
                  </svg>
                  <span className="text-xs font-medium">{imageUrl ? '更换头像' : '上传头像'}</span>
                </>
              )}
            </div>
          )}
        </div>
      </div>
    </Upload>
  )
}
