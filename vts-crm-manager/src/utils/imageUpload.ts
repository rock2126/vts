import { Base64 } from 'js-base64'

import { getEnv } from '@/env'
import { fileUpload } from '@/services/api/common'
import { STORAGE_GET_TOKEN, STORAGE_GET_USER_INFO } from '@/utils/storage'

export function uploadResult(response: any) {
  const data = response?.data
  if (response?.success === false || (response?.code !== null && response?.code !== undefined && response.code !== 200) || !data?.name) {
    throw new Error(response?.msg || response?.message || '图片上传失败，请重试')
  }
  return { ...data, link: `${getEnv().imgDomain}${data.name}` } as Common.UploadResult
}

export async function uploadImage(file: Blob) {
  const form = new FormData()
  form.append('file', file)
  return uploadResult(await fileUpload(form))
}

export const imageUploadRequest = async ({ file, onSuccess, onError }: any) => {
  try {
    const data = await uploadImage(file)
    onSuccess?.({ success: true, code: 200, data })
  } catch (error) {
    onError?.(error)
  }
}

export async function storedImageSource(source: string, signal?: AbortSignal): Promise<string> {
  if (!source || source.startsWith('blob:') || source.startsWith('data:')) return source
  const parsed = new URL(source, window.location.origin)
  // Existing external image services and bundled public icons retain their own URLs.
  if (parsed.origin !== window.location.origin || !parsed.pathname.startsWith('/trade/')) return source
  const name = decodeURIComponent(parsed.pathname.slice('/trade/'.length))
  if (/^upload\/(symbol|datasource|payment)\//.test(name)) return source
  if (!name) return ''
  const user = STORAGE_GET_USER_INFO() as User.UserInfo
  const env = getEnv()
  const response = await fetch(`/api/blade-resource/oss/endpoint/image?fileName=${encodeURIComponent(name)}`, {
    signal,
    headers: {
      'Blade-Auth': `${user?.token_type || 'Bearer'} ${STORAGE_GET_TOKEN() || ''}`,
      Authorization: `Basic ${Base64.encode(`${env.CLIENT_ID}:${env.CLIENT_SECRET}`)}`
    }
  })
  if (!response.ok) throw new Error('图片暂时无法预览，请重新上传')
  return URL.createObjectURL(await response.blob())
}
