/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import oshi.PlatformEnum;
import oshi.SystemInfo;
import oshi.hardware.HWDiskStore;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.LongSupplier;

/**
 * Entry point for all OSHI based collectors.
 *
 * <p>The worker creates one instance and shares it with every metric getter.  Keeping the
 * instance small and stateless (apart from the injectable clock used by rate metrics) is
 * important because OSHI already memoizes the expensive platform lookups internally.</p>
 */
public class OshiMetrics {

    private final HardwareAbstractionLayer hardware;
    private final OperatingSystem operatingSystem;
    private final LongSupplier nanoTime;
    private final boolean windows;
    private volatile List<HWDiskStore> diskStores;
    private volatile List<NetworkIF> localNetworkIFs;
    private volatile List<NetworkIF> networkIFs;
    private volatile List<OSFileStore> fileStores;

    public OshiMetrics() {
        this(new SystemInfo());
    }

    private OshiMetrics(SystemInfo systemInfo) {
        this(systemInfo.getHardware(), systemInfo.getOperatingSystem(),
                new LongSupplier() {
                    @Override
                    public long getAsLong() {
                        return System.nanoTime();
                    }
                }, SystemInfo.getCurrentPlatform() == PlatformEnum.WINDOWS);
    }

    OshiMetrics(HardwareAbstractionLayer hardware, OperatingSystem operatingSystem, LongSupplier nanoTime) {
        this(hardware, operatingSystem, nanoTime, SystemInfo.getCurrentPlatform() == PlatformEnum.WINDOWS);
    }

    OshiMetrics(HardwareAbstractionLayer hardware, OperatingSystem operatingSystem,
                LongSupplier nanoTime, boolean windows) {
        this.hardware = hardware;
        this.operatingSystem = operatingSystem;
        this.nanoTime = nanoTime;
        this.windows = windows;
    }

    public HardwareAbstractionLayer getHardware() {
        return hardware;
    }

    public OperatingSystem getOperatingSystem() {
        return operatingSystem;
    }

    /**
     * OSHI creates new snapshot objects on every HardwareAbstractionLayer call. Keep the
     * objects once and refresh their counters with updateAttributes() before each sample.
     */
    List<HWDiskStore> getDiskStores() {
        List<HWDiskStore> result = diskStores;
        if (result == null) {
            synchronized (this) {
                result = diskStores;
                if (result == null) {
                    result = immutableCopy(hardware.getDiskStores());
                    diskStores = result;
                }
            }
        }
        return result;
    }

    List<OSFileStore> getFileStores() {
        List<OSFileStore> result = fileStores;
        if (result == null) {
            synchronized (this) {
                result = fileStores;
                if (result == null) {
                    result = immutableCopy(operatingSystem.getFileSystem().getFileStores());
                    fileStores = result;
                }
            }
        }
        return result;
    }

    List<NetworkIF> getNetworkIFs(boolean includeLocal) {
        List<NetworkIF> result = includeLocal ? localNetworkIFs : networkIFs;
        if (result == null) {
            synchronized (this) {
                result = includeLocal ? localNetworkIFs : networkIFs;
                if (result == null) {
                    result = immutableCopy(hardware.getNetworkIFs(includeLocal));
                    if (includeLocal) {
                        localNetworkIFs = result;
                    } else {
                        networkIFs = result;
                    }
                }
            }
        }
        return result;
    }

    private static <T> List<T> immutableCopy(List<T> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<T>(source));
    }

    long nanoTime() {
        return nanoTime.getAsLong();
    }

    boolean isWindows() {
        return windows;
    }
}
