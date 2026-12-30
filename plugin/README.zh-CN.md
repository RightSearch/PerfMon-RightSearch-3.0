# PerfMon Metrics Collector — RightSearch 初学者版（简体中文）

[English](README.md) | **简体中文（当前）**

面向初学者的 JMeter PerfMon 客户端插件，版本 **3.0.1-local**。聚焦最常用的性能指标，提供中文 / English 切换、自动单位、按类别分组的图表，并保持对旧测试计划的兼容。

![RightSearch 初学者版界面](docs/perfmon-ui-preview.png)

![向下滚动查看其他类别](docs/perfmon-charts-scrolled.png)

## 界面名称

- JMeter 中的监听器名称：

  ```text
  jp@gc - PerfMon Metrics Collector — modified by RightSearch for beginners
  ```

- 中文界面顶部标题：

  ```text
  性能监控 PerfMon Collector — RightSearch 初学者修改版
  ```

- 中文 / English 切换会同步更新标题、表头、下拉项、图表标题、图例和按钮。
- 顶部保持 JMeter 常规面板样式，不额外显示帮助链接或作者栏。

## 保留的监控项

配置表共 6 列：`主机 / IP`、`端口`、`监控指标`、`指标参数`、`曲线标签（可不填）`、`曲线颜色`。

| 监控指标 | 指标参数（下拉） | 自动单位 |
|---|---|---|
| CPU | CPU 使用率、CPU 空闲率 | `%` |
| Memory | 内存使用率、内存已用量 | `%` / `GB` |
| Swap | 已用交换空间 | `GB` |
| Disks I/O | 磁盘读取速率、磁盘写入速率 | `MB/s` |
| Network I/O | 网络接收速率、网络发送速率 | `MB/s` |
| TCP | 已建立连接数、等待关闭连接数 | 个 |

**适用范围**：本插件聚焦上述 6 类常用指标。以下高级项不包含在当前初学者界面中，如有需要可使用原版插件或专业监控工具：

- CPU 内核态 / 用户态 / iowait / 硬中断 / 软中断等细分指标；
- 网卡链路速率、丢包、错误、溢出、包计数等；
- Memory / Swap / 磁盘的长尾细分项；
- TCP 除已建立、等待关闭外的全部状态细分；
- 需要额外配置的 JMX、EXEC、TAIL 类别；
- 按进程（Scope）采集的 CPU / Memory 指标。

## 旧计划迁移

- 旧版四字段 `metricConnections` 保持兼容。
- 旧计划中的常用项会尽量映射到当前保留的指标；无法识别的参数回退到该类默认项。
- 重复行会去重，曲线颜色会按保留行重新映射。
- 旧计划中的 JMX / EXEC / TAIL 会记录警告并跳过，不会误映射成 CPU。
- 规范化后的配置会在加载时写回当前测试计划，无需用户手动重新配置。

## 图表与错误提示

- 只有一个“图表”页签，按“指标类别 + 自动单位”分组，向下滚动可查看其他类别。
- 同一类别、同一单位的多条曲线显示在同一张图中，用颜色和短图例区分主机或子项。
- 百分比图固定 0–100 纵轴；Memory 使用率（`%`）与已用量（`GB`）因量纲不同分为两张图。
- 曲线标签可留空，留空时使用默认短标签；图例示例：`localhost（使用率）`。
- 点击“曲线颜色”按钮可选择颜色或恢复自动配色，也可直接点击表格色块选色。
- 采样失败时显示中英文错误说明并保留必要技术信息；下一次成功采样后自动清除旧错误。

### ServerAgent 启动前检查

点击运行时会先检查配置的主机和端口（对主机/端口去重后做 TCP 探测）：

- ServerAgent 尚不可达时，JMeter GUI 显示中英双语提示，逐条列出 `无法连接 / Cannot connect: 主机:端口`；提示监控本机时把 Host/IP 改为 `localhost` 或 `127.0.0.1`，监控远程机器时必须在目标机器上启动 Agent 并放行 TCP 端口，同时提示先启动 `startAgent.bat --tcp-port 4444`，随后重新运行测试；
- 本次不启动采集，避免产生冗长的连接异常；启动 Agent 后重新运行即可；
- 命令行 `jmeter -n ...` 无 GUI 时，同样的双语提示会输出到标准输出并写入 JMeter 日志；
- 错误提示使用与图表协调的浅红色样式，不再使用醒目的黄色警告条。

