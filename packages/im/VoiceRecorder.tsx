import React, { useEffect, useRef, useState } from '@/im/runtime'
import { attachmentLimit } from './client'

export function VoiceRecorder({
  locale,
  busy,
  onFile,
  onActive,
  onError
}: {
  locale: string
  busy: boolean
  onFile: (file: File) => void
  onActive: (value: boolean) => void
  onError: (message: string) => void
}) {
  const zh = locale.startsWith('zh')
  const [state, setState] = useState<'idle' | 'opening' | 'recording'>('idle')
  const [seconds, setSeconds] = useState(0)
  const recorder = useRef<MediaRecorder>()
  const stream = useRef<MediaStream>()
  const generation = useRef(0)
  const alive = useRef(false)
  function release() {
    stream.current?.getTracks().forEach((track) => track.stop())
    stream.current = undefined
  }
  function cancel() {
    generation.current++
    if (recorder.current?.state === 'recording') recorder.current.stop()
    release()
    if (alive.current) setState('idle')
    onActive(false)
  }
  useEffect(() => {
    alive.current = true
    return () => {
      alive.current = false
      cancel()
    }
  }, [])
  useEffect(() => {
    if (state !== 'recording') return
    const start = Date.now()
    const interval = setInterval(() => setSeconds(Math.floor((Date.now() - start) / 1000)), 500)
    return () => clearInterval(interval)
  }, [state])
  async function start() {
    if (!navigator.mediaDevices?.getUserMedia || typeof MediaRecorder === 'undefined') {
      onError(
        zh
          ? '此浏览器无法录音，请使用 HTTPS 或本机地址打开，也可选择音频文件。'
          : 'Recording requires a supported browser on HTTPS or localhost. You can also attach an audio file.'
      )
      return
    }
    const token = ++generation.current
    onActive(true)
    setState('opening')
    onError('')
    try {
      const mic = await navigator.mediaDevices.getUserMedia({ audio: true })
      if (token !== generation.current) {
        mic.getTracks().forEach((track) => track.stop())
        return
      }
      stream.current = mic
      const mime = ['audio/webm;codecs=opus', 'audio/mp4', 'audio/ogg;codecs=opus'].find((type) => MediaRecorder.isTypeSupported(type))
      const rec = new MediaRecorder(mic, { ...(mime ? { mimeType: mime } : {}), audioBitsPerSecond: 48000 })
      recorder.current = rec
      const chunks: Blob[] = []
      let size = 0
      rec.ondataavailable = (e) => {
        if (token !== generation.current || !e.data.size) return
        size += e.data.size
        if (size > attachmentLimit) {
          cancel()
          onError(zh ? '录音超过 5 MB，请缩短后重录。' : 'Recording exceeds 5 MB. Please record a shorter message.')
        } else chunks.push(e.data)
      }
      rec.onerror = () => {
        if (token === generation.current) {
          cancel()
          onError(zh ? '录音中断，请重试。' : 'Recording interrupted. Please try again.')
        }
      }
      rec.onstop = () => {
        if (token !== generation.current) return
        release()
        onActive(false)
        setState('idle')
        if (!size) {
          onError(zh ? '未录到声音，请重试。' : 'Empty recording. Please try again.')
          return
        }
        const type = (rec.mimeType || chunks[0].type).split(';')[0]
        const ext = type.includes('mp4') ? 'm4a' : type.includes('ogg') ? 'ogg' : 'webm'
        onFile(new File(chunks, 'voice-' + Date.now() + '.' + ext, { type }))
      }
      rec.start(250)
      setSeconds(0)
      setState('recording')
    } catch (error) {
      if (token !== generation.current) return
      cancel()
      const denied = (error as Error).name === 'NotAllowedError'
      onError(
        denied
          ? zh
            ? '请允许使用麦克风后再录音。'
            : 'Allow microphone access to record.'
          : zh
          ? '麦克风不可用，请检查设备。'
          : 'Check your microphone and try again.'
      )
    }
  }
  return (
    <>
      {state === 'idle' && (
        <button type="button" disabled={busy} onClick={start}>
          {zh ? '录音' : 'Record voice'}
        </button>
      )}
      {state === 'opening' && <small>{zh ? '等待麦克风…' : 'Waiting for microphone…'}</small>}
      {state === 'recording' && (
        <button
          type="button"
          onClick={() => {
            if (recorder.current?.state === 'recording') recorder.current.stop()
          }}
        >
          {zh ? '结束录音' : 'Finish recording'} · {Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2, '0')}
        </button>
      )}
      {state !== 'idle' && (
        <button type="button" onClick={cancel}>
          {zh ? '取消' : 'Cancel'}
        </button>
      )}
    </>
  )
}

export function VoicePreview({ file }: { file: File }) {
  const [src, setSrc] = useState('')
  useEffect(() => {
    const url = URL.createObjectURL(file)
    setSrc(url)
    return () => URL.revokeObjectURL(url)
  }, [file])
  return src ? <audio controls preload="metadata" src={src} /> : null
}
