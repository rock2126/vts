import { uploadImage } from '@/utils/imageUpload'

export const upload = async ({ file }: { file: Blob }) => ({ data: await uploadImage(file) })
