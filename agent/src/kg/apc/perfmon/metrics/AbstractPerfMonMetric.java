/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import kg.apc.perfmon.PerfMonMetricGetter;
import kg.apc.perfmon.AgentEdition;
import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;

import java.util.Hashtable;
import java.util.Locale;

/**
 * @author undera
 */
public abstract class AbstractPerfMonMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    protected static final String PARAMS_DELIMITER = PerfMonMetricGetter.DVOETOCHIE;
    protected final OshiMetrics metrics;
    private final static Hashtable unitDividingFactors = new Hashtable();

    public AbstractPerfMonMetric(OshiMetrics metrics) {
        this.metrics = metrics;
        unitDividingFactors.put("b", Long.valueOf(1L));
        unitDividingFactors.put("kb", Long.valueOf(1024L));
        unitDividingFactors.put("mb", Long.valueOf(1024L * 1024L));
        unitDividingFactors.put("gb", Long.valueOf(1024L * 1024L * 1024L));
    }

    protected int getUnitDividingFactor(String unit) {
        long factor = getUnitDividingFactorLong(unit);
        return factor > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) factor;
    }

    protected long getUnitDividingFactorLong(String unit) {
        if (unit == null) {
            return 1L;
        }
        Object factor = unitDividingFactors.get(unit.toLowerCase(Locale.ROOT));
        if ("gb".equalsIgnoreCase(unit) && !AgentEdition.extendedProtocol()) {
            // The legacy 2.2.4 edition keeps the original b/kb/mb protocol.
            return 1L;
        }
        return factor == null ? 1L : ((Long) factor).longValue();
    }

    abstract public void getValue(StringBuffer res) throws Exception;

    public static AbstractPerfMonMetric createMetric(String metricType, String metricParamsStr, OshiMetrics metrics, boolean isNoExec) {
        log.debug("Creating metric: " + metricType + " with params: " + metricParamsStr);
        AbstractPerfMonMetric metric;
        if (metricType.indexOf(' ') > 0) {
            metricType = metricType.substring(0, metricType.indexOf(' '));
        }

        MetricParamsOshi metricParams = MetricParamsOshi.createFromString(metricParamsStr, metrics);
        PerfMonMetricsService service = PerfMonMetricsService.getInstance();

        try {
            metric = service.getMetric(metricType, metricParams, metrics, isNoExec);
        } catch (IllegalArgumentException ex) {
            log.debug(ex.toString());
            log.debug("Invalid parameters specified for metric " + metricType + ": " + metricParams);
            metric = new InvalidPerfMonMetric();
            throw new IllegalArgumentException("Invalid parameters specified for metric " + metricType + ": " + metricParams, ex);
        } catch (RuntimeException ex) {
            log.debug("Invalid metric specified: " + metricType, ex);
            metric = new InvalidPerfMonMetric();
            throw new RuntimeException("Invalid metric specified: " + metricType, ex);
        }

        log.debug("Have metric object: " + metric.toString());
        return metric;
    }
}
