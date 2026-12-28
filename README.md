# PerfMon RightSearch 3.0

A beginner-friendly JMeter PerfMon client plugin, together with its matching Windows ServerAgent.
This repository contains source code, tests, build configuration and documentation only.

一个面向初学者的 JMeter PerfMon 性能监控插件，以及配套的 Windows ServerAgent。本仓库同时包含
**客户端插件源码、Agent 源码、测试、构建配置和完整说明**。可运行的 JAR/ZIP 统一发布在
GitHub Releases，不提交到 Git 仓库。

> 当前为 **3.0 系列**：客户端插件 `3.0.1-local` + ServerAgent Windows Only `3.0.0`。
> 旧版插件兼容版 ServerAgent 2.2.4 保留在
> [ServerAgent-Win10-Win11-Fix](https://github.com/RightSearch/ServerAgent-Win10-Win11-Fix)。

---

## Preview / 界面效果

![PerfMon RightSearch 功能标注效果图](docs/preview.png)

*功能标注图：可以切换语言、修改曲线标签和颜色、添加多台服务器、放大或缩小图表。
最新版本的实际界面截图见 [plugin/docs/perfmon-ui-preview.png](plugin/docs/perfmon-ui-preview.png)。*

---

## Download / 直接下载

**所有可运行文件只放在 [GitHub Releases](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/latest)，
仓库里不提交 `dist/` 或构建产物。**

- **全新 JMeter 推荐下载完整插件包**：
  [PerfMon-Plugin-3.0.1-Bundle.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/latest/download/PerfMon-Plugin-3.0.1-Bundle.zip)
  （包含插件 JAR + `jmeter-plugins-cmn-jmeter-0.7.jar` + `perfmon-2.2.2.jar`，避免缺少依赖）
- 配套 Agent：
  [ServerAgent-Windows-Only-3.0.0.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/latest/download/ServerAgent-Windows-Only-3.0.0.zip)
- 单独插件 JAR：
  [jmeter-plugins-perfmon-3.0.1-local.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/latest/download/jmeter-plugins-perfmon-3.0.1-local.jar)
  （需要同时安装 Release 中的两个依赖 JAR；不想单独配就用上面的 Bundle）
- Release 还附带依赖 JAR 与 `SHA256SUMS.txt` 校验文件。
- 自己构建时产物在 `plugin/target/`、`agent/target/`，这两个目录已加入 `.gitignore`，不入库。

### Compatibility / 兼容矩阵

| 客户端插件 | 推荐 ServerAgent | 说明 |
|---|---|---|
| `jmeter-plugins-perfmon-3.0.1-local.jar` | `ServerAgent-Windows-Only-3.0.0.zip` | 支持 0.5 秒刷新、GB 单位和启动前 Agent 检测 |
| 原版 PerfMon 客户端 2.1 / 2.2.x | `ServerAgent-Win10-Win11-Fix` 仓库的 2.2.4 | 老插件兼容版，整数秒、b/kb/mb 旧协议 |

---

## What's changed / 改了什么

### Client plugin / 客户端插件

- **Beginner-friendly metrics / 常用指标精简**：只保留 6 个指标家族和 11 个常用子项：
  - CPU: usage / idle (`%`)
  - Memory: usage (`%`) / used (`GB`)
  - Swap: used (`GB`)
  - Disks I/O: read / write rate (`MB/s`)
  - Network I/O: receive / send rate (`MB/s`)
  - TCP: established / close-wait connections
- **Bilingual UI / 中英文切换**：标题、表头、下拉项、图标题、图例和错误文本切换中文/英文。
- **Automatic units / 自动单位**：不再手动选择单位，也不需要写 `unit=kb` 等原始参数。
- **Grouped charts / 按类别分组**：同类指标画在一张图，不同主机或子指标用颜色和短图例区分；
  Memory 使用率（%）与容量（GB）因量纲不同分两张图，可向下滚动。
- **Agent preflight / 启动前检查**：运行前探测配置的 host/port。Agent 未启动时，JMeter GUI
  弹出中英双语提示；CLI 输出双语提示并写入 `jmeter.log`，本次跳过采集，不刷 Java 异常。
- **Error recovery / 错误恢复**：采样失败显示中英文说明，下一次成功采样自动清除旧错误。
- **Legacy JMX migration / 旧计划迁移**：旧四字段 `metricConnections` 保持兼容；非法指标参数、
  重复行、旧单位自动归一或清理，并在加载后写回运行时 TestElement。
- **Cleanup / 精简界面**：去掉参数助手、模板按钮、多余页签、Preview、Log/Display Only 和
  Configure 对话框；只保留常用控件。

### ServerAgent Windows Only 3.0.0

- Windows 采集层从已停止维护的 SIGAR 换成 **OSHI 6.6.5**（含 JNA，无需 SIGAR DLL/JAR）。
- 重写 CPU、Memory、Swap、Disk I/O、Network I/O、TCP 指标，保留原文本协议。
- 3.0.0 在 2.2.4 老插件兼容版基础上增加：小数秒 `interval:0.5`（Worker 500ms，最小钳制100ms）
  和 `unit=gb`（long 换算，避免 int 溢出）。
- Java 8 字节码（`--release 8`），Windows-only 验证，JDK 17 实跑。
- 2.2.4 模式收到 3.0.0 专用的小数 interval / GB 单位会安全回退，不破坏旧插件。

More details / 更多细节：[CHANGELOG.md](CHANGELOG.md)。

---

## Quick start / 三步开始

### 1. Start ServerAgent 3.0.0

需要 Java 8 或更高版本。解压 `ServerAgent-Windows-Only-3.0.0.zip`，在 Windows 解压目录运行：

```bat
startAgent.bat --tcp-port 4444 --udp-port 0
```

远程机器的 Windows 防火墙要放行 TCP 4444。

### 2. Install the JMeter plugin

**全新 JMeter 不能只复制一个插件 JAR！** 插件还依赖两个公共库，否则打开旧计划会报
`ClassNotFoundException: kg.apc.jmeter.vizualizers.CorrectedResultCollector`。

推荐从 Releases 下载 `PerfMon-Plugin-3.0.1-Bundle.zip`：关闭 JMeter，解压后把里面的
`lib` 文件夹合并复制到 `$JMETER_HOME`。包内路径与等价手动复制方式：

```text
lib/jmeter-plugins-cmn-jmeter-0.7.jar  →  $JMETER_HOME/lib/
lib/perfmon-2.2.2.jar                  →  $JMETER_HOME/lib/
lib/ext/jmeter-plugins-perfmon-3.0.1-local.jar →  $JMETER_HOME/lib/ext/
```

插件 JAR 的单独路径：

```text
$JMETER_HOME/lib/ext/
```

删除旧的 PerfMon 插件 JAR（同一 JMeter 只保留一份 PerfMon 插件），重启 JMeter。

两个依赖 JAR 也作为独立 Release 附件提供，若你已从别处安装过
`jmeter-plugins-cmn-jmeter-0.7.jar` 与 `perfmon-2.2.2.jar`，可只替换插件 JAR。

### 3. Add the listener and run

在测试计划中添加：

```text
PerfMon Metrics Collector — modified by RightSearch for beginners
```

选择“主机 / IP”（本机可用 `localhost`）、“端口”（`4444`）、“监控指标”和“指标参数”，
按需填曲线标签（可不填）或颜色，选择刷新间隔后开始测试。

> 如果 Agent 没启动，会直接弹中英文提示，而不会刷一屏 Java 异常。启动 Agent 后重新运行即可。

---

## Repository structure / 仓库结构

```text
.
├─ plugin/                       JMeter PerfMon 客户端插件源码
│  ├─ pom.xml
│  ├─ README.md                  插件详细说明
│  ├─ docs/                      界面截图
│  ├─ src/main/...               插件源码
│  └─ src/test/...               69 个测试
├─ agent/                        ServerAgent Windows Only 源码
│  ├─ pom.xml                    Maven profiles: 2.2.4 legacy / 3.0.0 modern（默认3.0.0）
│  ├─ README.md                  Agent 详细说明
│  ├─ src/… / test/…             源码与 164 个测试
│  ├─ startAgent.bat/.sh
│  └─ zip.xml                    ZIP 发行配置
├─ settings.xml                  阿里云 Maven 镜像配置
├─ CHANGELOG.md
├─ NOTICE.md
├─ LICENSE                       Apache License 2.0
└─ README.md
```

> 仓库只跟踪源码与文档；可运行 ZIP/JAR 在 GitHub Releases。`plugin/target/` 和
> `agent/target/` 是本地构建目录，已 `.gitignore`，不会提交。

---

## Build from source / 从源码构建

要求：JDK 17（或支持 `--release 8` 的 JDK）、Maven 3.9.x、Windows 验证环境。

### Build Agent 3.0.0

```powershell
cd agent
mvn -s ../settings.xml -B clean package
```

默认构建 3.0.0，输出 `target/ServerAgent-Windows-Only-3.0.0.zip`；源码也保留了
`-Plegacy` 用于构建 2.2.4 老插件兼容版。

### Build plugin 3.0.1-local

```powershell
cd plugin
mvn -s ../settings.xml -B -f pom.xml "-DargLine=--add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.security=ALL-UNNAMED --add-opens java.desktop/java.awt.font=ALL-UNNAMED --add-opens java.desktop/java.awt=ALL-UNNAMED" clean package
```

客户端 **69 个测试**、Agent **每个版本 164 个测试**全部通过。

---

## Validation highlights / 验证摘要

- 客户端 69 tests、Agent 2.2.4 / 3.0.0 各 164 tests 通过。
- 真实 JMeter CLI + ServerAgent 3.0.0：5 个监控系列，每个系列 8 个样本，采样时间戳中位差约 511ms。
- 原版插件 2.1 + Agent 2.2.4：5 个系列、20 个样本，约 1 秒/点，兼容验证通过。
- 真实 `jmeter-plugins-cmn-jmeter-0.7.jar` classpath 运行探针通过（编译依赖为0.8，运行用0.7共有API）。
- Agent 未启动的 CLI 测试：中英双语日志，无 Java 异常堆栈；Agent 启动后重新运行可正常采集。

Known limits / 已知限制：Windows-only 实际验证；未实测所有 JDK/机型；OSHI 磁盘/文件系统/网卡列表
缓存一次，不支持热插拔；高级 CPU 细分、网络丢包/错误、JMX/EXEC/TAIL 等已从初学者 UI 移除。

---

## License & attribution

本仓库是以下上游项目的修改版，遵循 Apache License 2.0（见 [LICENSE](LICENSE)）：

- [undera/perfmon-agent](https://github.com/undera/perfmon-agent) — ServerAgent
- [undera/jmeter-plugins](https://github.com/undera/jmeter-plugins) — PerfMon 客户端插件

主要修改者 / Maintainer: **RightSearch**。修改说明见 [NOTICE.md](NOTICE.md) 与 [CHANGELOG.md](CHANGELOG.md)。
仓库只包含源代码、测试、构建配置和发布包，不包含个人测试计划、日志、本机路径或 IDE 配置。
