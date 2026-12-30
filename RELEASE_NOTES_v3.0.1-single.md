# PerfMon RightSearch 3.0.1 — 第二版：单文件安装版

这是第二版发行包，与第一版 `V3.0.0` 分开维护、互不覆盖。

第二版的核心变化：**全新 JMeter 只需要一个插件 JAR**。`jmeter-plugins-perfmon-3.0.1-all-in-one.jar` 已内置插件本身及运行所需的 `jmeter-plugins-cmn-jmeter-0.7.jar`、`perfmon-2.2.2.jar`，不需要再往 `$JMETER_HOME/lib/` 复制公共依赖。

## Downloads — 第二版 V3.0.1

- **插件（只需这一个文件）**：`jmeter-plugins-perfmon-3.0.1-all-in-one.jar`
- **配套 Agent**：`ServerAgent-Windows-Only-3.0.0.zip`
- **校验文件**：`SHA256SUMS.txt`

第一版旧安装包继续保留在 [V3.0.0 Release](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0)，不会被本次发布替换。

## 安装（第二版，全新 JMeter 推荐）

1. 关闭 JMeter。
2. 从本 Release 下载 `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`。
3. **只把这一个 JAR** 复制到 `$JMETER_HOME/lib/ext/`。
4. 删除旧的 PerfMon 插件 JAR，重启 JMeter。
5. ServerAgent 仍为独立程序：另下载 `ServerAgent-Windows-Only-3.0.0.zip`，解压后运行 `startAgent.bat --tcp-port 4444 --udp-port 0`。

`all-in-one` 不需要再安装 `jmeter-plugins-cmn-jmeter-0.7.jar` 或 `perfmon-2.2.2.jar`。

**注意：** 同一个 JMeter 中只安装一个 PerfMon 插件版本，不要把第一版模块化文件和第二版 all-in-one 混装，也不要同时保留旧的 PerfMon 插件 JAR。需要旧版时，请用第一版 `V3.0.0` 的安装包；两个版本各自独立安装，互不覆盖。

## 第一版是什么

第一版 `V3.0.0` 是模块化安装方式：

- `jmeter-plugins-perfmon-3.0.1-local.jar` → `$JMETER_HOME/lib/ext/`
- `jmeter-plugins-cmn-jmeter-0.7.jar`、`perfmon-2.2.2.jar` → `$JMETER_HOME/lib/`

或直接下载第一版的 `PerfMon-Plugin-3.0.1-Bundle.zip`，合并其中的 `lib` 文件夹。第一版仍然可以正常运行，本 Release 不会修改它。

## 验证

- 在一个干净 JMeter 5.6.3 环境中，**只放** `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`，旧测试计划可正常加载，PerfMon 监听器可正常启动；不出现 `ClassNotFoundException: CorrectedResultCollector`。
- 另一个干净 JMeter 环境，只按第一版方式安装 `jmeter-plugins-perfmon-3.0.1-local.jar` + `jmeter-plugins-cmn-jmeter-0.7.jar` + `perfmon-2.2.2.jar`，旧测试计划同样正常加载。
- 两个版本分别放在独立的 JMeter 环境中验证；不要混装到同一个 JMeter。

## 说明

- 插件功能与第一版一致：6 类 11 个常用指标、中文/English、自动单位、按类别分组图表、旧计划迁移、Agent 启动前检查等。
- all-in-one 内嵌的依赖版本为 `jmeter-plugins-cmn-jmeter-0.7` 与 `perfmon-2.2.2`，与真实 JMeter 5.6.3 运行环境一致。
- 配套 Agent 同为 `ServerAgent-Windows-Only-3.0.0`。
- 详细功能说明见仓库 [README.md](https://github.com/RightSearch/PerfMon-RightSearch-3.0#readme)；第一版安装说明见 `V3.0.0` Release。

License: Apache-2.0（based on undera/perfmon-agent and undera/jmeter-plugins）.  
Maintainer: RightSearch.
