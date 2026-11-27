# MT5 扩展 28 worker

来源：[Portexa scripts/mt5-worker](https://github.com/AuYuHui/Portexa/tree/fdfcd244c6a03fc7d25b9631638e56d60b326ae9/scripts/mt5-worker)，MIT 许可证见本目录 LICENSE。
三个源文件按该版本引入，build.py 仅调整默认输出为本目录的 compute。

这里提供构建源码，不包含已编译程序或终端映像。上游尚无公开 Release 下载包。

## 项目内目录

```text
native/mt5-worker/
  build.py
  translate.py
  compute.c
  compute          # Linux x86_64 构建产物
  terminal-image   # 需自行准备的匹配终端映像
```

compute、terminal-image 和生成的中间文件由本目录 .gitignore 排除，仍可作为本地及部署文件存放。

终端映像要求：iPhone/iPad 版 MT5 5.0.6300（5251）中的 ARM64 Mach-O 可执行文件。
文件大小 8,404,704 字节，SHA-256：

```text
02b9f6103789bc652eb179264e99d8697b2a33d97ed6f06dabef3e83fc28a161
```

## 构建及检查

在 Linux x86_64 中安装 Python 3、能解析 ARM64 Mach-O 的 llvm-objdump、C 编译器和静态 C 库。
把映像放到本目录并命名为 terminal-image，然后进入 ds-mt5-jar 模块目录执行：

```sh
python3 native/mt5-worker/build.py --image native/mt5-worker/terminal-image
python3 native/mt5-worker/build.py --check --image native/mt5-worker/terminal-image
```

默认输出到 native/mt5-worker/compute，构建过程包括映像哈希验证和离线自检。
计算程序使用 Linux x86_64 ELF 格式，macOS JVM 无法直接执行。Java 服务需要与 worker 在同一 Linux 运行环境内。

## Java 路径

从 vts 仓库根目录或 ds-mt5-jar 模块目录启动 Java 时，默认读取本目录的 compute / terminal-image。
其他工作目录可用 JVM 参数指定目录：

```sh
java -Dmt5.worker.dir=/absolute/path/to/native/mt5-worker ...
```

MT5_COMPUTE_WORKER、MT5_TERMINAL_IMAGE 环境变量分别覆盖对应文件路径。
部署时要把包含这两个文件的目录一起复制到 Java 服务运行环境，不会嵌入 JAR。
