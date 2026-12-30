# PerfMon RightSearch 3.0.2 — Third Edition: Windows Installer with Bundled ServerAgent and Java Runtime / 第三版：内置 ServerAgent 与 Java 运行时的 Windows 一键安装包

The current release for beginners. Version naming: first edition **V3.0.0** (legacy modular), second edition **V3.0.1** (Windows installer without bundled runtime; manual single-file option also kept), third edition **V3.0.2** (this release). All three editions are kept in separate Releases; only one edition should be installed in a given JMeter copy.

面向初学者的当前版本。版本命名：第一版 **V3.0.0**（旧版模块化）、第二版 **V3.0.1**（不内置运行时的 Windows 一键安装版，同时保留手动单文件方式）、第三版 **V3.0.2**（本次发布）。三个版本分别保留在独立 Release；同一个 JMeter 一次只安装一个版本。

## Before you open JMeter / 打开 JMeter 之前

> **Close JMeter → extract this ZIP → run `Install-PerfMon-Chinese.bat` or `Install-PerfMon-English.bat` → follow the prompts → start JMeter.**  
> Run the installer **before** opening JMeter. Installation/restore is blocked while JMeter is running. If you move JMeter to another folder, run the `.bat` again for the new folder so the plugin is installed in that JMeter's `lib\ext`.
>
> **先关闭 JMeter → 解压本 ZIP → 运行 `Install-PerfMon-Chinese.bat` 或 `Install-PerfMon-English.bat` → 按提示操作 → 再启动 JMeter。**  
> 必须在打开 JMeter **之前**运行安装器；JMeter 正在运行时安装/恢复会被拒绝。如果移动了 JMeter 到新文件夹，需要对新位置的 JMeter 再运行一次 `.bat`。

## Download / 下载

- `PerfMon-RightSearch-3.0.2-Windows-Installer.zip` — the single complete package / 一个完整的安装包
  - `Install-PerfMon-English.bat` — English one-click installer / 英文一键安装器
  - `Install-PerfMon-Chinese.bat` — Chinese one-click installer / 中文一键安装器
  - `Install-PerfMon.ps1` — shared installer script selected by the two `.bat` files
  - `VERSION.txt` — package version / 安装包版本
  - `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` — client plugin with its runtime dependencies / 已内置依赖的客户端插件
  - `ServerAgent-Windows-Only-3.0.0.zip` — matching Windows ServerAgent **with a bundled minimal Java runtime** / 配套 Windows Agent，**内置最小 Java 运行时**
  - `README.txt` — English / 简体中文 guide
  - `LICENSE`, `NOTICE.md`
- `SHA256SUMS.txt` — package checksum / 安装包校验值

## Install / 安装

### 中文

