package kg.apc.perfmon.metrics;

public interface PerfMonMetricsCreator {

    public AbstractPerfMonMetric getMetricProvider(String metricType, MetricParamsOshi metricParams, OshiMetrics metrics, boolean isNoExec);

}
