# Changelog — RightSearch PerfMon 3.0

**English | [简体中文](CHANGELOG.zh-CN.md)**

## Third edition V3.0.2 — current release

- Added prominent Chinese/English usage-order warnings in README, installer output and package README: close JMeter, run the `.bat` installer first, then open JMeter; re-run the installer if JMeter is moved to another folder.
- Published the audited seven-image illustrated guide under `docs/usage/` with bilingual captions and notes; the full image sequence is also embedded directly in both root READMEs with a prominent "start here" link at the top.
- Windows 10 21H2 console compatibility: removed the forced `chcp 65001` from both `.bat` launchers so the console keeps the system code page (936 on Chinese Windows). Because some legacy Windows 10 console fonts still lack CJK glyphs (showing boxes), the Chinese UI now switches the current console font to NSimSun/SimSun (with Microsoft YaHei fallbacks) before printing, using the Win32 console font API; if font switching is unavailable it continues with the default font. Package `.txt` guides are UTF-8 with BOM for legacy Notepad detection.
- Added `PerfMon-RightSearch-3.0.2-Windows-Installer.zip`, the single complete Windows package for beginners.
- The ZIP contains `Install-PerfMon-English.bat`, `Install-PerfMon-Chinese.bat`, the shared `Install-PerfMon.ps1`, `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`, `ServerAgent-Windows-Only-3.0.0.zip`, `README.txt`, `LICENSE` and `NOTICE.md`.
- Two clearly named `.bat` entry points: `Install-PerfMon-English.bat` shows an English UI; `Install-PerfMon-Chinese.bat` shows a Chinese UI. Both use the same safe installer logic.
- The installer finds JMeter automatically, moves old `*perfmon*.jar` files to `backup\PerfMon-RightSearch\<timestamp>\` (a reversible backup, not deletion), installs the all-in-one JAR and prompts for a JMeter restart. It accepts a typed or dragged JMeter folder and attempts rollback on failure.
- The bundled ServerAgent now includes its own minimal Java runtime, so beginners do not need a local JDK/JRE. `startAgent.bat` quotes paths, prefers `runtime\bin\java.exe` and falls back to system Java 8+ only when the runtime is absent.
- The runtime is generated with `jlink` from Eclipse Temurin JDK 21.0.13.1+2 using modules `java.base,java.desktop,java.logging,java.management,java.naming,java.sql`; the Agent ZIP includes `runtime/legal/` and `RUNTIME-NOTICE.txt`.
- The installer and guides show ServerAgent instructions in the selected language (local/remote, TCP 4444, JMeter host and port, bundled Agent ZIP path) and advise a simple ASCII path such as `D:\ServerAgent-3.0.0` for best compatibility.
- Root and component documentation is available in English and Simplified Chinese. The README includes the project background/attribution to `undera/perfmon-agent` and `undera/jmeter-plugins`, a beginner-friendly purpose statement, and an infringement-contact disclaimer using GitHub Issues.
- Source hygiene: removed private path examples and informal TODO/FIXME comments; all 110 Java files carry a license identifier; no personal contact details, local paths, credentials, logs, IDE files or build outputs are tracked.
- Unreachable-Agent prompt now lists each failed `host:port` as `无法连接 / Cannot connect`, tells users to use `localhost`/`127.0.0.1` when monitoring the local computer, and explains that remote monitoring requires ServerAgent on that remote machine with its TCP port allowed.
- Permission handling: before install/update or restore, the installer probes write access to `$JMETER_HOME\lib\ext` and `$JMETER_HOME`. If it is not writable it shows a bilingual explanation, distinguishes user-writable C: folders from protected locations such as Program Files, and offers a Windows UAC prompt to relaunch as administrator in a new window. Declining UAC or lacking permission leaves files unchanged.
- Verified: 69 client tests and 164 Agent tests pass; the bundled runtime starts ServerAgent 3.0.0 successfully; the installer was tested on a JMeter 5.6.3 copy with an old PerfMon JAR, which was backed up while the existing test plan loaded and ran.
- Re-run behavior: a second run detects the identical all-in-one JAR and exits without overwriting or creating a new backup; leftover old JARs are backed up separately. Backup folder names include milliseconds and a suffix if needed, avoiding collisions on quick repeated runs.
- Conflict case: if a same-named all-in-one JAR has different content (hash mismatch), it is treated as an old JAR, moved to backup, and the correct bundled version is installed.
- Installer menu: both named `.bat` files open a bilingual menu — **[1] install/update** (with automatic backup), **[2] restore the previous plugin**, **[0] exit**. For novice users, restore asks for **no backup number or folder**: installation copies the original PerfMon JARs into the fixed `backup\PerfMon-RightSearch\Previous` folder and restore automatically copies from it back to `lib\ext`. Current PerfMon JARs are first moved to `backup\PerfMon-RightSearch-Removed\<timestamp>\`, so the restore itself is reversible. Repeated restore is a no-op; no-backup cases produce a clear message. Existing timestamped backups from earlier installer builds are automatically migrated by promoting the oldest backup into `Previous`.

## Second edition V3.0.1 — single-file manual package (available)

- Packaged the client plugin with its runtime dependencies as `jmeter-plugins-perfmon-3.0.1-all-in-one.jar`; on a fresh JMeter only this JAR is needed in `lib/ext/`.
- Also provided the original modular files (`jmeter-plugins-perfmon-3.0.1-local.jar`, `jmeter-plugins-cmn-jmeter-0.7.jar`, `perfmon-2.2.2.jar`) and `PerfMon-Plugin-3.0.1-Bundle.zip` for existing setups.
- Restored as a separate Release after user feedback: the V3.0.1 Release keeps the single-file `all-in-one.jar`, the standalone `ServerAgent-Windows-Only-3.0.0.zip` **without a bundled Java runtime**, and `SHA256SUMS.txt`. It is the manual alternative for users who already have Java 8+; the third edition V3.0.2 is the recommended current installer with a bundled runtime.
- Also provides `PerfMon-RightSearch-3.0.1-Windows-Installer.zip`: the same bilingual install/update/restore menu and automatic backup logic as the third edition, but its bundled Agent has **no Java runtime** (Java 8+ is required on the Agent machine). The original manual single-file assets remain available in the same Release.

## First edition V3.0.0 — legacy modular release

- Kept as the legacy modular release: plugin JAR plus two dependency JARs, or `PerfMon-Plugin-3.0.1-Bundle.zip`.

## Client plugin 3.0.1-local

- Focused beginner metric catalog: six common families and 11 items — CPU (usage/idle), Memory (usage % / used GB), Swap (used GB), Disks I/O (read/write MB/s), Network I/O (receive/send MB/s), TCP (established/close-wait).
- Chinese/English switching for titles, table headers, selectors, chart titles, legends and errors; automatic units; category-grouped charts with short legends.
- Legacy four-field `metricConnections` remains supported; invalid parameters, duplicate rows and old units are normalized and written back to the test plan on load.
- Agent preflight: a TCP probe before collection. If ServerAgent is unavailable, GUI shows a bilingual dialog, CLI writes the notice to stdout and `jmeter.log`, and collection is skipped without a connection-exception stack trace; `testEnded` releases `workerHost`.
- Sampling errors appear on a light red panel and clear after the next successful sample.
- Removed the parameter helper, template and standalone auto-color buttons, Rows/Settings/Preview, Configure and Log/Display Only controls; the top bar keeps the dynamic bilingual title.
- 69 JUnit tests pass; a runtime probe with the actual `jmeter-plugins-cmn-jmeter-0.7.jar` passes.

## ServerAgent Windows Only 3.0.0

- Based on the 2.2.4 legacy-plugin-compatible edition with the collection layer migrated from SIGAR to OSHI 6.6.5.
- Supports `interval:0.5` (500 ms worker, minimum 100 ms) and `unit=gb` using long arithmetic; 2.2.4 safely falls back on 3.0-only parameters with a warning.
- Windows CPU system combines SYSTEM+IRQ+SOFTIRQ with a zero first sample; network rates use nanosecond deltas; memory usage is total minus available; invalid rows are isolated.
- Maven `modern` builds 3.0.0 with `agent.extensions=true`; `legacy` still builds 2.2.4. Java 8 bytecode (`--release 8`), Maven compiler 3.13.0, Surefire 3.2.5, Aliyun mirror in `settings.xml`.
- 164 tests pass per edition; real Agent startup, Socket probes, original plugin 2.1 + Agent 2.2.4 compatibility, and new plugin 3.0.1 + Agent 3.0.0 validation passed.
