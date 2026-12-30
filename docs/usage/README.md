# PerfMon RightSearch 3.0.2 — 图解使用步骤 / Illustrated quick start

[简体中文](#简体中文) | [English](#english)

> The screenshots below document the current third edition **V3.0.2**, which includes ServerAgent with a minimal Java runtime.  
> 以下截图对应当前第三版 **V3.0.2**（ServerAgent 内置最小 Java 运行时）。

---

## 简体中文

### 使用前必读

1. **先关闭 JMeter。**
2. 解压 `PerfMon-RightSearch-3.0.2-Windows-Installer.zip`。
3. 先双击 `Install-PerfMon-Chinese.bat`（英文界面用 `Install-PerfMon-English.bat`），按提示完成安装或更新。
4. 安装完成后再打开 JMeter。
5. 如果以后移动 JMeter 到新文件夹，请对新位置的 JMeter 再运行一次 `.bat`。

> 只有目标 JMeter 目录没有写入权限时（例如放在 `C:\Program Files\...`）才需要管理员权限。普通用户可写目录（例如 `C:\apache-jmeter-5.6.3`）不需要管理员权限；安装器检测到无权限时会给出中英文说明并可弹出 UAC 提示。截图中的“以管理员身份运行”仅作为权限不足时的备选操作。

### 步骤 1：下载 JMeter 和本项目的安装包

![步骤1：下载 JMeter 和 PerfMon 安装包](01-download-and-extract.png)

从 JMeter 官网下载 JMeter；从本项目的 GitHub Releases 下载 `PerfMon-RightSearch-3.0.2-Windows-Installer.zip`。

### 步骤 2：解压并选择安装入口

![步骤2：解压安装包并选择中文或英文 BAT](02-choose-bat-and-extract.png)

解压到当前文件夹。需要中文界面就双击 `Install-PerfMon-Chinese.bat`，需要 English UI 就双击 `Install-PerfMon-English.bat`。`ServerAgent-Windows-Only-3.0.0.zip` 已内置在安装包中，第三版的 Agent 自带最小 Java 运行时，不需要另装 JDK/JRE。

### 步骤 3：运行 BAT，选择“安装或更新”

![步骤3：运行 BAT 并选择安装或更新](03-run-bat-install.png)

建议先关闭 JMeter。普通可写目录可直接双击；如果安装器提示没有写入权限，再按提示用管理员权限继续。菜单出现后输入 `1`：

```text
[1] 安装或更新 PerfMon 插件（自动备份旧插件）
```

安装器会自动找到 JMeter，把旧的 `*perfmon*.jar` 移到备份目录，再安装 all-in-one JAR。

### 步骤 4：在 JMeter 中添加 PerfMon 监听器

![步骤4：在 JMeter 中添加 PerfMon 监听器](04-load-perfmon-listener.png)

重新打开 JMeter，打开测试计划，右键线程组 → `Add` / 添加 → `Listener` / 监听器，选择：

```text
jp@gc - PerfMon Metrics Collector — modified by RightSearch for beginners
```

能显示这个监听器就说明插件已正确加载。截图中测试计划的 URL 和名称已打码。

### 步骤 5：启动 ServerAgent 并配置监控项

![步骤5：启动 ServerAgent 并配置指标](05-configure-serveragent-and-metrics.png)

把安装包里的 `ServerAgent-Windows-Only-3.0.0.zip` 解压到简单路径（例如 `D:\ServerAgent-3.0.0`，建议不含中文、空格或特殊符号），运行其中的 `startAgent.bat --tcp-port 4444 --udp-port 0`。第三版会使用内置运行时，不需要本机安装 Java。

在 PerfMon 监听器里配置：

- `Host / IP`：本机填 `localhost`；远程 Windows 服务器填该服务器的 IP
- `Port`：`4444`
- `Metric family` / `Metric parameter`：选择需要的指标，例如 CPU usage
- `Label` 和颜色可以自定义
- 界面支持中文和 English 切换

### 步骤 6：运行测试并查看图表

![步骤6：运行测试并查看 CPU 和 Memory 图表](06-view-charts.png)

运行测试后等待采样，PerfMon 会按指标类别显示图表。本机 Agent 的图例会显示 `localhost`。如果 Agent 未启动，插件会给出中英文提示并跳过本次采集。

### 步骤 7：恢复安装前的旧插件

![步骤7：要恢复旧插件就选择 2](07-restore-previous-plugin.png)

如果以后想用回安装前的旧插件：

1. 关闭 JMeter
2. 再次运行安装器的 `.bat`
3. 选择 `[2] Restore the previous PerfMon plugin from backup`（中文界面为“恢复安装前的旧插件”）

**不需要输入备份编号，也不需要选择目录。** 安装器会自动从固定文件夹 `backup\PerfMon-RightSearch\Previous` 把旧 JAR 放回 `lib\ext`。当前安装的插件会先移到 `backup\PerfMon-RightSearch-Removed\<时间戳>\`，没有删除。恢复后重新启动 JMeter。

---

## English

### Before you start

1. **Close JMeter first.**
2. Extract `PerfMon-RightSearch-3.0.2-Windows-Installer.zip`.
3. Run `Install-PerfMon-English.bat` (English UI) or `Install-PerfMon-Chinese.bat` (Chinese UI) first, then follow the installer prompts.
4. Open JMeter only after installation/update has finished.
5. If you move JMeter to another folder, run the `.bat` again for that new folder.

> Administrator rights are needed only when the target JMeter folder is not writable (for example under `C:\Program Files\...`). A user-writable folder such as `C:\apache-jmeter-5.6.3` normally needs no administrator rights. The installer explains the permission issue bilingually and offers a Windows UAC prompt when needed. The “Run as administrator” screenshot is only a fallback for a protected folder.

### Step 1: Download JMeter and this installer

![Step 1: Download JMeter and PerfMon](01-download-and-extract.png)

Download JMeter from its official website and `PerfMon-RightSearch-3.0.2-Windows-Installer.zip` from this project's GitHub Releases.

### Step 2: Extract the ZIP and choose a BAT

![Step 2: Extract and choose the Chinese or English BAT](02-choose-bat-and-extract.png)

Extract to the current folder. Double-click `Install-PerfMon-English.bat` for English or `Install-PerfMon-Chinese.bat` for Chinese. `ServerAgent-Windows-Only-3.0.0.zip` is already inside the installer ZIP; in the third edition it includes a minimal Java runtime, so no separate JDK/JRE is needed.

### Step 3: Run the BAT and choose install/update

![Step 3: Run the BAT and choose install or update](03-run-bat-install.png)

Close JMeter first. A user-writable folder can be handled by a normal double-click; if the installer reports no write permission, continue with administrator rights as prompted. In the menu enter `1`:

```text
[1] Install or update the PerfMon plugin (automatically backs up old plugins)
```

The installer finds JMeter, moves old `*perfmon*.jar` files to backup, and installs the all-in-one JAR.

### Step 4: Add the PerfMon listener in JMeter

![Step 4: Add the PerfMon listener in JMeter](04-load-perfmon-listener.png)

Start JMeter again, open the test plan, right-click the Thread Group → Add → Listener, and choose:

```text
jp@gc - PerfMon Metrics Collector — modified by RightSearch for beginners
```

If this listener is available, the plugin is loaded. The URL and request name in the screenshots have been pixelated.

### Step 5: Start ServerAgent and configure metrics

![Step 5: Start ServerAgent and configure metrics](05-configure-serveragent-and-metrics.png)

Extract `ServerAgent-Windows-Only-3.0.0.zip` from the installer folder to a simple path such as `D:\ServerAgent-3.0.0` (prefer ASCII, without spaces or unusual symbols), then run `startAgent.bat --tcp-port 4444 --udp-port 0`. The third edition uses its bundled runtime, so no local Java installation is needed.

In the PerfMon listener set:

- `Host / IP`: `localhost` for a local Agent; the server IP for a remote Windows server
- `Port`: `4444`
- `Metric family` / `Metric parameter`: choose the desired metric, for example CPU usage
- `Label` and color can be customized
- The UI can switch between Chinese and English

### Step 6: Run the test and read the charts

![Step 6: Run the test and view CPU and Memory charts](06-view-charts.png)

Start the test and wait for samples. PerfMon displays grouped charts; the local Agent legend shows `localhost`. If ServerAgent is not running, the plugin shows a bilingual notice and skips this collection run.

### Step 7: Restore the previous plugin

![Step 7: Choose 2 to restore the original plugin](07-restore-previous-plugin.png)

To return to the plugin used before installation:

1. Close JMeter.
2. Run the installer `.bat` again.
3. Choose `[2] Restore the previous PerfMon plugin from backup`.

**No backup number and no folder selection are needed.** The installer automatically restores the old JARs from the fixed folder `backup\PerfMon-RightSearch\Previous` to `lib\ext`. The currently installed plugin is first moved to `backup\PerfMon-RightSearch-Removed\<timestamp>\` (not deleted). Restart JMeter after restoring.
