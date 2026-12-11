import { PageLoading } from '@ant-design/pro-components'
import { ConfigProvider, theme as antdTheme } from 'antd'

import BubbleSpinner from '@/components/Base/BubbleSpinner'
import { STORAGE_GET_THEME } from '@/utils/storage'

// 全局加载组件
// Umi 4 默认 按页分包 ，从而在页面切换时存在加载过程，通过该文件来配置加载动画
export default () => {
  const isDark = STORAGE_GET_THEME() === 'dark'
  return (
    <ConfigProvider
      theme={{
        algorithm: isDark ? antdTheme.darkAlgorithm : antdTheme.defaultAlgorithm,
        token: {
          colorPrimary: isDark ? '#3b82f6' : '#2563eb'
        }
      }}
    >
      <div
        style={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          background: isDark ? '#0b1120' : '#f8fafc'
        }}
      >
        <PageLoading indicator={<BubbleSpinner size={30} />} />
      </div>
    </ConfigProvider>
  )
}
