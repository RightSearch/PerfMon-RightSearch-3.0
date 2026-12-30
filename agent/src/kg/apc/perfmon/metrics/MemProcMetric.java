/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.software.os.OSProcess;

import java.util.Arrays;

/**
 * Memory metrics of a single process.
 */
class MemProcMetric extends AbstractMemMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    public static final byte VIRTUAL = 0;
    public static final byte SHARED = 1;
    public static final byte PAGE_FAULTS = 2;
    public static final byte MAJOR_FAULTS = 3;
    public static final byte MINOR_FAULTS = 4;
    public static final byte RESIDENT = 5;
    public static final String[] types = {"virtual", "shared", "pagefaults",
            "majorfaults", "minorfaults", "resident"};
    private int type = -1;
    private boolean invalid = false;
    private boolean hasPrevious = false;
    private long previousFaults;
    private long dividingFactor = 1L;

    public MemProcMetric(OshiMetrics metrics, MetricParamsOshi params) {
        super(metrics, params);
        if (params.type.length() == 0) {
            type = RESIDENT;
        } else {
            type = Arrays.asList(types).indexOf(params.type);
            if (type < 0) {
                log.warn("Invalid proc mem type: " + params.type);
                invalid = true;
            }
        }
        dividingFactor = getUnitDividingFactorLong(params.getUnit());
    }

    @Override
    public void getValue(StringBuffer res) {
        if (invalid) {
            res.append("NaN");
            return;
        }
        if (type == SHARED) {
            // OSHI 6.6.5 does not expose a portable shared-memory figure for a process.
            res.append("NaN");
            return;
        }
        try {
            OSProcess process = params.getProcessSnapshot();
            if (process == null) {
                hasPrevious = false;
                res.append("NaN");
                return;
            }
            double val;
            long factor = 1L;
            switch (type) {
                case VIRTUAL:
                    val = process.getVirtualSize();
                    factor = dividingFactor;
                    break;
                case RESIDENT:
                    val = process.getResidentSetSize();
                    factor = dividingFactor;
                    break;
                case PAGE_FAULTS:
                    long cur = process.getMajorFaults() + process.getMinorFaults();
                    val = delta(cur);
                    previousFaults = cur;
                    hasPrevious = true;
                    break;
                case MAJOR_FAULTS:
                    cur = process.getMajorFaults();
                    val = delta(cur);
                    previousFaults = cur;
                    hasPrevious = true;
                    break;
                case MINOR_FAULTS:
                    cur = process.getMinorFaults();
                    val = delta(cur);
                    previousFaults = cur;
                    hasPrevious = true;
                    break;
                default:
                    res.append("NaN");
                    return;
            }
            res.append(Double.toString(val / factor));
        } catch (RuntimeException ex) {
            log.warn("Failed to get process memory metric: " + ex.getMessage());
            hasPrevious = false;
            res.append("NaN");
        }
    }

    private double delta(long current) {
        if (!hasPrevious) {
            return 0d;
        }
        long value = current - previousFaults;
        return value > 0L ? (double) value : 0d;
    }
}
