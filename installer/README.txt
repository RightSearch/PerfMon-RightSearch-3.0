PerfMon RightSearch Third Edition - Windows Installer (V3.0.2)
PerfMon RightSearch 第三版 · Windows 一键安装器（V3.0.2，内置 ServerAgent 与 Java 运行时）
================================================================

IMPORTANT / 重要：
- Close JMeter first. Run this `.bat` installer BEFORE opening JMeter; installation is blocked while JMeter is running.
- 请先关闭 JMeter。必须在打开 JMeter **之前**运行本 `.bat` 安装器；JMeter 正在运行时安装器不会修改文件。
- If you move JMeter to another folder, run the `.bat` again for the new folder.
- 如果移动了 JMeter 到新文件夹，需要对新位置的 JMeter 再运行一次 `.bat`。

ENGLISH
-------
This is the current third edition. It installs or updates the JMeter PerfMon plugin, backs up old
plugin JARs, and can restore the plugin you used before installation. ServerAgent is bundled with
a minimal Java runtime, so no local JDK/JRE is required for beginners.

What is in the ZIP
- Install-PerfMon-English.bat: English installer entry point.
- Install-PerfMon-Chinese.bat: Chinese installer entry point (中文界面).
- Install-PerfMon.ps1: shared installer script selected by the two `.bat` files.
- VERSION.txt: package version (3.0.2).
- jmeter-plugins-perfmon-3.0.1-all-in-one.jar: single-file JMeter plugin (dependencies included).
- ServerAgent-Windows-Only-3.0.0.zip: matching Windows ServerAgent with a bundled minimal Java runtime.
- README.txt: this guide.
- RUNTIME-NOTICE.txt: bundled Java runtime notice.
- LICENSE, NOTICE.md.

How to use
1. Close JMeter.
2. Extract PerfMon-RightSearch-3.0.2-Windows-Installer.zip to a folder (do not run it from inside the ZIP).
3. Double-click `Install-PerfMon-English.bat` for English, or `Install-PerfMon-Chinese.bat` for Chinese.
4. Choose an action in the menu:
   [1] Install or update the PerfMon plugin (automatically backs up old plugins)
   [2] Restore the previous PerfMon plugin from backup
   [0] Exit

Install / update
- The installer searches for JMeter automatically. If it cannot find JMeter, enter or paste the
  JMeter folder path; you can also drag the JMeter folder onto the `.bat`.
- It finds old *perfmon*.jar files in the target JMeter's lib\ext folder and moves them to
  backup\PerfMon-RightSearch\<timestamp>\ inside the JMeter folder. This is a reversible move, not deletion.
- It copies jmeter-plugins-perfmon-3.0.1-all-in-one.jar into lib\ext. That JAR already contains
  jmeter-plugins-cmn-jmeter-0.7.jar and perfmon-2.2.2.jar; no additional PerfMon dependency is needed in lib\.
- Re-running is safe: if the same all-in-one JAR is already installed, it reports "already installed"
  and changes nothing. If a same-named JAR has different content, it backs up that JAR and installs
  the bundled correct version. Backup folders use millisecond timestamps and a unique suffix so
  repeated runs do not overwrite earlier backups.
- Restart JMeter after installation.

Restore the previous plugin
- Re-run the `.bat` and choose [2]. No backup number or folder selection is needed: it automatically
  restores from the fixed folder backup\PerfMon-RightSearch\Previous.
- During install/update the original PerfMon JARs are copied to that fixed Previous folder as the
  restore point. Timestamped folders remain only as internal history; the restore action always uses Previous.
- Restore copies the JARs from Previous back to lib\ext. The Previous folder itself is kept.
- The currently installed PerfMon JARs are first moved to
  backup\PerfMon-RightSearch-Removed\<timestamp>\ (not deleted), so restore is reversible too.
- If the previous plugin is already restored, running restore again reports that no changes are needed.
- If no backup exists, it reports that no previous-plugin backup was found (for example, the plugin was
  installed on a clean JMeter with no old PerfMon plugin).
- Restart JMeter after restoring.

How to use ServerAgent (also shown during install/update)
1. Local monitoring: extract ServerAgent-Windows-Only-3.0.0.zip to a separate folder under a simple path
   (for example D:\ServerAgent-3.0.0; prefer ASCII without spaces or unusual symbols; do not put it
   inside the JMeter folder), run startAgent.bat --tcp-port 4444 --udp-port 0 and keep the window open.
   The bundled Java runtime is used automatically; no local JDK/JRE installation is required.
2. Remote monitoring: copy the extracted ServerAgent folder to the target Windows server, run the same
   command there, and allow inbound TCP 4444 in that server's firewall.
3. In JMeter open the PerfMon listener: Host = localhost for a local Agent, or the server IP for a
   remote Agent; Port = 4444.
4. If the Agent is not running, the plugin shows a bilingual notice instead of a Java error stack trace.

Notes
- Permissions: install/update and restore need write access to lib\ext and backup. A user-writable JMeter
  folder on C: (for example C:\apache-jmeter-5.6.3 or a folder under the user profile) normally needs no
  administrator rights; protected folders such as C:\Program Files\... do. If write access is missing,
  the installer explains this bilingually and offers a Windows UAC prompt to continue as administrator
  in a new window. Declining leaves files unchanged.
- An old PerfMon plugin JAR must not remain in lib\ext together with the new JAR, because duplicate
  class names can conflict. The installer handles this automatically.
