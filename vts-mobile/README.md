# VTS Mobile

独立的 Expo / React Native 客户端。iOS 与 Android 使用同一组原生业务页面，直接连接 VTS 网关和行情 WebSocket。交易时段、K 线分桶、入金账户判定和手续费换算复用仓库里的纯函数。源码压缩包包含这些依赖以及预生成的 Android Gradle 和 iOS Xcode 工程，解压后保留目录结构即可构建。本地 Android 开发签名由 Expo 在生成工程时创建。

## 启动与构建

在 vts-mobile 目录中执行，推荐 Node.js 24 和 npm。

```sh
npm ci
npm run typecheck
npm test
export EXPO_PUBLIC_VTS_ORIGIN=https://your-vts-host.example
npm start
```

将示例域名替换为实际的 VTS H5 站点。应用从该站点读取 /platform/config.json，并访问同源 /api。正式服务需要可用的 HTTPS 证书和 WSS 地址。项目默认地址是现有站点配置中的 https://client.vts.io，本次构建机访问该地址时 TLS 握手失败。

| 配置                   | 用途                                                           |
| ---------------------- | -------------------------------------------------------------- |
| EXPO_PUBLIC_VTS_ORIGIN | H5 所用 VTS 网关的完整站点地址                                 |
| EXPO_PUBLIC_VTS_WS     | 可选，覆盖平台配置中的行情 WebSocket 地址                      |
| EXPO_PUBLIC_VTS_GROUP  | 可选，指定客户组后优先读取该组的注册方式；未指定时读取全局配置 |

Android 模拟器访问本机网关时可设置 `EXPO_PUBLIC_VTS_ORIGIN=http://10.0.2.2:8080`。同一验收包也可在 USB 连接的 Android 手机上使用，执行 `adb reverse tcp:8080 tcp:8080` 后启动。应用先尝试回环地址，再尝试模拟器宿主地址，HTTP 仅开放给这两个本地地址。应用使用运行时配置的 WebSocket 端口；若网关另行暴露行情服务，可设置 EXPO_PUBLIC_VTS_WS。

```sh
npx expo prebuild --platform android --clean --no-install
npm run android
npm run ios
npm run export
```

Android 本地构建需要 JDK 17、Android SDK 与 NDK。设置 ANDROID_HOME 后，在 android 目录运行 `./gradlew assembleRelease` 或 `./gradlew bundleRelease`。APK 生成在 android/app/build/outputs/apk/release/，AAB 在 android/app/build/outputs/bundle/release/。Expo 新生成的本地工程默认使用开发签名。发布至商店时配置团队的签名。

Expo SDK 58 的 iOS 构建需要 Xcode 26.4 或更高版本、iOS SDK 和 CocoaPods。Xcode 26.4 要求 macOS 26.2 或更高版本。源码包已附上 Podfile.lock 和 VTS.xcworkspace。在 ios 目录执行 `pod install --deployment` 还原已锁定的依赖，用 Xcode 打开 VTS.xcworkspace，选择团队后通过 Archive 导出 IPA。当前 iOS 与 Android 的应用标识暂用 `com.vts.client.mobile`。切换本地模拟器配置和正式配置时，重新生成对应原生工程。iOS/Android 的 JavaScript 导出产物在 dist/ 下。

## 业务覆盖与验收

对照范围为 vts-client/config/routes.ts 内启用的 44 条 /:lng/app/\* 路由，另包含 /:lng/support。下表列出移动页面对应的实现与验收差异。

| H5 移动入口                                                                                                                 | 原生流程                                                                                     |
| --------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| login、forget-pwd、reset-success                                                                                            | 登录、按客户组或全局配置注册、找回密码、条款、记住账户和系统密码自动填充                     |
| authorization                                                                                                               | 独立应用从安全存储恢复会话，登录后读取本人账户                                               |
| quote、quote/search、quote/kline                                                                                            | 品种分类、自选、搜索、分组行情、深度、合约交易时段、历史及实时 K 线、快捷交易                |
| trade                                                                                                                       | 买卖、市价/限价/止损单、手数和步长校验、杠杆及保证金模式、预估保证金、止盈止损、下单确认     |
| position、position/record、position/record/detail                                                                           | 当前仓位、挂单、平仓及部分平仓、改撤单、保护单、逐仓保证金调整、成交与资金历史、模拟账户入金 |
| account/select、create、info、transfer、transfer/detail                                                                     | 账户列表与切换、开户、详情、改名、真实账户间划转、划转明细                                   |
| user-center、person-info、modify-password、bind-email、bind-phone、language                                                 | 个人资料、验证码与密码、联系方式、语言和交易偏好                                             |
| user-center/message、message/:id                                                                                            | 通知、公告、未读数、详情和全部已读                                                           |
| verify-msg、verify-document、verify-status、verify-success、certification-information、kyc-webview-page、verify-status-face | 初级认证、证件上传、审核结果、供应商核身及回跳。通过状态归入同一认证状态页                   |
| deposit、deposit/process/:method、deposit/otc/:id、deposit/wait/:id                                                         | 可用渠道、链上地址与二维码、待支付订单恢复、OTC 凭证上传及取消、状态与记录                   |
| withdraw、withdraw/process/:method、withdraw/preview、withdraw/wait/:id                                                     | 银行卡和钱包出金、手续费和到账预览、密码和验证码确认、状态                                   |
| record/payment、bankcard-address、wallet-address                                                                            | 出入金与划转记录、时间筛选、收款地址及银行卡备注和删除                                       |
| viewer/markdown                                                                                                             | 从站点读取服务条款与隐私协议                                                                 |
| test                                                                                                                        | H5 专属 VConsole 浏览器诊断页。原生调试使用 Expo/React Native 开发工具                       |
| /:lng/support                                                                                                               | 访客及会员客服会话、常见问题、转人工、历史、已读、邀请码、联系人和屏蔽                       |

原生图表支持 H5 的十个周期、十字光标、平移和缩放、蜡烛/折线/OHLC、默认三条均线与 MACD，并提供 SMA、EMA、BOLL。高级图表通过独立 WebView 加载同一站点的 TradingView 控件，使用该版本的指标库。历史及实时行情由原生桥提供。该控件的桥接回调有自动化测试，设备上的显示和手势仍待验收。国家列表、注册配置已接本机 VTS 网关实测。交易、出入金、划转和基础认证有组件与接口契约回归；真实业务账户、到账通知、第三方核身回跳及 iOS 设备仍待联调。
