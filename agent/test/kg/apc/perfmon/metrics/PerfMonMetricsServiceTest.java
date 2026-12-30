/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;

public class PerfMonMetricsServiceTest extends TestCase {

    PerfMonMetricsService service = PerfMonMetricsService.getInstance();

    public final void testGetInstance() {
        PerfMonMetricsService instance = PerfMonMetricsService.getInstance();
        assertNotNull(instance);
        assertEquals(service, instance);
    }

    public final void testGetMetric() {
        String metricType = "cpu";
        OshiMetrics metrics = new OshiMetrics();
        MetricParamsOshi metricParams = MetricParamsOshi.createFromString("idle", metrics);

        AbstractPerfMonMetric metric = service.getMetric(metricType, metricParams, metrics, false);

        assertNotNull(metric);
        assertEquals(CPUTotalMetric.class, metric.getClass());
        System.out.println(metric.getClass());
    }

    public final void testFailedLookupDoesNotAccumulateCreatorHistory() {
        OshiMetrics metrics = new OshiMetrics();
        MetricParamsOshi params = MetricParamsOshi.createFromString("", metrics);
        for (int i = 0; i < 2; i++) {
            try {
                service.getMetric("not-a-metric-type", params, metrics, false);
                fail("unknown metric type must be rejected");
            } catch (RuntimeException expected) {
                String message = expected.getMessage();
                assertNotNull(message);
                assertEquals("creator should appear once in each failure", message.indexOf("PerfMonMetricsCreatorImpl"),
                        message.lastIndexOf("PerfMonMetricsCreatorImpl"));
            }
        }
    }
}
