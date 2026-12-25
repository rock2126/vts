// https://umijs.org/config/
import { sentryWebpackPlugin } from '@sentry/webpack-plugin'
import { defineConfig } from '@umijs/max'
import CompressionPlugin from 'compression-webpack-plugin'
import { join } from 'path'
import { GenerateSW } from 'workbox-webpack-plugin'
import { DEFAULT_LOCALE } from '../src/constants/index'
import serverEnv from '../src/env/server'
import defaultSettings from './defaultSettings'
import proxy from './proxy'
import routes from './routes'
import dayjs from 'dayjs'
const { REACT_APP_ENV = 'dev' } = process.env

import { GitRevisionPlugin } from 'git-revision-webpack-plugin'

const gitRevisionPlugin = new GitRevisionPlugin({
  // https://www.npmjs.com/package/git-revision-webpack-plugin#configuration
  branch: true,
  commithashCommand: 'rev-parse --short HEAD' // 获取commit SHA的命令
})

const sentryRelease = process.env.SENTRY_RELEASE || gitRevisionPlugin.commithash() || undefined
const shouldUploadSentrySourceMaps =
  process.env.NODE_ENV === 'production' && Boolean(process.env.SENTRY_AUTH_TOKEN) && process.env.VTS_SKIP_SENTRY_UPLOAD !== '1'
const sentryEnvironment =
  process.env.SENTRY_ENVIRONMENT ||
  (process.env.NODE_ENV === 'production'
    ? process.env.REACT_APP_ENV === 'dev'
      ? 'production'
      : process.env.REACT_APP_ENV || 'production'
    : 'development')
const sentryTracesSampleRate = process.env.SENTRY_TRACES_SAMPLE_RATE || (process.env.NODE_ENV === 'production' ? '0.1' : '0')

