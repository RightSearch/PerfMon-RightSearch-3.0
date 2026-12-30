/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.hardware.VirtualMemory;

import java.util.Arrays;

/**
 * Swap/page-file metrics.
 */
class SwapMetric extends AbstractPerfMonMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    public static final byte PAGE_IN = 0;
    public static final byte PAGE_OUT = 1;
    public static final byte FREE = 2;
    public static final byte TOTAL = 3;
    public static final byte USED = 4;
    public static final String[] types = {"pagein", "pageout", "free", "total", "used"};
    private final VirtualMemory virtualMemory;
    private int type = -1;
    private boolean invalid = false;
    private boolean hasPrevious = false;
    private long previousPages;
    private long dividingFactor = 1L;

    public SwapMetric(OshiMetrics metrics, MetricParamsOshi params) {
        super(metrics);
        virtualMemory = metrics == null ? null : metrics.getHardware().getMemory().getVirtualMemory();
        if (params.type.length() == 0) {
            type = USED;
        } else {
            type = Arrays.asList(types).indexOf(params.type);
            if (type < 0) {
                log.warn("Unknown swap type: " + params.type);
                invalid = true;
            }
        }
        dividingFactor = getUnitDividingFactorLong(params.getUnit());
    }

    @Override
    public void getValue(StringBuffer res) {
        if (invalid || virtualMemory == null) {
            res.append("NaN");
            return;
        }
        try {
            double val;
            long factor = 1L;
            switch (type) {
                case PAGE_IN:
                case PAGE_OUT:
                    long current = type == PAGE_IN
                            ? virtualMemory.getSwapPagesIn() : virtualMemory.getSwapPagesOut();
                    if (current < 0L) {
                        res.append("NaN");
                        return;
                    }
                    val = hasPrevious ? current - previousPages : 0d;
                    if (val < 0d) {
                        val = 0d;
                    }
                    previousPages = current;
                    hasPrevious = true;
                    break;
                case FREE:
                case TOTAL:
                case USED:
                    long total = virtualMemory.getSwapTotal();
                    long used = virtualMemory.getSwapUsed();
                    if (total < 0L || used < 0L) {
                        res.append("NaN");
                        return;
                    }
                    if (used > total) {
                        used = total;
                    }
                    val = type == TOTAL ? total : (type == USED ? used : total - used);
                    factor = dividingFactor;
                    break;
                default:
                    res.append("NaN");
                    return;
            }
            res.append(Double.toString(val / factor));
        } catch (RuntimeException ex) {
            log.warn("Failed to get swap metric: " + ex.getMessage());
            hasPrevious = false;
            res.append("NaN");
        }
    }
}
