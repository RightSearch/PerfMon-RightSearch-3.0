# PerfMon RightSearch 3.0.3 — Windows Installer / Windows 一键安装版

The current, self-contained Windows package for beginners. This release supersedes the intermediate V3.0.1 and V3.0.2 packages; the legacy V3.0.0 modular release is kept separately.

面向初学者的当前完整 Windows 安装包。本版本替代中间版本 V3.0.1、V3.0.2；兼容旧版的 V3.0.0 模块化安装另行保留。

## Download / 下载

- `PerfMon-RightSearch-3.0.3-Windows-Installer.zip` — the single complete package / 一个完整的安装包
  - `Install-PerfMon-English.bat` — English one-click installer / English 一键安装器
  - `Install-PerfMon-Chinese.bat` — Chinese one-click installer / 中文一键安装器
  - `Install-PerfMon.ps1` — shared installer script selected by the two `.bat` files
  - `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` — client plugin with its runtime dependencies / 已内置依赖的客户端插件
  - `ServerAgent-Windows-Only-3.0.0.zip` — matching Windows ServerAgent / 配套 Windows Agent
  - `README.txt` — English / 简体中文 guide
  - `LICENSE`, `NOTICE.md`
- `SHA256SUMS.txt` — package checksum / 安装包校验值

## Install / 安装

### 中文

1. 关闭 JMeter。
2. 下载并解压 `PerfMon-RightSearch-3.0.3-Windows-Installer.zip`（不要直接在压缩包里运行）。
3. 双击 `Install-PerfMon-Chinese.bat`（中文界面）或 `Install-PerfMon-English.bat`（English UI）。
   - 安装器会自动查找 JMeter；找不到时按提示输入路径，或把 JMeter 文件夹拖到 `.bat` 上。
   - 自动识别并备份旧 `*perfmon*.jar` 到 `$JMETER_HOME\backup\PerfMon-RightSearch\<时间戳>\`（移动备份，不删除）。
   - 把 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` 安装到 `lib\ext\`，不需要在 `lib\` 另放 PerfMon 依赖。
   - 启动时用**中英文显示 ServerAgent 使用方法**，并给出内置 Agent ZIP 的路径。
4. 按窗口提示完成，然后重新启动 JMeter。

ServerAgent 是独立程序，不在 JMeter 的 `lib\ext` 中运行：

1. 把安装包中的 `ServerAgent-Windows-Only-3.0.0.zip` 解压到独立文件夹（不要放进 JMeter 目录）。
2. 本机监控：运行 `startAgent.bat --tcp-port 4444 --udp-port 0`，并保持窗口打开（需要 Java 8+）。
3. 监控远程 Windows 服务器：把解压后的整个 ServerAgent 文件夹复制到目标服务器，运行同样命令，并在目标服务器防火墙放行 TCP 4444。
4. 在 JMeter 的 PerfMon 监听器里填：主机 `localhost`（本机 Agent）或服务器 IP（远程），端口 `4444`。

### English

1. Close JMeter.
2. Download and extract `PerfMon-RightSearch-3.0.3-Windows-Installer.zip` (do not run it from inside the ZIP).
3. Double-click `Install-PerfMon-English.bat` (English UI) or `Install-PerfMon-Chinese.bat` (Chinese UI).
   - The installer finds JMeter automatically; if not found, enter the path or drag the JMeter folder onto the `.bat`.
   - It identifies and backs up old `*perfmon*.jar` files to `$JMETER_HOME\backup\PerfMon-RightSearch\<timestamp>\` (a backup, not deletion).
   - It installs `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` into `lib\ext\`; no extra PerfMon dependency is needed in `lib\`.
   - At startup it prints **bilingual ServerAgent instructions**, including the path to the bundled Agent ZIP.
4. Follow the prompts, then start JMeter again.

ServerAgent is a separate application, not a JMeter `lib\ext` plugin:

1. Extract `ServerAgent-Windows-Only-3.0.0.zip` from the installer folder to a separate folder (not inside the JMeter folder).
2. Local monitoring: run `startAgent.bat --tcp-port 4444 --udp-port 0` and keep the window open (Java 8+ required).
3. Remote monitoring: copy the extracted ServerAgent folder to the target Windows server, run the same command there, and allow inbound TCP 4444 in that server's firewall.
4. In the JMeter PerfMon listener, set Host to `localhost` (local Agent) or the server IP (remote Agent), and Port to `4444`.

## Why old plugin JARs are backed up / 为什么要备份旧插件

Old PerfMon plugin JARs and the all-in-one JAR contain the same class names (for example `kg.apc.jmeter.perfmon.PerfMonCollector`). If both stay in `lib\ext`, JMeter may load the old version or report class conflicts. The installer therefore moves old JARs into `backup\PerfMon-RightSearch\<timestamp>\` instead of deleting them.

旧插件与 all-in-one JAR 包含同名类（例如 `kg.apc.jmeter.perfmon.PerfMonCollector`）；同时留在 `lib\ext` 可能加载到旧版本或产生冲突。所以安装器将旧 JAR **移动到备份目录**，不删除。

- Old files are not deleted; they remain in the backup folder.
- To restore: remove `lib\ext\jmeter-plugins-perfmon-3.0.1-all-in-one.jar`, then copy the backup JARs back to `lib\ext`.
- Test plans (`.jmx`) and user data are not modified.

## Releases / 版本

| Release | Purpose | Install |
|---|---|---|
| **V3.0.3** (current) | Current complete beginner package | One-click Windows installer with bundled ServerAgent |
| [V3.0.0](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0) (legacy) | Kept for existing modular setups | Modular plugin JAR + two dependencies, or the V3.0.0 Bundle |

Intermediate V3.0.1 and V3.0.2 releases have been removed. Install only one edition in a given JMeter copy.

## Verification / 验证

- The installer ZIP includes `ServerAgent-Windows-Only-3.0.0.zip`; the installer verifies it exists and prints a bilingual ServerAgent guide with its path.
- On a JMeter 5.6.3 copy with the legacy plugin installed: the old `jmeter-plugins-perfmon-3.0.1-local.jar` was moved to backup, `lib\ext` retained only the all-in-one JAR, and JMeter CLI loaded and ran the existing test plan with no `ClassNotFoundException` or XML error.
- Client: 69 JUnit tests pass; Agent: 164 tests pass. Legacy V3.0.0 installation is still verified separately.

License: Apache-2.0 (based on undera/perfmon-agent and undera/jmeter-plugins).  
Maintainer: RightSearch.