export default defineConfig({
  base: '/',
  /**
   * @name 开启 hash 模式
   * @description 让 build 之后的产物包含 hash 后缀。通常用于增量发布和避免浏览器加载缓存。
   * @doc https://umijs.org/docs/api/config#hash
   */
  hash: true,

  plugins: [require.resolve('./plugins/prefetch.ts')],

  devtool: process.env.NODE_ENV === 'development' ? 'eval' : shouldUploadSentrySourceMaps ? 'hidden-source-map' : false,
  // 只设置 dev 阶段的 sourcemap
  // devtool: process.env.NODE_ENV === 'development' ?  'source-map' : 'eval' , // 启用sourcemap 结合 sentry 上传后会自动删除dist下的.map文件

  /**
   * @name 兼容性设置
   * @description 设置 ie11 不一定完美兼容，需要检查自己使用的所有依赖
   * @doc https://umijs.org/docs/api/config#targets
   */
  // targets: {
  //   ie: 11,
  // },
  /**
   * @name 路由的配置，不在路由中引入的文件不会编译
   * @description 只支持 path，component，routes，redirect，wrappers，title 的配置
   * @doc https://umijs.org/docs/guides/routes
   */
  // umi routes: https://umijs.org/docs/routing
  routes,
  /**
   * @name moment 的国际化配置
   * @description 如果对国际化没有要求，打开之后能减少js的包大小
   * @doc https://umijs.org/docs/api/config#ignoremomentlocale
   */
  ignoreMomentLocale: true,
  /**
   * @name 代理配置
   * @description 可以让你的本地服务器代理到你的服务器上，这样你就可以访问服务器的数据了
   * @see 要注意以下 代理只能在本地开发时使用，build 之后就无法使用了。
   * @doc 代理介绍 https://umijs.org/docs/guides/proxy
   * @doc 代理配置 https://umijs.org/docs/api/config#proxy
   */
  proxy: process.env.MOCK !== '1' ? proxy[REACT_APP_ENV as keyof typeof proxy] : undefined,
  /**
   * @name 快速热更新配置
   * @description 一个不错的热更新组件，更新时可以保留 state
   */
  fastRefresh: true,
  //============== 以下都是max的插件配置 ===============
  /**
   * @name 数据流插件
   * @@doc https://umijs.org/docs/max/data-flow
   */
  model: {},
  /**
   * 一个全局的初始数据流，可以用它在插件之间共享数据
   * @description 可以用来存放一些全局的数据，比如用户信息，或者一些全局的状态，全局初始状态在整个 Umi 项目的最开始创建。
   * @doc https://umijs.org/docs/max/data-flow#%E5%85%A8%E5%B1%80%E5%88%9D%E5%A7%8B%E7%8A%B6%E6%80%81
   */
  initialState: {},
  /**
   * @name layout 插件
   * @doc https://umijs.org/docs/max/layout-menu
   */
  title: serverEnv?.name,
  layout: {
    locale: true,
    ...defaultSettings
  },
  /**
   * @name moment2dayjs 插件
   * @description 将项目中的 moment 替换为 dayjs
   * @doc https://umijs.org/docs/max/moment2dayjs
   */
  moment2dayjs: {
    preset: 'antd',
    plugins: ['duration']
  },
  /**
   * @name 国际化插件
   * @doc https://umijs.org/docs/max/i18n
   */
  locale: {
    default: DEFAULT_LOCALE,
    antd: true,
    // default true, when it is true, will use `navigator.language` overwrite default
    baseNavigator: true
  },
  /**
   * @name 主题的配置
   * @description 虽然叫主题，但是其实只是 less 的变量设置
   * @doc antd的主题设置 https://ant.design/docs/react/customize-theme-cn
   * @doc umi 的theme 配置 https://umijs.org/docs/api/config#theme
   */
  theme: {},
  /**
   * @name antd 插件
   * @description 内置了 babel import 插件
   * @doc https://umijs.org/docs/max/antd#antd
   */
  antd: {
    // 配置 antd 的 configProvider
    configProvider: {},
    // themes
    dark: false,
    compact: false, // 开启紧凑主题
    // babel-plugin-import
    import: false,
    // less or css, default less
    style: 'less',
    // shortcut of `configProvider.theme`
    // use to configure theme token, antd v5 only
    // 配置 antd@5 的 theme token，等同于配置 configProvider.theme，且该配置项拥有更高的优先级
    // theme: {
    //   token: {
    //     ...themeColor
    //   }
    // },
    // antd <App /> valid for version 5.1.0 or higher, default: undefined
    appConfig: {},
    // 配置 antd 的 DatePicker、TimePicker、Calendar 组件是否使用 moment 作为日期处理库，默认为 false
    momentPicker: true,
    // Add StyleProvider for legacy browsers
    styleProvider: {
      hashPriority: 'high',
      legacyTransformer: true
    }
  },
  /**
   * @name 网络请求配置
   * @description 它基于 axios 和 ahooks 的 useRequest 提供了一套统一的网络请求和错误处理方案。
   * @doc https://umijs.org/docs/max/request
   */
  request: {
    // 构建时配置可以为 useRequest 配置 dataField ，该配置的默认值是 data。该配置的主要目的是方便 useRequest 直接消费数据。如果你想要在消费数据时拿到后端的原始数据，需要在这里配置 dataField 为 ''
    dataField: ''
  },
  /**
   * @name 权限插件
   * @description 基于 initialState 的权限插件，必须先打开 initialState
   * @doc https://umijs.org/docs/max/access
   */
  access: {},
  /**
   * @name <head> 中额外的 script
   * @description 配置 <head> 中额外的 script
   */
  headScripts: [
    // 解决首次加载时白屏的问题
    { src: '/scripts/loading.js', async: true },
    { src: '/scripts/sw.js', async: true }
  ],

  // pwa配置
  links: [
    { rel: 'manifest', href: '/platform/manifest.json' },
    { rel: 'shortcut icon', href: '/platform/favicon.ico' }
  ],

  // seo
  metas: [
    { name: 'apple-mobile-web-app-capable', content: 'yes' },
    { name: 'apple-mobile-web-app-status-bar-style', content: 'default' },
    { name: 'description', content: `Trading Platform` },
    { name: 'format-detection', content: 'telephone=no' },
    { name: 'mobile-web-app-capable', content: 'yes' },
    { name: 'msapplication-tap-highlight', content: 'no' },
    { name: 'viewport', content: 'width=device-width, initial-scale=1' },
    // { name: 'theme-color', content: '#183EFC' } // 使用你的主题色
    ...(process.env.PLATFORM_SEO === '1'
      ? [
          { name: 'application-name', content: serverEnv?.name },
          { name: 'apple-mobile-web-app-title', content: serverEnv?.name }
        ]
      : [])
  ],
  // favicons: [
  //   // 完整地址
  //   // 'https://domain.com/favicon.ico'
  //   // 此时将指向 `/favicon.png` ，确保你的项目含有 `public/favicon.png`
  //   // '/favicon.png'
  //   ENV?.favicon || ''
  // ],

  //================ pro 插件配置 =================
  presets: ['umi-presets-pro'],
  /**
   * @name openAPI 插件的配置
   * @description 基于 openapi 的规范生成serve 和mock，能减少很多样板代码
   * @doc https://pro.ant.design/zh-cn/docs/openapi/
   */
  openAPI: [
    {
      requestLibPath: "import { request } from '@umijs/max'",
      // 或者使用在线的版本
      // schemaPath: "https://gw.alipayobjects.com/os/antfincdn/M%24jrzTTYJN/oneapi.json"
      schemaPath: join(__dirname, 'oneapi.json'),
      mock: false
    },
    {
      requestLibPath: "import { request } from '@umijs/max'",
      schemaPath: 'https://gw.alipayobjects.com/os/antfincdn/CA1dOm%2631B/openapi.json',
      projectName: 'swagger'
    }
  ],

  // mfsu: {
  //   strategy: 'normal'
  // },
  mfsu: false, // 不使用mfsu，否则引入tradingview组件会有兼容问题
  esbuildMinifyIIFE: true, // 解决打包 esbuild helpers 冲突
  requestRecord: {},
  tailwindcss: {},
  extraPostCSSPlugins: [require('tailwindcss'), require('autoprefixer')],
  // 将 node 的环境变量注入 define 配置中，可以在浏览器window.xx获取
  // 不在通过这种方式，通过public/platform/config.js 获取
  define:
    // 开发环境使用环境变量，生产环境使用配置文件
    {
      'process.env.PLATFORM_SEO': process.env.PLATFORM_SEO,
      // git版本信息，用于sentry日志上报
      'process.env.COMMITHASH': gitRevisionPlugin.commithash(),
      'process.env.BRANCH': gitRevisionPlugin.branch(),
      'process.env.LASTCOMMITDATETIME': dayjs(gitRevisionPlugin.lastcommitdatetime() as string).format('YYYY-MM-DD HH:mm:ss'),
      'process.env.SENTRY_DSN': process.env.SENTRY_DSN || '',
      'process.env.SENTRY_ENVIRONMENT': sentryEnvironment,
      'process.env.SENTRY_RELEASE': sentryRelease,
      'process.env.SENTRY_TRACES_SAMPLE_RATE': sentryTracesSampleRate,
      ...(process.env.NODE_ENV === 'development' || process.env.PLATFORM_SEO === '1'
        ? {
            'process.env.BASE_URL': process.env.BASE_URL,
            'process.env.WS_URL': process.env.WS_URL,
            'process.env.IMG_DOMAIN': process.env.IMG_DOMAIN,
            'process.env.CLIENT_ID': process.env.CLIENT_ID,
            'process.env.CLIENT_SECRET': process.env.CLIENT_SECRET,
            // seo配置-按需把public/platform/config.json配置同步过来，需要在.env-conf 中配置
            'process.env.name': process.env.name,
            'process.env.desc': process.env.desc
          }
        : {})
    },
  // 配置额外的 babel 插件。可传入插件地址或插件函数。
  extraBabelPlugins: process.env.NODE_ENV === 'production' ? ['transform-remove-console'] : [],
  // https://umijs.org/docs/api/config#codesplitting
  codeSplitting: {
    jsStrategy: 'granularChunks'
  },
  // 使用本地字体
  chainWebpack(config) {
    config.module
      .rule('otf') //自己取的名字
      .test(/\.(otf|ttf|TTF)(\?.*)?$/) //匹配规则
      .use('url-loader') //使用的loader不是file-loader
      .loader(require.resolve('url-loader')) //	倒入loader
      .tap((options) => ({
        // 定义打包的一些规则
        ...options,
        name: 'public/fonts/[name].[hash:8].[ext]'
      }))

    if (process.env.NODE_ENV === 'production') {
      // workbox 配置
      config.plugin('workbox').use(GenerateSW, [
        {
          cacheId: Date.now().toString(), // 设置前缀
          skipWaiting: true, // 强制等待中的 Service Worker 被激活
          clientsClaim: true, // Service Worker 被激活后使其立即获得页面控制权
          cleanupOutdatedCaches: true, //删除过时、老版本的缓存
          swDest: 'service-wroker.js', // 输出 Service worker 文件
          include: ['**/*.{html,js,css,png,jpg,svg,.woff2,.woff,.otf}'], // 匹配的文件
          exclude: [
            /index\.html$/,
            '/service-wroker.js',
            '/scripts/sw.js',
            '/umi.js',
            '/umi.css',
            '/scripts/loading.js',
            '/platform/config.js',
            '/platform/config.json',
            /^manifest.*\.json$/, //排除所有 manifest.json 文件
            /^\/iconfont\/.*$/, // 排除 iconfont 目录下的所有文件
            /^\/platform\/.*$/ // 排除 iconfont 目录下的所有文件
          ], // 忽略的文件
          disableDevLogs: true,
          runtimeCaching: [
            {
              urlPattern: /.*\.js.*/i,
              // Hashed bundles must be fetched from the current deployment first.
              // Serving an older cached entry can mix runtime and chunk versions.
              handler: 'NetworkFirst',
              options: {
                cacheName: 'seed-js-v2',
                networkTimeoutSeconds: 10,
                expiration: {
                  maxEntries: 30, //最多缓存30个，超过的按照LRU原则删除
                  maxAgeSeconds: 12 * 60 * 60 // 12hour
                }
              }
            },
            {
              urlPattern: /.*css.*/,
              handler: 'StaleWhileRevalidate',
              options: {
                cacheName: 'seed-css',
                expiration: {
                  maxEntries: 30, //最多缓存30个，超过的按照LRU原则删除
                  maxAgeSeconds: 12 * 60 * 60 // 12hour
                }
              }
            },
            {
              urlPattern: /.*(png|svga|jpg|jpeg|gif|ico|webp).*/,
              handler: 'StaleWhileRevalidate',
              options: {
                cacheName: 'seed-image',
                expiration: {
                  maxEntries: 100, //最多缓存100个，超过的按照LRU原则删除
                  maxAgeSeconds: 7 * 24 * 60 * 60 // 7 days
                }
              }
            },
            {
              urlPattern: /.*(otf|ttf|woff|woff2).*/,
              handler: 'StaleWhileRevalidate',
              options: {
                cacheName: 'seed-font',
                expiration: {
                  maxEntries: 4, //最多缓存4个，超过的按照LRU原则删除
                  maxAgeSeconds: 7 * 24 * 60 * 60 // 7 days
                }
              }
            },
            {
              urlPattern: /\/platform\/.+\/.+\.json$/i,
              handler: 'NetworkFirst', // 优先使用网络资源，如果网络资源不可用，则使用缓存资源
              options: {
                cacheName: 'seed-json',
                expiration: {
                  maxEntries: 32,
                  maxAgeSeconds: 1 // 1s
                }
              }
            }
          ]
        }
      ])

      // 在打包时生成gzip文件。这样就不需要浪费服务器资源来压缩
      config.plugin('compression-webpack-plugin').use(
        new CompressionPlugin({
          test: /.js$|.html$|.css$|.otf$|.ttf$|.TTF|.woff2|.svg$/, // 压缩js，html，css文件
          deleteOriginalAssets: false, // 不删除源文件
          threshold: 1024 * 50, //  只压缩大小超过此50kb阈值的资源（单位为字节）
          algorithm: 'brotliCompress', // 使用br算法压缩
          filename: '[path][base].br'
        })
      )
      if (shouldUploadSentrySourceMaps) {
        config.plugin('sentry-webpack-plugin').use(
          sentryWebpackPlugin({
            org: process.env.SENTRY_ORG,
            project: process.env.SENTRY_PROJECT,
            authToken: process.env.SENTRY_AUTH_TOKEN,
            release: {
              name: sentryRelease
            },
            sourcemaps: {
              filesToDeleteAfterUpload: ['dist/**/*.map']
            },
            telemetry: false
          })
        )
      }
    }

    config.plugin('git-version').use(GitRevisionPlugin, [])
  }
})
