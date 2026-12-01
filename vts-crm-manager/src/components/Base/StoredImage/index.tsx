import { Image, ImageProps } from 'antd'
import { useEffect, useState } from 'react'

import { storedImageSource } from '@/utils/imageUpload'

export default function StoredImage({ src, preview = false, ...props }: ImageProps) {
  const [url, setUrl] = useState<string>()
  useEffect(() => {
    const controller = new AbortController()
    let objectUrl = ''
    setUrl(undefined)
    if (src)
      storedImageSource(src, controller.signal)
        .then((value) => {
          if (controller.signal.aborted) {
            if (value.startsWith('blob:') && value !== src) URL.revokeObjectURL(value)
            return
          }
          objectUrl = value.startsWith('blob:') && value !== src ? value : ''
          setUrl(value)
        })
        .catch(() => {})
    return () => {
      controller.abort()
      if (objectUrl) URL.revokeObjectURL(objectUrl)
    }
  }, [src])
  return <Image {...props} src={url} preview={preview} />
}
