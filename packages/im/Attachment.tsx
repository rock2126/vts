import React, { useEffect, useRef, useState } from '@/im/runtime'
import { api, fetchAttachment, type Attachment, type Scope } from './client'
import { attachmentLabels } from './copy'

export function AttachmentView({
  file,
  scope,
  path,
  locale,
  received
}: {
  file: Attachment
  scope: Scope
  path: string
  locale: string
  received: boolean
}) {
  const t = attachmentLabels(locale)
  const zh = locale.startsWith('zh')
  const [transcribing, setTranscribing] = useState(false)
  const [transcript, setTranscript] = useState('')
  const [sttError, setSttError] = useState('')
  const sttGeneration = useRef(0)
  const timer = useRef<ReturnType<typeof setTimeout>>()
  useEffect(
    () => () => {
      sttGeneration.current++
      clearTimeout(timer.current)
    },
    [path, scope, received]
  )
  function convert() {
    const generation = ++sttGeneration.current
    setTranscribing(true)
    setSttError('')
    async function poll(start: boolean) {
      try {
        const result = await api<{ state: string; text: string | null }>(scope, path + '/transcript' + (start ? '?retry=true' : ''), 'POST')
        if (generation !== sttGeneration.current) return
        if (result.state === 'PENDING') {
          timer.current = setTimeout(() => poll(false), 1800)
          return
        }
        if (result.state === 'UNSUPPORTED') {
          setSttError(zh ? '当前聊天模型未能识别音频，可播放原语音。' : 'The chat model could not recognize audio. You can play the recording.')
          setTranscribing(false)
          return
        }
        if (result.state !== 'READY' || !result.text) throw Error('STT_FAILED')
        setTranscript(result.text)
      } catch {
        if (generation !== sttGeneration.current) return
        setSttError(zh ? '暂时无法转写，可稍后重试。' : 'Transcription unavailable. Try again.')
      }
      setTranscribing(false)
    }
    void poll(true)
  }
  const [preview, setPreview] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const localUrl = useRef('')
  const controller = useRef<AbortController>()
  useEffect(
    () => () => {
      controller.current?.abort()
      if (localUrl.current) URL.revokeObjectURL(localUrl.current)
    },
    [path, scope]
  )
  async function open(download: boolean) {
    if (busy) return
    const abort = new AbortController()
    controller.current = abort
    setBusy(true)
    setError('')
    try {
      if (!localUrl.current) {
        const blob = await fetchAttachment(scope, path, abort.signal)
        if (abort.signal.aborted) return
        localUrl.current = URL.createObjectURL(blob)
      }
      if (download) {
        const a = document.createElement('a')
        a.href = localUrl.current
        a.download = file.name
        document.body.appendChild(a)
        a.click()
        a.remove()
      } else setPreview(localUrl.current)
    } catch (e) {
      if (!abort.signal.aborted) setError((e as Error).message)
    } finally {
      if (!abort.signal.aborted) setBusy(false)
    }
  }
  return (
    <div className="im-file">
      <strong>{file.name}</strong> <small>{Math.ceil(file.size / 1024)} KB</small>
      <div>
        {file.mediaType.startsWith('audio/') && !preview && (
          <button disabled={busy} onClick={() => open(false)}>
            {locale.startsWith('zh') ? '播放语音' : 'Play voice'}
          </button>
        )}
        {file.mediaType.startsWith('image/') && !preview && (
          <button disabled={busy} onClick={() => open(false)}>
            {t.preview}
          </button>
        )}
        {file.mediaType.startsWith('audio/') && received && !transcript && (
          <button disabled={transcribing} onClick={convert}>
            {transcribing ? (zh ? '转写中…' : 'Transcribing…') : zh ? '转文字' : 'Transcribe'}
          </button>
        )}
        <button disabled={busy} onClick={() => open(true)}>
          {t.download}
        </button>
      </div>
      {preview && file.mediaType.startsWith('audio/') && <audio controls autoPlay src={preview} />}
      {preview && file.mediaType.startsWith('image/') && <img src={preview} alt={file.name} />}
      {transcript && <p aria-live="polite">{transcript}</p>}
      {sttError && <small role="alert">{sttError}</small>}
      {error && <small role="alert">{error}</small>}
    </div>
  )
}
