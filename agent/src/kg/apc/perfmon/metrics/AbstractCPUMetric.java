/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;

/**
 * @author undera
 */
abstract class AbstractCPUMetric extends AbstractPerfMonMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    protected final MetricParamsOshi params;

    public static AbstractCPUMetric getMetric(OshiMetrics metrics, MetricParamsOshi params) {
        if (params.PID >= 0) {
            return new CPUProcMetric(metrics, params);
        } else {
            return new CPUTotalMetric(metrics, params);
        }
    }

    protected AbstractCPUMetric(OshiMetrics metrics, MetricParamsOshi params) {
        super(metrics);
        this.params = params;
    }
}
