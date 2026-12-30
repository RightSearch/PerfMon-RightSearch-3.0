# Notice & attribution / 声明与署名

This repository is a modified distribution based on the following open-source projects,
licensed under the Apache License 2.0 (see `LICENSE`):

- [undera/perfmon-agent](https://github.com/undera/perfmon-agent) — ServerAgent origin.
- [undera/jmeter-plugins](https://github.com/undera/jmeter-plugins) — PerfMon client plugin origin.

Local modifications by **RightSearch** include:

- Replacing the Windows collection layer (SIGAR) with OSHI 6.6.5 and rewriting the metric
  implementations around OSHI.
- Fixing error handling, metric semantics, and Maven build/package configuration; Java 8
  release compilation and AliYun Maven mirror settings.
- Splitting two Agent editions: 2.2.4 legacy-plugin-compatible and 3.0.0 for the new client
  (fractional interval / GB unit extensions).
- Reworking the beginner-facing client UI: simpler common metrics, Chinese/English switching,
  automatic units, category-grouped charts, startup Agent availability warning, legacy JMX
  migration, and removal of redundant controls.
- Adding tests and documentation. See `CHANGELOG.md` and `plugin/README.md` / `agent/README.md`.

Original copyright notices and the Apache License 2.0 text are preserved in `LICENSE` and
in source files. Third-party dependencies bundled in the release archives retain their own
licenses; their original JAR files are included under `lib/` of the runnable distribution.

### Bundled Java runtime in the Windows Release package

The Windows Release package's `ServerAgent-Windows-Only-3.0.0.zip` also contains a minimal
Java runtime generated with `jlink` from Eclipse Temurin JDK 21.0.13.1+2 (OpenJDK 21).
It is distributed under GPLv2 with the Classpath Exception. The runtime is included only in
the Release package, not in the Git source tree. See `RUNTIME-NOTICE.txt` and
`runtime/legal/` inside the Agent ZIP for details.

---

## 中文说明

本仓库基于以下 Apache License 2.0 开源项目修改（完整协议见 `LICENSE`）：

- [undera/perfmon-agent](https://github.com/undera/perfmon-agent)：ServerAgent 上游。
- [undera/jmeter-plugins](https://github.com/undera/jmeter-plugins)：PerfMon 客户端插件上游。

**RightSearch** 的修改包括：Windows 采集层从 SIGAR 迁移至 OSHI 6.6.5 并重写指标；修复错误处理、指标语义、Maven 构建与打包配置，使用 Java 8 编译目标；拆分 2.2.4 老插件兼容版与 3.0.0 新插件配套版；重做面向初学者的客户端界面（精简常用指标、中英文切换、自动单位、按类别分图、Agent 启动前检查、旧 JMX 迁移等）；补充自动化测试与文档。

原始版权声明与 Apache 2.0 协议文本保留在 `LICENSE` 及源文件中；发布包 `lib/` 内的第三方依赖保留其各自许可信息。

### Windows 发布包内置的 Java 运行时

Windows Release 包中的 `ServerAgent-Windows-Only-3.0.0.zip` 还包含由 Eclipse Temurin JDK 21.0.13.1+2（OpenJDK 21）通过 `jlink` 生成的最小 Java 运行时，按 GPLv2 with the Classpath Exception 分发。该运行时仅包含在 Release 包中，不在 Git 源码树内；详情见 Agent ZIP 内的 `RUNTIME-NOTICE.txt` 与 `runtime/legal/`。
