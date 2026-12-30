/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.hardware.GlobalMemory;

import java.util.Arrays;

/**
 * Physical memory metrics.
 */
class MemTotalMetric extends AbstractMemMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    public static final byte ACTUAL_FREE = 0;
    public static final byte ACTUAL_USED = 1;
    public static final byte FREE = 2;
    public static final byte FREE_PERCENT = 3;
    public static final byte RAM = 4;
    public static final byte TOTAL = 5;
    public static final byte USED = 6;
    public static final byte USED_PERCENT = 7;
    public static final String[] types = {"actualfree", "actualused", "free", "freeperc",
            "ram", "total", "used", "usedperc"};
    private final GlobalMemory memory;
    private int type = -1;
    private boolean invalid = false;
    private long dividingFactor = 1L;

    public MemTotalMetric(OshiMetrics metrics, MetricParamsOshi params) {
        super(metrics, params);
        memory = metrics == null ? null : metrics.getHardware().getMemory();
        if (params.type.length() == 0) {
            type = USED_PERCENT;
        } else {
            type = Arrays.asList(types).indexOf(params.type);
            if (type < 0) {
                log.warn("Invalid total mem type: " + params.type);
                invalid = true;
            }
        }
        dividingFactor = getUnitDividingFactorLong(params.getUnit());
    }

    @Override
    public void getValue(StringBuffer res) {
        if (invalid || memory == null) {
            res.append("NaN");
            return;
        }
        try {
            long total = memory.getTotal();
            long available = memory.getAvailable();
            if (total <= 0L) {
                res.append("NaN");
                return;
            }
            if (available < 0L) {
                available = 0L;
            } else if (available > total) {
                available = total;
            }
            long used = total - available;
            double val;
            long factor = 1L;
            switch (type) {
                case ACTUAL_FREE:
                case FREE:
                    // OSHI exposes one "available" figure, which is the closest equivalent
                    // to SIGAR's free/actualfree values on Windows.
                    val = available;
                    factor = dividingFactor;
                    break;
                case ACTUAL_USED:
                case USED:
                    val = used;
                    factor = dividingFactor;
                    break;
                case TOTAL:
                    val = total;
                    factor = dividingFactor;
                    break;
                case RAM:
                    // SIGAR's "ram" value is the installed RAM rounded down to whole MiB.
                    val = total / (1024L * 1024L);
                    break;
                case FREE_PERCENT:
                    val = 100d * available / total;
                    break;
                case USED_PERCENT:
                    val = 100d * used / total;
                    break;
                default:
                    res.append("NaN");
                    return;
            }
            res.append(Double.toString(val / factor));
        } catch (RuntimeException ex) {
            log.warn("Failed to get total memory metric: " + ex.getMessage());
            res.append("NaN");
        }
    }
}
