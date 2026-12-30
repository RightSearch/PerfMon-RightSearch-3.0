/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;
import oshi.hardware.GlobalMemory;

public class MemTotalMetricTest extends TestCase {

    public void testByteMetricsAndPercentages() {
        GlobalMemory memory = MetricTestSupport.METRICS.getHardware().getMemory();
        long total = memory.getTotal();
        long available = memory.getAvailable();
        assertTrue(total > 0L);
        assertTrue(available >= 0L && available <= total);

        double reportedTotal = MetricTestSupport.value("memory", "total");
        double reportedUsed = MetricTestSupport.value("memory", "used");
        double reportedFree = MetricTestSupport.value("memory", "free");
        double reportedActualFree = MetricTestSupport.value("memory", "actualfree");
        assertEquals(total, reportedTotal, 1d);
        assertEquals(available, reportedFree, total * 0.01d);
        assertEquals(reportedFree, reportedActualFree, 1d);
        assertEquals(total, reportedUsed + reportedFree, total * 0.01d);

        double usedPercent = MetricTestSupport.value("memory", "usedperc");
        double freePercent = MetricTestSupport.value("memory", "freeperc");
        assertTrue(usedPercent >= 0d && usedPercent <= 100d);
        assertTrue(freePercent >= 0d && freePercent <= 100d);
        assertEquals(100d, usedPercent + freePercent, 1d);

        double defaultPercent = MetricTestSupport.value("memory", "");
        assertTrue(defaultPercent >= 0d && defaultPercent <= 100d);
        assertEquals(usedPercent, defaultPercent, 0.01d);
    }

    public void testAdditionalTypesAndUnits() {
        for (String type : MemTotalMetric.types) {
            double value = MetricTestSupport.value("memory", type);
            assertTrue(type + " must be finite and non-negative: " + value,
                    MetricTestSupport.isNonNegativeFinite(value));
        }
        double total = MetricTestSupport.value("memory", "total");
        double used = MetricTestSupport.value("memory", "used");
        double totalMb = MetricTestSupport.value("memory", "total:unit=mb");
        double usedMb = MetricTestSupport.value("memory", "used:unit=mb");
        assertEquals(total / (1024d * 1024d), totalMb, 0.001d);
        assertEquals(used / (1024d * 1024d), usedMb, 0.001d);
        double totalGb = MetricTestSupport.value("memory", "total:unit=gb");
        double usedGb = MetricTestSupport.value("memory", "used:unit=gb");
        if (kg.apc.perfmon.AgentEdition.extendedProtocol()) {
            assertEquals(total / (1024d * 1024d * 1024d), totalGb, 0.001d);
            assertEquals(used / (1024d * 1024d * 1024d), usedGb, 0.001d);
        } else {
            assertEquals("legacy 2.2.4 keeps the original unknown-unit fallback",
                    total, totalGb, 0.001d);
            assertEquals(used, usedGb, 0.001d);
        }

        double totalMbFromRam = MetricTestSupport.value("memory", "ram");
        assertEquals((double) (((long) total) / (1024L * 1024L)), totalMbFromRam, 0d);
    }

    public void testInvalidTypeReturnsNaN() {
        assertTrue(Double.isNaN(MetricTestSupport.value("memory", "does-not-exist")));
    }
}
