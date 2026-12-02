# MT5 扩展 28 worker

来源：[Portexa scripts/mt5-worker](https://github.com/AuYuHui/Portexa/tree/fdfcd244c6a03fc7d25b9631638e56d60b326ae9/scripts/mt5-worker)，MIT 许可证见本目录 LICENSE。
三个源文件按该版本引入。项目调整了默认输出位置，并支持原生 Linux x86_64 / ARM64 构建；C 沙箱按编译架构选择审计架构号，保留原有系统调用限制。

这里提供构建源码、Linux x86_64 / ARM64 预编译程序和匹配的终端映像，均纳入 Git 管理。

## 项目内目录

```text
native/mt5-worker/
  build.py
  translate.py
  compute.c
  compute          # 已纳入 Git 的 Linux x86_64 预编译程序
  compute-linux-arm64 # OrbStack ARM64 使用的独立产物
  terminal-image   # 已纳入 Git 的匹配终端映像
```

`compute`、`compute-linux-arm64` 和 `terminal-image` 随仓库分发；本目录 `.gitignore` 仅排除 `translated.inc` 和 Python 缓存。

终端映像要求：iPhone/iPad 版 MT5 5.0.6300（5251）中的 ARM64 Mach-O 可执行文件。
文件大小 8,404,704 字节，SHA-256：

```text
02b9f6103789bc652eb179264e99d8697b2a33d97ed6f06dabef3e83fc28a161
```

## 构建及检查

在原生 Linux x86_64 或 ARM64 中安装 Python 3、能解析 ARM64 Mach-O 的 llvm-objdump、C 编译器和静态 C 库。
仓库已包含 `terminal-image`，需要重新构建时进入 trade-quote-mt5 模块目录执行：

```sh
python3 native/mt5-worker/build.py --image native/mt5-worker/terminal-image
python3 native/mt5-worker/build.py --check --image native/mt5-worker/terminal-image
```

默认输出到 native/mt5-worker/compute，构建过程包括映像哈希验证和离线自检。
计算程序使用与构建环境匹配的 Linux ELF 格式，macOS JVM 无法直接执行。Java 服务与 worker 必须在匹配架构的 Linux 运行环境内运行；x86 转译环境可能不支持 worker 所需的 seccomp，不能据此跳过沙箱。

## Java 路径

从 vts 仓库根目录或 trade-quote-mt5 模块目录启动 Java 时，默认读取本目录的 compute / terminal-image。
其他工作目录可用 JVM 参数指定目录：

```sh
java -Dmt5.worker.dir=/absolute/path/to/native/mt5-worker ...
```

MT5_COMPUTE_WORKER、MT5_TERMINAL_IMAGE 环境变量分别覆盖对应文件路径。
部署时要把包含这两个文件的目录一起复制到 Java 服务运行环境，不会嵌入 JAR。

## OrbStack ARM64 部署

`deploy/docker-compose/docker-compose_dev.yml` 的 `trade-market` 服务内嵌 trade-quote-mt5，使用以下只读挂载和环境变量：

- `compute-linux-arm64` → `/opt/mt5/compute`，`MT5_COMPUTE_WORKER=/opt/mt5/compute`。
- `terminal-image` → `/opt/mt5/terminal-image`，`MT5_TERMINAL_IMAGE=/opt/mt5/terminal-image`。

在原生 Linux ARM64 构建环境内，从本模块目录执行：

```sh
python3 native/mt5-worker/build.py --image native/mt5-worker/terminal-image \
  --output native/mt5-worker/compute-linux-arm64
```

Alpine 的构建依赖为 `gcc musl-dev linux-headers llvm20 python3`；可通过
`--objdump /usr/lib/llvm20/bin/llvm-objdump` 指定工具路径。计算程序静态链接，运行时不需要编译工具。

重新打包 `trade-market` 并构建 Docker 镜像后，从仓库根目录更新服务：

```sh
docker compose -p vts --env-file deploy/docker-compose/.env.dev \
  -f deploy/docker-compose/docker-compose_dev.yml up -d --no-deps trade-market
```

2026-11-30 已在 OrbStack ARM64 的目标 Java 镜像内验证 Java → worker 调用及离线零值挑战；此检查不代表券商账户同步或实时行情已验证。

此次部署的服务健康检查为 UP，但已有 MT5 数据源在账户认证阶段收到服务端状态 1000（本 SDK 枚举为 INVALID_TERMINAL），尚未完成 MT5 同步；具体拒绝原因仍需服务端证据确认。

### 认证拒绝对照（2026-11-30）

对同一 mt51 配置、相同容器网络进行了各一次有界认证对照：Portexa Go 认证核心、当前 Java 认证实现，以及仓库历史研究探针的 BUILD_6300 直连配置。三者均收到认证状态 1000。Go SDK 未显式检查状态码，随后以服务端证明不匹配结束；这不能视为认证通过。

使用 Go 原始算法复算 Java 实际发包中的兼容 MD5 与 SHA-256 证明均匹配，模式、版本、协议值、随机数符号扩展、实例校验和与保留区也通过检查。历史文档中确有特定账号、接入点的成功认证记录；该记录不能证明当前配置必然可用。目前仍需官方客户端对照或服务端日志确认拒绝原因，未修改状态/证明校验以绕过拒绝。

补充验证：兼容分支在 XM build 5660 和 Vantage build 5830 上均完成了真实认证、worker 计算、完整账户同步、账号匹配及有效报价接收，并分别通过两轮各 60 秒的持续行情和重连自动恢复订阅验证。测试使用临时测试账号，当前 mt51 数据源配置保持原值。客户端声明采用 Portexa 默认 devid；认证兼容细节及验证数据见模块根 README。
