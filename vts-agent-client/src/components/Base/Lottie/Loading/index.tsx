import './index.less'

import { useIntl } from '@umijs/max'
import Lottie from 'lottie-react'
import { forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react'

import { observer } from 'mobx-react'
import { getEnv } from '@/env'
import Modal from '../../Modal'
import animationData from './loading.json'

type IProps = {
  width?: number
  height?: number
}

function Loading({ width = 400, height = 400 }: IProps) {
  const lottieRef = useRef(null)

  useEffect(() => {
    if (lottieRef.current) {
      // @ts-ignore
      lottieRef.current?.setSpeed(1)
    }
  }, [])

  return (
    <>
      {animationData && (
        <Lottie
          className={/^(lex|vts)$/i.test(getEnv().name || '') ? 'lex-loading' : undefined}
          animationData={animationData}
          renderer="svg"
          autoplay={true}
          loop={true}
          assetsPath="/platform/img/lottie/"
          style={{ width, height }}
          lottieRef={lottieRef}
        />
      )}
    </>
  )
}

export default observer(Loading)

export type ModalLoadingRef = {
  show: (before?: () => void) => void
  close: (after?: () => void) => void
}

export const ModalLoading = forwardRef(
  (
    { title, tips, open, width }: { width?: number; title?: React.ReactNode; tips?: React.ReactNode; open?: boolean },
    ref: React.Ref<ModalLoadingRef>
  ) => {
    const [isOpen, setIsOpen] = useState<any>(false)
    const intl = useIntl()
    const [loadedEnd, setLoadedEnd] = useState(false)

    // 暴露给父组件的方法
    useImperativeHandle(ref, () => {
      return {
        show: (before?: () => void) => {
          before?.()
          setIsOpen(true)
        },
        close: (after?: () => void) => {
          setIsOpen(false)
          after?.()
        }
      }
    })

    useEffect(() => {
      setIsOpen(open)
    }, [open])

    return (
      <Modal
        open={isOpen}
        width={width || 400}
        closable={false}
        maskClosable={false}
        footer={null}
        centered
        title={title}
        styles={{ content: { padding: 0 }, header: { paddingInline: 20, paddingTop: 20 } }}
      >
        <div className="relative -top-4">
          <Loading width={width} height={300} />
        </div>
        <div className="flex items-center justify-center text-secondary text-base relative -top-10 ">
          {tips}
          <span className="dot-ani" />
        </div>
      </Modal>
    )
  }
)
