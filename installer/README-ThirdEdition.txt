PerfMon RightSearch Third Edition - One-Click Installer (V3.0.2)
PerfMon RightSearch 第三版 · 一键安装器（V3.0.2）
================================================================

ENGLISH
-------
No need to find or manually delete old PerfMon plugin JARs.

How to use
1. Close JMeter.
2. Extract PerfMon-OneClick-Installer-3.0.2.zip to a folder (do not run it from inside the ZIP).
3. Double-click Install-PerfMon.bat.
4. The installer searches for JMeter automatically. If it cannot find JMeter, enter or paste
   the JMeter folder path; you can also drag the JMeter folder onto Install-PerfMon.bat.
5. Follow the prompts, then restart JMeter.

What the installer does
- Finds old *perfmon*.jar files in the target JMeter's lib\ext folder.
- Moves those JARs to backup\PerfMon-RightSearch\<timestamp>\ inside the JMeter folder.
  This is a reversible move, not deletion. To restore the old plugin later, remove
  jmeter-plugins-perfmon-3.0.1-all-in-one.jar and copy the backup JARs back to lib\ext.
- Copies jmeter-plugins-perfmon-3.0.1-all-in-one.jar into lib\ext.
- The all-in-one JAR already contains jmeter-plugins-cmn-jmeter-0.7.jar and perfmon-2.2.2.jar;
  no additional PerfMon dependency is needed in lib\.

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

【使用方法】
1. 关闭正在运行的 JMeter。
2. 把 PerfMon-OneClick-Installer-3.0.2.zip 解压到任意文件夹（不要直接在压缩包里双击）。
3. 双击 Install-PerfMon.bat。
4. 安装器会自动寻找 JMeter 目录。如果没有找到，会提示输入或粘贴 JMeter 路径；
   也可以直接把 JMeter 文件夹拖到 Install-PerfMon.bat 上。
5. 按窗口提示完成，重新启动 JMeter 即可。

【安装器会做什么】
- 在目标 JMeter 的 lib\ext 中自动识别 *perfmon*.jar 旧插件文件。
- 把这些旧 JAR 移动到 JMeter 的 backup\PerfMon-RightSearch\<时间戳>\ 文件夹。
  这是“移动备份”，不会删除。以后想换回旧版，可以把备份文件复制回 lib\ext
  （先移除 jmeter-plugins-perfmon-3.0.1-all-in-one.jar）。
- 把 jmeter-plugins-perfmon-3.0.1-all-in-one.jar 复制到 lib\ext。
- 这个 all-in-one JAR 已经内置 jmeter-plugins-cmn-jmeter-0.7.jar 与 perfmon-2.2.2.jar，
  lib\ 中不需要再放 PerfMon 依赖。

【说明】
- 同一个 JMeter 的 lib\ext 中不能再保留旧的 PerfMon 插件 JAR，否则同名类会冲突。
  这个安装器替你自动识别并隔离旧文件，所以不需要你手动找哪个是 PerfMon 插件。
- 如果 JMeter 正在运行，请先关闭 JMeter，再运行安装器。
- 安装器不会删除用户数据，也不会修改测试计划（.jmx）。
- 如果目录中有其他插件依赖公共库 jmeter-plugins-cmn-jmeter-0.7.jar，安装器不会动 lib\ 里的那份公共库。
