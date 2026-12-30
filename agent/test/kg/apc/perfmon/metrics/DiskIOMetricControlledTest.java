/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;
import oshi.hardware.HWDiskStore;
import oshi.hardware.HWPartition;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Deterministic tests for cumulative disk counters, selectivity and units.
 */
public class DiskIOMetricControlledTest extends TestCase {

    // [readBytes, writeBytes, reads, writes, queue, transferTimeMillis]
    private static final long[] DISK0_INITIAL = {1000L, 2000L, 10L, 20L, 1L, 100L};
    private static final long[] DISK1_INITIAL = {5000L, 6000L, 50L, 60L, 2L, 200L};
    // [total, free, usable, totalInodes, freeInodes]
    private static final long[] FS_C_INITIAL = {1000000L, 400000L, 350000L, 1000L, 400L};
    private static final long[] FS_D_INITIAL = {2000000L, 1200000L, 1100000L, 2000L, 900L};
    private static long[] DISK0;
    private static long[] DISK1;
    private static long[] FS_C;
    private static long[] FS_D;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        DISK0 = DISK0_INITIAL.clone();
        DISK1 = DISK1_INITIAL.clone();
        FS_C = FS_C_INITIAL.clone();
        FS_D = FS_D_INITIAL.clone();
    }

    public void testReadAndWriteBytesArePerSecondRates() {
        Fixture fixture = new Fixture();
        OshiMetrics metrics = fixture.metrics();
        AbstractPerfMonMetric read = metric(metrics, "readbytes");
        AbstractPerfMonMetric write = metric(metrics, "writebytes");
        AbstractPerfMonMetric readKb = metric(metrics, "readbytes:disk=1:unit=kb");
        AbstractPerfMonMetric reads = metric(metrics, "reads");
        AbstractPerfMonMetric writes = metric(metrics, "writes");
        AbstractPerfMonMetric queue = metric(metrics, "queue");
        AbstractPerfMonMetric service = metric(metrics, "service");

        assertEquals(0d, value(read), 0d);
        assertEquals(0d, value(write), 0d);
        assertEquals(0d, value(readKb), 0d);
        assertEquals(0d, value(reads), 0d);
        assertEquals(0d, value(writes), 0d);
        assertEquals(3d, value(queue), 0d);
        assertEquals(0d, value(service), 0d);

        fixture.advanceNanos(2000000000L); // two seconds
        DISK0[0] += 2000L;
        DISK1[0] += 6000L;
        DISK0[1] += 4000L;
        DISK1[1] += 8000L;
        DISK0[2] += 10L;
        DISK1[2] += 30L;
        DISK0[3] += 20L;
        DISK1[3] += 40L;
        DISK0[4] = 4L;
        DISK1[4] = 6L;
        DISK0[5] += 1000L;
        DISK1[5] += 2000L;

        assertEquals(4000d, value(read), 0.000001d);
        assertEquals(6000d, value(write), 0.000001d);
        assertEquals(3000d / 1024d, value(readKb), 0.0000001d);
        assertEquals(40d, value(reads), 0.000001d);
        assertEquals(60d, value(writes), 0.000001d);
        assertEquals(10d, value(queue), 0.000001d);
        assertEquals(0.03d, value(service), 0.0000001d);
    }

    public void testDiskSelectorSupportsOrdinalAndDeviceName() {
        Fixture fixture = new Fixture();
        OshiMetrics metrics = fixture.metrics();
        AbstractPerfMonMetric byOrdinal = metric(metrics, "readbytes:disk=1");
        AbstractPerfMonMetric byName = metric(metrics, "writebytes:disk=\\\\.\\PHYSICALDRIVE1");
        AbstractPerfMonMetric byDrive = metric(metrics, "readbytes:disk=D\\:");
        AbstractPerfMonMetric missing = metric(metrics, "readbytes:disk=999");
        assertEquals(0d, value(byOrdinal), 0d);
        assertEquals(0d, value(byName), 0d);
        assertEquals(0d, value(byDrive), 0d);
        assertTrue(Double.isNaN(value(missing)));

        fixture.advanceNanos(1000000000L);
        DISK1[0] += 600L;
        DISK1[1] += 800L;
        assertEquals(600d, value(byOrdinal), 0.000001d);
        assertEquals(800d, value(byName), 0.000001d);
        assertEquals(600d, value(byDrive), 0.000001d);
        assertTrue(Double.isNaN(value(missing)));
    }

    public void testFileSystemMetricsAndSelectors() {
        Fixture fixture = new Fixture();
        OshiMetrics metrics = fixture.metrics();
        assertEquals(3000000d / 1024d, metricValue(metrics, "total"), 0.000001d);
        assertEquals(1600000d / 1024d, metricValue(metrics, "free"), 0.000001d);
        assertEquals(1450000d / 1024d, metricValue(metrics, "available"), 0.000001d);
        assertEquals(1400000d / 1024d, metricValue(metrics, "used"), 0.000001d);
        assertEquals(3000d, metricValue(metrics, "files"), 0.000001d);
        assertEquals(1300d, metricValue(metrics, "freefiles"), 0.000001d);
        assertEquals(100d * 1400000d / 3000000d, metricValue(metrics, "useperc"), 0.000001d);

        assertEquals(2000000d / 1024d, metricValue(metrics, "total:fs=D\\:"), 0.000001d);
        assertEquals(600000d / 1024d, metricValue(metrics, "used:disk=0"), 0.000001d);
        assertEquals(800000d / 1024d, metricValue(metrics, "used:disk=1"), 0.000001d);
        assertEquals(800000d / 1024d / (1024d * 1024d),
                metricValue(metrics, "used:disk=1:unit=mb"), 0.0000001d);
        assertTrue(Double.isNaN(metricValue(metrics, "used:disk=999")));
        assertTrue(Double.isNaN(metricValue(metrics, "used:fs=Q\\:")));
    }

    private static AbstractPerfMonMetric metric(OshiMetrics metrics, String params) {
        return new DiskIOMetric(metrics, MetricParamsOshi.createFromString(params, metrics));
    }

    private static double metricValue(OshiMetrics metrics, String params) {
        return value(metric(metrics, params));
    }

    private static double value(AbstractPerfMonMetric metric) {
        return Double.parseDouble(MetricTestSupport.stringValue(metric));
    }

    private static final class Fixture {
        private final long[] clock = {1000000000L};
        private final List<HWDiskStore> disks = Arrays.asList(
                fakeDisk("\\\\.\\PHYSICALDRIVE0", "Disk Zero", DISK0,
                        Collections.singletonList(new HWPartition("p0", "Partition 0", "Basic", "u0", 1000000L, 0, 0, "C:\\"))),
                fakeDisk("\\\\.\\PHYSICALDRIVE1", "Disk One", DISK1,
                        Collections.singletonList(new HWPartition("p1", "Partition 1", "Basic", "u1", 2000000L, 0, 0, "D:\\"))));
        private final List<OSFileStore> stores = Arrays.asList(
                fakeStore("C:\\", "C:\\", FS_C),
                fakeStore("D:\\", "D:\\", FS_D));

        private OshiMetrics metrics() {
            final HardwareAbstractionLayer hardware = proxy(HardwareAbstractionLayer.class, new Handler() {
                @Override
                public Object handle(String method, Object[] args) {
                    if ("getDiskStores".equals(method)) {
                        return disks;
                    }
                    return null;
                }
            });
            final FileSystem fileSystem = proxy(FileSystem.class, new Handler() {
                @Override
                public Object handle(String method, Object[] args) {
                    if ("getFileStores".equals(method)) {
                        return stores;
                    }
                    return null;
                }
            });
            final OperatingSystem os = proxy(OperatingSystem.class, new Handler() {
                @Override
                public Object handle(String method, Object[] args) {
                    if ("getFileSystem".equals(method)) {
                        return fileSystem;
                    }
                    return null;
                }
            });
            return new OshiMetrics(hardware, os, new java.util.function.LongSupplier() {
                @Override
                public long getAsLong() {
                    return clock[0];
                }
            }, true);
        }

        private void advanceNanos(long nanos) {
            clock[0] += nanos;
        }
    }

    private interface Handler {
        Object handle(String method, Object[] args);
    }

    private static <T> T proxy(Class<T> type, final Handler handler) {
        return type.cast(Proxy.newProxyInstance(DiskIOMetricControlledTest.class.getClassLoader(),
                new Class[]{type}, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("toString".equals(name)) {
                            return "Fake" + type.getSimpleName();
                        }
                        if ("hashCode".equals(name)) {
                            return Integer.valueOf(System.identityHashCode(proxy));
                        }
                        if ("equals".equals(name)) {
                            return Boolean.valueOf(proxy == args[0]);
                        }
                        Object result = handler.handle(name, args);
                        if (result != null) {
                            return result;
                        }
                        return defaultValue(method.getReturnType());
                    }
                }));
    }

    private static HWDiskStore fakeDisk(final String name, final String model, final long[] counters,
                                        final List<HWPartition> partitions) {
        return proxy(HWDiskStore.class, new Handler() {
            @Override
            public Object handle(String method, Object[] args) {
                if ("getName".equals(method)) {
                    return name;
                }
                if ("getModel".equals(method)) {
                    return model;
                }
                if ("getPartitions".equals(method)) {
                    return partitions;
                }
                if ("updateAttributes".equals(method)) {
                    return Boolean.TRUE;
                }
                if ("getReadBytes".equals(method)) {
                    return Long.valueOf(counters[0]);
                }
                if ("getWriteBytes".equals(method)) {
                    return Long.valueOf(counters[1]);
                }
                if ("getReads".equals(method)) {
                    return Long.valueOf(counters[2]);
                }
                if ("getWrites".equals(method)) {
                    return Long.valueOf(counters[3]);
                }
                if ("getCurrentQueueLength".equals(method)) {
                    return Long.valueOf(counters[4]);
                }
                if ("getTransferTime".equals(method)) {
                    return Long.valueOf(counters[5]);
                }
                if ("getTimeStamp".equals(method)) {
                    return Long.valueOf(1L);
                }
                return null;
            }
        });
    }

    private static OSFileStore fakeStore(final String name, final String mount, final long[] values) {
        return proxy(OSFileStore.class, new Handler() {
            @Override
            public Object handle(String method, Object[] args) {
                if ("getName".equals(method)) {
                    return name;
                }
                if ("getMount".equals(method)) {
                    return mount;
                }
                if ("getVolume".equals(method)) {
                    return "Volume " + name;
                }
                if ("getType".equals(method)) {
                    return "NTFS";
                }
                if ("updateAttributes".equals(method)) {
                    return Boolean.TRUE;
                }
                if ("getTotalSpace".equals(method)) {
                    return Long.valueOf(values[0]);
                }
                if ("getFreeSpace".equals(method)) {
                    return Long.valueOf(values[1]);
                }
                if ("getUsableSpace".equals(method)) {
                    return Long.valueOf(values[2]);
                }
                if ("getTotalInodes".equals(method)) {
                    return Long.valueOf(values[3]);
                }
                if ("getFreeInodes".equals(method)) {
                    return Long.valueOf(values[4]);
                }
                if ("getLabel".equals(method) || "getLogicalVolume".equals(method)) {
                    return "";
                }
                return null;
            }
        });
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
