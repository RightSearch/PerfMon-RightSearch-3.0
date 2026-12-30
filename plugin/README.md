# PerfMon Metrics Collector — RightSearch Beginner Edition

**English | [简体中文](README.zh-CN.md)**

A beginner-friendly JMeter PerfMon client plugin, version **3.0.1-local**. It focuses on the most common performance metrics and provides Chinese/English switching, automatic units, category-grouped charts and compatibility with existing test plans.

![RightSearch beginner UI](docs/perfmon-ui-preview.png)

![Scroll down for other categories](docs/perfmon-charts-scrolled.png)

## Listener name

- Listener name shown in JMeter:

  ```text
  jp@gc - PerfMon Metrics Collector — modified by RightSearch for beginners
  ```

- Title shown in the Chinese UI:

  ```text
  性能监控 PerfMon Collector — RightSearch 初学者修改版
  ```

- Switching between 中文 and English updates the title, table headers, selectors, chart titles, legends and buttons.
- The top area keeps the standard JMeter panel style; no extra help link or author bar is added.

## Included measurements

The configuration table has six columns: `Host / IP`, `Port`, `Metric family`, `Metric parameter`, `Series label (optional)` and `Chart color`.

| Metric family | Parameters (drop-down) | Automatic unit |
|---|---|---|
| CPU | CPU usage, CPU idle | `%` |
| Memory | Memory usage, Memory used | `%` / `GB` |
| Swap | Swap used | `GB` |
| Disks I/O | Disk read rate, Disk write rate | `MB/s` |
| Network I/O | Network receive rate, Network send rate | `MB/s` |
| TCP | Established connections, Close-wait connections | count |

**Scope**: this plugin focuses on the common measurements above. The following advanced items are not part of the current beginner UI; use the original plugin or a professional monitoring tool if you need them:

- CPU kernel/user/iowait/hardirq/softirq breakdown and similar details;
- network link speed, packet drops, errors, overruns and packet counters;
- long-tail Memory/Swap/Disk breakdowns;
- TCP states other than established and close-wait;
- JMX, EXEC and TAIL, which require additional configuration;
- per-process (Scope) CPU/Memory collection.

## Legacy test-plan migration

- The legacy four-field `metricConnections` format remains supported.
- Common entries in old plans are mapped to the retained metrics where possible; unrecognized parameters fall back to the default for that family.
- Duplicate rows are removed and chart colors are remapped to the retained rows.
- Legacy JMX/EXEC/TAIL entries are logged with a warning and skipped; they are never silently mapped to CPU.
- The normalized configuration is written back to the current test plan when it is loaded, so manual reconfiguration is not required.

## Charts and error handling

- There is one `Charts` tab, grouped by metric family + automatic unit; scroll down for other categories.
- Series of the same family and unit appear in one chart, distinguished by color and short legends.
- Percentage charts use a fixed 0–100 Y axis. Memory usage (`%`) and Memory used (`GB`) are separate charts because their units differ.
- Series labels may be left blank to use the default short label; example legend: `localhost（使用率）`.
- Use the `Chart color` button to pick a color or restore automatic colors; color swatches in the table are also editable.
- Sampling errors are shown in Chinese and English with technical details; old errors are cleared after the next successful sample.

### ServerAgent preflight

Before collection starts, configured hosts/ports are checked (after de-duplicating host/port pairs) with a TCP probe:

- When ServerAgent is unreachable, the JMeter GUI shows a bilingual warning listing each unreachable address as `无法连接 / Cannot connect: host:port`. It suggests `localhost`/`127.0.0.1` for local monitoring, notes that a remote machine needs ServerAgent running on that machine with its TCP port allowed, and suggests starting `startAgent.bat --tcp-port 4444`, then rerunning the test;
- Collection does not start for that run, avoiding a long connection-exception trace; start the Agent and rerun;
- For command-line `jmeter -n ...`, the same bilingual notice goes to standard output and the JMeter log;
- Error notices use a light red panel that fits the chart UI instead of a bright yellow warning bar.

