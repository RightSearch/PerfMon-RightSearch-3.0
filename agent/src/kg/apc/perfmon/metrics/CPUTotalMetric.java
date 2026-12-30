/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.hardware.CentralProcessor;

import java.util.Arrays;
import java.util.Locale;

/**
 * Total or per-logical-core CPU usage.
 */
class CPUTotalMetric extends AbstractCPUMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    public static final byte COMBINED = 0;
    public static final byte IDLE = 1;
    public static final byte IRQ = 2;
    public static final byte NICE = 3;
    public static final byte SOFTIRQ = 4;
    public static final byte STOLEN = 5;
    public static final byte SYSTEM = 6;
    public static final byte USER = 7;
    public static final byte IOWAIT = 8;
    public static final String[] types = {"combined", "idle", "irq", "nice", "softirq",
            "stolen", "system", "user", "iowait"};
    private final CentralProcessor processor;
    private int type = -1;
    private int coreID = -1;
    private boolean invalid = false;
    private boolean hasPrevious = false;
    private long[] previousTicks;
    private long[][] previousCoreTicks;

    protected CPUTotalMetric(OshiMetrics metrics, MetricParamsOshi params) {
        super(metrics, params);
        processor = metrics == null ? null : metrics.getHardware().getProcessor();
        if (processor == null) {
            invalid = true;
            return;
        }

        if (params.type.length() == 0) {
            type = COMBINED;
        } else {
            String requestedType = params.type.toLowerCase(Locale.ROOT);
            if ("sys".equals(requestedType)) {
                // The PerfMon metrics convention uses "sys"; the original agent's
                // canonical type name is "system". Accept both.
                requestedType = "system";
            }
            type = Arrays.asList(types).indexOf(requestedType);
            if (type < 0) {
                log.warn("Invalid total cpu type: " + params.type);
                invalid = true;
            }
        }

        if (params.coreID == -1) {
            coreID = -1;
        } else if (params.coreID < 0) {
            log.warn("Invalid CPU core selector: " + params.coreID);
            invalid = true;
        } else {
            int avail;
            try {
                avail = processor.getLogicalProcessorCount();
            } catch (RuntimeException ex) {
                log.warn("Cannot get CPU count: " + ex.getMessage());
                invalid = true;
                return;
            }
            if (params.coreID >= avail) {
                log.warn("Invalid core ID on this system: " + params.coreID + " (available: " + avail + ")");
                invalid = true;
            } else {
                coreID = params.coreID;
            }
        }
    }

    @Override
    public void getValue(StringBuffer res) {
        if (invalid || processor == null) {
            res.append("NaN");
            return;
        }
        try {
            double val = coreID < 0 ? getSystemValue() : getCoreValue();
            if (Double.isNaN(val) || Double.isInfinite(val)) {
                res.append("NaN");
            } else {
                if (val < 0d) {
                    val = 0d;
                } else if (val > 100d) {
                    val = 100d;
                }
                res.append(Double.toString(val));
            }
        } catch (RuntimeException ex) {
            log.warn("Failed to get total cpu metric: " + types[type] + ": " + ex.getMessage());
            hasPrevious = false;
            previousTicks = null;
            previousCoreTicks = null;
            res.append("NaN");
        }
    }

    private double getSystemValue() {
        if (type == COMBINED) {
            if (!hasPrevious || !compatible(previousTicks, processor.getSystemCpuLoadTicks())) {
                previousTicks = processor.getSystemCpuLoadTicks();
                previousCoreTicks = null;
                hasPrevious = true;
                return 0d;
            }
            double load = processor.getSystemCpuLoadBetweenTicks(previousTicks);
            // Keep a baseline taken after OSHI's own sample so adjacent windows do not overlap.
            previousTicks = processor.getSystemCpuLoadTicks();
            if (!isValidFraction(load)) {
                hasPrevious = true;
                return 0d;
            }
            return 100d * load;
        }

        long[] current = processor.getSystemCpuLoadTicks();
        if (!hasPrevious || !compatible(previousTicks, current)) {
            previousTicks = current;
            previousCoreTicks = null;
            hasPrevious = true;
            return 0d;
        }
        double value = calculateFraction(previousTicks, current, type);
        previousTicks = current;
        return value < 0d ? 0d : 100d * value;
    }

    private double getCoreValue() {
        long[][] current = processor.getProcessorCpuLoadTicks();
        if (type == COMBINED) {
            if (!hasPrevious || !compatible(previousCoreTicks, current)) {
                previousCoreTicks = current;
                previousTicks = null;
                hasPrevious = true;
                return 0d;
            }
            double[] loads = processor.getProcessorCpuLoadBetweenTicks(previousCoreTicks);
            previousCoreTicks = processor.getProcessorCpuLoadTicks();
            if (coreID >= loads.length || !isValidFraction(loads[coreID])) {
                return 0d;
            }
            return 100d * loads[coreID];
        }

        if (!hasPrevious || !compatible(previousCoreTicks, current)) {
            previousCoreTicks = current;
            previousTicks = null;
            hasPrevious = true;
            return 0d;
        }
        double value = calculateFraction(previousCoreTicks[coreID], current[coreID], type);
        previousCoreTicks = current;
        return value < 0d ? 0d : 100d * value;
    }

    private double calculateFraction(long[] previous, long[] current, int metricType) {
        long total = 0L;
        long[] delta = new long[current.length];
        for (int i = 0; i < current.length; i++) {
            delta[i] = current[i] - previous[i];
            if (delta[i] < 0L) {
                // Counters were reset or the tick layout changed. Skip this sample.
                return 0d;
            }
            total += delta[i];
        }
        if (total <= 0L) {
            return 0d;
        }

        long selected;
        switch (metricType) {
            case IDLE:
                selected = delta[CentralProcessor.TickType.IDLE.getIndex()];
                break;
            case IRQ:
                selected = delta[CentralProcessor.TickType.IRQ.getIndex()];
                break;
            case NICE:
                selected = delta[CentralProcessor.TickType.NICE.getIndex()];
                break;
            case SOFTIRQ:
                selected = delta[CentralProcessor.TickType.SOFTIRQ.getIndex()];
                break;
            case STOLEN:
                selected = delta[CentralProcessor.TickType.STEAL.getIndex()];
                break;
            case SYSTEM:
                selected = delta[CentralProcessor.TickType.SYSTEM.getIndex()];
                if (metrics.isWindows()) {
                    // SIGAR Windows reports interrupt/DPC time as part of "sys".
                    selected += delta[CentralProcessor.TickType.IRQ.getIndex()]
                            + delta[CentralProcessor.TickType.SOFTIRQ.getIndex()];
                }
                break;
            case USER:
                selected = delta[CentralProcessor.TickType.USER.getIndex()];
                break;
            case IOWAIT:
                selected = delta[CentralProcessor.TickType.IOWAIT.getIndex()];
                break;
            default:
                return 0d;
        }
        return (double) selected / (double) total;
    }

    private static boolean isValidFraction(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value) && value >= 0d && value <= 1d;
    }

    private static boolean compatible(long[] previous, long[] current) {
        return previous != null && current != null && previous.length == current.length
                && current.length >= CentralProcessor.TickType.values().length;
    }

    private static boolean compatible(long[][] previous, long[][] current) {
        if (previous == null || current == null || previous.length != current.length || current.length == 0) {
            return false;
        }
        for (int i = 0; i < previous.length; i++) {
            if (!compatible(previous[i], current[i])) {
                return false;
            }
        }
        return true;
    }
}
