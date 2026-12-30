/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.software.os.InternetProtocolStats;

import java.util.Arrays;
import java.util.Locale;

/**
 * TCP socket state counters.
 */
class TCPStatMetric extends AbstractPerfMonMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    public static final byte BOUND = 0;
    public static final byte CLOSE = 1;
    public static final byte CLOSE_WAIT = 2;
    public static final byte CLOSING = 3;
    public static final byte ESTAB = 4;
    public static final byte FIN_WAIT1 = 5;
    public static final byte FIN_WAIT2 = 6;
    public static final byte IDLE = 7;
    public static final byte INBOUND_TOTAL = 8;
    public static final byte LAST_ACK = 9;
    public static final byte LISTEN = 10;
    public static final byte OUTBOUND_TOTAL = 11;
    public static final byte SYN_RECV = 12;
    public static final byte TIME_WAIT = 13;
    public static final String[] types = {"bound", "close", "close_wait",
            "closing", "estab", "fin_wait1", "fin_wait2", "idle",
            "inbound", "last_ack", "listen", "outbound", "syn_recv", "time_wait"};
    private final InternetProtocolStats stats;
    private final int type;
    private final boolean invalid;

    public TCPStatMetric(OshiMetrics metrics, MetricParams params) {
        super(metrics);
        stats = metrics == null ? null : metrics.getOperatingSystem().getInternetProtocolStats();
        type = resolveType(params.type);
        invalid = type < 0 || stats == null;
        if (type < 0) {
            log.warn("Unknown TCP type: " + params.type);
        }
    }

    private int resolveType(String requestedType) {
        if (requestedType.length() == 0) {
            return ESTAB;
        }
        String normalized = requestedType.toLowerCase(Locale.ROOT);
        // Accept the compact spelling used in the requirements and common variants,
        // while retaining the original underscore spellings as canonical names.
        if ("closewait".equals(normalized)) {
            normalized = "close_wait";
        } else if ("finwait1".equals(normalized)) {
            normalized = "fin_wait1";
        } else if ("finwait2".equals(normalized)) {
            normalized = "fin_wait2";
        } else if ("lastack".equals(normalized)) {
            normalized = "last_ack";
        } else if ("timewait".equals(normalized)) {
            normalized = "time_wait";
        } else if ("synrecv".equals(normalized)) {
            normalized = "syn_recv";
        }
        return Arrays.asList(types).indexOf(normalized);
    }

    @Override
    public void getValue(StringBuffer res) {
        if (invalid) {
            res.append("NaN");
            return;
        }
        try {
            double val;
            switch (type) {
                case INBOUND_TOTAL:
                    val = stats.getTCPv4Stats().getConnectionsPassive()
                            + stats.getTCPv6Stats().getConnectionsPassive();
                    break;
                case OUTBOUND_TOTAL:
                    val = stats.getTCPv4Stats().getConnectionsActive()
                            + stats.getTCPv6Stats().getConnectionsActive();
                    break;
                case IDLE:
                    // OSHI 6.6.5 has no IDLE TCP state. Windows does not expose one through
                    // the IP Helper state table either; keep the historical numeric shape.
                    val = 0d;
                    break;
                default:
                    InternetProtocolStats.TcpState wanted = toState(type);
                    long count = 0L;
                    java.util.List<InternetProtocolStats.IPConnection> connections = stats.getConnections();
                    if (connections == null) {
                        res.append("NaN");
                        return;
                    }
                    for (InternetProtocolStats.IPConnection connection : connections) {
                        if (connection == null || connection.getType() == null
                                || !connection.getType().startsWith("tcp")) {
                            continue;
                        }
                        if (connection.getState() == wanted) {
                            count++;
                        }
                    }
                    val = count;
                    break;
            }
            res.append(Double.toString(val));
        } catch (RuntimeException ex) {
            log.warn("Failed to get TCP metric: " + ex.getMessage());
            res.append("NaN");
        }
    }

    private InternetProtocolStats.TcpState toState(int metricType) {
        switch (metricType) {
            case BOUND:
                // Windows reports bound-but-not-connected sockets with a state that OSHI
                // maps to UNKNOWN. This is the closest available approximation.
                return InternetProtocolStats.TcpState.UNKNOWN;
            case CLOSE:
                return InternetProtocolStats.TcpState.CLOSED;
            case CLOSE_WAIT:
                return InternetProtocolStats.TcpState.CLOSE_WAIT;
            case CLOSING:
                return InternetProtocolStats.TcpState.CLOSING;
            case ESTAB:
                return InternetProtocolStats.TcpState.ESTABLISHED;
            case FIN_WAIT1:
                return InternetProtocolStats.TcpState.FIN_WAIT_1;
            case FIN_WAIT2:
                return InternetProtocolStats.TcpState.FIN_WAIT_2;
            case LAST_ACK:
                return InternetProtocolStats.TcpState.LAST_ACK;
            case LISTEN:
                return InternetProtocolStats.TcpState.LISTEN;
            case SYN_RECV:
                return InternetProtocolStats.TcpState.SYN_RECV;
            case TIME_WAIT:
                return InternetProtocolStats.TcpState.TIME_WAIT;
            default:
                return InternetProtocolStats.TcpState.NONE;
        }
    }
}