### Simplified interface

- The file panel keeps only `Filename` and `Browse…`; legacy options unrelated to this plugin (Configure, Save time/Save success, Log/Display Only and similar) are hidden.
- Rows/Settings, Preview, Include labels/RegExp, Line width, Force max Y and similar controls that are not useful for the current workflow are removed; common configuration controls remain.

## Compatible editions

| Client plugin | Recommended ServerAgent | Supported features |
|---|---|---|
| `3.0.1-local` | `ServerAgent-Windows-Only-3.0.0.zip` | `0.5 / 1 / 2 / 5 s` refresh; `interval:0.5` for 0.5 s; `unit=gb` for GB |
| Original plugin 2.1 / 2.2.x | ServerAgent 2.2.4 in the separate `ServerAgent-Win10-Win11-Fix` repository | Integer-second refresh and original `b/kb/mb` protocol |

This client supports legacy four-field `metricConnections` and adds `metricColors`, `uiLanguage` and `intervalMs`. Each Agent edition passes 164 tests.

## Build and install

```text
mvn -s ../settings.xml -B -f pom.xml "-DargLine=--add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.security=ALL-UNNAMED --add-opens java.desktop/java.awt.font=ALL-UNNAMED --add-opens java.desktop/java.awt=ALL-UNNAMED" clean package
```

- All **69 client JUnit tests pass**, covering the metric catalog, persistence of rows/parameters/labels/colors, automatic units, legacy plan repair and de-duplication, grouped charts and short legends, bilingual switching, Agent preflight and error clearing.
- Runtime validation passed on the actual JMeter 5.6.3 library `jmeter-plugins-cmn-jmeter-0.7.jar` classpath (compiled against 0.8; only common APIs are used).
- **Installation options**:
- **Third edition V3.0.2 (recommended for beginners)**: download `PerfMon-RightSearch-3.0.2-Windows-Installer.zip` from the V3.0.2 Release, extract it, and run `Install-PerfMon-English.bat` for the English UI or `Install-PerfMon-Chinese.bat` for the Chinese UI. It backs up old `*perfmon*.jar` files to `backup\PerfMon-RightSearch\<timestamp>\`, installs the all-in-one JAR, and includes the matching `ServerAgent-Windows-Only-3.0.0.zip` with a bundled minimal Java runtime; ServerAgent startup instructions are shown in the selected language.
- **Second edition V3.0.1 (Windows installer, no bundled runtime)**: download `PerfMon-RightSearch-3.0.1-Windows-Installer.zip` from the V3.0.1 Release and choose install/update or restore in its bilingual menu; the standalone `ServerAgent-Windows-Only-3.0.0.zip` requires Java 8+ on the machine where it runs. The manual single-file `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` is also kept in that Release.
- **Legacy release V3.0.0 (modular)**: copy `jmeter-plugins-perfmon-3.0.1-local.jar` to `$JMETER_HOME/lib/ext/` and place `jmeter-plugins-cmn-jmeter-0.7.jar` plus `perfmon-2.2.2.jar` in `$JMETER_HOME/lib/`; or use the V3.0.0 `PerfMon-Plugin-3.0.1-Bundle.zip`. Remove old PerfMon plugin JARs and restart JMeter. Install only one edition in a given JMeter copy.

## Known limits

- Runtime validation covers Windows ServerAgent only; Linux Agent was not validated and the current UI does not provide Linux-specific metrics.
- Advanced CPU breakdown, network drop/error counters, JMX/EXEC/TAIL and per-process collection are not available in the current UI; use the original plugin or a professional monitoring tool for those needs.
- The plugin only connects to hosts and ports specified in its configuration table and sends no telemetry.

---

Maintainer: **RightSearch**. See the repository [README](../README.md), [NOTICE](../NOTICE.md) and [CHANGELOG](../CHANGELOG.md).
