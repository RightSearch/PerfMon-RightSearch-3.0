/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;

import java.util.*;

public class PerfMonMetricsService {

    private static final Logger log = LoggingManager.getLoggerForClass();
    private static PerfMonMetricsService service;
    private ServiceLoader loader;

    private PerfMonMetricsService() {
        loader = ServiceLoader.load(PerfMonMetricsCreator.class);
    }

    public static synchronized PerfMonMetricsService getInstance() {
        if (service == null) {
            service = new PerfMonMetricsService();
        }
        return service;
    }

    public AbstractPerfMonMetric getMetric(String metricType, MetricParamsOshi metricParams, OshiMetrics metrics, boolean isNoExec) throws IllegalArgumentException, RuntimeException {
        AbstractPerfMonMetric metric = null;
        List metricExceptions = new ArrayList();
        List triedClasses = new ArrayList();

        Iterator mCreators = loader.iterator();
        while (metric == null && mCreators.hasNext()) {
            PerfMonMetricsCreator mCreator = (PerfMonMetricsCreator) mCreators.next();
            try {
                metric = mCreator.getMetricProvider(metricType, metricParams, metrics, isNoExec);
            } catch (Exception e) {
                log.debug("Error when getting metrics from: " + mCreator.getClass());
                log.debug(e.getMessage());
                triedClasses.add(mCreator.getClass());
                metricExceptions.add(e);
                metric = null;
            }
        }

        if (metric == null) {
            metric = new InvalidPerfMonMetric();
            log.error("Couldn't get metrics from: " + Arrays.toString(triedClasses.toArray()));
            for (int i = 0; i < metricExceptions.size(); i++) {
                log.error(((Exception) metricExceptions.get(i)).getMessage());
            }
            Throwable cause = metricExceptions.isEmpty() ? null : (Throwable) metricExceptions.get(metricExceptions.size() - 1);
            if (cause != null) {
                throw new RuntimeException("Couldn't get metrics from: " + Arrays.toString(triedClasses.toArray())
                        + ": " + cause.getMessage(), cause);
            }
            throw new RuntimeException("Couldn't get metrics from: " + Arrays.toString(triedClasses.toArray()));
        }

        return metric;
    }

}
