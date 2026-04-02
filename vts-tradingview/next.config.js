/** @type {import('next').NextConfig} */
let nextConfig = {
  // 环境变量 https://nextjs.org/docs/pages/api-reference/next-config-js/env
  env: {
    APP_ENV: process?.env?.APP_ENV || '',
    PLATFORM: process?.env?.PLATFORM || '',
    APP_MODE: process?.env?.APP_MODE || '',
  },
  reactStrictMode: false,
  trailingSlash: false,
  // 导出目录
  distDir: 'dist',
  // 配置跨域代理
  async rewrites() {
    return process.env.NODE_ENV === 'development'
      ? [
          // 获取k线历史数据接口转发
          {
            source: '/api/:path*',
            destination: `${process.env.MEXT_PUBLIC_BASE_URL}/api/:path*`
          }
        ]
      : []
  }
}

if(process.env.APP_MODE === '1') {
  // APP离线包中 使用相对路径加载
  nextConfig.assetPrefix = './'
}

if (process.env.NODE_ENV === 'production') {
  // 启用静态导出
  nextConfig.output = 'export'
}

module.exports = nextConfig
