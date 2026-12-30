/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

/**
 * Shared real-OSHI fixture for the metric integration tests.
 */
final class MetricTestSupport {

    static final OshiMetrics METRICS = new OshiMetrics();

    private MetricTestSupport() {
    }

    static AbstractPerfMonMetric metric(String metricType, String params) {
        return AbstractPerfMonMetric.createMetric(metricType, params, METRICS, false);
    }

    static String stringValue(AbstractPerfMonMetric metric) {
        StringBuffer buffer = new StringBuffer();
        try {
            metric.getValue(buffer);
        } catch (Exception ex) {
            throw new AssertionError("Metric " + metric.getClass().getSimpleName() + " threw " + ex, ex);
        }
        return buffer.toString();
    }

    static double value(AbstractPerfMonMetric metric) {
        return Double.parseDouble(stringValue(metric));
    }

    static double value(String metricType, String params) {
        return value(metric(metricType, params));
    }

    static boolean isNonNegativeFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value) && value >= 0d;
    }
}
