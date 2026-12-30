# ServerAgent Windows Only

**English | [简体中文](README.zh-CN.md)**

Agent application to access system metrics on remote machines.

> The Windows collection layer is backed by [OSHI](https://github.com/oshi/oshi) 6.6.5 instead of the unmaintained SIGAR library.

> This Windows-only distribution is built from one OSHI core and provides two editions:
> **2.2.4** for the original/legacy PerfMon client plugins, and **3.0.0** for the RightSearch
> PerfMon 3.0.1 client plugin. Both pass 164 tests.

## Editions

| Edition | Use with | Protocol |
|---|---|---|
| `ServerAgent-Windows-Only-2.2.4.zip` | Original client plugin (verified with original 2.1) | Original protocol only: integer-second `interval`, `b/kb/mb` units |
| `ServerAgent-Windows-Only-3.0.0.zip` | RightSearch PerfMon 3.0.1 client plugin | Adds `interval:0.5` (500 ms) and `unit=gb` on top of everything in 2.2.4 |

- 2.2.4 ignores fractional `interval` with a warning and treats `unit=gb` as the original
  unknown-unit fallback (1), so it cannot be accidentally used for 3.0.0-only features.
- 3.0.0 accepts `interval:0.5` and clamps the worker to at least 100 ms; byte metrics accept
  `unit=gb` in addition to `b/kb/mb` (all 1024-based, case-insensitive).
- The startup log identifies the edition: `ServerAgent Windows Only v2.2.4 started` or
  `ServerAgent Windows Only v3.0.0 started`.

## Installation

_You do not need any root/admin privilege_. You can just unzip the the ServerAgent-X.X.X.zip somewhere on the server. Then launch the agent using `startAgent.sh` script on Unix, or `startAgent.bat` script on Windows.

The agent is compiled for Java 8. The GitHub Release Windows package includes a minimal Java runtime generated with `jlink` from Eclipse Temurin JDK 21 (Windows x64), so no separate JDK/JRE installation is required. `startAgent.bat` uses the bundled `runtime\bin\java.exe` automatically and falls back to system Java 8+ only if the runtime is absent (for example in a source build).

For the best compatibility on Windows, extract the package to a simple path such as `D:\ServerAgent-3.0.0`; avoid deep folders containing Chinese characters, spaces or unusual symbols. The launcher quotes its paths, but a simple path avoids command-prompt and antivirus edge cases.

## Building From Source

The build requires Maven 3 and a JDK that supports `--release 8` (tested with JDK 17).
The checked-in Maven settings route Maven Central through the Aliyun mirror:

```
# Legacy-compatible 2.2.4
mvn -s settings.xml -B -Plegacy clean package

# New-plugin companion 3.0.0
mvn -s settings.xml -B -Pmodern clean package
```

The Maven build produces the source Agent package without a runtime; it needs system Java 8+. The GitHub Release package is additionally prepared with a jlink runtime generated from Eclipse Temurin JDK 21.0.13.1+2 using modules `java.base,java.desktop,java.logging,java.management,java.naming,java.sql`, `--strip-debug`, `--no-header-files`, `--no-man-pages` and `--compress=zip-6`. See `RUNTIME-NOTICE.txt`; the runtime's `legal/` files are included.

The runnable distributions are `target/ServerAgent-Windows-Only-2.2.4.zip` and
`target/ServerAgent-Windows-Only-3.0.0.zip`. They keep the original layout
(`ServerAgent.jar`, `CMDRunner.jar`, `startAgent.bat`, `lib/`) and bundle OSHI, JNA and
SLF4J in `lib/`. No SIGAR DLL or JAR is included.

## Usage
To start the agent, simply run `startAgent.bat/sh` file. It will open UDP/TCP
server ports where clients can connect and query the metrics. Some information 
will be printed to standard output, informing you on problems gathering metrics 
(logging verbosity regulated with `--loglevel parameter`).

Each metric row is initialized independently. If one row is misconfigured or cannot
connect, the Agent logs a warning and skips only that row; the remaining rows in the
same `metrics` batch continue to collect data. In particular, `jmx` needs a reachable
JMX remote endpoint (the Agent's default is `localhost:4711`), and `exec` needs a
non-empty command.

You can specify the listening ports as arguments (0 disables listening), default is 4444:

```
$ ./startAgent.sh --udp-port 0 --tcp-port 3450
INFO    2011-11-25 19:02:14.315 [kg.apc.p] (): Binding TCP to 3450
```

You can use the `--auto-shutdown` option when starting the agent to automatically 
stop it once the last client is disconnected. It is recommended to use this feature only with 
TCP connections:

```
$ ./startAgent.sh --udp-port 0 --auto-shutdown
INFO    2011-11-25 19:48:59.321 [kg.apc.p] (): Agent will shutdown when all clients disconnected
INFO    2011-11-25 19:48:59.424 [kg.apc.p] (): Binding TCP to 4444
```

You can use the `--sysinfo` option to view available system objects:

```
$ ./startAgent.sh --sysinfo
INFO    2011-11-25 19:51:25.517 [kg.apc.p] (): *** Logging available processes ***
INFO    2011-11-25 19:51:25.542 [kg.apc.p] (): Process: pid=24244 name=bash args=-bash
INFO    2011-11-25 19:51:25.543 [kg.apc.p] (): Process: pid=25086 name=dash args=/bin/sh ./startAgent.sh --sysinfo
INFO    2011-11-25 19:51:25.543 [kg.apc.p] (): Process: pid=25088 name=java args=java -jar ./CMDRunner.jar --tool PerfMonAgent --sysinfo
INFO    2011-11-25 19:51:25.549 [kg.apc.p] (): *** Logging available filesystems ***
INFO    2011-11-25 19:51:25.551 [kg.apc.p] (): Filesystem: fs=/dev type=devtmpfs
INFO    2011-11-25 19:51:25.551 [kg.apc.p] (): Filesystem: fs=/ type=ext4
INFO    2011-11-25 19:51:25.551 [kg.apc.p] (): Filesystem: fs=/var/run type=tmpfs
INFO    2011-11-25 19:51:25.551 [kg.apc.p] (): Filesystem: fs=/home type=ext4
INFO    2011-11-25 19:51:25.552 [kg.apc.p] (): Filesystem: fs=/var/lock type=tmpfs
INFO    2011-11-25 19:51:25.552 [kg.apc.p] (): Filesystem: fs=/proc type=proc
INFO    2011-11-25 19:51:25.553 [kg.apc.p] (): *** Logging available network interfaces ***
INFO    2011-11-25 19:51:25.554 [kg.apc.p] (): Network interface: iface=lo addr=127.0.0.1 type=Local Loopback
INFO    2011-11-25 19:51:25.554 [kg.apc.p] (): Network interface: iface=eth0 addr=192.168.0.1 type=Ethernet
INFO    2011-11-25 19:51:25.555 [kg.apc.p] (): *** Done logging sysinfo ***
INFO    2011-11-25 19:51:25.555 [kg.apc.p] (): Binding UDP to 4444
INFO    2011-11-25 19:51:26.560 [kg.apc.p] (): Binding TCP to 4444
```

The `--interval <seconds>` argument can be used to change metrics collection frequency.

## Using Server Agent With Other Applications

Server Agent uses simple plain-text protocol, anyone can use agent's 
capabilities implementing client, based on `kg.apc.perfmon.client.Transport`
interface. If anyone's interested, start the topic on the support forums and I'll describe how to
connect third-party client app to agent.

ServerAgent has simple text protocol and can work on UDP and TCP transports. Most of cases will use TCP.

To have your first talk with the agent, start it locally. Then use telnet utility to connect to it:

```
user@ubuntu:~$ telnet localhost 4444
Trying 127.0.0.1...
Connected to localhost.
Escape character is '^]'.
```

If connection has succeeded, you should see "Accepting new TCP connection" message in ServerAgent console log. Type "test" and press Enter in telnet chat, server should answer with short "Yep":

```
test
Yep
```

Type "exit":

```
exit
Connection closed by foreign host.
```

That's it. You sending a command line, server answering. Command line consists of command, sometimes with parameters. Parameters are separated from command with a colon sign.

Possible commands are: 
  * exit - terminates current client session and closes connection to agent, no parameters
  * test - test if server is alive, no parameters
  * shutdown - terminate all client connections and shutdown agent process, no parameters
  * interval - change metrics reporting interval used in 'metrics' command. Both editions accept an integer number of seconds such as `5`. The 3.0.0 edition also accepts a decimal such as `0.5` for sub-second refresh (minimum effective worker interval 100 ms); the 2.2.4 legacy edition logs a warning and keeps its current interval. Interval can be changed in the middle of metrics reporting. Example: `interval:5`
  * metrics - starts automatic metrics collection, parameters are metrics list to collect, described below. Example: `metrics:cpu`
  * metrics-single - calls single metric collection iteration. Example: `metrics-single:memory`

### Specifying Metrics
Metrics list consists of metric specifications, separated by TAB character. Metric collection output consists of float values, TAB separated. Example:

```
metrics-single:cpu<TAB>memory
22.05736894164194<TAB>57.52359562205553
```

Byte-valued metrics (memory, swap, process memory, disk bytes/rates and byte-based
network rates) accept an optional unit parameter, for example
`metrics-single:memory:total:unit=gb`. The recognized units are `b`, `kb`, `mb` and, in the
3.0.0 edition only, `gb` (1024-based). Percentages and counters ignore the unit. The
2.2.4 legacy edition keeps the original `b/kb/mb` behavior for strict old-plugin compatibility.
Each metric specification consists of several fields, colon-separated. Short example:

```
metrics-single:cpu:idle    memory:free
80.02238388360381    57.52359562205553
```

Fields number is metric-type specific. Possible metric types are:
  * cpu
  * memory
  * swap
  * disks
  * network
  * tcp
  * tail
  * exec
  * jmx

Fields corresponding to each metric type are described below. 
Last example (Yep, ServerAgent can be shell exec vulnerability. If you have issue with this, ask me and I'll introduce 'secure' mode, disabling insecure metric types):

```
metrics-single:exec:/bin/sh:-c:free | grep Mem | awk '{print $7}'
1152488
```

## Viewing Available System Objects
Server Agent has special command-line option `--sysinfo` 
for printing available processes, filesystems and network interfaces together 
with their selectors.

# Supported Metrics

## CPU Metrics 
### Total 
Primary
  * *combined* 
  * idle 
  * system (alias `sys`)
  * user 
  * iowait

Additional 
  * irq 
  * nice 
  * softirq 
  * stolen 

### Per Process 
  * *percent*
  * total 
  * system 
  * user

## Memory Metrics 
### Total 
Primary
  * *usedperc* - relative memory usage in percents
  * freeperc
  * used 
  * free

Additional
  * actualfree 
  * actualused  
  * ram 
  * total 

### Per Process 
Primary 
  * *resident*
  * virtual
  * shared

Additional
  * pagefaults
  * majorfaults
  * minorfaults 

## Disk I/O Metrics  
Primary
  * *queue*
  * reads 
  * writes 
  * readbytes
  * writebytes 

Additional
  * available
  * service
  * files
  * free
  * freefiles
  * total
  * useperc
  * used

`readbytes` and `writebytes` are bytes per second. The legacy `fs=<mount>` selector
still selects a file system. `disk=<ordinal|device name|model|mount>` selects a
physical disk for I/O counters or a disk's mounted volumes for capacity metrics.

## Network I/O Metrics  
Primary
  * *bytesrecv* / rx - received bytes per second
  * *bytessent* / tx - sent bytes per second
  * rxpackets - received packets per sampling interval
  * txpackets - sent packets per sampling interval

Additional
  * used
  * speed 
  * rxdrops
  * rxerr
  * rxframe
  * rxoverruns
  * txcarrier
  * txcollisions
  * txdrops
  * txerr
  * txoverruns

Use `iface=<name|display name|index>` to select an adapter. Without a selector the
counter deltas of all non-local adapters are aggregated. Counters that OSHI does not
expose on the current platform (`rxframe`, `rxoverruns`, `txcarrier`, `txdrops` and
`txoverruns`) return `NaN`; an unknown selector or subtype also returns `NaN` without
stopping the agent. `rx`/`tx` report bytes per second as required by the migration
specification; use `rxpackets`/`txpackets` for the packet counters.

## JMX Metrics 

Since version 0.5.2 Server Agent has ability to monitor some [JMX](http://docs.oracle.com/javase/6/docs/api/javax/management/package-summary.html#package_description)
values inside Java Virtual Machine. To enable JMX monitoring you must start Java 
with some special properties enabled, like described [here](http://docs.oracle.com/javase/6/docs/technotes/guides/management/agent.html).
Here's simplest (and not so secure) options to start Java with JMX enabled:

```
java -Dcom.sun.management.jmxremote.port=4711 -Dcom.sun.management.jmxremote.authenticate=false \
  -Dcom.sun.management.jmxremote.local.only=false -Dcom.sun.management.jmxremote.ssl=false <other options>
```

By default the Server Agent will try to connect to JMX server at localhost with port 4711. 
If you started JMX server at different host/port or using authentication with username/password,
please, use following additional parameters:
  * `url=<hostname>\:<port>`
  * `user=<username>`
  * `password=<password>`

Available JMX metric types:
  * gc-time - time spent in garbage collection, milliseconds ([used method](http://docs.oracle.com/javase/6/docs/api/java/lang/management/GarbageCollectorMXBean.html#getCollectionTime()))
  * memory-usage - heap memory used by VM, bytes ([method used](http://docs.oracle.com/javase/6/docs/api/java/lang/management/MemoryMXBean.html#getHeapMemoryUsage()))
  * memory-committed - heap memory committed by VM, bytes ([method used](http://docs.oracle.com/javase/6/docs/api/java/lang/management/MemoryMXBean.html#getHeapMemoryUsage()))
  * memorypool-usage - heap memory pool usage, bytes ([method used](http://docs.oracle.com/javase/6/docs/api/java/lang/management/MemoryPoolMXBean.html#getUsage())) 
  * memorypool-committed - heap memory pool committed size, bytes ([method used](http://docs.oracle.com/javase/6/docs/api/java/lang/management/MemoryPoolMXBean.html#getUsage())) 
  * class-count - loaded class count in VM ([used method](http://docs.oracle.com/javase/6/docs/api/java/lang/management/ClassLoadingMXBean.html#getLoadedClassCount()))
  * compile-time - time spent in compilation, milliseconds ([used method](http://docs.oracle.com/javase/6/docs/api/java/lang/management/CompilationMXBean.html#getTotalCompilationTime()))

Examples:

```
gc-time - monitor GC time at localhost:4711
memory-usage:url=somehost.com\:4715 - use alternative hostname/password
class-count:url=somehost.com\:4715:user=apc:password=SecurityPlease123 - some secure setup access
```

## TCP Metrics 
TCP metrics represents TCP socket state statistics (like open ports).
Primary
  * *estab* - established connections
  * time_wait
  * close_wait

Additional
  * bound
  * close
  * closing
  * fin_wait1
  * fin_wait2
  * idle
  * inbound
  * last_ack
  * listen
  * outbound
  * syn_recv 

## Swap Metrics 
  * *used*
  * pagein
  * pageout
  * free
  * total 

## Custom Metrics 
If you haven't found appropriate metric in above lists,
you can set up collecting any value with custom metrics. 

Security note: Both `exec` and `tail` metric types can be turned off by providing `--no-exec` flag to
server agent. This enables more secure service with only strict KPI fetching.

### EXEC 
This metric type interprets parameter string as path to process to start and
arguments to pass to the process. Parameters separated with colon (not space), 
see examples below. The process must print out to standard output single line
containing single numeric metric value.

In most cases you'll need to start system interpreter (cmd.exe, /bin/sh)
to run complex sequences of parameterized calls.

Example1: Monitoring Linux _cached_ memory size (unavailable via SIGAR lib in default metrics), 
used _free_ utility output:

```
/bin/sh:-c:free | grep Mem | awk '{print $7}'
```

Example2: Monitoring MySQL _select_ query count:

```
/bin/sh:-c:echo "show global status like 'Com_select'" | mysql -u root | awk ' $1 =="Com_select" {print $2}'
```

### TAIL 
Another way to collect cutom metrics is to read lines off the end of the file.
Metric parameter for tail type is path to file to read. Lines added to file must 
contain single numeric metric. Example: 

```
123
342
333
297
```
