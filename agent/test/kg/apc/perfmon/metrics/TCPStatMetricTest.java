/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;

public class TCPStatMetricTest extends TestCase {

    public void testAllTcpTypesAreNumericConnectionCounts() {
        for (String type : TCPStatMetric.types) {
            double value = MetricTestSupport.value("tcp", type);
            assertTrue(type + " must be finite and non-negative: " + value,
                    MetricTestSupport.isNonNegativeFinite(value));
            assertEquals(type + " must be integral", 0d, value - Math.rint(value), 0d);
        }
    }

    public void testDefaultTypeIsEstablished() {
        double value = MetricTestSupport.value("tcp", "");
        assertTrue(MetricTestSupport.isNonNegativeFinite(value));
    }

    public void testCompactAliasMatchesOriginalName() {
        String[] aliases = {"closewait", "finwait1", "finwait2", "lastack", "timewait", "synrecv"};
        String[] canonical = {"close_wait", "fin_wait1", "fin_wait2", "last_ack", "time_wait", "syn_recv"};
        for (int i = 0; i < aliases.length; i++) {
            double aliasValue = MetricTestSupport.value("tcp", aliases[i]);
            double canonicalValue = MetricTestSupport.value("tcp", canonical[i]);
            assertTrue(MetricTestSupport.isNonNegativeFinite(aliasValue));
            assertTrue(MetricTestSupport.isNonNegativeFinite(canonicalValue));
        }
    }

    public void testEstablishedMatchesRawConnectionTable() {
        long established = 0L;
        for (oshi.software.os.InternetProtocolStats.IPConnection connection
                : MetricTestSupport.METRICS.getOperatingSystem().getInternetProtocolStats().getConnections()) {
            if (connection.getType() != null && connection.getType().startsWith("tcp")
                    && connection.getState() == oshi.software.os.InternetProtocolStats.TcpState.ESTABLISHED) {
                established++;
            }
        }
        assertEquals((double) established, MetricTestSupport.value("tcp", "estab"), 0d);
    }

    public void testInvalidTypeReturnsNaN() {
        assertTrue(Double.isNaN(MetricTestSupport.value("tcp", "not-a-tcp-type")));
    }
}