1. 关闭 JMeter。
2. 下载并解压 `PerfMon-RightSearch-3.0.2-Windows-Installer.zip`（不要直接在压缩包里运行）。
3. 双击 `Install-PerfMon-Chinese.bat`（中文界面）或 `Install-PerfMon-English.bat`（English UI），在菜单中选择 **[1] 安装或更新 PerfMon 插件**。
   - 安装器会自动查找 JMeter；找不到时按提示输入路径，或把 JMeter 文件夹拖到 `.bat` 上。
   - 自动识别并备份旧 `*perfmon*.jar` 到 `$JMETER_HOME\backup\PerfMon-RightSearch\<时间戳>\`（移动备份，不删除）。
   - 把 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` 安装到 `lib\ext\`，不需要在 `lib\` 另放 PerfMon 依赖。
   - 启动时按所选语言显示 ServerAgent 使用方法，并给出内置 Agent ZIP 的路径。
4. 按窗口提示完成，然后重新启动 JMeter。以后想恢复安装前的旧插件：再次运行同一个 `.bat`，选择 **[2] 恢复安装前的旧插件** 即可；**不需要输入编号或选择目录**，安装器自动使用固定文件夹 `backup\PerfMon-RightSearch\Previous`。

ServerAgent 是独立程序，不在 JMeter 的 `lib\ext` 中运行：

1. 把安装包中的 `ServerAgent-Windows-Only-3.0.0.zip` 解压到独立文件夹（不要放进 JMeter 目录）。建议用简单路径，例如 `D:\ServerAgent-3.0.0`，路径尽量不含中文、空格或特殊符号。
2. 本机监控：运行 `startAgent.bat --tcp-port 4444 --udp-port 0`，并保持窗口打开。启动脚本会自动使用**内置最小 Java 运行时**，不需要本机安装 JDK/JRE。
3. 监控远程 Windows 服务器：把解压后的整个 ServerAgent 文件夹复制到目标服务器，运行同样命令，并在目标服务器防火墙放行 TCP 4444。
4. 在 JMeter 的 PerfMon 监听器里填：主机 `localhost`（本机 Agent）或服务器 IP（远程），端口 `4444`。

### English

1. Close JMeter.
2. Download and extract `PerfMon-RightSearch-3.0.2-Windows-Installer.zip` (do not run it from inside the ZIP).
3. Double-click `Install-PerfMon-English.bat` (English UI) or `Install-PerfMon-Chinese.bat` (Chinese UI), then choose **[1] Install or update the PerfMon plugin** in the menu.
   - The installer finds JMeter automatically; if not found, enter the path or drag the JMeter folder onto the `.bat`.
   - It identifies and backs up old `*perfmon*.jar` files to `$JMETER_HOME\backup\PerfMon-RightSearch\<timestamp>\` (a backup, not deletion).
   - It installs `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` into `lib\ext\`; no extra PerfMon dependency is needed in `lib\`.
   - At startup it prints ServerAgent instructions in the selected language, including the path to the bundled Agent ZIP.
4. Follow the prompts, then start JMeter again. To restore the plugin used before installation: run the same `.bat` and choose **[2] Restore previous PerfMon plugin from backup**. No number or folder selection is needed; it automatically uses the fixed `backup\PerfMon-RightSearch\Previous` folder.

ServerAgent is a separate application, not a JMeter `lib\ext` plugin:

1. Extract `ServerAgent-Windows-Only-3.0.0.zip` to a separate folder (not inside the JMeter folder). Use a simple path such as `D:\ServerAgent-3.0.0`; avoid Chinese characters, spaces or unusual symbols where possible.
2. Local monitoring: run `startAgent.bat --tcp-port 4444 --udp-port 0` and keep the window open. The launcher uses the **bundled minimal Java runtime** automatically; no local JDK/JRE installation is required.
3. Remote monitoring: copy the extracted ServerAgent folder to the target Windows server, run the same command there, and allow inbound TCP 4444 in that server's firewall.
4. In the JMeter PerfMon listener, set Host to `localhost` (local Agent) or the server IP (remote Agent), and Port to `4444`.

## Why old plugin JARs are backed up / 为什么要备份旧插件

Old PerfMon plugin JARs and the all-in-one JAR contain the same class names (for example `kg.apc.jmeter.perfmon.PerfMonCollector`). If both stay in `lib\ext`, JMeter may load the old version or report class conflicts. The installer therefore moves old JARs into `backup\PerfMon-RightSearch\<timestamp>\` instead of deleting them.

旧插件与 all-in-one JAR 包含同名类（例如 `kg.apc.jmeter.perfmon.PerfMonCollector`）；同时留在 `lib\ext` 可能加载到旧版本或产生冲突。所以安装器将旧 JAR **移动到备份目录**，不删除。

- Old files are not deleted; they remain in the backup folder.
- Restore from the menu: run either `.bat` and choose **[2] Restore previous PerfMon plugin from backup**. No backup list or number input is shown; for novice users it automatically uses the single fixed `backup\PerfMon-RightSearch\Previous` folder.
- Install/update copies the original PerfMon JARs into `Previous` as the restore point. Timestamped backup folders are internal history only; restore always reads `Previous`. For a JMeter that already has only timestamped backups from an earlier installer build, restore automatically promotes the oldest such backup into `Previous` once.
- Restore copies the JARs from `Previous` back to `lib\ext` and keeps `Previous`. Before restoring, it moves current PerfMon JARs to `backup\PerfMon-RightSearch-Removed\<timestamp>\` (not deleted), so even the restore can be reversed. Repeated restore is a no-op; when no backup exists, the installer says so clearly.
- Test plans (`.jmx`) and user data are not modified.

## Releases / 版本

| Edition | Version | Status / Install |
|---|---|---|
| Third edition | **V3.0.2** (current) | Complete Windows installer with bundled ServerAgent and Java runtime |
| [Second edition](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.1) | V3.0.1 (available) | Windows installer without a bundled runtime: same install/update/restore menu, Agent requires Java 8+; manual single-file assets also kept |
| [First edition](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0) | V3.0.0 (legacy) | Kept for existing modular setups: plugin JAR + two dependencies, or the Bundle |

The intermediate V3.0.3 package was removed and its work was folded into the current V3.0.2 third edition. The second-edition V3.0.1 Release is retained. Install only one edition in a given JMeter copy.

## Runtime and licensing / 运行时与许可

- The Agent ZIP includes a minimal Java runtime generated with `jlink` from **Eclipse Temurin JDK 21.0.13.1+2** (Windows x64).
- Modules: `java.base,java.desktop,java.logging,java.management,java.naming,java.sql`.
- Build flags: `--strip-debug --no-header-files --no-man-pages --compress=zip-6`.
- OpenJDK runtime license: GPLv2 with the Classpath Exception; see `runtime/legal/` inside the Agent ZIP and `RUNTIME-NOTICE.txt`.
- The runtime is included only in the Release package, not in the Git source repository.

## Unreachable-Agent guidance / 无法连接时的提示

- If the TCP preflight cannot reach a configured `host:port`, the plugin now lists each failed endpoint as `无法连接 / Cannot connect: host:port`.
- It advises `localhost` (or `127.0.0.1`) when monitoring this computer, and explains that remote monitoring requires ServerAgent on the remote machine with its TCP port allowed in the firewall. Starting the Agent only on the current computer cannot collect another machine's metrics.
- 如果 TCP 预检无法连接配置的 `host:port`，插件会逐条显示 `无法连接 / Cannot connect: host:port`。
- 监控本机时会提示把 Host/IP 改为 `localhost`（或 `127.0.0.1`）；监控远程机器时，必须在目标机器上启动 ServerAgent 并在防火墙放行对应 TCP 端口。只在当前电脑启动 Agent 不能采集另一台机器的指标。

## Permissions / 管理员权限

- The installer probes write access to `$JMETER_HOME\lib\ext` and `$JMETER_HOME` before install/update or restore.
- A user-writable JMeter folder on C: (for example `C:\apache-jmeter-5.6.3` or a folder under the user profile) normally needs no administrator rights. Protected folders such as `C:\Program Files\...` do.
- If write access is missing, a bilingual message explains the issue and offers a Windows UAC prompt to continue as administrator in a new window. Declining the UAC prompt or having insufficient permissions leaves files unchanged.
- 安装/更新或恢复前会探测 `$JMETER_HOME\lib\ext` 与 `$JMETER_HOME` 的写入权限。
- C 盘上当前用户可写的 JMeter 目录（例如 `C:\apache-jmeter-5.6.3` 或用户目录下的文件夹）通常不需要管理员权限；`C:\Program Files\...` 等受保护目录需要。
- 若没有写入权限，会用中英文解释原因，并可弹出 Windows UAC 提示在新窗口中用管理员身份继续；取消 UAC 或权限不足时不会改动任何文件。

## Verification / 验证

- The bundled runtime started `ServerAgent Windows Only v3.0.0` successfully on Windows and listened on the configured TCP port.
- `startAgent.bat` uses `runtime\bin\java.exe` when present and falls back to system Java 8+ only when the runtime is missing (source builds).
- The installer ZIP includes `ServerAgent-Windows-Only-3.0.0.zip` with `runtime/`, `RUNTIME-NOTICE.txt` and the runtime's `legal/` files.
- On a JMeter 5.6.3 copy with the legacy plugin installed: the old `jmeter-plugins-perfmon-3.0.1-local.jar` was moved to backup, `lib\ext` retained only the all-in-one JAR, and JMeter CLI loaded and ran the existing test plan with no `ClassNotFoundException` or XML error.
- Repeated-run boundary tested: a second run detected the identical all-in-one JAR, printed "already installed", changed no files and created no additional backup. Adding a leftover old PerfMon JAR beside the current all-in-one JAR and rerunning moved only the old JAR to backup. Existing old JARs with multiple entries are handled by the same backup loop, and unique millisecond backup folder names prevent overwriting earlier backups.
- Same-name/different-content test: replacing the installed `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` with an older JAR of the same name caused the installer to back up that conflicting JAR and install the bundled correct version; the following run was a no-op again.
- Restore menu tested end-to-end with **no backup selection prompt**: install copied the original local JAR to `Previous`; choosing restore automatically moved the installed all-in-one to `backup\PerfMon-RightSearch-Removed\<timestamp>\` and put the original local JAR back into `lib\ext`; a second restore made no change. A copy with only old timestamped backups was also migrated automatically to `Previous`. The same menu is included in the second-edition V3.0.1 installer ZIP (without a bundled Java runtime).
- Client: 69 JUnit tests pass; Agent: 164 tests pass. Legacy V3.0.0 installation is still verified separately.

License: Apache-2.0 for the project (based on undera/perfmon-agent and undera/jmeter-plugins); bundled OpenJDK runtime under GPLv2+CE.  
Maintainer: RightSearch.
