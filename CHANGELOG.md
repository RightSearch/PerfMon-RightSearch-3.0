# Changelog — RightSearch PerfMon 3.0

**English | [简体中文](CHANGELOG.zh-CN.md)**

## Third edition enhanced V3.0.3 — bundled ServerAgent and bilingual setup guide

- Final package name: `PerfMon-RightSearch-3.0.3-Windows-Installer.zip`; it includes `ServerAgent-Windows-Only-3.0.0.zip` alongside the installer and the all-in-one plugin.
- `Install-PerfMon-English.bat` and `Install-PerfMon-Chinese.bat` start the installer in the selected language and guide the user through ServerAgent setup (local/remote, TCP 4444, Java 8+, JMeter host/port), including the bundled Agent ZIP path.
- Improved installer UI and package readme (English / 简体中文); no change to plugin or Agent functionality.
- Verified the installer on a JMeter 5.6.3 copy with the first-edition plugin: old JAR backed up, all-in-one installed, old test plan loads and runs, Agent ZIP present in the package.
- Release cleanup: removed intermediate `V3.0.1` and `V3.0.2` releases/tags and their obsolete release-note files. Only current `V3.0.3` and legacy `V3.0.0` remain; changelog history is kept here.

## Third edition V3.0.2 — Windows one-click installer

- Bilingual documentation: the root, plugin, Agent and installer guides are available in English and Simplified Chinese; installer output is bilingual.
- Removed private path examples and informal comments from public source; pre-release scans confirm no phone numbers, personal email addresses, local paths, personal test plans, secrets or IDE settings.
- Added `installer/Install-PerfMon.bat`, `Install-PerfMon.ps1` and a bilingual installer readme.
- The installer automatically finds `*perfmon*.jar` old plugin files (and duplicate dependency JARs) in the target JMeter's `lib\ext`, moves them to `backup\PerfMon-RightSearch\<timestamp>\` (a reversible backup, not deletion), then installs the single-file all-in-one JAR.
- Detects common JMeter folders automatically; if not found, accepts a typed path or a JMeter folder dropped onto the `.bat`.
- Best-effort rollback: if moving old files or copying the new JAR fails, old files are restored; on success it prompts for a JMeter restart.
- Verified on a JMeter 5.6.3 copy with the first-edition plugin: the old JAR was moved to backup, only the all-in-one JAR remained in `lib\ext`, and the existing test plan loaded, started and ran with no `ClassNotFoundException`.

## Client plugin 3.0.1-local

- **Installation dependency note (packaging fix)**: on a fresh JMeter, `jmeter-plugins-perfmon-3.0.1-local.jar` also needs common libraries `jmeter-plugins-cmn-jmeter-0.7.jar` (contains `CorrectedResultCollector`) and `perfmon-2.2.2.jar` in `lib/`; the plugin goes in `lib/ext/`.
  - Released `PerfMon-Plugin-3.0.1-Bundle.zip` as a GitHub Release asset containing the three files and installation notes.
  - **Simplest install**: added `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`, which merges the plugin and both dependencies; on a fresh JMeter only this one JAR is needed in `lib/ext/`. Verified on a clean JMeter 5.6.3 environment.
  - The repository tracks source and documentation only; no `dist/` or build outputs are committed.
- Beginner metric catalog: six common metric families and 11 sub-items:
  CPU (usage/idle), Memory (usage %/used GB), Swap (used GB), Disks I/O (read/write rate MB/s), Network I/O (receive/send rate MB/s), TCP (established/close-wait).
- Chinese/English switching covers titles, table headers, metric and parameter selectors, chart titles, legends and error messages.
- Automatic units: CPU/Memory usage `%`, memory capacity `GB`, disk/network rates `MB/s`, TCP connection count.
- Series of the same family and unit share one chart with short legends such as `localhost（标签）`; Memory usage % and Memory GB are separate charts.
- Legacy four-field `metricConnections` stays supported; invalid parameters, duplicate rows and old units are normalized and written back to the test plan when loaded.
- Agent preflight: a TCP probe before collection; if ServerAgent is unavailable, GUI shows a bilingual dialog, CLI writes the notice to stdout and `jmeter.log`, and collection is skipped without a connection-exception stack trace; `testEnded` releases `workerHost`.
- Sampling errors are shown on a light red panel and cleared automatically after the next successful sample.
- Removed parameter helper, template button, standalone auto-color button, Rows/Settings/Preview, Configure and Log/Display Only controls; the top bar keeps only the dynamic bilingual title.
- Version 3.0.1-local removed the help/author row and restored the standard panel color; 3.0.0-local introduced the RightSearch beginner title and the simplified metrics.
- 69 JUnit tests pass; a runtime probe with the actual `cmn-jmeter-0.7.jar` passes.

## ServerAgent Windows Only 3.0.0

Based on the 2.2.4 legacy-plugin-compatible edition (SIGAR → OSHI 6.6.5):

- Supports `interval:0.5`: fractional-second parsing, 500 ms worker, minimum clamped to 100 ms.
- Supports `unit=gb`: long factor (1024^3) avoids int overflow; JMX divider adds a long overload.
- Maven `modern` profile builds 3.0.0 with `agent.extensions=true`; `legacy` still builds 2.2.4.
- Startup log: `ServerAgent Windows Only v3.0.0 started`; 2.2.4 safely falls back on 3.0-only fractional/GB parameters and logs a warning.
- 164 tests pass per edition (same core suite, edition-specific assertions).

## Core OSHI migration (shared by 2.2.4 / 3.0.0)

- Removed SIGAR dependency and DLL; added OSHI 6.6.5, JNA, JNA Platform and SLF4J dependencies bundled in `lib/`.
- Rewrote `CPUTotalMetric`, `CPUProcMetric`, `MemTotalMetric`, `MemProcMetric`, `SwapMetric`, `DiskIOMetric`, `NetworkIOMetric`, `TCPStatMetric` and their factory/service classes.
- `OshiMetrics` caches system information; `MetricParamsOshi` supports `pid/name`, a common PTQL subset and `disk/fs/iface` selectors; invalid parameters return NaN instead of crashing.
- Windows CPU `system` combines SYSTEM+IRQ+SOFTIRQ with a zero first sample; network rates use real nanosecond deltas; memory `used=total-available`; disk/network semantics corrected; invalid rows isolated.
- `--release 8`, Maven compiler 3.13.0, Surefire 3.2.5, Aliyun mirror in `settings.xml`.
- 164 tests on both editions; real Agent startup, Socket probes, original plugin 2.1 + Agent 2.2.4 compatibility, and new plugin 3.0.1 + Agent 3.0.0 validation (5 series × 8 samples, median interval about 511 ms).
