/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;

public class CPUProcMetricTest extends TestCase {

    public void testAllProcessCpuTypes() throws Exception {
        int pid = MetricTestSupport.METRICS.getOperatingSystem().getProcessId();
        for (String type : CPUProcMetric.types) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("cpu", "pid=" + pid + ":" + type);
            assertEquals(type + " first sample", 0d, MetricTestSupport.value(metric), 0d);
            Thread.sleep(80L);
            double value = MetricTestSupport.value(metric);
            assertTrue(type + " must be finite and non-negative: " + value,
                    MetricTestSupport.isNonNegativeFinite(value));
        }
    }

    public void testInvalidOrMissingProcessReturnsNaN() {
        assertTrue(Double.isNaN(MetricTestSupport.value("cpu", "pid=2147483647:percent")));
        assertTrue(Double.isNaN(MetricTestSupport.value("cpu", "name=no-such-process-xyz#0:percent")));
        assertTrue(Double.isNaN(MetricTestSupport.value("cpu", "pid=2147483647:not-a-type")));
    }
}
