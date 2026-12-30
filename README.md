# PerfMon RightSearch 3.0

**English | [简体中文](README.zh-CN.md)**

> **New here? Start with the [7-step illustrated guide](docs/usage/README.md).**

A beginner-friendly JMeter PerfMon client plugin, together with its matching Windows ServerAgent. This repository contains source code, tests, build configuration and documentation. Ready-to-use packages are published on GitHub Releases.

> Current client plugin: `3.0.1-local` · ServerAgent Windows Only: `3.0.0`  
> The legacy-compatible ServerAgent 2.2.4 is maintained separately in [ServerAgent-Win10-Win11-Fix](https://github.com/RightSearch/ServerAgent-Win10-Win11-Fix).

## Before you open JMeter — order of use

> **Close JMeter → extract the installer ZIP → run `Install-PerfMon-Chinese.bat` or `Install-PerfMon-English.bat` → follow the installer → start JMeter.**  
> Run the `.bat` installer **before** opening JMeter; the installer refuses to modify files while that JMeter is running. If you move JMeter to another folder, run the `.bat` again for the new folder so the plugin is installed into that JMeter's `lib\ext`.

---

## Background and disclaimer

This project is a beginner-oriented modification by **RightSearch** based on the open-source projects [undera/perfmon-agent](https://github.com/undera/perfmon-agent) and [undera/jmeter-plugins](https://github.com/undera/jmeter-plugins). Its purpose is to make PerfMon monitoring easier to install and use for newcomers. Even though tools such as InfluxDB and Prometheus are very powerful, beginners can still find their configuration and usage overwhelming; this project offers a simpler, more direct starting point. We gratefully acknowledge all upstream authors and contributors. This project is not affiliated with or endorsed by the upstream projects, the Apache Software Foundation or the vendors of the tools mentioned above. If any content or code unintentionally infringes your rights, please open a GitHub Issue in this repository; the relevant content will be removed or corrected as soon as possible after verification.

---

## Preview

![PerfMon RightSearch feature overview](docs/preview.png)

*Feature overview: switch language, edit series labels and colors, add multiple servers, and enlarge or shrink a chart.*

---

## Download

All installable packages are published on [GitHub Releases](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases). The source repository does not store build outputs.

The repository publishes **three editions**: the current third edition, the second-edition single-file manual install, and the legacy first edition. **Install only one edition in a given JMeter copy and do not mix JARs from different editions.**

Naming: first edition **V3.0.0** (legacy modular), second edition **V3.0.1** (Windows installer without bundled Java runtime; manual single-file option also kept), third edition **V3.0.2** (current Windows installer with bundled runtime).

### Third edition V3.0.2 — Windows installer with bundled ServerAgent and Java runtime (recommended)

Release: [V3.0.2](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.2)

- **Complete Windows installer**: [PerfMon-RightSearch-3.0.2-Windows-Installer.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.2/PerfMon-RightSearch-3.0.2-Windows-Installer.zip)
  Extract the ZIP and double-click `Install-PerfMon-English.bat` (English UI) or `Install-PerfMon-Chinese.bat` (中文界面). The installer finds JMeter, moves old `*perfmon*.jar` files to `backup\PerfMon-RightSearch\<timestamp>\` (a reversible backup, not deletion), then installs the all-in-one JAR. **No need to identify or manually delete the old PerfMon plugin.**
- **Everything included**: the ZIP contains the all-in-one plugin JAR (`jmeter-plugins-perfmon-3.0.1-all-in-one.jar`) and the matching `ServerAgent-Windows-Only-3.0.0.zip`. ServerAgent includes its own minimal Java runtime, so **no local JDK/JRE is required** for beginners. During startup the installer shows ServerAgent instructions in the language selected by the `.bat`.
- **Checksums**: `SHA256SUMS.txt`

### Second edition V3.0.1 — Windows installer without a bundled Java runtime

Release: [V3.0.1](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.1)

- **Windows installer**: [PerfMon-RightSearch-3.0.1-Windows-Installer.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.1/PerfMon-RightSearch-3.0.1-Windows-Installer.zip)
  Contains English and Chinese `.bat` entry points. The menu offers **[1] install/update** (automatically backs up old plugin JARs) and **[2] restore the previous plugin from backup**. It bundles the all-in-one plugin JAR and the standalone Agent **without a Java runtime**; the machine running that Agent needs Java 8+.
- **Manual single-file plugin**: [jmeter-plugins-perfmon-3.0.1-all-in-one.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.1/jmeter-plugins-perfmon-3.0.1-all-in-one.jar)
  Bundles the plugin plus `jmeter-plugins-cmn-jmeter-0.7.jar` and `perfmon-2.2.2.jar`; for manual install copy it to `$JMETER_HOME/lib/ext/`.
- **Matching Agent**: [ServerAgent-Windows-Only-3.0.0.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.1/ServerAgent-Windows-Only-3.0.0.zip)
  This is the standalone Agent **without a bundled runtime**; the target machine needs Java 8+ to run it. Use the third edition if you want the built-in runtime.
- **Checksums**: `SHA256SUMS.txt`

### Legacy release V3.0.0 — Modular installation (kept for existing setups)

Release: [V3.0.0](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0)

- **Recommended directory bundle**: [PerfMon-Plugin-3.0.1-Bundle.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/PerfMon-Plugin-3.0.1-Bundle.zip)
- **Modular plugin JAR**: [jmeter-plugins-perfmon-3.0.1-local.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/jmeter-plugins-perfmon-3.0.1-local.jar)
- **Dependencies**: [jmeter-plugins-cmn-jmeter-0.7.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/jmeter-plugins-cmn-jmeter-0.7.jar), [perfmon-2.2.2.jar](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/perfmon-2.2.2.jar)
- **Matching Agent**: [ServerAgent-Windows-Only-3.0.0.zip](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/download/V3.0.0/ServerAgent-Windows-Only-3.0.0.zip)

Source builds output to `plugin/target/` and `agent/target/`; both directories are ignored by `.gitignore`.

### Compatibility

| Edition / client plugin | Recommended ServerAgent | Notes |
|---|---|---|
| **Third edition V3.0.2** Windows Installer | Bundled `ServerAgent-Windows-Only-3.0.0.zip` (with minimal Java runtime) | Automatically backs up old `*perfmon*.jar` files, installs the all-in-one JAR, and prints a ServerAgent guide in the selected language |
| **Second edition V3.0.1** `all-in-one.jar` | Standalone `ServerAgent-Windows-Only-3.0.0.zip` | Manual single-file install; no bundled runtime, so the target machine needs Java 8+ for the Agent |
| **V3.0.0** `jmeter-plugins-perfmon-3.0.1-local.jar` | `ServerAgent-Windows-Only-3.0.0.zip` | Modular plugin; requires the two dependency JARs (or use the V3.0.0 Bundle) |
| Original PerfMon client 2.1 / 2.2.x | `ServerAgent-Win10-Win11-Fix` 2.2.4 | Original protocol: integer-second refresh and b/kb/mb units |

---

## Features

### Client plugin

- **Focused metrics**: 6 metric families and 11 common measurements:
  - CPU: usage, idle (`%`)
  - Memory: usage (`%`), used (`GB`)
  - Swap: used (`GB`)
  - Disks I/O: read rate, write rate (`MB/s`)
  - Network I/O: receive rate, send rate (`MB/s`)
  - TCP: established connections, close-wait connections
- **Bilingual UI**: title, table headers, metric/parameter selectors, chart titles, legends and error messages follow the language setting.
- **Automatic units**: units are selected from the metric definition; no manual `unit=kb` or similar raw parameters are required.
- **Grouped charts**: series of the same metric family and unit share one chart, distinguished by color and short legends. Memory usage (`%`) and Memory used (`GB`) are separate charts because their units differ. Scroll down to see other categories.
- **Agent preflight**: before starting collection, configured hosts/ports are checked. If ServerAgent is unreachable, the GUI shows a bilingual warning listing each unreachable `host:port`, explaining how to change to `localhost`/`127.0.0.1` for local monitoring, and warning that remote monitoring requires ServerAgent on that remote machine and an open TCP port. CLI output and `jmeter.log` receive the same notice; collection is skipped instead of emitting a long connection-exception trace. Start the Agent and run again.
- **Error handling**: sampling errors are shown in Chinese and English and cleared automatically after the next successful sample.
- **Legacy JMX migration**: old four-field `metricConnections` data stays supported; invalid metric parameters, duplicate rows and old units are normalized and written back to the current test plan.
- **Simplified UI**: parameter helpers, template buttons, redundant tabs, Preview, Log/Display Only and Configure controls are removed; common configuration and chart controls remain.

### ServerAgent Windows Only 3.0.0

- The collection layer moved from legacy SIGAR to **OSHI 6.6.5** (via JNA; no SIGAR DLL/JAR).
- CPU, Memory, Swap, Disk I/O, Network I/O and TCP metrics were rewritten on OSHI while preserving the original text protocol.
- Compared with 2.2.4, 3.0.0 adds fractional seconds `interval:0.5` (500 ms worker, minimum 100 ms) and `unit=gb` (long arithmetic to avoid int overflow).
- Compiled for Java 8 (`--release 8`); runtime validation was performed on Windows with JDK 17.
- **Zero-install runtime for beginners**: the GitHub Release Windows package embeds a minimal `jlink` Java runtime built from Eclipse Temurin JDK 21.0.13.1+2. `startAgent.bat` automatically uses the bundled runtime, so no local JDK/JRE is required. The runtime is not committed to Git; see `agent/RUNTIME-NOTICE.txt`.
- The 2.2.4 edition keeps the original protocol; 3.0-only fractional/GB parameters are handled with a safe fallback and a warning.

More details: [CHANGELOG.md](CHANGELOG.md).

---

## Illustrated usage guide

[Open the full bilingual 7-step guide](docs/usage/README.md). The same images are shown here so beginners can follow directly from the repository homepage.

### 1. Download and extract
![Download JMeter and the installer](docs/usage/01-download-and-extract.png)

### 2. Choose the Chinese or English BAT
![Choose the Chinese or English BAT](docs/usage/02-choose-bat-and-extract.png)

### 3. Close JMeter, run the BAT and choose [1] Install/update
![Run BAT and install or update](docs/usage/03-run-bat-install.png)

### 4. Open JMeter and add the PerfMon listener
![Load the PerfMon listener in JMeter](docs/usage/04-load-perfmon-listener.png)

### 5. Start ServerAgent and configure metrics
![Start ServerAgent and configure metrics](docs/usage/05-configure-serveragent-and-metrics.png)

### 6. Run the test and view the charts
![View PerfMon charts](docs/usage/06-view-charts.png)

### 7. To restore the previous plugin, run the BAT and choose [2]
![Restore the previous plugin](docs/usage/07-restore-previous-plugin.png)

## Quick start

### 1. Start ServerAgent 3.0.0

The bundled ServerAgent includes a minimal Java runtime, so **no separate JDK/JRE installation is required**. Extract `ServerAgent-Windows-Only-3.0.0.zip` to a simple path such as `D:\ServerAgent-3.0.0` (prefer ASCII, without spaces or unusual symbols) and run from the extracted directory:

```bat
startAgent.bat --tcp-port 4444 --udp-port 0
```

For a remote server, allow inbound TCP 4444 in that server's firewall.

### 2. Install the JMeter plugin

#### Third edition V3.0.2 — Windows installer with bundled ServerAgent and Java runtime (recommended)

1. Close JMeter.
2. Download `PerfMon-RightSearch-3.0.2-Windows-Installer.zip` from the [V3.0.2 Release](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.2) and **extract it** (do not run from inside the ZIP).
3. Double-click `Install-PerfMon-English.bat` for an English UI, or `Install-PerfMon-Chinese.bat` for a Chinese UI. It searches for JMeter automatically; if not found, enter the JMeter path when prompted or drag the JMeter folder onto the `.bat`.
4. The installer moves old `*perfmon*.jar` files to `$JMETER_HOME\backup\PerfMon-RightSearch\<timestamp>\` (not deleted) and installs `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` into `lib\ext\`.
5. At startup the installer also displays ServerAgent instructions in the language you selected. The Agent ZIP `ServerAgent-Windows-Only-3.0.0.zip` is inside the installer folder: extract it to a separate folder (for example `D:\ServerAgent-3.0.0`; avoid Chinese characters, spaces or unusual symbols in the path), run `startAgent.bat --tcp-port 4444 --udp-port 0`, then use `localhost:4444` for a local Agent or `<server-ip>:4444` for a remote one. The bundled runtime is used automatically, so no local Java is needed. Allow inbound TCP 4444 on a remote Windows server.
6. Restart JMeter. To restore the old plugin later, run the installer again and choose **[2] Restore previous plugin**; no backup number or folder selection is needed. It automatically uses the fixed `backup\PerfMon-RightSearch\Previous` folder.

> **Re-running is safe**: the installer compares the installed all-in-one JAR with its bundled copy. If they are identical it reports "already installed" and changes nothing. If an old extra PerfMon JAR remains alongside it, only that old JAR is moved to backup. Backup folders use a unique timestamp, so repeated runs do not overwrite earlier backups.

> **Permissions**: install/update and restore need write access only to `$JMETER_HOME\lib\ext` and `$JMETER_HOME\backup`. A user-writable JMeter folder on C: (for example `C:\apache-jmeter-5.6.3` or a folder under the user profile) normally does **not** require administrator rights. Protected folders such as `C:\Program Files\...` do. If write access is missing, the installer shows a bilingual explanation and offers a Windows UAC prompt to continue as administrator in a new window; declining leaves files unchanged.

#### Second edition V3.0.1 — Windows installer without bundled runtime (manual single-file option also kept)

1. Close JMeter.
2. Download and extract `PerfMon-RightSearch-3.0.1-Windows-Installer.zip` from the [V3.0.1 Release](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.1). Double-click `Install-PerfMon-English.bat` or `Install-PerfMon-Chinese.bat`, then choose **[1] Install or update**.
3. The installer automatically backs up old `*perfmon*.jar` files and installs the all-in-one JAR. Re-run it and choose **[2]** to restore the previous plugin from backup.
4. The bundled second-edition ServerAgent does **not** include a Java runtime; install Java 8+ on the machine where ServerAgent runs. To use Java-less setup, choose the third edition V3.0.2.
5. Manual alternative: download `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` from V3.0.1 and copy only this JAR into `$JMETER_HOME/lib/ext/`.

#### Legacy release V3.0.0 — modular installation (kept for existing setups)

Download `PerfMon-Plugin-3.0.1-Bundle.zip` from the [V3.0.0 Release](https://github.com/RightSearch/PerfMon-RightSearch-3.0/releases/tag/V3.0.0). It contains the modular plugin JAR and the two dependency JARs. Close JMeter, extract the ZIP and merge its `lib` folder into `$JMETER_HOME`:

```text
lib/jmeter-plugins-cmn-jmeter-0.7.jar          →  $JMETER_HOME/lib/
lib/perfmon-2.2.2.jar                          →  $JMETER_HOME/lib/
lib/ext/jmeter-plugins-perfmon-3.0.1-local.jar →  $JMETER_HOME/lib/ext/
```

If the same dependency versions are already installed, you can copy only `jmeter-plugins-perfmon-3.0.1-local.jar` into `$JMETER_HOME/lib/ext/`. Note: **copying only the modular plugin JAR into a fresh JMeter is incomplete** and may report `ClassNotFoundException: kg.apc.jmeter.vizualizers.CorrectedResultCollector`.

### 3. Add the listener and run

Add this listener to the test plan:

```text
PerfMon Metrics Collector — modified by RightSearch for beginners
```

Select `Host / IP` (use `localhost` when the Agent is local), `Port` (`4444`), `Metric family` and `Metric parameter`; series label and color are optional. Set a refresh interval and start the test.

> If ServerAgent is not running when the test starts, a bilingual notice is shown and this collection is skipped. Start the Agent and run again.

---

## Repository structure

```text
.
├─ plugin/                       JMeter PerfMon client plugin source
│  ├─ pom.xml
│  ├─ README.md                  Plugin guide (English)
│  ├─ README.zh-CN.md            Plugin guide (简体中文)
│  ├─ docs/                      UI screenshots
│  ├─ src/main/                  plugin source
│  └─ src/test/                  69 tests
├─ agent/                        ServerAgent Windows Only source
│  ├─ pom.xml                    Maven profiles: 2.2.4 legacy / 3.0.0 modern (3.0.0 default)
│  ├─ README.md                  Agent guide (English)
│  ├─ README.zh-CN.md            Agent guide (简体中文)
│  ├─ src/                       collection source
│  ├─ test/                      164 tests
│  ├─ startAgent.bat / .sh
│  └─ zip.xml                    ZIP assembly configuration
├─ installer/                    Windows one-click installer source
├─ docs/
│  └─ preview.png                Annotated feature overview
├─ settings.xml                  Aliyun Maven mirror configuration
├─ CHANGELOG.md
├─ RELEASE_NOTES.md               Current release notes (English / 简体中文)
├─ NOTICE.md
├─ LICENSE                       Apache License 2.0
└─ README.md / README.zh-CN.md
```

> The repository tracks source code, tests and documentation only; installers and packages are provided via GitHub Releases. The `plugin/target/` and `agent/target/` build output directories are ignored by `.gitignore`.

---

## Build from source

Requirements: JDK 17 (or a JDK that supports `--release 8`), Maven 3.9.x, Windows validation environment.

### Build Agent 3.0.0

```powershell
cd agent
mvn -s ../settings.xml -B clean package
```

The default build produces 3.0.0 at `target/ServerAgent-Windows-Only-3.0.0.zip`. Use `-Plegacy` to build the 2.2.4 original-client-compatible edition.

### Build plugin 3.0.1-local

```powershell
cd plugin
mvn -s ../settings.xml -B -f pom.xml "-DargLine=--add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.security=ALL-UNNAMED --add-opens java.desktop/java.awt.font=ALL-UNNAMED --add-opens java.desktop/java.awt=ALL-UNNAMED" clean package
```

All **69 client tests** and **164 Agent tests per edition** pass.

---

## Validation summary

- 69 client JUnit tests pass; each Agent edition (2.2.4 and 3.0.0) passes 164 tests.
- Current and legacy editions tested separately: the V3.0.2 installer backed up an old PerfMon JAR on a JMeter 5.6.3 copy and ran an existing test plan successfully; the V3.0.0 modular installation still works. The V3.0.2 installer ZIP includes `ServerAgent-Windows-Only-3.0.0.zip` with its own minimal Java runtime; the launcher started ServerAgent 3.0.0 successfully without using the system JDK.
- Second-edition single-file install was verified separately: only `jmeter-plugins-perfmon-3.0.1-all-in-one.jar` in a clean JMeter 5.6.3 copy loaded the existing PerfMon test plan normally.
- Real JMeter CLI + ServerAgent 3.0.0: 5 metric series, 8 samples per series, median timestamp delta about 511 ms.
- Original plugin 2.1 + Agent 2.2.4: 5 series, 20 samples, about 1 sample per second; compatibility verified.
- Runtime validation passed with the actual `jmeter-plugins-cmn-jmeter-0.7.jar` classpath (compiled against 0.8; only common APIs are used).
- ServerAgent unavailable: CLI prints a bilingual notice with no Java exception stack trace; rerunning after starting the Agent collects normally.

**Known limits**: Runtime validation was performed on Windows only; other operating systems, hardware and JDK versions were not individually tested. OSHI disk, filesystem and network interface lists are cached at startup and do not refresh after hardware hot-plug. Advanced CPU breakdown, network drop/error counters, JMX/EXEC/TAIL and similar capabilities are not included in this beginner UI.

---

## License and attribution

This repository is a modified distribution of the following upstream projects under the Apache License 2.0 (see [LICENSE](LICENSE)):

- [undera/perfmon-agent](https://github.com/undera/perfmon-agent) — ServerAgent
- [undera/jmeter-plugins](https://github.com/undera/jmeter-plugins) — PerfMon client plugin

Maintainer: **RightSearch**. See [NOTICE.md](NOTICE.md) and [CHANGELOG.md](CHANGELOG.md).  
The repository contains source code, tests, build configuration and documentation only; it does not contain personal test plans, run logs, local paths or IDE settings.
