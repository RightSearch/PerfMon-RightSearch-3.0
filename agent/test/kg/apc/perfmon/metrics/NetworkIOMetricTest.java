/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;

public class NetworkIOMetricTest extends TestCase {

    public void testSupportedNetworkTypesAreNumeric() throws Exception {
        String[] supported = {"bytesrecv", "bytessent", "rx", "tx", "rxpackets", "txpackets",
                "rxdrops", "rxerr", "txerr", "txcollisions", "used", "speed"};
        for (String type : supported) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("network", type);
            double first = MetricTestSupport.value(metric);
            assertTrue(type + " first sample: " + first, MetricTestSupport.isNonNegativeFinite(first));
            Thread.sleep(35L);
            double second = MetricTestSupport.value(metric);
            assertTrue(type + " second sample: " + second, MetricTestSupport.isNonNegativeFinite(second));
        }
    }

    public void testCumulativeCountersStartAtZero() throws Exception {
        for (String type : new String[]{"bytesrecv", "bytessent", "rx", "tx", "rxpackets", "txpackets",
                "rxdrops", "rxerr", "txerr", "txcollisions"}) {
            AbstractPerfMonMetric metric = MetricTestSupport.metric("network", type);
            assertEquals(type + " first sample", 0d, MetricTestSupport.value(metric), 0d);
            Thread.sleep(25L);
            assertTrue(type, MetricTestSupport.isNonNegativeFinite(MetricTestSupport.value(metric)));
        }
    }

    public void testUnsupportedHardwareCountersReturnNaN() {
        for (String type : new String[]{"rxframe", "rxoverruns", "txcarrier", "txdrops", "txoverruns"}) {
            assertTrue(type, Double.isNaN(MetricTestSupport.value("network", type)));
        }
        assertTrue(Double.isNaN(MetricTestSupport.value("network", "not-a-network-type")));
    }

    public void testIfaceByNameDisplayNameAndIndex() throws Exception {
        List<NetworkIF> interfaces = MetricTestSupport.METRICS.getHardware().getNetworkIFs(false);
        assertFalse(interfaces.isEmpty());
        NetworkIF first = interfaces.get(0);
        AbstractPerfMonMetric byName = MetricTestSupport.metric("network", "rx:iface=" + first.getName());
        AbstractPerfMonMetric byDisplayName = MetricTestSupport.metric("network", "rx:iface=" + first.getDisplayName());
        AbstractPerfMonMetric byIndex = MetricTestSupport.metric("network", "rx:iface=" + first.getIndex());
        assertEquals(0d, MetricTestSupport.value(byName), 0d);
        assertEquals(0d, MetricTestSupport.value(byDisplayName), 0d);
        assertEquals(0d, MetricTestSupport.value(byIndex), 0d);
        Thread.sleep(40L);
        assertTrue(MetricTestSupport.isNonNegativeFinite(MetricTestSupport.value(byName)));
        assertTrue(MetricTestSupport.isNonNegativeFinite(MetricTestSupport.value(byDisplayName)));
        assertTrue(MetricTestSupport.isNonNegativeFinite(MetricTestSupport.value(byIndex)));

        assertTrue(Double.isNaN(MetricTestSupport.value("network", "rx:iface=no-such-interface-xyz")));
    }

    public void testLoopbackCanBeSelectedExplicitly() {
        double first = MetricTestSupport.value("network", "rx:iface=lo");
        assertTrue(MetricTestSupport.isNonNegativeFinite(first));
    }

    public void testRxAndTxAreByteRatesUsingControlledCountersAndClock() throws Exception {
        long[] counters = {1000L, 5000L, 10L, 20L, 2L, 3L, 4L, 5L, 100000000L};
        long[] clock = {1000000000L};
        OshiMetrics fake = fakeMetrics(Arrays.asList(fakeNetworkIF(7, "test0", "Test Adapter", counters)), clock);

        AbstractPerfMonMetric rx = new NetworkIOMetric(fake, MetricParams.createFromString("rx"));
        AbstractPerfMonMetric tx = new NetworkIOMetric(fake, MetricParams.createFromString("tx"));
        AbstractPerfMonMetric rxPackets = new NetworkIOMetric(fake, MetricParams.createFromString("rxpackets"));
        AbstractPerfMonMetric txPackets = new NetworkIOMetric(fake, MetricParams.createFromString("txpackets"));
        assertEquals(0d, MetricTestSupport.value(rx), 0d);
        assertEquals(0d, MetricTestSupport.value(tx), 0d);
        assertEquals(0d, MetricTestSupport.value(rxPackets), 0d);
        assertEquals(0d, MetricTestSupport.value(txPackets), 0d);

        counters[0] += 2000L;
        counters[1] += 6000L;
        counters[2] += 20L;
        counters[3] += 30L;
        clock[0] += 2000000000L; // a two second sampling window
        assertEquals(1000d, MetricTestSupport.value(rx), 0.000001d);
        assertEquals(3000d, MetricTestSupport.value(tx), 0.000001d);
        assertEquals(20d, MetricTestSupport.value(rxPackets), 0d);
        assertEquals(30d, MetricTestSupport.value(txPackets), 0d);
    }

    public void testNetworkUnitsSelectorsAndCounterReset() {
        long[] counters = {1000L, 5000L, 10L, 20L, 2L, 3L, 4L, 5L, 100000000L};
        long[] clock = {1000000000L};
        NetworkIF nic = fakeNetworkIF(7, "test0", "Test Adapter", counters);
        OshiMetrics fake = fakeMetrics(Arrays.asList(nic), clock);

        AbstractPerfMonMetric rx = new NetworkIOMetric(fake, MetricParams.createFromString("rx:iface=Test Adapter"));
        AbstractPerfMonMetric rxKb = new NetworkIOMetric(fake, MetricParams.createFromString("rx:unit=kb:iface=7"));
        AbstractPerfMonMetric txOrdinal = new NetworkIOMetric(fake, MetricParams.createFromString("tx:iface=0"));
        assertEquals(0d, MetricTestSupport.value(rx), 0d);
        assertEquals(0d, MetricTestSupport.value(rxKb), 0d);
        assertEquals(0d, MetricTestSupport.value(txOrdinal), 0d);
        counters[0] += 1024L;
        counters[1] += 2048L;
        clock[0] += 1000000000L;
        assertEquals(1024d, MetricTestSupport.value(rx), 0.000001d);
        assertEquals(1d, MetricTestSupport.value(rxKb), 0.000001d);
        assertEquals(2048d, MetricTestSupport.value(txOrdinal), 0.000001d);
        assertTrue(Double.isNaN(MetricTestSupport.value(new NetworkIOMetric(fake,
                MetricParams.createFromString("rx:iface=missing")))));

        // A counter that goes backwards (adapter reset) must not produce a negative rate.
        counters[0] = 10L;
        clock[0] += 1000000000L;
        assertEquals(0d, MetricTestSupport.value(rx), 0d);
        counters[0] = 110L;
        clock[0] += 1000000000L;
        assertEquals(100d, MetricTestSupport.value(rx), 0.000001d);
    }

    public void testDefaultAggregatesInterfaces() {
        long[] first = {1000L, 2000L, 10L, 20L, 0L, 0L, 0L, 0L, 100000000L};
        long[] second = {100L, 200L, 1L, 2L, 0L, 0L, 0L, 0L, 100000000L};
        long[] clock = {1000000000L};
        OshiMetrics fake = fakeMetrics(Arrays.asList(
                fakeNetworkIF(1, "test0", "Adapter A", first),
                fakeNetworkIF(2, "test1", "Adapter B", second)), clock);
        AbstractPerfMonMetric rx = new NetworkIOMetric(fake, MetricParams.createFromString("rx"));
        assertEquals(0d, MetricTestSupport.value(rx), 0d);
        first[0] += 300L;
        second[0] += 700L;
        clock[0] += 1000000000L;
        assertEquals(1000d, MetricTestSupport.value(rx), 0.000001d);
    }

    private static OshiMetrics fakeMetrics(final List<NetworkIF> interfaces, final long[] clock) {
        HardwareAbstractionLayer hardware = (HardwareAbstractionLayer) Proxy.newProxyInstance(
                NetworkIOMetricTest.class.getClassLoader(),
                new Class[]{HardwareAbstractionLayer.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("getNetworkIFs".equals(name)) {
                            return interfaces;
                        }
                        if ("toString".equals(name)) {
                            return "FakeHardware";
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(name)) {
                            return proxy == args[0];
                        }
                        return defaultValue(method.getReturnType());
                    }
                });
        return new OshiMetrics(hardware, null, new java.util.function.LongSupplier() {
            @Override
            public long getAsLong() {
                return clock[0];
            }
        }, true);
    }

    private static NetworkIF fakeNetworkIF(final int index, final String name, final String displayName,
                                           final long[] counters) {
        return (NetworkIF) Proxy.newProxyInstance(
                NetworkIOMetricTest.class.getClassLoader(),
                new Class[]{NetworkIF.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String methodName = method.getName();
                        if ("getName".equals(methodName)) {
                            return name;
                        }
                        if ("getDisplayName".equals(methodName)) {
                            return displayName;
                        }
                        if ("getIndex".equals(methodName)) {
                            return index;
                        }
                        if ("updateAttributes".equals(methodName)) {
                            return true;
                        }
                        if ("getBytesRecv".equals(methodName)) {
                            return counters[0];
                        }
                        if ("getBytesSent".equals(methodName)) {
                            return counters[1];
                        }
                        if ("getPacketsRecv".equals(methodName)) {
                            return counters[2];
                        }
                        if ("getPacketsSent".equals(methodName)) {
                            return counters[3];
                        }
                        if ("getInDrops".equals(methodName)) {
                            return counters[4];
                        }
                        if ("getInErrors".equals(methodName)) {
                            return counters[5];
                        }
                        if ("getOutErrors".equals(methodName)) {
                            return counters[6];
                        }
                        if ("getCollisions".equals(methodName)) {
                            return counters[7];
                        }
                        if ("getSpeed".equals(methodName)) {
                            return counters[8];
                        }
                        if ("toString".equals(methodName)) {
                            return name;
                        }
                        if ("hashCode".equals(methodName)) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(methodName)) {
                            return proxy == args[0];
                        }
                        return defaultValue(method.getReturnType());
                    }
                });
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        return null;
    }
}
