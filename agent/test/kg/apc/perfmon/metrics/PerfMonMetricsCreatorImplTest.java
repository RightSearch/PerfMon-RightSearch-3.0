/* SPDX-License-Identifier: Apache-2.0 */
/**
 *
 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;

/**
 * @author hifi
 */
public class PerfMonMetricsCreatorImplTest extends TestCase {

    /**
     * Test method for {@link kg.apc.perfmon.metrics.PerfMonMetricsCreatorImpl#getMetricProvider(String, MetricParamsOshi, OshiMetrics, boolean)}.
     */
    public final void testGetMetricProvider() {
        PerfMonMetricsCreatorImpl getter = new PerfMonMetricsCreatorImpl();
        System.out.println("createMetric");
        String metricType = "cpu";
        String metricParams = "idle";
        OshiMetrics metrics = new OshiMetrics();
        MetricParamsOshi metricParamsOshi = MetricParamsOshi.createFromString(metricParams, metrics);
        Class expResult = CPUTotalMetric.class;
        AbstractPerfMonMetric result = getter.getMetricProvider(metricType, metricParamsOshi, metrics, false);
        assertEquals(expResult, result.getClass());
    }

    /**
     * Test method for {@link kg.apc.perfmon.metrics.PerfMonMetricsCreatorImpl#getMetricProvider(String, MetricParamsOshi, OshiMetrics, boolean)}.
     */
    public final void testGetMetricProviderError() {
        Throwable catched = null;
        PerfMonMetricsCreatorImpl getter = new PerfMonMetricsCreatorImpl();
        System.out.println("createMetric");
        String metricType = "not exist";
        String metricParams = "idle";
        OshiMetrics metrics = new OshiMetrics();
        MetricParamsOshi metricParamsOshi = MetricParamsOshi.createFromString(metricParams, metrics);
        try {
            AbstractPerfMonMetric result = getter.getMetricProvider(metricType, metricParamsOshi, metrics, false);
        } catch (Throwable e) {
            catched = e;
        }
        assertNotNull(catched);
        assertEquals(RuntimeException.class, catched.getClass());
    }

    public final void testNoExec() {
        PerfMonMetricsCreatorImpl getter = new PerfMonMetricsCreatorImpl();
        System.out.println("no-exec");
        String metricType = "exec";
        String metricParams = "";
        OshiMetrics metrics = new OshiMetrics();
        MetricParamsOshi metricParamsOshi = MetricParamsOshi.createFromString(metricParams, metrics);
        AbstractPerfMonMetric result = getter.getMetricProvider(metricType, metricParamsOshi, metrics, true);
        assertNotNull(result);
        assertEquals(InvalidPerfMonMetric.class, result.getClass());
    }


}
