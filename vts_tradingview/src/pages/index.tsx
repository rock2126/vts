import { observer } from 'mobx-react'
import dynamic from 'next/dynamic'
import Head from 'next/head'
import { useRouter } from 'next/router'
import Script from 'next/script'
import { useEffect, useState } from 'react'

import Loading from '@/components/loading'
import { symbolInfoArr, ThemeConst } from '@/components/Tradingview/constant'
import { useConfig } from '@/context/configProvider'
import { useStores } from '@/context/mobxProvider'
import { getEnv } from '@/env'
import { getInjectParams } from '@/utils/getInjectParams'
const Tradingview = dynamic(() => import('@/components/Tradingview').then((mod) => mod), { ssr: false })

export default observer(() => {
  const [error, showError] = useState(false)
  const [showChart, setShowChart] = useState(false)
  const [isScriptReady, setIsScriptReady] = useState(false)
  const { isMobile, isIpad } = useConfig()
  const { ws } = useStores()
  const { query } = useRouter()
  const loading = ws.loading

  const injectParams = getInjectParams()
  const params = {
    ...query,
    ...injectParams
  } as any

  useEffect(() => {
    if (params.symbolName) {
      // 展示图表
      setShowChart(true)
    }
  }, [params, isMobile])

  return (
    <>
      <Script
        src={`${process.env.APP_MODE === '1' ? '.' : ''}/static/datafeeds/udf/dist/bundle.js`}
        strategy="lazyOnload"
        onReady={() => {
          setIsScriptReady(true)
        }}
      />
      {params.symbolName && (
        <div
          style={{
            backgroundColor: params.theme === 'dark' ? ThemeConst.black : ThemeConst.white,
            height: '100vh'
          }}
        >
          {!showChart && loading && <Loading />}
          {isScriptReady && showChart && <Tradingview />}
        </div>
      )}
    </>
  )
})
