PerfMon RightSearch Second Edition - Windows Installer (V3.0.1, no bundled Java runtime)
PerfMon RightSearch 第二版 · Windows 一键安装器（V3.0.1，不内置 Java 运行时）
================================================================

IMPORTANT / 重要：
- Close JMeter first. Run this `.bat` installer BEFORE opening JMeter; installation is blocked while JMeter is running.
- 请先关闭 JMeter。必须在打开 JMeter **之前**运行本 `.bat` 安装器；JMeter 正在运行时安装器不会修改文件。
- If you move JMeter to another folder, run the `.bat` again for the new folder.
- 如果移动了 JMeter 到新文件夹，需要对新位置的 JMeter 再运行一次 `.bat`。

ENGLISH
-------
This is the second edition. It installs or updates the JMeter PerfMon plugin, backs up old plugin
JARs, and can restore the plugin you used before installation. The bundled standalone ServerAgent
does NOT include a Java runtime: Java 8+ is required on the machine where ServerAgent runs.
If you do not have Java, use the third edition V3.0.2 with the bundled runtime.

What is in the ZIP
- Install-PerfMon-English.bat: English installer entry point.
- Install-PerfMon-Chinese.bat: Chinese installer entry point (中文界面).
- Install-PerfMon.ps1: shared installer script selected by the two `.bat` files.
- VERSION.txt: package version (3.0.1).
- jmeter-plugins-perfmon-3.0.1-all-in-one.jar: single-file JMeter plugin (dependencies included).
- ServerAgent-Windows-Only-3.0.0.zip: matching standalone Windows ServerAgent (no bundled Java runtime).
- README.txt: this bilingual guide.
- LICENSE, NOTICE.md.

How to use
1. Close JMeter.
2. Extract PerfMon-RightSearch-3.0.1-Windows-Installer.zip to a folder (do not run it from inside the ZIP).
3. Double-click `Install-PerfMon-English.bat` for English, or `Install-PerfMon-Chinese.bat` for Chinese.
4. Choose an action in the menu:
   [1] Install or update the PerfMon plugin (automatically backs up old plugins)
   [2] Restore the previous PerfMon plugin from backup
   [0] Exit

Install / update
- Finds JMeter automatically, or accepts a typed/dragged JMeter folder.
- Moves old *perfmon*.jar files from lib\ext to backup\PerfMon-RightSearch\<timestamp>\ (a reversible move, not deletion).
- Copies jmeter-plugins-perfmon-3.0.1-all-in-one.jar into lib\ext. It already contains the two runtime dependencies.
- Re-running with the same all-in-one JAR is a no-op; a same-named JAR with different content is backed up and replaced.
- Restart JMeter after installation.

Restore the previous plugin
- Re-run the `.bat` and choose [2]. No backup number or folder selection is needed: it automatically
  restores from the fixed folder backup\PerfMon-RightSearch\Previous.
- During install/update the original PerfMon JARs are copied to Previous as the restore point; timestamped folders are history only.
- Restore copies the JARs from Previous back to lib\ext and keeps the Previous folder.
- Current PerfMon JARs are first moved to backup\PerfMon-RightSearch-Removed\<timestamp>\ (not deleted).
- Restore is idempotent; if there is no backup, the installer says so clearly.
- Restart JMeter after restoring.

How to use ServerAgent
1. Extract ServerAgent-Windows-Only-3.0.0.zip to a separate folder (for example D:\ServerAgent-3.0.0).
2. Install Java 8+ on the machine where ServerAgent will run, then run:
   startAgent.bat --tcp-port 4444 --udp-port 0
   Keep that window open.
3. Remote monitoring: copy the extracted ServerAgent folder to the target Windows server, run the
   same command there, and allow inbound TCP 4444 in that server's firewall.
4. In JMeter's PerfMon listener set Host to localhost (local Agent) or the server IP (remote), Port 4444.
5. If the Agent is not running, the plugin shows a bilingual notice instead of a Java error stack trace.

Notes
- Permissions: install/update and restore need write access to lib\ext and backup. A user-writable JMeter
  folder on C: (for example C:\apache-jmeter-5.6.3 or a folder under the user profile) normally needs no
  administrator rights; protected folders such as C:\Program Files\... do. If write access is missing,
  the installer explains this bilingually and offers a Windows UAC prompt to continue as administrator
  in a new window. Declining leaves files unchanged.
