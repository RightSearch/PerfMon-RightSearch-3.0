/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;

public class SwapMetricTest extends TestCase {

    public void testAllSwapTypesAreNumeric() {
        for (String type : SwapMetric.types) {
            double value = MetricTestSupport.value("swap", type);
            assertTrue(type + ": " + value, MetricTestSupport.isNonNegativeFinite(value));
        }
        double total = MetricTestSupport.value("swap", "total");
        double used = MetricTestSupport.value("swap", "used");
        double free = MetricTestSupport.value("swap", "free");
        assertTrue(used <= total + 1d);
        assertEquals(total, used + free, 1d);
        double totalMb = MetricTestSupport.value("swap", "total:unit=mb");
        assertEquals(total / (1024d * 1024d), totalMb, 0.0001d);
        double defaultUsed = MetricTestSupport.value("swap", "");
        assertEquals(defaultUsed, used, Math.max(1d, total * 0.01d));
    }

    public void testPageCountersStartAtZero() throws Exception {
        for (String type : new String[]{"pagein", "pageout"}) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("swap", type);
            assertEquals(0d, MetricTestSupport.value(metric), 0d);
            Thread.sleep(30L);
            assertTrue(type, MetricTestSupport.isNonNegativeFinite(MetricTestSupport.value(metric)));
        }
    }

    public void testInvalidTypeReturnsNaN() {
        assertTrue(Double.isNaN(MetricTestSupport.value("swap", "not-a-swap-type")));
    }
}
