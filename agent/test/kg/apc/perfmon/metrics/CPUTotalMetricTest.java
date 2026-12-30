/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;
import oshi.hardware.CentralProcessor;
import oshi.hardware.HardwareAbstractionLayer;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CPUTotalMetricTest extends TestCase {

    public void testAllCpuTypesReportPercent() throws Exception {
        for (String type : CPUTotalMetric.types) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("cpu", type);
            assertEquals(type + " first sample", 0d, MetricTestSupport.value(metric), 0d);
            Thread.sleep(60L);
            double value = MetricTestSupport.value(metric);
            assertTrue(type + " must be finite and non-negative: " + value,
                    MetricTestSupport.isNonNegativeFinite(value));
            assertTrue(type + " must be a percentage: " + value, value <= 100d);
        }
    }

    public void testDefaultTypeIsCombined() throws Exception {
        assertEquals(CPUTotalMetric.class, MetricTestSupport.metric("cpu", "").getClass());
        AbstractPerfMonMetric metric = MetricTestSupport.metric("cpu", "");
        assertEquals(0d, MetricTestSupport.value(metric), 0d);
        Thread.sleep(60L);
        double value = MetricTestSupport.value(metric);
        assertTrue(value >= 0d && value <= 100d);
    }

    public void testCoreSelectorWorksForEveryLogicalCore() throws Exception {
        int cores = MetricTestSupport.METRICS.getHardware().getProcessor().getLogicalProcessorCount();
        assertTrue(cores > 0);
        List<AbstractPerfMonMetric> metrics = new ArrayList<AbstractPerfMonMetric>();
        for (int core = 0; core < cores; core++) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("cpu", "core=" + core + ":combined");
            assertEquals(0d, MetricTestSupport.value(metric), 0d);
            metrics.add(metric);
        }
        Thread.sleep(80L);
        for (int core = 0; core < metrics.size(); core++) {
            double value = MetricTestSupport.value(metrics.get(core));
            assertTrue("core " + core + ": " + value, value >= 0d && value <= 100d);
        }
    }

    public void testCoreSelectorWorksForIdle() throws Exception {
        AbstractPerfMonMetric metric = MetricTestSupport.metric("cpu", "core=0:idle");
        assertEquals(0d, MetricTestSupport.value(metric), 0d);
        Thread.sleep(60L);
        double value = MetricTestSupport.value(metric);
        assertTrue(value >= 0d && value <= 100d);
    }

    public void testInvalidAndOutOfRangeCoreReturnNaN() {
        assertTrue(Double.isNaN(MetricTestSupport.value("cpu", "core=99999:idle")));
        assertTrue(Double.isNaN(MetricTestSupport.value("cpu", "core=-2:idle")));
        assertTrue(Double.isNaN(MetricTestSupport.value("cpu", "core=not-a-number:idle")));
    }

    public void testInvalidCpuTypeReturnsNaN() {
        assertTrue(Double.isNaN(MetricTestSupport.value("cpu", "does-not-exist")));
    }

    public void testSysAliasReportedAsPercentage() throws Exception {
        AbstractPerfMonMetric sys = MetricTestSupport.metric("cpu", "sys");
        AbstractPerfMonMetric system = MetricTestSupport.metric("cpu", "system");
        assertEquals(0d, MetricTestSupport.value(sys), 0d);
        assertEquals(0d, MetricTestSupport.value(system), 0d);
        Thread.sleep(60L);
        double value = MetricTestSupport.value(sys);
        assertTrue(value >= 0d && value <= 100d);
        assertTrue(MetricTestSupport.isNonNegativeFinite(MetricTestSupport.value(system)));
    }

    public void testControlledTickDeltasAndCoreSelection() {
        ControlledCpu cpu = new ControlledCpu();
        OshiMetrics metrics = cpu.metrics();
        Map<String, AbstractPerfMonMetric> metricsByName = new LinkedHashMap<String, AbstractPerfMonMetric>();
        for (String type : CPUTotalMetric.types) {
            AbstractPerfMonMetric metric = AbstractPerfMonMetric.createMetric("cpu", type, metrics, false);
            assertEquals(type + " first sample", 0d, MetricTestSupport.value(metric), 0d);
            metricsByName.put(type, metric);
        }
        AbstractPerfMonMetric core0Combined = AbstractPerfMonMetric.createMetric("cpu", "core=0:combined", metrics, false);
        AbstractPerfMonMetric core0Idle = AbstractPerfMonMetric.createMetric("cpu", "core=0:idle", metrics, false);
        AbstractPerfMonMetric core1Idle = AbstractPerfMonMetric.createMetric("cpu", "core=1:idle", metrics, false);
        AbstractPerfMonMetric outOfRangeCore = AbstractPerfMonMetric.createMetric("cpu", "core=2:idle", metrics, false);
        AbstractPerfMonMetric sysAlias = AbstractPerfMonMetric.createMetric("cpu", "sys", metrics, false);
        assertEquals(0d, MetricTestSupport.value(core0Combined), 0d);
        assertEquals(0d, MetricTestSupport.value(core0Idle), 0d);
        assertEquals(0d, MetricTestSupport.value(core1Idle), 0d);
        assertEquals(0d, MetricTestSupport.value(sysAlias), 0d);

        cpu.ticks = new long[]{200L, 0L, 100L, 1500L, 0L, 40L, 20L, 0L};
        cpu.coreTicks = new long[][]{
                {20L, 0L, 0L, 180L, 0L, 0L, 0L, 0L},
                {0L, 0L, 0L, 200L, 0L, 0L, 0L, 0L}
        };
        double totalDelta = 880d;
        double epsilon = 1e-9;
        assertEquals(100d * 180d / totalDelta, MetricTestSupport.value(metricsByName.get("combined")), epsilon);
        assertEquals(100d * 100d / totalDelta, MetricTestSupport.value(metricsByName.get("user")), epsilon);
        double systemValue = MetricTestSupport.value(metricsByName.get("system"));
        assertEquals(100d * 80d / totalDelta, systemValue, epsilon);
        assertEquals(systemValue, MetricTestSupport.value(sysAlias), epsilon);
        assertEquals(100d * 700d / totalDelta, MetricTestSupport.value(metricsByName.get("idle")), epsilon);
        assertEquals(100d * 20d / totalDelta, MetricTestSupport.value(metricsByName.get("irq")), epsilon);
        assertEquals(100d * 10d / totalDelta, MetricTestSupport.value(metricsByName.get("softirq")), epsilon);
        assertEquals(0d, MetricTestSupport.value(metricsByName.get("iowait")), epsilon);
        assertEquals(10d, MetricTestSupport.value(core0Combined), epsilon);
        assertEquals(90d, MetricTestSupport.value(core0Idle), epsilon);
        assertEquals(100d, MetricTestSupport.value(core1Idle), epsilon);
        assertTrue(Double.isNaN(MetricTestSupport.value(outOfRangeCore)));
    }

    private static final class ControlledCpu {
        private long[] ticks = {100L, 0L, 50L, 800L, 0L, 20L, 10L, 0L};
        private long[][] coreTicks = {
                {10L, 0L, 0L, 90L, 0L, 0L, 0L, 0L},
                {0L, 0L, 0L, 100L, 0L, 0L, 0L, 0L}
        };

        private OshiMetrics metrics() {
            final CentralProcessor processor = (CentralProcessor) Proxy.newProxyInstance(
                    CPUTotalMetricTest.class.getClassLoader(), new Class[]{CentralProcessor.class},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String name = method.getName();
                            if ("getLogicalProcessorCount".equals(name)) {
                                return Integer.valueOf(coreTicks.length);
                            }
                            if ("getSystemCpuLoadTicks".equals(name)) {
                                return ticks.clone();
                            }
                            if ("getSystemCpuLoadBetweenTicks".equals(name)) {
                                return Double.valueOf(load(ticks, (long[]) args[0]));
                            }
                            if ("getProcessorCpuLoadTicks".equals(name)) {
                                long[][] copy = new long[coreTicks.length][];
                                for (int i = 0; i < coreTicks.length; i++) {
                                    copy[i] = coreTicks[i].clone();
                                }
                                return copy;
                            }
                            if ("getProcessorCpuLoadBetweenTicks".equals(name)) {
                                long[][] previous = (long[][]) args[0];
                                double[] loads = new double[coreTicks.length];
                                for (int i = 0; i < coreTicks.length; i++) {
                                    loads[i] = load(coreTicks[i], previous[i]);
                                }
                                return loads;
                            }
                            if ("toString".equals(name)) {
                                return "ControlledCpu";
                            }
                            if ("hashCode".equals(name)) {
                                return System.identityHashCode(proxy);
                            }
                            if ("equals".equals(name)) {
                                return proxy == args[0];
                            }
                            return null;
                        }
                    });
            final HardwareAbstractionLayer hardware = (HardwareAbstractionLayer) Proxy.newProxyInstance(
                    CPUTotalMetricTest.class.getClassLoader(), new Class[]{HardwareAbstractionLayer.class},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if ("getProcessor".equals(method.getName())) {
                                return processor;
                            }
                            if ("toString".equals(method.getName())) {
                                return "ControlledHardware";
                            }
                            if ("hashCode".equals(method.getName())) {
                                return System.identityHashCode(proxy);
                            }
                            if ("equals".equals(method.getName())) {
                                return proxy == args[0];
                            }
                            return null;
                        }
                    });
            return new OshiMetrics(hardware, null, new java.util.function.LongSupplier() {
                @Override
                public long getAsLong() {
                    return 0L;
                }
            }, true);
        }

        private static double load(long[] current, long[] previous) {
            long total = 0L;
            long idle = 0L;
            for (int i = 0; i < current.length; i++) {
                long delta = current[i] - previous[i];
                total += delta;
                if (i == CentralProcessor.TickType.IDLE.getIndex()
                        || i == CentralProcessor.TickType.IOWAIT.getIndex()) {
                    idle += delta;
                }
            }
            return total > 0L ? (double) (total - idle) / total : 0d;
        }
    }
}
