# PerfMon RightSearch 3.0.2 — 第三版：一键安装（自动备份旧插件）

这是第三版发行包，与第一版 `V3.0.0`、第二版 `V3.0.1` 分开维护、互不覆盖。

第三版解决一个初学者很现实的问题：**不用自己判断 lib\ext 里哪个是旧 PerfMon 插件 JAR，也不用自己手动删除。** 下载 Windows 一键安装器，关闭 JMeter，双击 `Install-PerfMon.bat`，安装器会替你识别旧文件、备份并安装好新版。

## Downloads — 第三版 V3.0.2

- **推荐给初学者的安装包**：`PerfMon-OneClick-Installer-3.0.2.zip`
  - 内含 `Install-PerfMon.bat`、`Install-PerfMon.ps1`、`jmeter-plugins-perfmon-3.0.1-all-in-one.jar` 和安装说明。
- **配套 Agent**：`ServerAgent-Windows-Only-3.0.0.zip`
- **校验文件**：`SHA256SUMS.txt`

## 安装步骤

1. 关闭正在运行的 JMeter。
2. 下载并解压 `PerfMon-OneClick-Installer-3.0.2.zip`（先解压，不要在压缩包里直接双击）。
3. 双击 `Install-PerfMon.bat`。
   - 安装器会自动查找 JMeter 目录；
   - 如果找不到，会提示你输入/粘贴 JMeter 路径；也可以把 JMeter 文件夹拖到 `Install-PerfMon.bat` 上。
4. 安装器会自动完成：
   - 找到 `lib\ext` 中所有 `*perfmon*.jar` 相关旧 JAR；
   - **移动到备份目录**（不是删除）：
     `$JMETER_HOME\backup\PerfMon-RightSearch\<时间戳>\`
   - 把 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` 复制到 `lib\ext`；
   - 显示备份目录位置和安装结果。
5. 重新启动 JMeter 即可。

安装器会提示先关闭 JMeter；移动旧文件后，同一 JMeter 中只保留一个 PerfMon 插件（all-in-one JAR），不会出现两个同名插件类冲突。

## 为什么需要“移动”旧插件

旧插件 JAR 与新版 all-in-one JAR 都包含 `kg.apc.jmeter.perfmon.PerfMonCollector` 等同名类。如果两个 JAR 同时留在 `lib\ext`，JMeter 可能加载到旧版本或产生冲突。因此第三版安装器不是把两个 JAR 硬凑在一起，而是自动把旧 JAR**移动到备份文件夹**，再安装新版单文件 JAR。

- 旧文件**没有被删除**，可在 `backup\PerfMon-RightSearch\<时间戳>\` 找到。
- 想恢复旧版：先移除 `lib\ext\jmeter-plugins-perfmon-3.0.1-all-in-one.jar`，再把备份目录中的旧 JAR 复制回 `lib\ext`。
- 测试计划（.jmx）和用户数据不会被修改。

## 与第一版、第二版的关系

| 版本 | Release | 安装方式 |
|---|---|---|
| 第三版 V3.0.2 | [本 Release](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.2) | Windows 一键安装器：自动识别/备份旧 PerfMon JAR，再装 all-in-one |
| 第二版 V3.0.1 | [V3.0.1](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.1) | 手动单文件：只复制 `all-in-one.jar` 到 `lib\ext` |
| 第一版 V3.0.0 | [V3.0.0](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0) | 模块化：插件 JAR + 两个依赖 JAR（或 Bundle ZIP） |

三个版本分别放在不同 Release，资产互不覆盖。**同一个 JMeter 中只能安装一个版本，不要混装。**

## 验证

- 在一个预先安装第一版旧插件 + 依赖 JAR 的 JMeter 5.6.3 副本上执行第三版安装器：
  - 旧 `jmeter-plugins-perfmon-3.0.1-local.jar` 被自动移动到 `backup\PerfMon-RightSearch\<时间戳>\`；
  - `lib\ext` 只留下 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`；
  - 重新运行 JMeter CLI 加载旧测试计划正常，无 `ClassNotFoundException` / XML 加载异常。
- 第二版“干净 JMeter 单独放 all-in-one”和第一版“干净 JMeter 放模块化插件 + 两个依赖”也分别验证通过。

## English

**PerfMon RightSearch 3.0.2 — Third Edition: One-Click Installer (backs up old plugins)**

This is the third edition, published separately from first edition `V3.0.0` and second edition `V3.0.1`.

### Downloads — V3.0.2

- **Recommended beginner installer**: `PerfMon-OneClick-Installer-3.0.2.zip`
  Contains `Install-PerfMon.bat`, `Install-PerfMon.ps1`, `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` and a bilingual readme.
- **Matching Agent**: `ServerAgent-Windows-Only-3.0.0.zip`
- **Checksums**: `SHA256SUMS.txt`

### How to use

1. Close JMeter.
2. Download and extract `PerfMon-OneClick-Installer-3.0.2.zip` (do not run it from inside the ZIP).
3. Double-click `Install-PerfMon.bat`.
   - It searches for the JMeter folder automatically.
   - If not found, enter or paste the JMeter path; you can also drag the JMeter folder onto `Install-PerfMon.bat`.
4. The installer:
   - finds old `*perfmon*.jar` files in `lib\ext`;
   - **moves** them to `$JMETER_HOME\backup\PerfMon-RightSearch\<timestamp>\` (a backup, not deletion);
   - copies `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` to `lib\ext`;
   - prints the installation result and backup path.
5. Start JMeter again.

The all-in-one JAR includes the plugin and its runtime dependencies (`jmeter-plugins-cmn-jmeter-0.7.jar`, `perfmon-2.2.2.jar`). No additional PerfMon dependency is needed in `$JMETER_HOME/lib/`.

### Why old plugin JARs are moved, not left in place

Old plugin JARs and the new all-in-one JAR both contain classes such as `kg.apc.jmeter.perfmon.PerfMonCollector`. Keeping both in `lib\ext` can load the old version or cause class conflicts. The installer therefore moves old JARs out of `lib\ext` into a backup folder instead of mixing them with the new JAR.

- Old files are **not deleted**; they remain in `backup\PerfMon-RightSearch\<timestamp>\`.
- To restore: remove `lib\ext\jmeter-plugins-perfmon-3.0.1-all-in-one.jar`, then copy the backup JARs back to `lib\ext`.
- Test plans (`.jmx`) and user data are not modified.

### Relationship to the other editions

| Edition | Release | Installation |
|---|---|---|
| Third V3.0.2 | This Release | Windows one-click installer; backs up old PerfMon JARs, then installs all-in-one |
| Second V3.0.1 | [V3.0.1](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.1) | Manual single file: copy `all-in-one.jar` to `lib\ext` |
| First V3.0.0 | [V3.0.0](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0) | Modular: plugin JAR plus two dependency JARs (or the Bundle ZIP) |

The three editions have separate Releases and assets. **Install only one edition in a given JMeter copy.**

### Verification

- On a JMeter 5.6.3 copy with the first-edition plugin and dependency JARs installed, the V3.0.2 installer moved the old `jmeter-plugins-perfmon-3.0.1-local.jar` to `backup\PerfMon-RightSearch\<timestamp>\`; `lib\ext` then contained only the all-in-one JAR, and JMeter CLI loaded and ran the existing test plan with no `ClassNotFoundException` or XML error.
- V3.0.1 (all-in-one JAR alone in a clean JMeter) and V3.0.0 (modular plugin plus dependencies in a clean JMeter) were also verified separately.

License: Apache-2.0 (based on undera/perfmon-agent and undera/jmeter-plugins).  
Maintainer: RightSearch.
