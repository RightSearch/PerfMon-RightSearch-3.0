/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import oshi.hardware.HWDiskStore;
import oshi.hardware.NetworkIF;
import oshi.software.os.OSFileStore;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Exercises sysinfo logging against small in-memory OSHI collections.
 *
 * <p>Reading every real process command line on Windows is intentionally avoided here:
 * that is a slow OS-wide operation and not needed to verify the logging paths.</p>
 */
public class SysInfoLoggerTest extends TestCase {

    public SysInfoLoggerTest(String testName) {
        super(testName);
    }

    public static Test suite() {
        return new TestSuite(SysInfoLoggerTest.class);
    }

    public void testDoItWithSmallFakeInventory() {
        List<OSProcess> processes = Arrays.asList(
                OshiTestDoubles.process(100, "java", "C:\\Java\\bin\\java.exe", "java -jar agent.jar"),
                OshiTestDoubles.process(200, "notes", "/usr/bin/notes", null));
        OperatingSystem operatingSystem = OshiTestDoubles.operatingSystem(processes);
        OshiMetrics metrics = new OshiMetrics(null, operatingSystem, new java.util.function.LongSupplier() {
            @Override
            public long getAsLong() {
                return 0L;
            }
        }, true) {
            @Override
            List<HWDiskStore> getDiskStores() {
                return Collections.emptyList();
            }

            @Override
            List<OSFileStore> getFileStores() {
                return Collections.emptyList();
            }

            @Override
            List<NetworkIF> getNetworkIFs(boolean includeLocal) {
                return Collections.emptyList();
            }
        };

        SysInfoLogger.doIt(metrics);
    }
}
