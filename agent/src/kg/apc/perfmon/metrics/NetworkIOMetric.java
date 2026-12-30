/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.hardware.NetworkIF;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Network interface metrics.
 *
 * <p>Byte counters exposed by OSHI are cumulative, so {@code rx}/{@code tx} (and their
 * {@code bytesrecv}/{@code bytessent} aliases) are reported as byte deltas per second.
 * Packet, drop, error and collision counters remain per-interval deltas.</p>
 */
class NetworkIOMetric extends AbstractPerfMonMetric {

    private static final Logger log = LoggingManager.getLoggerForClass();
    public static final byte RX_BYTES = 0;
    public static final byte RX_DROPPED = 1;
    public static final byte RX_ERRORS = 2;
    public static final byte RX_FRAME = 3;
    public static final byte RX_OVERRUNS = 4;
    public static final byte RX_PACKETS = 5;
    public static final byte TX_BYTES = 6;
    public static final byte TX_CARRIER = 7;
    public static final byte TX_COLLISIONS = 8;
    public static final byte TX_DROPPED = 9;
    public static final byte TX_ERRORS = 10;
    public static final byte TX_OVERRUNS = 11;
    public static final byte USED = 12;
    public static final byte SPEED = 13;
    public static final byte TX_PACKETS = 14;
    public static final String[] types = {"bytesrecv", "rxdrops", "rxerr",
            "rxframe", "rxoverruns", "rx", "bytessent", "txcarrier", "txcollisions", "txdrops",
            "txerr", "txoverruns", "used", "speed", "tx"};
    private final int type;
    private final boolean invalid;
    private final String iface;
    private final long dividingFactor;
    private final Map<Integer, Long> previousCounters = new HashMap<Integer, Long>();
    private boolean hasRateClock = false;
    private long previousNanos;

    public NetworkIOMetric(OshiMetrics metrics, MetricParams params) {
        super(metrics);
        iface = params.iface == null ? "" : params.iface;
        type = resolveType(params.type);
        invalid = type < 0 || type == RX_FRAME || type == RX_OVERRUNS || type == TX_CARRIER
                || type == TX_DROPPED || type == TX_OVERRUNS;
        if (invalid) {
            log.warn("Network metric type is not available through OSHI: " + params.type);
        }
        dividingFactor = getUnitDividingFactorLong(params.getUnit());
    }

    private int resolveType(String requestedType) {
        if (requestedType.length() == 0) {
            return RX_BYTES;
        }
        String normalized = requestedType.toLowerCase(Locale.ROOT);
        // The requirements specify rx/tx as bytes per second. Provide explicit names for
        // the original packet counters so that they remain accessible.
        if ("rxpackets".equals(normalized) || "packetsrecv".equals(normalized)) {
            return RX_PACKETS;
        }
        if ("txpackets".equals(normalized) || "packetssent".equals(normalized)) {
            return TX_PACKETS;
        }
        int resolved = Arrays.asList(types).indexOf(normalized);
        if (resolved == RX_PACKETS) {
            return RX_BYTES;
        }
        if (resolved == TX_PACKETS) {
            return TX_BYTES;
        }
        return resolved;
    }

    static void logAvailableInterfaces(OshiMetrics metrics) {
        log.info("*** Logging available network interfaces ***");
        if (metrics == null) {
            return;
        }
        try {
            for (NetworkIF networkIF : metrics.getNetworkIFs(true)) {
                log.info("Network interface: iface=" + networkIF.getName()
                        + " index=" + networkIF.getIndex()
                        + " displayName=" + networkIF.getDisplayName()
                        + " addr=" + Arrays.toString(networkIF.getIPv4addr()));
            }
        } catch (RuntimeException ex) {
            log.debug("Can't get network info", ex);
        }
    }

