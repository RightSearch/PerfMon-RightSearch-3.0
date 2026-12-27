# Notice & attribution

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
