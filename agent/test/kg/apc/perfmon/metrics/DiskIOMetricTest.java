/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;
import oshi.hardware.HWDiskStore;
import oshi.software.os.OSFileStore;

import java.util.List;

public class DiskIOMetricTest extends TestCase {

    public void testAllDiskTypesAreNumericThroughFactory() throws Exception {
        for (String type : DiskIOMetric.types) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("disks", type);
            double first = MetricTestSupport.value(metric);
            assertTrue(type + " first sample: " + first, MetricTestSupport.isNonNegativeFinite(first));
            Thread.sleep(45L);
            double second = MetricTestSupport.value(metric);
            assertTrue(type + " second sample: " + second, MetricTestSupport.isNonNegativeFinite(second));
        }
    }

    public void testCumulativeIoCountersStartAtZero() throws Exception {
        for (String type : new String[]{"readbytes", "writebytes", "reads", "writes"}) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("disks", type);
            assertEquals(type + " first sample", 0d, MetricTestSupport.value(metric), 0d);
            Thread.sleep(45L);
            assertTrue(type, MetricTestSupport.isNonNegativeFinite(MetricTestSupport.value(metric)));
        }
    }

    public void testFileSystemTotalsAndPercent() {
        List<OSFileStore> stores = MetricTestSupport.METRICS.getOperatingSystem().getFileSystem().getFileStores();
        assertFalse(stores.isEmpty());
        double expectedKiB = 0d;
        for (OSFileStore store : stores) {
            expectedKiB += store.getTotalSpace() / 1024d;
        }
        assertEquals(expectedKiB, MetricTestSupport.value("disks", "total"), 1d);

        double usedPercent = MetricTestSupport.value("disks", "useperc");
        assertTrue(usedPercent >= 0d && usedPercent <= 100d);
        double used = MetricTestSupport.value("disks", "used");
        double free = MetricTestSupport.value("disks", "free");
        double available = MetricTestSupport.value("disks", "available");
        double total = MetricTestSupport.value("disks", "total");
        assertEquals(total, used + free, Math.max(2d, total * 0.001d));
        assertTrue(available >= 0d && available <= total + 1d);
    }

    public void testFsAndDiskSelectors() {
        OSFileStore store = MetricTestSupport.METRICS.getOperatingSystem().getFileSystem().getFileStores().get(0);
        String escapedMount = store.getMount().replace(":", "\\:");
        double singleTotal = MetricTestSupport.value("disks", "total:fs=" + escapedMount);
        assertEquals(store.getTotalSpace() / 1024d, singleTotal, Math.max(1d, singleTotal * 0.001d));

        List<HWDiskStore> disks = MetricTestSupport.METRICS.getHardware().getDiskStores();
        assertFalse(disks.isEmpty());
        String deviceName = disks.get(0).getName().replace(":", "\\:");
        AbstractPerfMonMetric first = MetricTestSupport.metric("disks", "reads:disk=0");
        AbstractPerfMonMetric second = MetricTestSupport.metric("disks", "reads:disk=" + deviceName);
        assertEquals(0d, MetricTestSupport.value(first), 0d);
        assertEquals(0d, MetricTestSupport.value(second), 0d);
        AbstractPerfMonMetric byteMetric = MetricTestSupport.metric("disks", "readbytes:disk=0");
        assertEquals(0d, MetricTestSupport.value(byteMetric), 0d);
    }

    public void testMissingSelectorsAndInvalidTypeReturnNaN() {
        assertTrue(Double.isNaN(MetricTestSupport.value("disks", "readbytes:disk=999")));
        assertTrue(Double.isNaN(MetricTestSupport.value("disks", "used:disk=999")));
        assertTrue(Double.isNaN(MetricTestSupport.value("disks", "used:fs=/path/that/does/not/exist")));
        assertTrue(Double.isNaN(MetricTestSupport.value("disks", "not-a-disk-type")));
    }
}
