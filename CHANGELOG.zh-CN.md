# 更新日志 — RightSearch PerfMon 3.0（简体中文）

[English](CHANGELOG.md) | **简体中文（当前）**

## 第三版增强 V3.0.3 — 内置 ServerAgent 与双语使用提示

- 最终安装包统一命名：`PerfMon-RightSearch-3.0.3-Windows-Installer.zip`，同时包含 `ServerAgent-Windows-Only-3.0.0.zip`，不用再单独下载 Agent。
- `Install-PerfMon-Chinese.bat` 与 `Install-PerfMon-English.bat` 分别以中文和英文启动安装器，并显示 ServerAgent 使用方法（本机/远程、TCP 4444、Java 8+、JMeter 主机与端口）以及内置 Agent ZIP 的路径。
- 安装器界面和包内说明进一步双语化（English / 简体中文）；插件与 Agent 功能不变。
- 在已安装第一版旧插件的 JMeter 5.6.3 副本上实测：旧 JAR 自动备份，all-in-one 安装成功，旧测试计划可加载运行，安装包内包含 Agent ZIP。
- 发布清理：删除中间版本 `V3.0.1`、`V3.0.2` 的 Release/Tag 及过时发布说明；只保留当前版 `V3.0.3` 与兼容旧版 `V3.0.0`，历史变更保留在本更新日志。

## Third edition V3.0.2 — Windows one-click installer

- 文档双语化：根目录、插件、Agent 和安装器说明均提供 English / 简体中文；安装器输出为双语。
- 清理公开源码中的私人路径示例与不正式注释；发布前扫描确认无手机号、邮箱、本机路径、个人测试计划或 IDE 配置。
- 新增 `installer/Install-PerfMon.bat`、`Install-PerfMon.ps1` 与安装说明。
- 安装器自动识别目标 JMeter 的 `lib\ext\*perfmon*.jar` 旧插件及重复依赖，移动到
  `backup\PerfMon-RightSearch\<时间戳>\` 备份（不是删除），再安装单文件 all-in-one JAR。
- 自动检测常见 JMeter 目录；找不到时支持输入路径或把 JMeter 文件夹拖到 bat 上。
- 安装前后尽可能回滚：移动旧文件或复制新 JAR 失败时恢复旧文件；安装成功后提示重启 JMeter。
- 在已安装第一版旧插件的 JMeter 5.6.3 副本上实测：旧 JAR 自动进备份目录，仅保留
  all-in-one JAR，旧测试计划加载/启动/运行正常，无 `ClassNotFoundException`。

## Client plugin 3.0.1-local

- **安装依赖说明（packaging fix）**：全新 JMeter 除 `jmeter-plugins-perfmon-3.0.1-local.jar`
  外还需要公共库 `jmeter-plugins-cmn-jmeter-0.7.jar`（包含 `CorrectedResultCollector`）与
  `perfmon-2.2.2.jar`，分别放 `lib/`，插件放 `lib/ext/`。新增
  `PerfMon-Plugin-3.0.1-Bundle.zip` 作为 GitHub Release 资产发布，包含三者及安装说明。
  **最简安装**：新增 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`，合并插件和上述两个依赖；
  全新 JMeter 只需将这一个 JAR 放入 `lib/ext/`。已在干净 JMeter 5.6.3 环境验证旧计划加载。
  仓库只保留源码和文档，不提交 `dist/` 或构建产物。
- 初学者指标目录：只保留 6 个常用指标家族、11 个子项：
  CPU（使用率/空闲率）、Memory（使用率%/已用量GB）、Swap（已用GB）、
  Disks I/O（读/写速率 MB/s）、Network I/O（接/发速率 MB/s）、TCP（已建立/等待关闭）。
- 中文/English 切换：标题、表头、指标和参数下拉、图标题、图例、错误提示同步。
- 自动单位：CPU/内存使用率 `%`，内存容量 `GB`，磁盘/网络速率 `MB/s`，TCP 连接数。
- 同一类别同单位的曲线画在一张图，短图例 `localhost（标签）`；Memory 使用率% 与容量GB 分图。
- 旧四字段 `metricConnections` 保持兼容；旧计划非法参数自动归一、重复行去重、颜色重映射，
  配置加载时写回 TestElement。
- Agent 启动前 TCP 探测：未启动时 GUI 中英双语弹窗、CLI 双语 stdout/jmeter.log；
  跳过本次采集，无 Java 异常堆栈；`testEnded` 及时释放 workerHost。
- 错误面板浅红样式，成功采样自动清错。
- 移除参数助手、模板按钮、独立自动配色按钮、Rows/Settings/Preview、Configure 和
  Log/Display Only 控件；顶部仅保留动态双语标题。
- 版本 3.0.1-local：删除使用说明/作者栏，恢复普通面板颜色；3.0.0-local 曾加入 RightSearch
  初学者标题和更精简的指标。
- 69 个 JUnit 测试通过；真实 `cmn-jmeter-0.7.jar` 运行探针通过。

## ServerAgent Windows Only 3.0.0

在 2.2.4 老插件兼容版（SIGAR → OSHI 6.6.5）基础上：

- 支持 `interval:0.5`：小数秒解析，Worker 500ms，最小 100ms 钳制。
- 支持 `unit=gb`：使用 long 因子（1024^3），避免 int 溢出；JMX divider 增加 long 重载。
- Maven `modern` profile 构建版本 3.0.0、`agent.extensions=true`；`legacy` 仍可构建 2.2.4。
- 启动日志：`ServerAgent Windows Only v3.0.0 started`；
  2.2.4 收到 3.0.0 专用小数/GB 时安全回退并记录警告。
- 164 个测试通过（与 2.2.4 共用同一套核心测试，按 edition 断言差异）。

## Core OSHI migration (shared by 2.2.4 / 3.0.0)

- 移除 SIGAR 依赖与 DLL；新增 OSHI 6.6.5、JNA、JNA Platform、SLF4J 依赖，打进 `lib/`。
- 重写 `CPUTotalMetric`、`CPUProcMetric`、`MemTotalMetric`、`MemProcMetric`、`SwapMetric`、
  `DiskIOMetric`、`NetworkIOMetric`、`TCPStatMetric` 及工厂/服务。
- `OshiMetrics` 统一缓存系统信息；`MetricParamsOshi` 支持 `pid/name`、常用 PTQL 子集、
  `disk/fs/iface` 选择器；非法参数返回 NaN，不再崩溃。
- CPU Windows `system` 合并 SYSTEM+IRQ+SOFTIRQ，首样本为0；网络速率用真实纳秒差分；
  内存 `used=total-available`；磁盘/网络指标修正原语义；无效行隔离。
- `--release 8`、Maven compiler 3.13.0、surefire 3.2.5、阿里云镜像 settings.xml。
- 164 tests on both editions；真实 Agent 启动、Socket 探测、原版插件2.1+2.2.4 兼容验证、
  新插件3.0.1+3.0.0 实际联调（5系列×8样本，中位间隔约511ms）。
