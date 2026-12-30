# ServerAgent Windows Only（简体中文）

**简体中文（当前） | [English](README.md)**

用于采集远程机器系统指标的 PerfMon ServerAgent。

> Windows 采集层从已停止维护的 SIGAR 迁移至 [OSHI](https://github.com/oshi/oshi) 6.6.5。

> 本发行版仅面向 Windows，同一套 OSHI 核心提供两个版本：
> **2.2.4** 用于原版 / 旧版 PerfMon 客户端插件；**3.0.0** 用于 RightSearch PerfMon 3.0.1 客户端插件。
> 两个版本各有 164 个测试通过。

## 版本

| 版本压缩包 | 搭配客户端 | 协议 |
|---|---|---|
| `ServerAgent-Windows-Only-2.2.4.zip` | 原版 PerfMon 客户端（使用原版 2.1 验证） | 仅原版协议：整数秒 `interval`、`b/kb/mb` 单位 |
| `ServerAgent-Windows-Only-3.0.0.zip` | RightSearch PerfMon 3.0.1 客户端 | 在 2.2.4 基础上增加 `interval:0.5`（500 ms）与 `unit=gb` |

- 2.2.4 收到小数 `interval` 时会记录警告并保持原间隔；`unit=gb` 回退到原未知单位行为，不会误用 3.0 专属特性。
- 3.0.0 接受 `interval:0.5`，Worker 最小间隔为 100 ms；字节类指标在 `b/kb/mb` 基础上支持 `unit=gb`（均按 1024 换算，不区分大小写）。
- 启动日志会标明版本：`ServerAgent Windows Only v2.2.4 started` 或 `ServerAgent Windows Only v3.0.0 started`。

## 安装与运行

无需 root/管理员权限。把 `ServerAgent-Windows-Only-3.0.0.zip` 解压到服务器任意目录，在解压目录运行：

```bat
startAgent.bat --tcp-port 4444 --udp-port 0
```

Agent 使用 Java 8 字节码。GitHub Release 的 Windows 安装包已经内置一个用 Eclipse Temurin JDK 21（Windows x64）通过 `jlink` 生成的最小 Java 运行时，**不需要另外安装 JDK/JRE**；`startAgent.bat` 会自动使用 `runtime\bin\java.exe`，只有缺少内置运行时（例如从源码自行构建）时才回退到系统中的 Java 8+。远程访问时，Windows 防火墙需放行 TCP 4444。

为避免命令行编码和杀毒软件等边界问题，建议解压到简单路径，例如 `D:\ServerAgent-3.0.0`；尽量不要放在含中文、空格或特殊符号的深层目录。启动脚本已正确引用带空格的路径，但简单路径对初学者更稳妥。

## 从源码构建

构建需要 Maven 3 和支持 `--release 8` 的 JDK（使用 JDK 17 验证）。仓库中的 Maven 配置使用阿里云镜像。

```bash
# 2.2.4 原版客户端兼容版
mvn -s settings.xml -B -Plegacy clean package

# 3.0.0 新客户端配套版
mvn -s settings.xml -B -Pmodern clean package
```

输出文件为 `target/ServerAgent-Windows-Only-2.2.4.zip` 和 `target/ServerAgent-Windows-Only-3.0.0.zip`。目录布局保持原样（`ServerAgent.jar`、`CMDRunner.jar`、`startAgent.bat`、`lib/`），`lib/` 中已打包 OSHI、JNA、SLF4J，不包含 SIGAR DLL/JAR。

Maven 构建得到的是不含运行时的源码包，需要系统 Java 8+；GitHub Release 包另外使用 Eclipse Temurin JDK 21.0.13.1+2 的 `jlink` 生成运行时：模块为 `java.base,java.desktop,java.logging,java.management,java.naming,java.sql`，参数为 `--strip-debug --no-header-files --no-man-pages --compress=zip-6`。许可信息见 `RUNTIME-NOTICE.txt` 及运行时自带的 `legal/` 目录。

## 使用说明

- 默认同时监听 TCP/UDP 4444；指定 `--udp-port 0` 可关闭 UDP。
- 每个指标行独立初始化：某一行配置错误或不可达时只记录警告并跳过该行，同一批其他行继续采集。
- 旧版 `jmx` 需要可达的 JMX 远程端点（默认 `localhost:4711`），`exec` 需要非空命令；初学者客户端界面不提供这些入口。
- `--auto-shutdown` 可在最后一个客户端断开后自动退出，建议仅配合 TCP 使用。
- `--sysinfo` 可查看当前可用系统对象；`--loglevel` 可调整日志级别。

更多原版参数与示例见 [English README](README.md)。

## 开源协议与署名

基于 [undera/perfmon-agent](https://github.com/undera/perfmon-agent) 修改，遵循 Apache License 2.0（见 `LICENSE`）。
Maintainer：**RightSearch**。完整变更见仓库根目录 [CHANGELOG.zh-CN.md](../CHANGELOG.zh-CN.md) 与 [NOTICE.md](../NOTICE.md)。
