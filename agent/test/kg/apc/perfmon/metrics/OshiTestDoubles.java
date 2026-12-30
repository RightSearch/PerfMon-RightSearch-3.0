/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import oshi.software.os.OperatingSystem;
import oshi.software.os.OSProcess;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Small in-memory OSHI doubles for deterministic parameter parsing and logging tests.
 */
final class OshiTestDoubles {

    private OshiTestDoubles() {
    }

    static OshiMetrics metrics(List<OSProcess> processes) {
        return new OshiMetrics(null, operatingSystem(processes), new java.util.function.LongSupplier() {
            @Override
            public long getAsLong() {
                return 0L;
            }
        }, true);
    }

    static OperatingSystem operatingSystem(final List<OSProcess> processes) {
        return proxy(OperatingSystem.class, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String name = method.getName();
                if ("getProcesses".equals(name)) {
                    return new ArrayList<OSProcess>(processes);
                }
                if ("getProcess".equals(name) && args != null && args.length == 1) {
                    int wanted = ((Integer) args[0]).intValue();
                    for (OSProcess process : processes) {
                        if (process.getProcessID() == wanted) {
                            return process;
                        }
                    }
                    return null;
                }
                if ("getProcessId".equals(name)) {
                    return Integer.valueOf(4242);
                }
                if ("hashCode".equals(name)) {
                    return Integer.valueOf(System.identityHashCode(proxy));
                }
                if ("equals".equals(name)) {
                    return Boolean.valueOf(proxy == args[0]);
                }
                if ("toString".equals(name)) {
                    return "FakeOperatingSystem";
                }
                return defaultValue(method.getReturnType());
            }
        });
    }

    static OSProcess process(final int pid, final String name, final String path, final String commandLine) {
        return proxy(OSProcess.class, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String methodName = method.getName();
                if ("getProcessID".equals(methodName)) {
                    return Integer.valueOf(pid);
                }
                if ("getParentProcessID".equals(methodName)) {
                    return Integer.valueOf(1);
                }
                if ("getName".equals(methodName)) {
                    return name;
                }
                if ("getPath".equals(methodName)) {
                    return path;
                }
                if ("getCommandLine".equals(methodName)) {
                    return commandLine;
                }
                if ("getArguments".equals(methodName)) {
                    return commandLine == null || commandLine.length() == 0
                            ? Collections.<String>emptyList() : Arrays.asList(commandLine.split(" "));
                }
                if ("getUser".equals(methodName)) {
                    return "tester";
                }
                if ("getStartTime".equals(methodName)) {
                    return Long.valueOf(pid * 1000L);
                }
                if ("hashCode".equals(methodName)) {
                    return Integer.valueOf(System.identityHashCode(proxy));
                }
                if ("equals".equals(methodName)) {
                    return Boolean.valueOf(proxy == args[0]);
                }
                if ("toString".equals(methodName)) {
                    return "FakeProcess[" + pid + "," + name + "]";
                }
                return defaultValue(method.getReturnType());
            }
        });
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(OshiTestDoubles.class.getClassLoader(),
                new Class[]{type}, handler));
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        return null;
    }
}
