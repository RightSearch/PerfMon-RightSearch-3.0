PerfMon RightSearch Third Edition - One-Click Installer (V3.0.2)
PerfMon RightSearch 第三版 · 一键安装器（V3.0.2，内置 ServerAgent 与 Java 运行时）
================================================================

ENGLISH
-------
No need to find or manually delete old PerfMon plugin JARs.
The matching ServerAgent is bundled inside this installer ZIP.

What is in the ZIP
- Install-PerfMon-English.bat: English one-click installer.
- Install-PerfMon-Chinese.bat: Chinese one-click installer (中文界面).
- Install-PerfMon.ps1: shared installer script used by the two `.bat` files.
- jmeter-plugins-perfmon-3.0.1-all-in-one.jar: single-file JMeter plugin (dependencies included).
- ServerAgent-Windows-Only-3.0.0.zip: matching Windows ServerAgent with a bundled minimal Java runtime.
- This guide.
- LICENSE and NOTICE.md; runtime licensing is inside the Agent ZIP (`runtime/legal`, `RUNTIME-NOTICE.txt`).

How to use
1. Close JMeter.
2. Extract PerfMon-RightSearch-3.0.2-Windows-Installer.zip to a folder (do not run it from inside the ZIP).
3. Double-click `Install-PerfMon-English.bat` for the English UI, or `Install-PerfMon-Chinese.bat` for the Chinese UI.
4. The installer searches for JMeter automatically. If it cannot find JMeter, enter or paste
   the JMeter folder path; you can also drag the JMeter folder onto the `.bat`.
5. The installer also prints ServerAgent instructions in the selected language. Follow the prompts, then restart JMeter.

What the installer does
- Finds old *perfmon*.jar files in the target JMeter's lib\ext folder.
- Moves those JARs to backup\PerfMon-RightSearch\<timestamp>\ inside the JMeter folder.
  This is a reversible move, not deletion. To restore the old plugin later, remove
  jmeter-plugins-perfmon-3.0.1-all-in-one.jar and copy the backup JARs back to lib\ext.
- Copies jmeter-plugins-perfmon-3.0.1-all-in-one.jar into lib\ext.
- The all-in-one JAR already contains jmeter-plugins-cmn-jmeter-0.7.jar and perfmon-2.2.2.jar;
  no additional PerfMon dependency is needed in lib\.
- Running the installer again is safe: if the same all-in-one JAR is already installed, it reports
  "already installed" and changes nothing. If other old PerfMon JARs are present, only those are
  moved to backup; the current all-in-one JAR is not moved or overwritten.

How to use ServerAgent (also shown by the installer)
1. Local monitoring: extract ServerAgent-Windows-Only-3.0.0.zip to a separate folder under
   a simple path (for example D:\ServerAgent-3.0.0; prefer ASCII without spaces or unusual
   symbols; do not put it inside the JMeter folder), run startAgent.bat --tcp-port 4444 --udp-port 0,
   and keep the Agent window open. The bundled Java runtime is used automatically; no local
   JDK/JRE installation is required.
2. Remote monitoring: copy the extracted ServerAgent folder to the target Windows server,
   run startAgent.bat --tcp-port 4444 --udp-port 0 there, and allow inbound TCP 4444
   in that server's firewall.
3. In JMeter, open the PerfMon listener: Host = localhost for a local Agent, or the server IP
   for a remote Agent; Port = 4444.
4. If the Agent is not running, the plugin shows a bilingual notice instead of a Java stack trace.

Notes
- An old PerfMon plugin JAR must not remain in lib\ext together with the new JAR, because
  duplicate class names can conflict. The installer handles this automatically.
- Close JMeter before running the installer.
- User data and test plans (.jmx) are not modified.
- If other plugins rely on jmeter-plugins-cmn-jmeter-0.7.jar in lib\, the installer leaves that
  shared library in place.

中文
----
不用自己找、也不用自己删除旧的 PerfMon 插件 JAR。
本安装包已经内置配套的 ServerAgent。

