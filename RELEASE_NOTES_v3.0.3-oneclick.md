# PerfMon RightSearch 3.0.3 — Third Edition Enhanced: One-Click Installer with Bundled ServerAgent / 第三版增强：内置 ServerAgent 的一键安装器

This is the third-edition enhanced package, published separately from first edition `V3.0.0`, second edition `V3.0.1`, and the earlier V3.0.2 installer. It does not overwrite them.

这是第三版增强包，与第一版 `V3.0.0`、第二版 `V3.0.1` 和较早的 V3.0.2 安装器分开维护，不会覆盖它们。

## Downloads / 下载 — V3.0.3

- **One complete installer ZIP / 一个完整的安装包**：`PerfMon-OneClick-Installer-3.0.3.zip`
  - `Install-PerfMon.bat`
  - `Install-PerfMon.ps1`
  - `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`
  - `ServerAgent-Windows-Only-3.0.0.zip`
  - `README-ThirdEdition.txt`（English / 简体中文）
- **Checksums / 校验文件**：`SHA256SUMS.txt`

The matching ServerAgent is now **inside the installer ZIP**, so a beginner only needs to download one package from this Release.

配套 ServerAgent 已经**直接放进安装 ZIP**，只需要下载这一个安装包即可开始。

## Install / 安装

### 中文

1. 关闭正在运行的 JMeter。
2. 下载并解压 `PerfMon-OneClick-Installer-3.0.3.zip`（不要直接在压缩包里双击）。
3. 双击 `Install-PerfMon.bat`。
   - 安装器会自动查找 JMeter；找不到时按提示输入路径，或把 JMeter 文件夹拖到 `.bat` 上。
   - 安装器会把旧 `*perfmon*.jar` 移到 `$JMETER_HOME\backup\PerfMon-RightSearch\<时间戳>\`（移动备份，不删除）。
   - 安装器把 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` 装到 `lib\ext\`。
   - 安装器还会在窗口中用**中英文显示 ServerAgent 使用方法**，并给出内置的 Agent ZIP 路径。
4. 按窗口提示操作，然后重新启动 JMeter。

ServerAgent 是独立程序，不在 JMeter 的 `lib\ext` 中运行：

1. 将安装包中的 `ServerAgent-Windows-Only-3.0.0.zip` 解压到独立文件夹（不要放进 JMeter 目录）。
2. 本机监控：运行 `startAgent.bat --tcp-port 4444 --udp-port 0` 并保持窗口打开（需要 Java 8+）。
3. 监控远程 Windows 服务器：把解压后的整个 ServerAgent 文件夹复制到目标机器再运行，并让目标机器的防火墙放行 TCP 4444。
4. 在 JMeter 的 PerfMon 监听器中填写：主机 `localhost`（本机）或服务器 IP（远程），端口 `4444`。

### English

1. Close JMeter.
2. Download and extract `PerfMon-OneClick-Installer-3.0.3.zip` (do not run it from inside the ZIP).
3. Double-click `Install-PerfMon.bat`.
   - It finds JMeter automatically; if not found, enter a path or drag the JMeter folder onto the `.bat`.
   - It moves old `*perfmon*.jar` files to `$JMETER_HOME\backup\PerfMon-RightSearch\<timestamp>\` (a backup, not deletion).
   - It installs `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` into `lib\ext\`.
   - It prints **bilingual ServerAgent instructions**, including the path to the bundled Agent ZIP.
4. Follow the prompts, then start JMeter again.

ServerAgent remains a separate application, not a JMeter `lib\ext` plugin:

1. Extract `ServerAgent-Windows-Only-3.0.0.zip` from the installer folder to a separate folder (not inside the JMeter folder).
2. Local monitoring: run `startAgent.bat --tcp-port 4444 --udp-port 0` and keep the window open (Java 8+ required).
3. Remote monitoring: copy the extracted ServerAgent folder to the target Windows server, run the same command there, and allow inbound TCP 4444 in that server's firewall.
4. In the JMeter PerfMon listener, set Host to `localhost` (local Agent) or the server IP (remote Agent), and Port to `4444`.

## Why old plugin JARs are backed up / 为什么要备份旧插件

Old PerfMon plugin JARs and the all-in-one JAR contain the same class names (for example `kg.apc.jmeter.perfmon.PerfMonCollector`). If both stay in `lib\ext`, JMeter may load the old version or report class conflicts. The installer therefore moves old JARs into `backup\PerfMon-RightSearch\<timestamp>\` instead of deleting them.

旧插件与 all-in-one JAR 都包含 `kg.apc.jmeter.perfmon.PerfMonCollector` 等同名类；同时留在 `lib\ext` 可能加载到旧版本或产生冲突。所以安装器将旧 JAR **移动到备份目录**，不删除。

- Old files are not deleted; they remain in the backup folder.
- To restore: remove `lib\ext\jmeter-plugins-perfmon-3.0.1-all-in-one.jar`, then copy the backup JARs back to `lib\ext`.
- Test plans (`.jmx`) and user data are not modified.

## Editions / 版本关系

| Edition | Release | Install |
|---|---|---|
| Third enhanced V3.0.3 | This Release | One-click installer with bundled ServerAgent |
| Third V3.0.2 | [V3.0.2](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.2) | Earlier one-click installer (Agent downloaded separately) |
| Second V3.0.1 | [V3.0.1](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.1) | Manual single-file `all-in-one.jar` |
| First V3.0.0 | [V3.0.0](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0) | Modular plugin JAR + two dependency JARs / Bundle |

Each edition has separate Release assets. Install only one edition in a given JMeter copy.

## Verification / 验证

- The installer ZIP includes `ServerAgent-Windows-Only-3.0.0.zip`; the installer verifies it exists and prints the bilingual ServerAgent guide with its path.
- Tested on a JMeter 5.6.3 copy with the first-edition plugin: the old `jmeter-plugins-perfmon-3.0.1-local.jar` was moved to backup, `lib\ext` retained only the all-in-one JAR, and JMeter CLI loaded and ran the existing test plan with no `ClassNotFoundException` or XML error.
- First edition, second edition and the V3.0.2 installer remain unchanged in their own Releases.

License: Apache-2.0 (based on undera/perfmon-agent and undera/jmeter-plugins).  
Maintainer: RightSearch.
