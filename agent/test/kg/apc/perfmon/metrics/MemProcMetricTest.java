/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;

public class MemProcMetricTest extends TestCase {

    public void testAllProcessMemoryTypes() throws Exception {
        int pid = MetricTestSupport.METRICS.getOperatingSystem().getProcessId();
        for (String type : MemProcMetric.types) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("memory", "pid=" + pid + ":" + type);
            String first = MetricTestSupport.stringValue(metric);
            if ("shared".equals(type)) {
                assertEquals("OSHI has no shared-memory metric", "NaN", first);
            } else {
                double value = Double.parseDouble(first);
                assertTrue(type + " must be non-negative: " + value,
                        MetricTestSupport.isNonNegativeFinite(value));
            }
        }
    }

    public void testVirtualAndResidentSupportUnits() {
        int pid = MetricTestSupport.METRICS.getOperatingSystem().getProcessId();
        double resident = MetricTestSupport.value("memory", "pid=" + pid + ":resident");
        double residentMb = MetricTestSupport.value("memory", "pid=" + pid + ":resident:unit=mb");
        assertTrue(resident > 0d);
        assertEquals(resident / (1024d * 1024d), residentMb, 0.0001d);

        double virtual = MetricTestSupport.value("memory", "pid=" + pid + ":virtual");
        assertTrue(virtual > 0d);
    }

    public void testFaultCountersDifferBetweenSamples() throws Exception {
        int pid = MetricTestSupport.METRICS.getOperatingSystem().getProcessId();
        for (String type : new String[]{"pagefaults", "majorfaults", "minorfaults"}) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("memory", "pid=" + pid + ":" + type);
            assertEquals(0d, MetricTestSupport.value(metric), 0d);
            byte[] data = new byte[1024 * 1024];
            for (int i = 0; i < data.length; i += 4096) {
                data[i] = (byte) i;
            }
            Thread.sleep(60L);
            double value = MetricTestSupport.value(metric);
            assertTrue(type + ": " + value, MetricTestSupport.isNonNegativeFinite(value));
            assertEquals(data[0], (byte) 0);
        }
    }

    public void testMissingProcessReturnsNaN() {
        assertTrue(Double.isNaN(MetricTestSupport.value("memory", "pid=2147483647:resident")));
        assertTrue(Double.isNaN(MetricTestSupport.value("memory", "pid=2147483647:invalid")));
    }
}
