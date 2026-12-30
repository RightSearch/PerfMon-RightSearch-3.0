/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.software.os.OSProcess;

import java.util.Arrays;

/**
 * CPU usage of a single process.
 */
class CPUProcMetric extends AbstractCPUMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    public static final byte PERCENT = 0;
    public static final byte TOTAL = 1;
    public static final byte SYSTEM = 2;
    public static final byte USER = 3;
    public static final String[] types = {"percent", "total", "system", "user"};
    private int type = -1;
    private boolean invalid = false;
    private OSProcess previousProcess;

    protected CPUProcMetric(OshiMetrics metrics, MetricParamsOshi params) {
        super(metrics, params);
        if (params.type.length() == 0) {
            type = PERCENT;
        } else {
            type = Arrays.asList(types).indexOf(params.type);
            if (type < 0) {
                log.warn("Invalid process cpu type: " + params.type);
                invalid = true;
            }
        }
    }

    @Override
    public void getValue(StringBuffer res) {
        if (invalid) {
            res.append("NaN");
            return;
        }
        OSProcess current;
        try {
            current = params.getProcessSnapshot();
            if (current == null) {
                previousProcess = null;
                res.append("NaN");
                return;
            }
            boolean sameProcess = previousProcess != null
                    && previousProcess.getProcessID() == current.getProcessID()
                    && previousProcess.getStartTime() == current.getStartTime();
            double val = 0d;
            if (sameProcess) {
                switch (type) {
                    case PERCENT:
                        val = 100d * current.getProcessCpuLoadBetweenTicks(previousProcess);
                        break;
                    case TOTAL:
                        val = current.getUserTime() + current.getKernelTime()
                                - previousProcess.getUserTime() - previousProcess.getKernelTime();
                        break;
                    case SYSTEM:
                        val = current.getKernelTime() - previousProcess.getKernelTime();
                        break;
                    case USER:
                        val = current.getUserTime() - previousProcess.getUserTime();
                        break;
                    default:
                        break;
                }
            }
            previousProcess = current;
            if (Double.isNaN(val) || Double.isInfinite(val) || val < 0d) {
                val = 0d;
            }
            res.append(Double.toString(val));
        } catch (RuntimeException ex) {
            log.warn("Failed to get process cpu metric: " + ex.getMessage());
            previousProcess = null;
            res.append("NaN");
        }
    }
}