- Close JMeter before running install/update or restore.
- User data and test plans (.jmx) are not modified.
- Install only one PerfMon plugin edition in a given JMeter copy.

中文
----
这是第二版：可安装或更新 JMeter PerfMon 插件、自动备份旧插件 JAR，并可从备份恢复安装前的旧插件。
本版配套的独立 ServerAgent **不内置 Java 运行时**：运行 ServerAgent 的机器需要安装 Java 8+。
如果不想安装 Java，请使用第三版 V3.0.2（含内置最小 Java 运行时）。

【压缩包内有什么】
- Install-PerfMon-Chinese.bat：中文安装入口。
- Install-PerfMon-English.bat：英文安装入口。
- Install-PerfMon.ps1：两个 `.bat` 共用的安装/恢复脚本。
- VERSION.txt：安装包版本（3.0.1）。
- jmeter-plugins-perfmon-3.0.1-all-in-one.jar：单文件 JMeter 插件（已含依赖）。
- ServerAgent-Windows-Only-3.0.0.zip：配套独立 Windows ServerAgent（不内置 Java 运行时）。
- README.txt：本说明。
- LICENSE、NOTICE.md。

【使用方法】
1. 关闭 JMeter。
2. 把 PerfMon-RightSearch-3.0.1-Windows-Installer.zip 解压到任意文件夹（不要直接在压缩包里双击）。
3. 中文界面双击 `Install-PerfMon-Chinese.bat`，英文界面双击 `Install-PerfMon-English.bat`。
4. 在菜单中选择操作：
   [1] 安装或更新 PerfMon 插件（自动备份旧插件）
   [2] 恢复安装前的旧 PerfMon 插件
   [0] 退出

【安装 / 更新】
- 自动查找 JMeter；也支持输入路径或把 JMeter 文件夹拖到 `.bat`。
- 把旧 `*perfmon*.jar` 从 lib\ext 移到 backup\PerfMon-RightSearch\<时间戳>\（移动备份，不删除）。
- 把 jmeter-plugins-perfmon-3.0.1-all-in-one.jar 复制到 lib\ext；该 JAR 已内置两个运行依赖。
- 重复运行相同版本不会重复覆盖；若同名 JAR 内容不同，会备份旧文件并安装正确版本。
- 安装后重新启动 JMeter。

【恢复旧插件】
- 再次运行 `.bat`，选择 [2] 即可，**不需要输入备份编号，也不需要选择目录**；安装器会自动从固定文件夹
  backup\PerfMon-RightSearch\Previous 恢复。
- 安装/更新时原 PerfMon JAR 会复制到 `Previous` 作为恢复点；带时间戳的文件夹仅作为内部历史保留。
- 恢复会把 `Previous` 里的 JAR 复制回 lib\ext，`Previous` 本身保留。
- 恢复前会把当前 PerfMon JAR 移到 backup\PerfMon-RightSearch-Removed\<时间戳>\（不删除）。
- 重复恢复不会改变文件；没有任何备份时会明确提示。
- 恢复后重新启动 JMeter。

【ServerAgent 使用方法】
1. 把 ServerAgent-Windows-Only-3.0.0.zip 解压到独立文件夹（例如 D:\ServerAgent-3.0.0）。
2. 在运行 ServerAgent 的机器上安装 Java 8+，然后在该文件夹运行：
   startAgent.bat --tcp-port 4444 --udp-port 0
   并保持窗口打开。
3. 监控远程 Windows 服务器：把整个 ServerAgent 文件夹复制到目标服务器，运行同样命令，
   并在该服务器防火墙允许 TCP 4444 入站。
4. 在 JMeter 的 PerfMon 监听器中填写：主机 localhost（本机）或服务器 IP（远程），端口 4444。
5. 如果 Agent 没启动，插件会显示中英文提示，不会抛出一屏 Java 异常。

【说明】
- 权限：安装/更新和恢复需要写入 lib\ext 与 backup 的权限。C 盘上当前用户可写的 JMeter 目录（例如
  `C:\apache-jmeter-5.6.3` 或用户目录下的文件夹）通常不需要管理员权限；`C:\Program Files\...` 等受保护目录才需要。
  若没有写入权限，安装器会用中英文说明，并可弹出 Windows UAC 提示在新窗口中用管理员身份继续；取消不会改动文件。
- 安装/更新或恢复前请关闭 JMeter。
- 安装器不会修改用户数据或测试计划（.jmx）。
- 同一个 JMeter 中只安装一个 PerfMon 插件版本。
