/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

public interface PerfMonMetricsCreator {

    public AbstractPerfMonMetric getMetricProvider(String metricType, MetricParamsOshi metricParams, OshiMetrics metrics, boolean isNoExec);

}
