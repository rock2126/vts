import { FormattedMessage, getIntl } from '@umijs/max'
import { GetProp, message, Upload, UploadFile, UploadProps } from 'antd'
import { useState } from 'react'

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
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    message.error(getIntl().formatMessage({ id: 'copy.imageSize' }, { size: 10 }))
    return Upload.LIST_IGNORE
  }
  return true
}

export default ({ onChange, maxCount = 3 }: { onChange: (p: UploadFile[]) => void; maxCount?: number }) => {
  const [fileList, setFileList] = useState<UploadFile[]>([])

  const syncDoneFiles = (list: UploadFile[]) => {
    const doneFiles = list.filter((item) => item.status === 'done' && item.url)
    onChange?.(doneFiles)
  }

  const handleChange: UploadProps['onChange'] = (info) => {
    const nextList: UploadFile[] = info.fileList.slice(-maxCount).map((file) => {
      const uploadedData = file.response?.data
      if (file.status === 'done' && uploadedData?.link) {
        return {
          ...file,
          name: uploadedData.originalName || file.name,
          url: uploadedData.link,
          thumbUrl: uploadedData.link
        }
      }
      return file
    })

    if (info.file.status === 'error') {
      message.error(info.file.error?.message || getIntl().formatMessage({ id: 'common.shangchuanshibai' }))
    }

    const cleanedList = nextList.filter((file) => file.status !== 'error')
    setFileList(cleanedList)
    syncDoneFiles(cleanedList)
  }

  const handleRemove = (uid: string) => {
    const nextList = fileList.filter((item) => item.uid !== uid)
    setFileList(nextList)
    syncDoneFiles(nextList)
  }

  const isUploading = fileList.some((item) => item.status === 'uploading')

  return (
    <div className="flex flex-col gap-3 w-full">
      {fileList.length < maxCount && (
        <Upload
          name="file"
          multiple
          accept="image/png,image/jpeg,image/jpg,image/webp"
          className="w-full [&_.ant-upload]:!w-full"
          showUploadList={false}
          fileList={fileList}
          maxCount={maxCount}
          customRequest={imageUploadRequest}
          beforeUpload={beforeUpload}
          onChange={handleChange}
        >
          <div className="flex items-center justify-center w-full cursor-pointer">
            <div className="flex flex-col items-center gap-2 justify-center w-full h-[116px] rounded-xl bg-[#f8fafc] dark:bg-[#161a1e] border border-dashed border-[#cbd5e1] dark:border-[#2f3844] text-[#64748b] dark:text-[#94a3b8] hover:border-[#14171a] dark:hover:border-[#baf640] hover:text-[#111827] dark:hover:text-[#f8fafc] transition-colors">
              {isUploading ? (
                <BubbleSpinner size={26} />
              ) : (
                <svg
                  width="24"
                  height="24"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="1.8"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                >
                  <path d="M12 16V4" />
                  <path d="m7 9 5-5 5 5" />
                  <path d="M4 16v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-2" />
                </svg>
              )}
              <span className="text-xs font-medium">
                <FormattedMessage id="mt.shangchuantupianhuotuozhuaifangru" /> ({fileList.length}/{maxCount})
              </span>
            </div>
          </div>
        </Upload>
      )}

      {fileList.length > 0 && (
        <div className="grid grid-cols-3 gap-3">
          {fileList.map((file) => (
            <div
              key={file.uid}
              className="relative h-[86px] rounded-xl border border-[#e2e8f0] dark:border-[#2b333d] bg-[#f8fafc] dark:bg-[#161a1e] overflow-hidden flex items-center justify-center"
            >
              {file.status === 'uploading' ? (
                <BubbleSpinner size={22} />
              ) : (
                <StoredImage src={file.url} alt={file.name} width="100%" height={86} preview className="object-cover w-full h-full" />
              )}
              <button
                type="button"
                aria-label={getIntl().formatMessage({ id: 'common.shanchu' })}
                onClick={() => handleRemove(file.uid)}
                className="absolute top-1.5 right-1.5 w-5 h-5 rounded-full border-0 bg-black/65 hover:bg-black/85 text-white flex items-center justify-center cursor-pointer text-xs leading-none"
              >
                ×
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
