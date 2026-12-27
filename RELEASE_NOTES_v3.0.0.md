# PerfMon RightSearch 3.0 — 初学者版插件 + 配套 ServerAgent

这是一个面向 JMeter 初学者的 PerfMon 客户端插件与 Windows ServerAgent 组合发布。
This is the beginner-friendly JMeter PerfMon client plugin bundled with its matching Windows
ServerAgent 3.0.0.

## Downloads

- `jmeter-plugins-perfmon-3.0.1-local.jar`
- `ServerAgent-Windows-Only-3.0.0.zip`
- `PerfMon-Plugin-3.0.1-Bundle.zip` — **推荐**；插件 JAR + 2 个必须的公共依赖，全新 JMeter 直接合并到 `lib/`
- `jmeter-plugins-cmn-jmeter-0.7.jar`、`perfmon-2.2.2.jar` — 单独依赖文件，需放入 `$JMETER_HOME/lib/`
- Checksums: `SHA256SUMS.txt` release asset. Source code only lives in the git repository.

## Highlights

### Client plugin 3.0.1-local

- 精简常用指标：6 类、11 个选项（CPU 使用率/空闲率、Memory 使用率/已用量、Swap 已用、
  磁盘读写速率、网络收发速率、TCP 已建立/等待关闭）。
- 中文 / English 一键切换，自动单位（%、GB、MB/s、连接数）。
- 同一类指标同单位画在一张图，可滚动；短图例、可选标签与曲线颜色。
- Agent 启动前检查：未启动时 GUI 弹出中英双语提示，CLI 输出双语日志并跳过本次采集，
  不再显示 Java 异常堆栈。
- 旧四字段 JMX 与旧计划兼容；非法参数、旧单位、重复行自动归一并在加载后写回运行时。
- 去掉参数助手、模板、多余页签/预览、Configure 等多余控件，顶部无帮助/作者栏。

### ServerAgent Windows Only 3.0.0

- Windows 采集层由 SIGAR 迁到 OSHI 6.6.5，移除 SIGAR 依赖。
- 支持 `interval:0.5`（500ms）和 `unit=gb`；旧的 2.2.4 老插件兼容版继续保留在单独仓库：
  https://github.com/RightSearch/ServerAgent-Win10-Win11-Fix
- Java 8 字节码（`--release 8`），JDK17 实跑。

## Verification

- 客户端 69 个测试全部通过；Agent 每个版本 164 个测试全部通过。
- 真实 JMeter CLI + Agent 3.0.0：5 个系列、每系列 8 个样本，采样时间戳中位差约 511ms。
- 原版插件 2.1 + Agent 2.2.4 实测兼容；新插件在真实 `jmeter-plugins-cmn-jmeter-0.7.jar`
  classpath 下运行探针通过。
- Agent 未启动的 CLI 测试有中英双语提示且无 Java 异常堆栈。

## Quick start (Chinese)

1. 解压 `ServerAgent-Windows-Only-3.0.0.zip`，运行
   `startAgent.bat --tcp-port 4444 --udp-port 0`（需要 Java 8+）。
2. 关闭 JMeter。全新 JMeter 推荐下载 `PerfMon-Plugin-3.0.1-Bundle.zip`，解压后把其中
   `lib` 文件夹合并到 `$JMETER_HOME`。等价手动操作：`jmeter-plugins-cmn-jmeter-0.7.jar`
   和 `perfmon-2.2.2.jar` 放 `$JMETER_HOME/lib/`，`jmeter-plugins-perfmon-3.0.1-local.jar`
   放 `$JMETER_HOME/lib/ext/`。删除旧的 PerfMon 插件 JAR，重启 JMeter。
   只复制插件 JAR 会因缺少 `CorrectedResultCollector` 而无法打开旧计划。
3. 添加监听器 `PerfMon Metrics Collector — modified by RightSearch for beginners`，
   填 `localhost:4444`，选择指标和刷新间隔后运行。

## Quick start (English)

1. Extract `ServerAgent-Windows-Only-3.0.0.zip` and run
   `startAgent.bat --tcp-port 4444 --udp-port 0` on Windows (Java 8+).
2. Close JMeter. For a fresh JMeter use `PerfMon-Plugin-3.0.1-Bundle.zip`: extract it and
   merge its `lib` folder into `$JMETER_HOME` (it contains the plugin in `lib/ext/` and the
   two required dependencies `jmeter-plugins-cmn-jmeter-0.7.jar` and `perfmon-2.2.2.jar`
   in `lib/`). Remove old PerfMon plugin JARs, restart JMeter.
3. Add `PerfMon Metrics Collector — modified by RightSearch for beginners`, enter
   `localhost:4444`, choose a metric/parameter and run the test.

Source, detailed docs, changelog and license: see repository root `README.md`.
License: Apache-2.0 (based on undera/perfmon-agent and undera/jmeter-plugins).
Maintainer: RightSearch.
