# PerfMon RightSearch 3.0 — 初学者版插件 + 配套 ServerAgent

这是一套面向 JMeter 初学者的 PerfMon 客户端插件与 Windows ServerAgent 发布。
This release bundles the beginner-friendly JMeter PerfMon client plugin with its matching Windows ServerAgent 3.0.0.

## Downloads

- `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` — **全新 JMeter 最简安装（推荐）**：单个 JAR，内含插件和两个运行依赖；只需复制到 `$JMETER_HOME/lib/ext/`。
- `ServerAgent-Windows-Only-3.0.0.zip` — 配套的 Windows ServerAgent。
- `PerfMon-Plugin-3.0.1-Bundle.zip` — 可选：模块化插件 JAR 加两个依赖的完整目录包。
- `jmeter-plugins-perfmon-3.0.1-local.jar` — 原模块化插件 JAR（适用于已安装两个依赖的环境）。
- `jmeter-plugins-cmn-jmeter-0.7.jar`、`perfmon-2.2.2.jar` — 单独依赖文件，放入 `$JMETER_HOME/lib/`。
- `SHA256SUMS.txt` — 发布资产校验值。源码仅维护在 Git 仓库，安装包统一通过 Releases 发布。

## Highlights

### Client plugin 3.0.1-local

- 精简常用指标：6 个类别、11 个常用选项（CPU 使用率/空闲率、Memory 使用率/已用量、Swap 已使用、磁盘读写速率、网络收发速率、TCP 已建立/等待关闭）。
- 中文 / English 切换，自动单位（%、GB、MB/s、连接数）。
- 同一类别、同一单位的曲线显示在同一张图，可向下滚动查看；提供短图例、可选标签与曲线颜色。
- ServerAgent 启动前检查：GUI 显示中英双语提示，CLI 输出双语提示并记录到 JMeter 日志；本次跳过采集，避免冗长的连接异常。启动 Agent 后重新运行即可。
- 兼容旧四字段 JMX 与旧计划；非法参数、旧单位、重复行会被规范化并回写到当前测试计划。
- 界面保持精简：保留常用配置与图表控件，顶部不额外显示帮助链接或作者栏。

### ServerAgent Windows Only 3.0.0

- Windows 采集层由 SIGAR 迁移至 OSHI 6.6.5，移除 SIGAR 依赖。
- 支持 `interval:0.5`（Worker 500 ms）和 `unit=gb`。
- 编译目标为 Java 8（`--release 8`），在 Windows + JDK 17 环境完成运行验证。
- 原版客户端兼容版 ServerAgent 2.2.4 继续维护在独立仓库：
  https://github.com/RightSearch/ServerAgent-Win10-Win11-Fix

## Verification

- 客户端 69 个测试全部通过；Agent 2.2.4 / 3.0.0 各 164 个测试全部通过。
- 真实 JMeter CLI + ServerAgent 3.0.0：5 个监控系列，每系列 8 个样本，采样时间戳中位差约 511 ms。
- 原版插件 2.1 + Agent 2.2.4 兼容性验证通过；新插件在实际 `jmeter-plugins-cmn-jmeter-0.7.jar` classpath 下运行验证通过。
- ServerAgent 未启动场景：CLI 输出中英双语提示且无 Java 异常堆栈；启动 Agent 后重新运行可正常采集。

## Quick start (Chinese)

1. 解压 `ServerAgent-Windows-Only-3.0.0.zip`，在 Windows 中运行 `startAgent.bat --tcp-port 4444 --udp-port 0`（需要 Java 8+）。
2. 关闭 JMeter。全新环境最简单：下载 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`，只把这一个 JAR 复制到 `$JMETER_HOME/lib/ext/`；它已包含两个运行依赖，无需再复制其他 JAR。删除旧的 PerfMon 插件 JAR 后重启 JMeter。若使用模块化安装：可下载 `PerfMon-Plugin-3.0.1-Bundle.zip` 并将其中 `lib` 文件夹合并到 `$JMETER_HOME`；仅复制模块化插件 JAR 可能因缺少 `CorrectedResultCollector` 而无法打开旧计划。
3. 添加监听器 `PerfMon Metrics Collector — modified by RightSearch for beginners`，填写 `localhost:4444`，选择指标与刷新间隔后运行测试。

## Quick start (English)

1. Extract `ServerAgent-Windows-Only-3.0.0.zip` and run `startAgent.bat --tcp-port 4444 --udp-port 0` on Windows (Java 8+).
2. Close JMeter. For a fresh installation, download `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` and copy that single JAR into `$JMETER_HOME/lib/ext/`. It already contains the two runtime dependencies. Remove old PerfMon plugin JARs and restart JMeter. The modular option is `PerfMon-Plugin-3.0.1-Bundle.zip`: merge its `lib` folder into `$JMETER_HOME` (plugin in `lib/ext/`, dependencies in `lib/`).
3. Add `PerfMon Metrics Collector — modified by RightSearch for beginners`, enter `localhost:4444`, choose a metric/parameter and run the test.

Source, detailed documentation, changelog and license: see repository root `README.md`.
License: Apache-2.0 (based on undera/perfmon-agent and undera/jmeter-plugins).
Maintainer: RightSearch.
