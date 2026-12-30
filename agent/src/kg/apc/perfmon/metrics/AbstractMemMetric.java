/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;

/**
 * @author undera
 */
abstract class AbstractMemMetric extends AbstractPerfMonMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    protected final MetricParamsOshi params;

    public static AbstractMemMetric getMetric(OshiMetrics metrics, MetricParamsOshi params) {
        if (params.PID >= 0) {
            return new MemProcMetric(metrics, params);
        } else {
            return new MemTotalMetric(metrics, params);
        }
    }

    public AbstractMemMetric(OshiMetrics metrics, MetricParamsOshi params) {
        super(metrics);
        this.params = params;
    }
}
