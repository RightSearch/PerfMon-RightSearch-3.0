# 更新日志 — RightSearch PerfMon 3.0（简体中文）

[English](CHANGELOG.md) | **简体中文（当前）**

## 第三版 V3.0.2 — 当前版本

- 在首页 README、安装器输出和包内 README 的最显眼位置增加中英文使用顺序提醒：先关闭 JMeter，先运行 `.bat` 安装器，安装完成后再打开 JMeter；如果移动 JMeter 到新文件夹，需要对新位置重新运行 `.bat`。
- 通过隐私与内容审核的 7 张图解使用步骤已发布到 `docs/usage/`，附中英文说明；同样的 7 张图片也直接嵌入中英文仓库首页 README，并在页面顶部加入醒目的“新手先看”入口。
- Windows 10 21H2 控制台兼容：两个 `.bat` 不再强制 `chcp 65001`，改用系统默认代码页（中文 Windows 为 936）。部分旧版 Windows 10 控制台字体仍缺少中文字符（显示为方框），因此中文界面在输出前会通过 Win32 控制台字体 API 把当前窗口字体切换为 NSimSun/SimSun（并以 Microsoft YaHei 作为回退）；如果字体切换不可用，则继续使用默认字体。包内 `.txt` 说明改为带 BOM 的 UTF-8，兼容旧版记事本识别。
- 新增 `PerfMon-RightSearch-3.0.2-Windows-Installer.zip`：面向初学者的单个完整 Windows 安装包。
- ZIP 包含 `Install-PerfMon-English.bat`、`Install-PerfMon-Chinese.bat`、共用的 `Install-PerfMon.ps1`、`jmeter-plugins-perfmon-3.0.1-all-in-one.jar`、`ServerAgent-Windows-Only-3.0.0.zip`、`README.txt`、`LICENSE`、`NOTICE.md`。
- 两个 `.bat` 命名直接区分语言：`Install-PerfMon-Chinese.bat` 显示中文界面，`Install-PerfMon-English.bat` 显示英文界面；两者使用同一套安全的安装逻辑。
- 安装器自动查找 JMeter；把旧 `*perfmon*.jar` 移至 `backup\PerfMon-RightSearch\<时间戳>\`（移动备份，不删除）；安装 all-in-one JAR；提示重启 JMeter。支持手动输入或拖入 JMeter 文件夹，失败时尽力回滚。
- 内置 ServerAgent 现在自带精简 Java 运行时，初学者**不需要本机安装 JDK/JRE**。`startAgent.bat` 对路径加引号，优先使用 `runtime\bin\java.exe`，仅在缺少内置运行时（如源码构建）时回退到系统 Java 8+。
- 运行时由 Eclipse Temurin JDK 21.0.13.1+2 通过 `jlink` 生成，模块为 `java.base,java.desktop,java.logging,java.management,java.naming,java.sql`；Agent ZIP 内附 `runtime/legal/` 与 `RUNTIME-NOTICE.txt`。
- 安装器和说明按所选语言显示 ServerAgent 用法（本机/远程、TCP 4444、JMeter 主机与端口、内置 Agent ZIP 路径），并建议解压到 `D:\ServerAgent-3.0.0` 这样的简单纯英文路径以获得最佳兼容性。
- 根目录与组件文档提供 English / 简体中文；首页增加项目背景、对 `undera/perfmon-agent` 和 `undera/jmeter-plugins` 的署名、面向初学者的说明，以及通过 GitHub Issues 联系处理侵权内容的声明。
- 源码清理：删除私人路径示例和不正式的 TODO/FIXME 注释；全部 110 个 Java 文件带许可证标识；仓库不跟踪个人联系方式、本机路径、凭据、日志、IDE 文件或构建产物。
- 无法连接 Agent 时的提示已改进：逐条列出 `无法连接 / Cannot connect: 主机:端口`；提示监控本机时把 Host/IP 改为 `localhost` 或 `127.0.0.1`；监控远程机器时必须在目标机器上启动 ServerAgent 并放行 TCP 端口。
- 权限处理：安装/更新或恢复前会探测 `$JMETER_HOME\lib\ext` 与 `$JMETER_HOME` 的写入权限。若不可写，会用中英文解释原因，说明 C 盘用户可写目录与 Program Files 等受保护目录的区别，并可弹出 Windows UAC 提示在新窗口中用管理员身份继续；取消 UAC 或权限仍不足时不会改动文件。
- 验证：客户端 69 个测试、Agent 164 个测试全部通过；内置运行时成功启动 ServerAgent 3.0.0；安装器在带旧 PerfMon JAR 的 JMeter 5.6.3 副本上实测成功，旧 JAR 已备份，旧测试计划可加载并运行。
- 重复运行行为：第二次运行会识别到相同的 all-in-one JAR，直接提示“已经安装”并退出，不覆盖文件、不新增备份；若同一目录残留其他旧 JAR，只备份这些旧文件。备份目录名包含毫秒并在必要时添加后缀，避免快速重复运行时目录冲突。
- 冲突情况：若同名 all-in-one JAR 的内容不同（哈希不一致），会将它当作旧 JAR 移入备份，再安装安装包内正确的版本。
- 安装器菜单：两个中英文 `.bat` 启动后会显示双语菜单 —— **[1] 安装/更新**（自动备份）、**[2] 恢复安装前的旧插件**、**[0] 退出**。为新手考虑，恢复**不需要输入备份编号或选择目录**：安装/更新时把原来的 PerfMon JAR 复制到固定文件夹 `backup\PerfMon-RightSearch\Previous`；恢复时自动从该文件夹复制回 `lib\ext`，并先把当前 PerfMon JAR 移到 `backup\PerfMon-RightSearch-Removed\<时间戳>\`，所以恢复操作也可撤回。重复恢复不会改变文件；没有备份时会明确提示。旧安装器留下的时间戳备份会自动把最早的一份整理到 `Previous`，无需用户选择。

## 第二版 V3.0.1 — 单文件手动安装版（独立保留）

- 把客户端插件与运行依赖合并为 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`；全新 JMeter 只需在 `lib/ext/` 放这个 JAR。
- 同时提供原模块化文件和 `PerfMon-Plugin-3.0.1-Bundle.zip`（`jmeter-plugins-perfmon-3.0.1-local.jar`、`jmeter-plugins-cmn-jmeter-0.7.jar`、`perfmon-2.2.2.jar`），给已有环境使用。
- 根据反馈恢复为独立 Release：V3.0.1 保留单文件 `all-in-one.jar`、**不含内置 Java 运行时**的独立 `ServerAgent-Windows-Only-3.0.0.zip` 和 `SHA256SUMS.txt`。这是给已经安装 Java 8+ 的用户使用的手动安装版本；第三版 V3.0.2 是当前推荐的、带内置运行时的一键安装版。
- 同时提供 `PerfMon-RightSearch-3.0.1-Windows-Installer.zip`：与第三版相同的中英文安装/更新/恢复菜单和自动备份逻辑，但内置 Agent **不含 Java 运行时**（运行 Agent 的机器需要 Java 8+）。原手动单文件资产仍保留在同一个 Release。

