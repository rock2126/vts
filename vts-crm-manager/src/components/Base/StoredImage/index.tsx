import { Image, ImageProps } from 'antd'
import { useEffect, useState } from 'react'

import { storedImageSource } from '@/utils/imageUpload'

export default function StoredImage({ src, preview = false, fallback, ...props }: ImageProps) {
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
        .catch(() => {
          if (!controller.signal.aborted && fallback) {
            setUrl(fallback)
          }
        })
    else if (fallback) {
      setUrl(fallback)
    }
    return () => {
      controller.abort()
      if (objectUrl) URL.revokeObjectURL(objectUrl)
    }
  }, [src, fallback])
  return <Image {...props} src={url} fallback={fallback} preview={preview} />
}
