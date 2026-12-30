/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;

/**
 * @author undera
 */
public class SysInfoLogger {

    private static final Logger log = LoggingManager.getLoggerForClass();

    public static void doIt(OshiMetrics metrics) {
        MetricParamsOshi.logAvailableProcesses(metrics);
        DiskIOMetric.logAvailableFilesystems(metrics);
        NetworkIOMetric.logAvailableInterfaces(metrics);
        log.info("*** Done logging sysinfo ***");
    }
}