    @Override
    public void getValue(StringBuffer res) {
        if (invalid || metrics == null) {
            res.append("NaN");
            return;
        }
        try {
            List<NetworkIF> selected = selectInterfaces();
            if (selected.isEmpty()) {
                res.append("NaN");
                return;
            }

            double sum = 0d;
            boolean any = false;
            for (NetworkIF networkIF : selected) {
                try {
                    if (!networkIF.updateAttributes()) {
                        continue;
                    }
                    any = true;
                    int key = interfaceKey(networkIF);
                    if (type == SPEED) {
                        sum += networkIF.getSpeed();
                    } else if (type == USED) {
                        sum += networkIF.getPacketsSent();
                    } else {
                        long current = readCounter(networkIF);
                        Long previous = previousCounters.get(key);
                        previousCounters.put(key, current);
                        if (previous != null && current >= previous.longValue()) {
                            sum += current - previous.longValue();
                        }
                    }
                } catch (RuntimeException ex) {
                    log.debug("Failed to get interface stat: " + networkIF.getName(), ex);
                }
            }
            if (!any) {
                res.append("NaN");
                return;
            }

            if (type == RX_BYTES || type == TX_BYTES) {
                long now = metrics.nanoTime();
                if (!hasRateClock) {
                    previousNanos = now;
                    hasRateClock = true;
                    sum = 0d;
                } else {
                    long elapsed = now - previousNanos;
                    previousNanos = now;
                    if (elapsed <= 0L) {
                        sum = 0d;
                    } else {
                        sum = sum * 1000000000d / elapsed;
                    }
                }
            }
            double value = sum / (type == RX_BYTES || type == TX_BYTES ? dividingFactor : 1);
            res.append(Double.toString(value));
        } catch (RuntimeException ex) {
            log.warn("Failed to get network metric: " + ex.getMessage());
            previousCounters.clear();
            hasRateClock = false;
            res.append("NaN");
        }
    }

    private List<NetworkIF> selectInterfaces() {
        // OSHI's non-local list excludes the Windows filter-driver pseudo interfaces,
        // which otherwise duplicate the counters of their real adapter.
        List<NetworkIF> all = metrics.getNetworkIFs(!iface.isEmpty());
        List<NetworkIF> selected = new ArrayList<NetworkIF>();
        if (all == null) {
            return selected;
        }
        if (iface.isEmpty()) {
            Set<Integer> seen = new HashSet<Integer>();
            for (NetworkIF networkIF : all) {
                if (networkIF != null && seen.add(interfaceKey(networkIF))) {
                    selected.add(networkIF);
                }
            }
            return selected;
        }

        for (NetworkIF networkIF : all) {
            if (networkIF != null && (iface.equalsIgnoreCase(networkIF.getName())
                    || iface.equalsIgnoreCase(networkIF.getDisplayName()))) {
                selected.add(networkIF);
            }
        }
        if (!selected.isEmpty()) {
            return selected;
        }

        Integer requestedIndex = null;
        try {
            requestedIndex = Integer.valueOf(iface);
        } catch (NumberFormatException ignored) {
            // The selector is an interface name, not an index.
        }
        if (requestedIndex != null) {
            for (int i = 0; i < all.size(); i++) {
                NetworkIF networkIF = all.get(i);
                if (networkIF != null && networkIF.getIndex() == requestedIndex.intValue()) {
                    selected.add(networkIF);
                }
            }
            if (selected.isEmpty() && requestedIndex.intValue() >= 0 && requestedIndex.intValue() < all.size()) {
                NetworkIF networkIF = all.get(requestedIndex.intValue());
                if (networkIF != null) {
                    selected.add(networkIF);
                }
            }
        }
        return selected;
    }

    private static int interfaceKey(NetworkIF networkIF) {
        return networkIF.getIndex();
    }

    private long readCounter(NetworkIF networkIF) {
        switch (type) {
            case RX_BYTES:
                return networkIF.getBytesRecv();
            case RX_DROPPED:
                return networkIF.getInDrops();
            case RX_ERRORS:
                return networkIF.getInErrors();
            case RX_PACKETS:
                return networkIF.getPacketsRecv();
            case TX_BYTES:
                return networkIF.getBytesSent();
            case TX_COLLISIONS:
                return networkIF.getCollisions();
            case TX_ERRORS:
                return networkIF.getOutErrors();
            case TX_PACKETS:
                return networkIF.getPacketsSent();
            default:
                return 0L;
        }
    }
}
