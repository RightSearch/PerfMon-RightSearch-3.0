# PerfMon Metrics Collector — modified by RightSearch for beginners

本地维护的 JMeter PerfMon 客户端插件，版本 **3.0.1-local**。面向初学者，保留最常用的
监控项，中文/English 一键切换。

![RightSearch 初学者版界面](docs/perfmon-ui-preview.png)

![向下滚动查看其他类别](docs/perfmon-charts-scrolled.png)

## 名称与顶部栏

- JMeter 中显示的名称：

  ```text
  jp@gc - PerfMon Metrics Collector — modified by RightSearch for beginners
  ```

- 中文界面顶部标题动态显示：

  ```text
  性能监控 PerfMon Collector — RightSearch 初学者修改版
  ```

- 顶部的“使用说明 / Help”和 `Author: RightSearch` 整栏已删除，原黄色背景也一并移除，
  顶部恢复和普通 JMeter 面板一致的颜色；不再提供额外帮助/作者栏。
- 原先的“插件帮助 / Help on this plugin”官方 Wiki 链接行也一并移除。
- 中文/English 切换仍会更新标题、表头、下拉项、图表标题、图例和按钮。

## 保留的监控项（面向初学者）

配置表 6 列：`主机 / IP`、`端口`、`监控指标`、`指标参数`、`曲线标签（可不填）`、`曲线颜色`。

只保留以下 6 个指标家族和最常用的子指标：

| 监控指标 | 指标参数（下拉） | 自动单位 |
|---|---|---|
| CPU | CPU 使用率、CPU 空闲率 | `%` |
| Memory | 内存使用率、内存已用量 | `%` / `GB` |
| Swap | 已用交换空间 | `GB` |
| Disks I/O | 磁盘读取速率、磁盘写入速率 | `MB/s` |
| Network I/O | 网络接收速率、网络发送速率 | `MB/s` |
| TCP | 已建立连接数、等待关闭连接数 | 连接数（个） |

**已从初学者界面移除**：

- CPU 内核/系统、用户态、iowait、硬中断、nice、软中断、steal 等细分；
- 网卡链路速率、丢包、错误、溢出、包计数、帧错误等较少用且部分平台不准的项；
- Memory 的 free/actual/free/ram/total、Swap 分页、磁盘队列/次数/容量/服务时间等长尾项；
- TCP 全部细分状态（只留已建立、等待关闭）；
- JMX、EXEC、TAIL 这三个需要额外配置的高级类别（原界面无法清楚解释它们的参数）；
- 按进程 Scope 的 CPU/Memory 指标。

旧计划加载时会尽量映射到保留项（如 CPU system/user → CPU 使用率，Network rxdrops →
网络接收速率；无效参数回落到该类默认项）。旧计划中的 JMX/EXEC/TAIL 会记录警告并跳过，
不会偷偷改成 CPU。新的配置文件不会再提供这些高级项。

单位由子指标自动决定，不再有手动单位列，也不需要写 `unit=`。`metricConnections` 仍是原四字段
兼容格式，`label=` 可选；留空使用默认短标签，图例是 `localhost（使用率）` 这样的短形式。

## 图表和错误体验

- 只保留一个“图表”页签，按指标家族+自动单位分组，向下滚动查看其他类别。
- 同一家族同单位的多条线（不同主机或不同子指标）在同一张图里，用颜色和短图例区分。
- Memory 使用率（%）与 Memory 已用量（GB）是两张图，因为量纲不同，不能共用 Y 轴。
- 百分比图固定 0–100；图左上显示短类别标题，右上显示自动单位，每张图约 365 像素高。
- “曲线颜色”只有一个按钮，菜单里有“选择颜色 / 恢复自动配色”；表格色块也可点击选色。
- 采样失败显示中英文双语说明并保留技术详情；下一次成功采样后旧错误自动清除。
- **点击运行时先检查 Agent 是否启动**（逐行读取配置的主机/端口做连通性探测）：
  - 如果未启动，JMeter GUI 弹出中英双语警告框，列出无法连接的地址，并提示先运行
    `startAgent.bat --tcp-port 4444` 后重新运行测试；
  - 本次不会启动 PerfMon 采集线程，因此不再刷 Java 报错堆栈，也不需要先 Clear 才能消失；
  - 命令行 `jmeter -n ...` 没有 GUI 时，会把同样的中英双语提示输出到 stdout 并写入
    JMeter 日志；
  - 错误面板颜色也改成与图表协调的浅红背景+红色文字，不再是刺眼的黄色。
- 文件面板只保留“文件名 + 浏览…”。原 ResultCollector 的 Configure、Save time/Save success 等
  保存选项和 Log/Display Only 复选框对本插件无用，已删除，避免弹出半英文对话框。
- 原 Rows / Settings 页签、Preview 实时预览、Include labels/RegExp、Line width、Force max Y
  等多余设置已删除。

## 配套版本与兼容

- **客户端本版 3.0.1-local** 配合 **ServerAgent Windows Only 3.0.0** 使用，可选用
  `0.5 / 1 / 2 / 5 秒`刷新间隔；0.5 秒会发送 `interval:0.5`；GB 单位发送 `unit=gb`。
- 老插件兼容的 **ServerAgent Windows Only 2.2.4** 只支持整数秒和 `b/kb/mb`，不能用于
  0.5 秒或 GB。两版 Agent 各 164 个测试通过。
- 旧版插件/旧 JMX 的四字段 `metricConnections` 读取方式继续保持；本版新属性
  `metricColors`、`uiLanguage`、`intervalMs` 沿用。

## 构建与验证

```text
mvn -s ../settings.xml -B -f pom.xml "-DargLine=--add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.security=ALL-UNNAMED --add-opens java.desktop/java.awt.font=ALL-UNNAMED --add-opens java.desktop/java.awt=ALL-UNNAMED" clean package
```

- 客户端 **69 个测试全部通过**：
  - 仅保留 6 个家族 11 个子指标、已删除项不再出现；
  - 6 列表格、参数/标签/颜色持久化、自动单位；
  - 旧计划修复、去除的 JMX/EXEC 不会误映射为 CPU；
  - 同一家族同图、短图例、双语标题/图例；
  - RightSearch 双语标题保留；使用说明、Author、学生提示行全部移除；
  - Agent 未启动检测、双语警告文本与端口列表；
  - 错误自动清除等既有功能。
- 运行时探针在真实 JMeter 5.6.3 公共库 `cmn-jmeter-0.7.jar` 下通过：
  3 个类别图、短图例、颜色、错误自动清除。
- 安装：把 `target/jmeter-plugins-perfmon-3.0.1-local.jar` 复制到
  `$JMETER_HOME/lib/ext/`，同时确保 `$JMETER_HOME/lib/` 中存在公共库
  `jmeter-plugins-cmn-jmeter-0.7.jar`（包含 `CorrectedResultCollector`）和
  `perfmon-2.2.2.jar`；GitHub Releases 的 `PerfMon-Plugin-3.0.1-Bundle.zip` 已打包好三者。
  删除旧的 PerfMon 插件，只保留一份本插件，然后重启 JMeter。

## 已知限制

- 只面向 Windows Agent 做验证；Linux Agent 未验证，初学者界面也不提供 Linux 专用指标。
- 高级指标（CPU 细分、网络错误/丢包、JMX/EXEC/TAIL、按进程）不再在界面提供；需要时请用
  原版插件或专业监控工具。
- 作者：RightSearch。
- 插件只连接你在表格中填写的主机和端口，不发送遥测。
