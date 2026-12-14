import React, { useEffect, useRef, useState } from '@/im/runtime'
import { voiceLabels } from './copy'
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
  const labels = voiceLabels(locale)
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
      onError(labels.unsupported)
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
          onError(labels.tooLarge)
        } else chunks.push(e.data)
      }
      rec.onerror = () => {
        if (token === generation.current) {
          cancel()
          onError(labels.interrupted)
        }
      }
      rec.onstop = () => {
        if (token !== generation.current) return
        release()
        onActive(false)
        setState('idle')
        if (!size) {
          onError(labels.empty)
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
      onError(denied ? labels.denied : labels.unavailable)
    }
  }
  return (
    <>
      {state === 'idle' && (
        <button type="button" disabled={busy} onClick={start}>
          {labels.record}
        </button>
      )}
      {state === 'opening' && <small>{labels.waiting}</small>}
      {state === 'recording' && (
        <button
          type="button"
          onClick={() => {
            if (recorder.current?.state === 'recording') recorder.current.stop()
          }}
        >
          {labels.finish} · {Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2, '0')}
        </button>
      )}
      {state !== 'idle' && (
        <button type="button" onClick={cancel}>
          {labels.cancel}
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
