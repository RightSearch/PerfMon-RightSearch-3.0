# PerfMon RightSearch 3.0（简体中文）

[English](README.md) | **简体中文（当前）**

> **新手先看：[7 步图解使用步骤](docs/usage/README.md)。**

面向初学者的 JMeter PerfMon 性能监控插件及配套 Windows ServerAgent。本仓库提供**客户端插件与 Agent 源码、自动化测试、构建配置和说明文档**；可运行的 JAR/ZIP 安装包统一在 GitHub Releases 发布。

> 当前版本线：客户端插件 `3.0.1-local` + ServerAgent Windows Only `3.0.0`。  
> 原版客户端兼容的 ServerAgent 2.2.4 维护在独立仓库：[ServerAgent-Win10-Win11-Fix](https://github.com/RightSearch/ServerAgent-Win10-Win11-Fix)。

## 使用前必读 — 打开 JMeter 之前先运行安装器

> **先关闭 JMeter → 解压安装包 → 双击 `Install-PerfMon-Chinese.bat`（英文界面用 `Install-PerfMon-English.bat`）→ 按安装器提示操作 → 再启动 JMeter。**  
> 必须在打开 JMeter **之前**运行 `.bat` 安装器；JMeter 正在运行时安装器会拒绝修改文件。以后如果把 JMeter 移动到其他文件夹，需要对新位置的 JMeter 再运行一次 `.bat`，插件才会安装到新 JMeter 的 `lib\ext`。

---

## 背景与免责声明

本项目由 **RightSearch** 基于开源项目 [undera/perfmon-agent](https://github.com/undera/perfmon-agent) 与 [undera/jmeter-plugins](https://github.com/undera/jmeter-plugins) 修改，面向 JMeter 初学者，目标是降低 PerfMon 性能监控的安装和使用门槛。即使 InfluxDB、Prometheus 等工具功能非常强大，初学者仍可能觉得配置和使用过于困难；本项目希望提供一个更简单、直接的选择。感谢所有上游作者和贡献者。本项目与上游项目、Apache Software Foundation 及上述工具厂商没有隶属或背书关系。若本项目的内容或代码无意侵犯了您的合法权益，请通过本仓库的 GitHub Issues 联系作者；核实后会尽快删除或更正相关内容。

---

## Preview / 界面效果

![PerfMon RightSearch 功能标注效果图](docs/preview.png)

*功能标注图：切换语言、修改曲线标签和颜色、添加多台服务器、放大或缩小图表。*

---

## Download / 下载

项目保留**三个版本**：当前第三版、第二版单文件手动安装版、第一版兼容旧版；**同一台 JMeter 一次只安装其中一个版本，不要混装。**

版本命名：第一版 **V3.0.0**（旧版模块化）、第二版 **V3.0.1**（不内置 Java 运行时的 Windows 一键安装版，同时保留手动单文件方式）、第三版 **V3.0.2**（当前完整 Windows 一键安装版，含内置运行时）。

### 第三版 V3.0.2 — 内置 ServerAgent 与 Java 运行时的 Windows 一键安装版（推荐）

Release 页面：[V3.0.2](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.2)

- **完整 Windows 一键安装包**：[PerfMon-RightSearch-3.0.2-Windows-Installer.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.2/PerfMon-RightSearch-3.0.2-Windows-Installer.zip)  
  解压后双击 `Install-PerfMon-Chinese.bat`（中文界面）或 `Install-PerfMon-English.bat`（English UI），安装器会自动查找 JMeter、识别并备份旧 `*perfmon*.jar` 到 `backup\PerfMon-RightSearch\<时间戳>\`（移动备份，不删除），再安装 all-in-one JAR。**不需要自己找旧 PerfMon 插件，也不需要手动删除。**
- **内置配套 Agent**：安装 ZIP 中已包含 `ServerAgent-Windows-Only-3.0.0.zip`；安装器启动时会按所选语言显示 ServerAgent 的使用方法。
- **ServerAgent 已内置最小 Java 运行时**：初学者**不需要另外安装 JDK/JRE**；启动脚本会自动使用内置运行时。完整说明见下文的 Agent 使用步骤。
- **校验文件**：`SHA256SUMS.txt`

### 第二版 V3.0.1 — 不内置 Java 运行时的 Windows 一键安装版

Release 页面：[V3.0.1](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.1)

- **Windows 安装器**：[PerfMon-RightSearch-3.0.1-Windows-Installer.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.1/PerfMon-RightSearch-3.0.1-Windows-Installer.zip)  
  内含中英文 `.bat` 入口。菜单提供 **[1] 安装/更新**（自动备份旧插件 JAR）与 **[2] 从备份恢复安装前的旧插件**。安装包内含 all-in-one 插件与**不内置 Java 运行时**的独立 Agent；运行该 Agent 的机器需要 Java 8+。
- **手动单文件插件**：[jmeter-plugins-perfmon-3.0.1-all-in-one.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.1/jmeter-plugins-perfmon-3.0.1-all-in-one.jar)  
  已内置 `jmeter-plugins-cmn-jmeter-0.7.jar`、`perfmon-2.2.2.jar`；手动安装时复制到 `$JMETER_HOME/lib/ext/`。
- **配套 Agent**：[ServerAgent-Windows-Only-3.0.0.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.1/ServerAgent-Windows-Only-3.0.0.zip)  
  这是**不内置 Java 运行时**的独立 Agent，运行它的机器需要 Java 8+；如果不想安装 Java，请使用第三版。
- **校验文件**：`SHA256SUMS.txt`

### 兼容旧版 V3.0.0 — 模块化安装（保留，可继续使用）

Release 页面：[V3.0.0](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0)

- **推荐完整目录包**：[PerfMon-Plugin-3.0.1-Bundle.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/PerfMon-Plugin-3.0.1-Bundle.zip)
- **模块化插件 JAR**：[jmeter-plugins-perfmon-3.0.1-local.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/jmeter-plugins-perfmon-3.0.1-local.jar)
- **依赖 JAR**：[jmeter-plugins-cmn-jmeter-0.7.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/jmeter-plugins-cmn-jmeter-0.7.jar)、[perfmon-2.2.2.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/perfmon-2.2.2.jar)
- **配套 Agent**：[ServerAgent-Windows-Only-3.0.0.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/ServerAgent-Windows-Only-3.0.0.zip)

从源码构建时，产物分别生成在 `plugin/target/`、`agent/target/`；这两个目录已被 `.gitignore` 忽略。

### Compatibility / 兼容矩阵

| 版本 / 客户端插件 | 推荐 ServerAgent | 说明 |
|---|---|---|
| **第三版 V3.0.2** Windows Installer | 安装包内置 `ServerAgent-Windows-Only-3.0.0.zip`（含最小 Java 运行时） | Windows 一键安装器：自动备份旧 `*perfmon*.jar`，安装 all-in-one，并按所选语言提示 Agent 用法；无需手动删除旧插件 |
| **第二版 V3.0.1** `all-in-one.jar` | 独立 `ServerAgent-Windows-Only-3.0.0.zip` | 手动单文件安装；不内置运行时，运行 Agent 的目标机器需要 Java 8+ |
| **兼容旧版 V3.0.0** `jmeter-plugins-perfmon-3.0.1-local.jar` | `ServerAgent-Windows-Only-3.0.0.zip` | 原模块化插件，需要另外安装两个依赖 JAR；或使用 V3.0.0 Bundle |
| 原版 PerfMon 客户端 2.1 / 2.2.x | `ServerAgent-Win10-Win11-Fix` 仓库的 2.2.4 | 保持原版协议，支持整数秒与 b/kb/mb 单位 |

---

## Features / 功能特性

### Client plugin / 客户端插件

- **Focused metrics / 常用指标精简**：保留 6 个指标类别和 11 个常用子项：
  - CPU：使用率、空闲率（`%`）
  - Memory：使用率（`%`）、已用量（`GB`）
  - Swap：已使用（`GB`）
  - Disks I/O：读取速率、写入速率（`MB/s`）
  - Network I/O：接收速率、发送速率（`MB/s`）
  - TCP：已建立连接数、等待关闭连接数
- **Bilingual UI / 中英文切换**：标题、表头、指标与参数选项、图表标题、图例和错误提示随语言设置同步更新。
- **Automatic units / 自动单位**：根据所选指标自动匹配单位，无需手动输入 `unit=kb` 等原始参数。
- **Grouped charts / 按类别分组**：同一类别、同一单位的曲线显示在一张图中，用颜色和短图例区分不同主机或子项；Memory 使用率（`%`）与已用量（`GB`）因单位不同分为两张图，可向下滚动查看。
- **Agent preflight / 启动前检查**：运行前检查配置的主机和端口。ServerAgent 尚不可达时，JMeter GUI 显示中英双语提示：逐条列出无法连接的 `主机:端口`，提示监控本机时应使用 `localhost`/`127.0.0.1`，并说明监控远程机器必须在目标机器上启动 Agent 且放行 TCP 端口。CLI 输出对应提示并写入 `jmeter.log`，同时跳过本次采集，避免产生冗长的连接异常。
- **Error handling / 错误提示**：采样失败时显示中英文错误说明，下一次成功采样后自动清除旧错误。
- **Legacy JMX migration / 旧计划迁移**：兼容旧版四字段 `metricConnections`；对非法指标参数、重复行和旧单位进行规范化，并回写到当前测试计划，减少手动重新配置。
- **Simplified UI / 精简界面**：精简参数助手、模板按钮、多余页签、Preview、Log/Display Only 和 Configure 对话框，仅保留常用配置与图表控件。

### ServerAgent Windows Only 3.0.0

- 采集层由旧版 SIGAR 迁移至 **OSHI 6.6.5**；通过 JNA 调用，不再依赖 SIGAR DLL/JAR。
- 基于 OSHI 重写 CPU、Memory、Swap、Disk I/O、Network I/O、TCP 指标，同时保留原有文本协议。
- 相较 2.2.4，3.0.0 新增小数秒 `interval:0.5`（Worker 500 ms，最小钳制 100 ms）和 `unit=gb`（使用 long 换算，避免 int 溢出）。
- 编译目标为 Java 8（`--release 8`）；当前在 Windows 环境使用 JDK 17 完成运行验证。
- **面向初学者的免安装运行时**：GitHub Release 的 Windows 包内置由 Eclipse Temurin JDK 21.0.13.1+2 通过 `jlink` 生成的最小 Java 运行时；`startAgent.bat` 会自动使用内置运行时，不需要本机 JDK/JRE。运行时不提交到 Git，许可信息见 `agent/RUNTIME-NOTICE.txt`。
- 2.2.4 版本继续保持原协议兼容；收到 3.0 专用的小数秒或 GB 参数时会安全回退并记录警告。

更多细节见 [CHANGELOG.zh-CN.md](CHANGELOG.zh-CN.md)。

---

## 图解使用步骤

[打开完整的中英文 7 步图解说明](docs/usage/README.md)。下面也直接放上同样的图片，初学者打开仓库首页就能照着操作。

### 1. 下载并解压
![下载 JMeter 和安装包](docs/usage/01-download-and-extract.png)

### 2. 选择中文版或英文版 BAT
![选择中文版或英文版 BAT](docs/usage/02-choose-bat-and-extract.png)

### 3. 关闭 JMeter，运行 BAT，输入 1 安装或更新
![运行 BAT 安装或更新](docs/usage/03-run-bat-install.png)

### 4. 打开 JMeter，添加 PerfMon 监听器
![在 JMeter 中添加 PerfMon 监听器](docs/usage/04-load-perfmon-listener.png)

### 5. 启动 ServerAgent 并配置监控项
![启动 ServerAgent 并配置指标](docs/usage/05-configure-serveragent-and-metrics.png)

### 6. 运行测试并查看图表
![查看 PerfMon 图表](docs/usage/06-view-charts.png)

### 7. 要恢复旧插件：再次运行 BAT，输入 2
![恢复旧插件](docs/usage/07-restore-previous-plugin.png)

## Quick start / 快速上手

### 1. Start ServerAgent 3.0.0

配套 ServerAgent 已内置最小 Java 运行时，**不需要另外安装 JDK/JRE**。把 `ServerAgent-Windows-Only-3.0.0.zip` 解压到简单路径（例如 `D:\ServerAgent-3.0.0`，建议不含中文、空格或特殊符号），在解压目录运行：

```bat
startAgent.bat --tcp-port 4444 --udp-port 0
```

监控远程服务器时，请确保该服务器的防火墙允许 TCP 4444 入站。

### 2. Install the JMeter plugin

#### 第三版 V3.0.2 — 内置 ServerAgent 与 Java 运行时的 Windows 一键安装版（推荐）

1. 关闭 JMeter。
2. 从 [V3.0.2 Release](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.2) 下载 `PerfMon-RightSearch-3.0.2-Windows-Installer.zip` 并**解压**（不要在压缩包里直接运行）。
3. 双击 `Install-PerfMon-Chinese.bat`（中文界面）或 `Install-PerfMon-English.bat`（英文界面）。安装器会自动查找 JMeter；找不到时会提示输入/粘贴 JMeter 路径，也可以把 JMeter 文件夹拖到该 `.bat` 上。
4. 安装器自动把旧 `*perfmon*.jar` 移动到 `$JMETER_HOME\backup\PerfMon-RightSearch\<时间戳>\`（不是删除），再把 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` 安装到 `lib\ext\`。
5. 安装器启动时会按所选语言提示 ServerAgent 用法。配套的 `ServerAgent-Windows-Only-3.0.0.zip` 就在安装器文件夹里：把它解压到独立文件夹（例如 `D:\ServerAgent-3.0.0`，路径建议不含中文、空格或特殊符号），运行 `startAgent.bat --tcp-port 4444 --udp-port 0`，本机 Agent 填 `localhost:4444`，远程 Agent 填服务器 IP:4444，并在远程 Windows 防火墙放行 TCP 4444。ServerAgent 自动使用内置运行时，不需要本机 Java。
6. 重新启动 JMeter。若要换回旧插件，重新运行安装器并选择 **[2] 恢复安装前的旧插件** 即可，**不需要输入备份编号，也不需要选择目录**；安装器会自动使用固定文件夹 `backup\PerfMon-RightSearch\Previous`。

> **重复运行是安全的**：安装器会比较已安装的 all-in-one JAR 与安装包内置版本。若二者相同，会提示“已经安装”，不会覆盖文件，也不会新增备份；若同一目录还残留其他旧 PerfMon JAR，则只备份这些旧文件。备份目录带唯一时间戳，重复运行不会覆盖以前的备份。

> **管理员权限**：安装/更新和恢复只需要写入 `$JMETER_HOME\lib\ext` 与 `$JMETER_HOME\backup` 的权限。C 盘上当前用户可写的 JMeter 目录（例如 `C:\apache-jmeter-5.6.3` 或用户目录下的文件夹）通常**不需要管理员权限**；`C:\Program Files\...` 等受保护目录才需要。若检测到没有写入权限，安装器会用中英文解释原因，并可弹出 Windows UAC 提示在新窗口中用管理员身份继续；取消则不会改动任何文件。

#### 第二版 V3.0.1 — 不内置 Java 运行时的 Windows 一键安装版（也保留手动单文件方式）

1. 关闭 JMeter。
2. 从 [V3.0.1 Release](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.1) 下载并解压 `PerfMon-RightSearch-3.0.1-Windows-Installer.zip`，双击 `Install-PerfMon-Chinese.bat` 或 `Install-PerfMon-English.bat`，选择 **[1] 安装或更新**。
3. 安装器会自动备份旧 `*perfmon*.jar` 并安装 all-in-one JAR；需要恢复时再次运行安装器，选择 **[2] 恢复安装前的旧插件**。
4. 第二版配套的 Agent **不内置 Java 运行时**，运行 Agent 的机器需要 Java 8+；如果不想安装 Java，请使用第三版 V3.0.2。
5. 手动方式仍保留：从 V3.0.1 下载 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`，只把这一个 JAR 复制到 `$JMETER_HOME/lib/ext/`。

#### 兼容旧版 V3.0.0 — 模块化安装（保留）

从 [V3.0.0 Release](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0) 下载 `PerfMon-Plugin-3.0.1-Bundle.zip`，包含原模块化插件 JAR + 两个依赖 JAR：关闭 JMeter，解压后将其中的 `lib` 文件夹合并到 `$JMETER_HOME`。对应路径：

```text
lib/jmeter-plugins-cmn-jmeter-0.7.jar          →  $JMETER_HOME/lib/
lib/perfmon-2.2.2.jar                          →  $JMETER_HOME/lib/
lib/ext/jmeter-plugins-perfmon-3.0.1-local.jar →  $JMETER_HOME/lib/ext/
```

如果环境中已经安装同版本的这两个依赖，也可只将模块化插件 `jmeter-plugins-perfmon-3.0.1-local.jar` 放入 `$JMETER_HOME/lib/ext/`。注意：**仅复制模块化插件 JAR 到全新 JMeter 会缺少依赖**，此时可能提示 `ClassNotFoundException: kg.apc.jmeter.vizualizers.CorrectedResultCollector`。

### 3. Add the listener and run

在测试计划中添加监听器：

```text
PerfMon Metrics Collector — modified by RightSearch for beginners
```

在监听的配置表中选择“主机 / IP”（Agent 运行在本机时可使用 `localhost`）、“端口”（`4444`）、“监控指标”和“指标参数”；曲线标签与颜色可选。设置刷新间隔后开始测试即可。

> 如果运行时 ServerAgent 尚未启动，界面会给出中英文提示并跳过本次采集；启动 Agent 后重新运行即可。

---

## Repository structure / 仓库结构

```text
.
├─ plugin/                       JMeter PerfMon 客户端插件源码
│  ├─ pom.xml
│  ├─ README.md                  插件说明（English）
│  ├─ README.zh-CN.md            插件说明（简体中文）
│  ├─ docs/                      界面截图
│  ├─ src/main/                  插件源码
│  └─ src/test/                  69 个测试
├─ agent/                        ServerAgent Windows Only 源码
│  ├─ pom.xml                    Maven profiles: 2.2.4 legacy / 3.0.0 modern（默认 3.0.0）
│  ├─ README.md                  Agent 说明（English）
│  ├─ README.zh-CN.md            Agent 说明（简体中文）
│  ├─ src/                       采集源码
│  ├─ test/                      164 个测试
│  ├─ startAgent.bat / .sh
│  └─ zip.xml                    ZIP 发行配置
├─ installer/                    Windows 一键安装器源码
├─ docs/
│  └─ preview.png                功能标注效果图
├─ settings.xml                  阿里云 Maven 镜像配置
├─ CHANGELOG.md / CHANGELOG.zh-CN.md
├─ RELEASE_NOTES.md               当前版本发布说明（English / 简体中文）
├─ NOTICE.md
├─ LICENSE                       Apache License 2.0
├─ README.md                     English
└─ README.zh-CN.md               简体中文
```

> 仓库仅跟踪源码、测试与文档；安装包由 GitHub Releases 提供。构建输出目录 `plugin/target/` 和 `agent/target/` 已在 `.gitignore` 中忽略。

---

## Build from source / 从源码构建

环境要求：JDK 17（或支持 `--release 8` 的 JDK）、Maven 3.9.x、Windows 验证环境。

### Build Agent 3.0.0

```powershell
cd agent
mvn -s ../settings.xml -B clean package
```

默认构建 3.0.0，输出 `target/ServerAgent-Windows-Only-3.0.0.zip`。如需构建 2.2.4 原版客户端兼容版，可使用 `-Plegacy`。

### Build plugin 3.0.1-local

```powershell
cd plugin
mvn -s ../settings.xml -B -f pom.xml "-DargLine=--add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.security=ALL-UNNAMED --add-opens java.desktop/java.awt.font=ALL-UNNAMED --add-opens java.desktop/java.awt=ALL-UNNAMED" clean package
```

客户端 **69 个测试**、Agent **每个版本 164 个测试**全部通过。

---

## Validation / 验证摘要

- 客户端 69 个 JUnit 测试通过；Agent 2.2.4 / 3.0.0 各 164 个测试通过。
- 当前版本与兼容旧版分别验证：V3.0.2 安装器在已安装旧 PerfMon 插件的 JMeter 5.6.3 副本上自动备份旧 JAR 并成功运行旧计划；V3.0.0 模块化安装仍然正常。V3.0.2 安装 ZIP 已内置带最小 Java 运行时的 `ServerAgent-Windows-Only-3.0.0.zip`，启动脚本已使用内置运行时成功启动 ServerAgent 3.0.0，不依赖系统 JDK。
- 第二版单文件安装也单独验证：在干净 JMeter 5.6.3 中只放 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`，旧 PerfMon 测试计划可正常加载。
- 真实 JMeter CLI + ServerAgent 3.0.0：5 个监控系列，每个系列 8 个样本，采样时间戳中位差约 511 ms。
- 原版插件 2.1 + Agent 2.2.4：5 个系列、20 个样本，约 1 秒/点，兼容性验证通过。
- 在实际 `jmeter-plugins-cmn-jmeter-0.7.jar` classpath 下运行验证通过（编译依赖为 0.8，仅使用两版本共有 API）。
- ServerAgent 未启动场景：CLI 输出中英双语提示，无 Java 异常堆栈；启动 Agent 后重新运行可正常采集。

**已知限制 / Known limits**：仅在 Windows 环境完成实际验证，其他操作系统、机型与 JDK 版本尚未逐一实测；OSHI 的磁盘、文件系统和网卡列表在启动时缓存，不支持热插拔后的自动刷新；高级 CPU 细分、网络丢包/错误计数及 JMX/EXEC/TAIL 等能力不包含在当前初学者界面中。

---

## License & attribution

本仓库基于以下上游项目修改，遵循 Apache License 2.0（见 [LICENSE](LICENSE)）：

- [undera/perfmon-agent](https://github.com/undera/perfmon-agent) — ServerAgent
- [undera/jmeter-plugins](https://github.com/undera/jmeter-plugins) — PerfMon 客户端插件

主要修改者 / Maintainer：**RightSearch**。修改说明见 [NOTICE.md](NOTICE.md) 与 [CHANGELOG.zh-CN.md](CHANGELOG.zh-CN.md)。
仓库仅包含源代码、测试、构建配置和文档，不包含个人测试计划、运行日志、本机路径或 IDE 配置。