### 精简的界面

- 文件面板仅保留“文件名 + 浏览…”，隐藏与当前插件无关的 Configure、Save time/Save success 和 Log/Display Only 等旧选项。
- 移除 Rows / Settings、Preview、Include labels/RegExp、Line width、Force max Y 等对当前使用场景无帮助的控件，只保留常用配置。

## 配套版本

| 客户端插件 | 推荐 ServerAgent | 支持特性 |
|---|---|---|
| `3.0.1-local` | `ServerAgent-Windows-Only-3.0.0.zip` | `0.5 / 1 / 2 / 5 秒`刷新；0.5 秒发送 `interval:0.5`；GB 发送 `unit=gb` |
| 原版插件 2.1 / 2.2.x | 独立仓库 `ServerAgent-Win10-Win11-Fix` 的 2.2.4 | 整数秒刷新与 `b/kb/mb` 原版协议 |

客户端本版支持旧四字段 `metricConnections`，并新增 `metricColors`、`uiLanguage`、`intervalMs` 属性。两个 Agent 版本各有 164 个测试。

## 构建与安装

```text
mvn -s ../settings.xml -B -f pom.xml "-DargLine=--add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.security=ALL-UNNAMED --add-opens java.desktop/java.awt.font=ALL-UNNAMED --add-opens java.desktop/java.awt=ALL-UNNAMED" clean package
```

- 客户端 **69 个 JUnit 测试全部通过**，覆盖指标目录、表格/参数/标签/颜色持久化、自动单位、旧计划修复与去重、图表分组与短图例、双语切换、Agent 启动前检查、错误清除等。
- 在真实 JMeter 5.6.3 公共库 `jmeter-plugins-cmn-jmeter-0.7.jar` classpath 下完成运行时验证（编译依赖为 0.8，仅使用两版本共有 API）。
- **第三版 V3.0.2｜一键安装（推荐初学者）**：从 GitHub V3.0.2 Release 下载 `PerfMon-RightSearch-3.0.2-Windows-Installer.zip`，解压后关闭 JMeter；中文界面双击 `Install-PerfMon-Chinese.bat`，English UI 双击 `Install-PerfMon-English.bat`。安装器会自动查找 JMeter、把旧 `*perfmon*.jar` 移动到 `backup\PerfMon-RightSearch\<时间戳>\` 备份（不删除），然后安装 all-in-one JAR；不需要自己找/删旧 PerfMon 插件。安装 ZIP 已内置带最小 Java 运行时的 `ServerAgent-Windows-Only-3.0.0.zip`，安装器启动时还会用对应语言说明 ServerAgent 用法。
- **第二版 V3.0.1｜Windows 一键安装版（不内置运行时）**：从 V3.0.1 Release 下载 `PerfMon-RightSearch-3.0.1-Windows-Installer.zip`，在中英文菜单里选择安装/更新或恢复旧插件；配套的独立 `ServerAgent-Windows-Only-3.0.0.zip` 不内置运行时，运行它的机器需要 Java 8+。该 Release 也保留手动单文件 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`。
- **兼容旧版 V3.0.0｜模块化安装（保留）**：自行构建或使用 `jmeter-plugins-perfmon-3.0.1-local.jar` 时，需要同时安装 `jmeter-plugins-cmn-jmeter-0.7.jar`（包含 `CorrectedResultCollector`）和 `perfmon-2.2.2.jar` 到 `$JMETER_HOME/lib/`；V3.0.0 Release 的 `PerfMon-Plugin-3.0.1-Bundle.zip` 已按正确目录打包三个文件。同一 JMeter 只安装一种版本，不要在已经使用 all-in-one JAR 的环境中重复安装这些依赖。

## 已知限制

- 仅针对 Windows ServerAgent 完成实际验证；Linux Agent 未验证，当前界面也不提供 Linux 专用指标。
- 高级 CPU 细分、网络丢包/错误计数、JMX/EXEC/TAIL、按进程采集等能力不在当前界面中提供；有相关需求时可使用原版插件或专业监控工具。
- 插件仅连接配置表中填写的主机和端口，不发送遥测数据。

---

主要修改者 / Maintainer：**RightSearch**。详见仓库根目录 [中文 README](../README.zh-CN.md)、[NOTICE](../NOTICE.md) 与 [CHANGELOG.zh-CN.md](../CHANGELOG.zh-CN.md)。