- Close JMeter before running install/update or restore.
- User data and test plans (.jmx) are not modified.
- If other plugins rely on jmeter-plugins-cmn-jmeter-0.7.jar in lib\, the installer leaves that
  shared library in place.

中文
----
这是当前第三版：可安装或更新 JMeter PerfMon 插件、自动备份旧插件 JAR，并可从备份恢复安装前的旧插件。
配套 ServerAgent 已内置最小 Java 运行时，初学者不需要本机安装 JDK/JRE。

【压缩包内有什么】
- Install-PerfMon-Chinese.bat：中文安装入口。
- Install-PerfMon-English.bat：英文安装入口。
- Install-PerfMon.ps1：两个 `.bat` 共用的安装/恢复脚本。
- VERSION.txt：安装包版本（3.0.2）。
- jmeter-plugins-perfmon-3.0.1-all-in-one.jar：单文件 JMeter 插件（已含依赖）。
- ServerAgent-Windows-Only-3.0.0.zip：配套 Windows ServerAgent，含内置最小 Java 运行时。
- README.txt：本说明。
- RUNTIME-NOTICE.txt：内置 Java 运行时许可说明。
- LICENSE、NOTICE.md。

【使用方法】
1. 关闭 JMeter。
2. 把 PerfMon-RightSearch-3.0.2-Windows-Installer.zip 解压到任意文件夹（不要直接在压缩包里双击）。
3. 中文界面双击 `Install-PerfMon-Chinese.bat`，英文界面双击 `Install-PerfMon-English.bat`。
4. 在菜单中选择操作：
   [1] 安装或更新 PerfMon 插件（自动备份旧插件）
   [2] 恢复安装前的旧 PerfMon 插件
   [0] 退出

【安装 / 更新】
- 安装器自动查找 JMeter；找不到时会提示输入/粘贴 JMeter 路径，也可把 JMeter 文件夹拖到 `.bat` 上。
- 在目标 JMeter 的 lib\ext 中自动识别旧 `*perfmon*.jar`，移动到
  backup\PerfMon-RightSearch\<时间戳>\（移动备份，不删除）。
- 把 jmeter-plugins-perfmon-3.0.1-all-in-one.jar 复制到 lib\ext。该 JAR 已内置
  jmeter-plugins-cmn-jmeter-0.7.jar 与 perfmon-2.2.2.jar，lib\ 中不需要再放 PerfMon 依赖。
- 重复运行安全：若已安装相同的 all-in-one JAR，会提示“已经安装”，不覆盖、不新增备份；
  若同名 JAR 内容不同，会把它当作旧 JAR 移入备份，再安装正确版本。备份目录名包含毫秒并带唯一后缀，
  不会覆盖以前的备份。
- 安装后重新启动 JMeter。

【恢复旧插件】
- 再次运行 `.bat`，选择 [2] 即可，**不需要输入备份编号，也不需要选择目录**；安装器会自动从固定文件夹
  backup\PerfMon-RightSearch\Previous 恢复。
- 安装/更新时，原来的 PerfMon JAR 会复制到固定文件夹 `Previous` 作为恢复点；带时间戳的文件夹仅作为内部历史保留，
  恢复操作始终只读取 `Previous`。
- 恢复会把 `Previous` 里的 JAR 复制回 lib\ext，`Previous` 本身保留。
- 恢复前会先把当前安装的 PerfMon JAR 移到
  backup\PerfMon-RightSearch-Removed\<时间戳>\（不删除），因此恢复操作也可以再撤回。
- 如果旧插件已经恢复，重复运行恢复会提示“已经恢复”，不改变文件。
- 如果没有任何备份（例如全新 JMeter 安装前没有旧 PerfMon 插件），会明确提示没有可恢复的旧插件备份。
- 恢复后重新启动 JMeter。

【ServerAgent 使用方法（安装/更新时也会显示）】
1. 本机监控：把 ServerAgent-Windows-Only-3.0.0.zip 解压到简单路径下的独立文件夹
   （例如 D:\ServerAgent-3.0.0；建议不含中文、空格或特殊符号；不要放进 JMeter 目录），
   在该文件夹运行 startAgent.bat --tcp-port 4444 --udp-port 0，并保持窗口打开。
   启动脚本会自动使用内置 Java 运行时，不需要本机安装 JDK/JRE。
2. 监控远程 Windows 服务器：把解压后的整个 ServerAgent 文件夹复制到目标服务器，运行同样命令，
   并在该服务器防火墙放行 TCP 4444。
3. 在 JMeter 的 PerfMon 监听器中填写：主机 localhost（本机 Agent）或服务器 IP（远程），端口 4444。
4. 如果 Agent 没启动，插件会显示中英文提示，不会抛出一屏 Java 异常。

【说明】
- 权限：安装/更新和恢复需要写入 lib\ext 与 backup 的权限。C 盘上当前用户可写的 JMeter 目录（例如
  `C:\apache-jmeter-5.6.3` 或用户目录下的文件夹）通常不需要管理员权限；`C:\Program Files\...` 等受保护目录才需要。
  若没有写入权限，安装器会用中英文说明，并可弹出 Windows UAC 提示在新窗口中用管理员身份继续；取消不会改动文件。
- 同一个 JMeter 的 lib\ext 中不能再保留旧的 PerfMon 插件 JAR，否则同名类会冲突；安装器会自动处理。
- 安装/更新或恢复前，请先关闭 JMeter。
- 安装器不会删除用户数据，也不会修改测试计划（.jmx）。
- 如果其他插件依赖公共库 jmeter-plugins-cmn-jmeter-0.7.jar，安装器不会动 lib\ 里的那份公共库。
