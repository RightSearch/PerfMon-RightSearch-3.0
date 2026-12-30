/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.hardware.HWDiskStore;
import oshi.hardware.HWPartition;
import oshi.software.os.OSFileStore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Disk throughput and file-system usage metrics.
 *
 * <p>OSHI separates cumulative device I/O counters ({@link HWDiskStore}) from
 * capacity/inode information ({@link OSFileStore}). The legacy {@code fs=} selector
 * continues to address file systems, while {@code disk=} addresses a disk by ordinal,
 * device name, model or one of its partition mount points.</p>
 */
class DiskIOMetric extends AbstractPerfMonMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    public static final byte AVAILABLE = 0;
    public static final byte DISK_QUEUE = 1;
    public static final byte READ_BYTES = 2;
    public static final byte READS = 3;
    public static final byte SERVICE_TIME = 4;
    public static final byte WRITE_BYTES = 5;
    public static final byte WRITES = 6;
    public static final byte FILES = 7;
    public static final byte FREE = 8;
    public static final byte FREE_FILES = 9;
    public static final byte TOTAL = 10;
    public static final byte USE_PERCENT = 11;
    public static final byte USED = 12;
    public static final String[] types = {"available", "queue", "readbytes",
            "reads", "service", "writebytes", "writes", "files", "free", "freefiles",
            "total", "useperc", "used"};
    private final int type;
    private final boolean invalid;
    private final String fsSelector;
    private final String diskSelector;
    private final long dividingFactor;
    private final Map<String, DiskCounters> previousIo = new HashMap<String, DiskCounters>();
    private boolean hasRateClock = false;
    private long previousNanos;

    public DiskIOMetric(OshiMetrics metrics, MetricParamsOshi params) {
        super(metrics);
        if (params.type.length() == 0) {
            type = DISK_QUEUE;
        } else {
            type = Arrays.asList(types).indexOf(params.type.toLowerCase(Locale.ROOT));
        }
        invalid = type < 0;
        if (invalid) {
            log.warn("Invalid disk io type: " + params.type);
        }
        fsSelector = params.fs == null ? "" : params.fs;
        diskSelector = params.disk == null ? "" : params.disk;
        dividingFactor = getUnitDividingFactorLong(params.getUnit());
    }

    private boolean isFileSystemMetric() {
        return type == AVAILABLE || type == FILES || type == FREE || type == FREE_FILES
                || type == TOTAL || type == USE_PERCENT || type == USED;
    }

    public static void logAvailableFilesystems(OshiMetrics metrics) {
        log.info("*** Logging available filesystems ***");
        if (metrics == null) {
            return;
        }
        try {
            for (OSFileStore store : metrics.getFileStores()) {
                log.info("Filesystem: fs=" + store.getMount() + " name=" + store.getName()
                        + " type=" + store.getType() + " total=" + store.getTotalSpace());
            }
            List<HWDiskStore> disks = metrics.getDiskStores();
            for (int i = 0; i < disks.size(); i++) {
                HWDiskStore disk = disks.get(i);
                log.info("Disk: disk=" + i + " name=" + disk.getName() + " model=" + disk.getModel());
                for (HWPartition partition : disk.getPartitions()) {
                    log.info("Disk partition: name=" + partition.getName()
                            + " mount=" + partition.getMountPoint()
                            + " id=" + partition.getIdentification());
                }
            }
        } catch (RuntimeException ex) {
            log.warn("Can't get filesystems map", ex);
        }
    }

    @Override
    public void getValue(StringBuffer res) {
        if (invalid || metrics == null) {
            res.append("NaN");
            return;
        }
        try {
            if (isFileSystemMetric()) {
                appendFileSystemValue(res);
            } else {
                appendIoValue(res);
            }
        } catch (RuntimeException ex) {
            log.warn("Failed to get disk metric " + (type >= 0 ? types[type] : "?"), ex);
            previousIo.clear();
            hasRateClock = false;
            res.append("NaN");
        }
    }

    private void appendFileSystemValue(StringBuffer res) {
        List<HWDiskStore> allDisks = safeList(metrics.getDiskStores());
        List<OSFileStore> allStores = safeList(metrics.getFileStores());
        List<OSFileStore> selected = new ArrayList<OSFileStore>();

        List<HWDiskStore> selectedDisks = selectDisks(allDisks);
        List<String> allowedMounts = new ArrayList<String>();
        if (!diskSelector.isEmpty() && !selectedDisks.isEmpty()) {
            for (HWDiskStore disk : selectedDisks) {
                for (HWPartition partition : safeList(disk.getPartitions())) {
                    String mount = normalizePath(partition.getMountPoint());
                    if (!mount.isEmpty()) {
                        allowedMounts.add(mount);
                    }
                }
            }
        }
        for (OSFileStore store : allStores) {
            if (!fsSelector.isEmpty() && !matchesFileStore(store, fsSelector)) {
                continue;
            }
            if (!diskSelector.isEmpty() && !selectedDisks.isEmpty()) {
                String mount = normalizePath(store.getMount());
                if (!allowedMounts.contains(mount) && !matchesFileStore(store, diskSelector)) {
                    continue;
                }
            } else if (!diskSelector.isEmpty() && selectedDisks.isEmpty()) {
                // A disk-style selector may also be a file-system name, volume or mount.
                if (!matchesFileStore(store, diskSelector)) {
                    continue;
                }
            }
            selected.add(store);
        }

        if (selected.isEmpty()) {
            res.append("NaN");
            return;
        }

        double val = 0d;
        double usedBytes = 0d;
        double totalBytes = 0d;
        boolean any = false;
        for (OSFileStore store : selected) {
            if (!store.updateAttributes()) {
                continue;
            }
            any = true;
            long total = Math.max(0L, store.getTotalSpace());
            long free = Math.max(0L, store.getFreeSpace());
            if (free > total) {
                free = total;
            }
            long usable = Math.max(0L, store.getUsableSpace());
            if (usable > total) {
                usable = total;
            }
            long used = total - free;
            switch (type) {
                case AVAILABLE:
                    val += usable / 1024d;
                    break;
                case FREE:
                    val += free / 1024d;
                    break;
                case TOTAL:
                    val += total / 1024d;
                    break;
                case USED:
                    val += used / 1024d;
                    break;
                case USE_PERCENT:
                    usedBytes += used;
                    totalBytes += total;
                    break;
                case FILES:
                    val += Math.max(0L, store.getTotalInodes());
                    break;
                case FREE_FILES:
                    val += Math.max(0L, store.getFreeInodes());
                    break;
                default:
                    res.append("NaN");
                    return;
            }
        }
        if (!any) {
            res.append("NaN");
            return;
        }

        if (type == USE_PERCENT) {
            if (totalBytes <= 0d) {
                res.append("NaN");
                return;
            }
            val = 100d * usedBytes / totalBytes;
        } else if (type == AVAILABLE || type == FREE || type == TOTAL || type == USED
                || type == FILES || type == FREE_FILES) {
            val = val / dividingFactor;
        }
        res.append(Double.toString(val));
    }

    private void appendIoValue(StringBuffer res) {
        List<HWDiskStore> disks = selectDisks(safeList(metrics.getDiskStores()));
        if (disks.isEmpty()) {
            res.append("NaN");
            return;
        }

        double queueSum = 0d;
        double readBytesDelta = 0d;
        double writeBytesDelta = 0d;
        double readsDelta = 0d;
        double writesDelta = 0d;
        double transferTimeDelta = 0d;
        boolean any = false;
        for (HWDiskStore disk : disks) {
            try {
                if (!disk.updateAttributes()) {
                    continue;
                }
                any = true;
                DiskCounters current = new DiskCounters(disk);
                DiskCounters previous = previousIo.get(diskKey(disk));
                previousIo.put(diskKey(disk), current);
                if (type == DISK_QUEUE) {
                    queueSum += Math.max(0L, current.queue);
                    continue;
                }
                if (previous == null) {
                    continue;
                }
                readBytesDelta += nonNegativeDelta(current.readBytes, previous.readBytes);
                writeBytesDelta += nonNegativeDelta(current.writeBytes, previous.writeBytes);
                readsDelta += nonNegativeDelta(current.reads, previous.reads);
                writesDelta += nonNegativeDelta(current.writes, previous.writes);
                transferTimeDelta += nonNegativeDelta(current.transferTime, previous.transferTime);
            } catch (RuntimeException ex) {
                log.debug("Failed to read disk stats: " + disk.getName(), ex);
            }
        }
        if (!any) {
            res.append("NaN");
            return;
        }

        double val;
        switch (type) {
            case DISK_QUEUE:
                val = queueSum;
                break;
            case READ_BYTES:
            case WRITE_BYTES:
                val = perSecond(type == READ_BYTES ? readBytesDelta : writeBytesDelta);
                val = val / dividingFactor;
                break;
            case READS:
                val = readsDelta / dividingFactor;
                break;
            case WRITES:
                val = writesDelta / dividingFactor;
                break;
            case SERVICE_TIME:
                double operations = readsDelta + writesDelta;
                val = operations > 0d ? (transferTimeDelta / 1000d) / operations : 0d;
                break;
            default:
                res.append("NaN");
                return;
        }
        res.append(Double.toString(val));
    }

    private double perSecond(double byteDelta) {
        long now = metrics.nanoTime();
        if (!hasRateClock) {
            previousNanos = now;
            hasRateClock = true;
            return 0d;
        }
        long elapsed = now - previousNanos;
        previousNanos = now;
        if (elapsed <= 0L) {
            return 0d;
        }
        return byteDelta * 1000000000d / elapsed;
    }

    private List<HWDiskStore> selectDisks(List<HWDiskStore> allDisks) {
        List<HWDiskStore> selected = new ArrayList<HWDiskStore>();
        for (int i = 0; i < allDisks.size(); i++) {
            HWDiskStore disk = allDisks.get(i);
            if (disk == null) {
                continue;
            }
            if (!fsSelector.isEmpty() && !diskMatchesFileSystem(disk, fsSelector)) {
                continue;
            }
            if (!diskSelector.isEmpty() && !matchesDisk(disk, i, diskSelector, allDisks.size())) {
                continue;
            }
            selected.add(disk);
        }
        return selected;
    }

    private boolean diskMatchesFileSystem(HWDiskStore disk, String selector) {
        String wanted = normalizePath(selector);
        for (HWPartition partition : safeList(disk.getPartitions())) {
            if (wanted.equalsIgnoreCase(normalizePath(partition.getMountPoint()))) {
                return true;
            }
        }
        return matchesDiskName(disk, selector);
    }

    private boolean matchesFileStore(OSFileStore store, String selector) {
        String normalized = normalizePath(selector);
        if (normalized.equalsIgnoreCase(normalizePath(store.getMount()))) {
            return true;
        }
        return equalsIgnoreCase(selector, store.getName()) || equalsIgnoreCase(selector, store.getVolume())
                || equalsIgnoreCase(selector, store.getLabel()) || equalsIgnoreCase(selector, store.getLogicalVolume());
    }

    private boolean matchesDisk(HWDiskStore disk, int ordinal, String selector, int diskCount) {
        Integer index = null;
        try {
            index = Integer.valueOf(selector);
        } catch (NumberFormatException ignored) {
            // Not an ordinal: fall through to names, models and partitions.
        }
        if (index != null) {
            if (index.intValue() >= 0 && index.intValue() < diskCount && index.intValue() == ordinal) {
                return true;
            }
            String normalized = normalizeDeviceName(disk.getName());
            if (normalized.toUpperCase(Locale.ROOT).endsWith("PHYSICALDRIVE" + index)) {
                return true;
            }
        }
        if (matchesDiskName(disk, selector)) {
            return true;
        }
        String wanted = normalizePath(selector);
        for (HWPartition partition : safeList(disk.getPartitions())) {
            if (wanted.equalsIgnoreCase(normalizePath(partition.getMountPoint()))
                    || equalsIgnoreCase(selector, partition.getName())
                    || equalsIgnoreCase(selector, partition.getIdentification())
                    || equalsIgnoreCase(selector, partition.getUuid())) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesDiskName(HWDiskStore disk, String selector) {
        if (equalsIgnoreCase(selector, disk.getName()) || equalsIgnoreCase(selector, disk.getModel())) {
            return true;
        }
        String normalizedName = normalizeDeviceName(disk.getName()).toLowerCase(Locale.ROOT);
        String normalizedSelector = normalizeDeviceName(selector).toLowerCase(Locale.ROOT);
        return !normalizedName.isEmpty() && normalizedName.equals(normalizedSelector);
    }

    private static String normalizeDeviceName(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.trim().replace('\\', '/');
        while (normalized.startsWith("./")) {
            normalized = normalized.substring(2);
        }
        int physical = normalized.toUpperCase(Locale.ROOT).lastIndexOf("PHYSICALDRIVE");
        if (physical >= 0) {
            return normalized.substring(physical);
        }
        int slash = normalized.lastIndexOf('/');
        return slash >= 0 ? normalized.substring(slash + 1) : normalized;
    }

    private static String normalizePath(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.trim().replace('\\', '/');
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private static boolean equalsIgnoreCase(String left, String right) {
        return left != null && right != null && left.equalsIgnoreCase(right);
    }

    private static long nonNegativeDelta(long current, long previous) {
        return current >= previous ? current - previous : 0L;
    }

    private static String diskKey(HWDiskStore disk) {
        String name = disk.getName();
        return (name == null || name.length() == 0 ? "index-" + disk.hashCode() : name);
    }

    private static <T> List<T> safeList(List<T> list) {
        return list == null ? new ArrayList<T>() : list;
    }

    private static final class DiskCounters {
        private final long readBytes;
        private final long writeBytes;
        private final long reads;
        private final long writes;
        private final long queue;
        private final long transferTime;

        private DiskCounters(HWDiskStore disk) {
            readBytes = disk.getReadBytes();
            writeBytes = disk.getWriteBytes();
            reads = disk.getReads();
            writes = disk.getWrites();
            queue = disk.getCurrentQueueLength();
            transferTime = disk.getTransferTime();
        }
    }
}