【安装包里有什么】
- Install-PerfMon-Chinese.bat：中文一键安装器。
- Install-PerfMon-English.bat：English 一键安装器。
- Install-PerfMon.ps1：两个 `.bat` 共用的安装脚本。
- jmeter-plugins-perfmon-3.0.1-all-in-one.jar：单文件 JMeter 插件（已含依赖）。
- ServerAgent-Windows-Only-3.0.0.zip：配套 Windows ServerAgent。
- 本说明文件。

【安装步骤】
1. 关闭正在运行的 JMeter。
2. 把 PerfMon-RightSearch-3.0.2-Windows-Installer.zip 解压到任意文件夹（不要直接在压缩包里双击）。
3. 中文界面请双击 `Install-PerfMon-Chinese.bat`；英文界面请双击 `Install-PerfMon-English.bat`。
4. 安装器会自动寻找 JMeter 目录。如果没有找到，会提示输入或粘贴 JMeter 路径；
   也可以直接把 JMeter 文件夹拖到对应的 `.bat` 上。
5. 安装器会按所选语言提示 ServerAgent 的用法；按窗口提示完成，重新启动 JMeter 即可。

【安装器会做什么】
- 在目标 JMeter 的 lib\ext 中自动识别 *perfmon*.jar 旧插件文件。
- 把这些旧 JAR 移动到 JMeter 的 backup\PerfMon-RightSearch\<时间戳>\ 文件夹。
  这是“移动备份”，不会删除。以后想换回旧版，可以把备份文件复制回 lib\ext
  （先移除 jmeter-plugins-perfmon-3.0.1-all-in-one.jar）。
- 把 jmeter-plugins-perfmon-3.0.1-all-in-one.jar 复制到 lib\ext。
- 这个 all-in-one JAR 已经内置 jmeter-plugins-cmn-jmeter-0.7.jar 与 perfmon-2.2.2.jar，
  lib\ 中不需要再放 PerfMon 依赖。
- 重复运行安装器是安全的：如果相同的 all-in-one JAR 已经安装，会提示“已经安装”，不会重复覆盖或新增备份；
  如果还残留其他旧 PerfMon JAR，只会把这些残留旧 JAR 移到备份目录，当前 all-in-one JAR 不会被移动。

【ServerAgent 使用方法（安装器启动时也会显示）】
1. 本机监控：把 ServerAgent-Windows-Only-3.0.0.zip 解压到简单路径下的独立文件夹
   （例如 D:\ServerAgent-3.0.0；建议不含中文、空格或特殊符号；不要放进 JMeter 目录），
   在该文件夹运行 startAgent.bat --tcp-port 4444 --udp-port 0，并保持窗口打开。
   启动脚本会自动使用内置 Java 运行时，不需要本机安装 JDK/JRE。
2. 监控远程 Windows 服务器：把解压后的整个 ServerAgent 文件夹复制到目标服务器，运行
   startAgent.bat --tcp-port 4444 --udp-port 0，并在该服务器的 Windows 防火墙放行 TCP 4444。
3. 然后在 JMeter 的 PerfMon 监听器中填写：主机 localhost（本机 Agent）或服务器 IP（远程），端口 4444。
4. 如果 Agent 没启动，插件会显示中英文提示，不会抛出一屏 Java 异常。

【说明】
- 同一个 JMeter 的 lib\ext 中不能再保留旧的 PerfMon 插件 JAR，否则同名类会冲突。
  这个安装器替你自动识别并隔离旧文件，所以不需要你手动找哪个是 PerfMon 插件。
- 如果 JMeter 正在运行，请先关闭 JMeter，再运行安装器。
- 安装器不会删除用户数据，也不会修改测试计划（.jmx）。
- 如果目录中有其他插件依赖公共库 jmeter-plugins-cmn-jmeter-0.7.jar，安装器不会动 lib\ 里的那份公共库。