## 第一版 V3.0.0 — 兼容旧版的模块化版本

- 保留原模块化安装方式：插件 JAR 加两个依赖 JAR，或使用 `PerfMon-Plugin-3.0.1-Bundle.zip`。

## 客户端插件 3.0.1-local

- 面向初学者的常用指标目录：6 个指标家族、11 个子项 —— CPU（使用率/空闲率）、Memory（使用率%/已用GB）、Swap（已用GB）、Disks I/O（读/写 MB/s）、Network I/O（接/发 MB/s）、TCP（已建立/等待关闭）。
- 中英文切换覆盖标题、表头、指标与参数选项、图表标题、图例和错误提示；自动单位；按类别分图并使用短图例。
- 保留旧版四字段 `metricConnections`；非法参数、重复行和旧单位在加载时规范化并写回测试计划。
- Agent 启动前检查：采集前进行 TCP 探测。ServerAgent 不可达时 GUI 显示中英双语弹窗，CLI 写入 stdout 与 `jmeter.log`，跳过本次采集，不产生连接异常堆栈；`testEnded` 释放 `workerHost`。
- 采样错误显示在浅红色面板中，下一次成功采样后自动清除。
- 移除参数助手、模板按钮、独立自动配色按钮、Rows/Settings/Preview、Configure 与 Log/Display Only 控件；顶部保留动态双语标题。
- 69 个 JUnit 测试通过；使用真实 `jmeter-plugins-cmn-jmeter-0.7.jar` 的运行探针通过。

## ServerAgent Windows Only 3.0.0

- 在 2.2.4 原版客户端兼容版基础上，将采集层从 SIGAR 迁移至 OSHI 6.6.5。
- 支持 `interval:0.5`（500 ms Worker，最小 100 ms）与 `unit=gb`（long 运算，避免溢出）；2.2.4 对 3.0 专属参数安全回退并记录警告。
- Windows CPU 的 `system` 合并 SYSTEM+IRQ+SOFTIRQ，首个样本为 0；网络速率使用纳秒差分；内存使用量为总量减可用量；无效行隔离。
- Maven `modern` 构建 3.0.0 并启用 `agent.extensions=true`，`legacy` 仍可构建 2.2.4。Java 8 字节码（`--release 8`）、Maven compiler 3.13.0、Surefire 3.2.5、阿里云镜像位于 `settings.xml`。
- 两个版本各有 164 个测试通过；真机 Agent 启动、Socket 探测、原版插件 2.1 + Agent 2.2.4 兼容性，以及新插件 3.0.1 + Agent 3.0.0 联调均通过。
