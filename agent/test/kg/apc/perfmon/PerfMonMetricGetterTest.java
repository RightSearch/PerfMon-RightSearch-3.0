/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon;

import junit.framework.TestCase;
import kg.apc.emulators.DatagramChannelEmul;
import kg.apc.perfmon.metrics.OshiMetrics;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;

/**
 * @author undera
 */
public class PerfMonMetricGetterTest extends TestCase {

    public PerfMonMetricGetterTest() {
    }

    public void testProcessCommand() throws IOException {
        System.out.println("processCommand");
        String toString = "test\ntest\nerr\n";
        final DatagramChannel channel = DatagramChannelEmul.open();
        channel.configureBlocking(false);
        final InetSocketAddress inetSocketAddress = new InetSocketAddress(
                "localhost", 4444);
        channel.connect(inetSocketAddress);
        PerfMonMetricGetter instance = new PerfMonMetricGetter(
                new OshiMetrics(),
                new PerfMonWorker(), channel, inetSocketAddress);
        instance.addCommandString(toString);
        instance.processNextCommand();
        instance.processNextCommand();
        try {
            instance.processNextCommand();
            fail();
        } catch (UnsupportedOperationException e) {
        }
    }

    public void testAddCommandString() throws IOException {
        System.out.println("addCommandString");
        String byteBufferToString = "";
        PerfMonMetricGetter instance = new PerfMonMetricGetter(
                new OshiMetrics(),
                new PerfMonWorker(), DatagramChannel.open());
        instance.addCommandString(byteBufferToString);
    }

    public void testProcessNextCommand() throws Exception {
        System.out.println("processNextCommand");
        PerfMonMetricGetter instance = new PerfMonMetricGetter(
                new OshiMetrics(),
                new PerfMonWorker(), DatagramChannel.open());
        boolean expResult = false;
        boolean result = instance.processNextCommand();
        assertEquals(expResult, result);
    }

    public void testSendMetrics() throws IOException {
        System.out.println("sendMetrics");
        PerfMonMetricGetter instance = new PerfMonMetricGetter(
                new OshiMetrics(),
                new PerfMonWorker(), DatagramChannel.open());
        instance.getMetricsLine();
    }

    public void testProcessCommand_single_metrics() throws IOException {
        System.out.println("processCommand");
        String toString = "metrics-single:cpu\tmemory\ttcp\n";
        final DatagramChannel channel = DatagramChannelEmul.open();
        channel.configureBlocking(false);
        final InetSocketAddress inetSocketAddress = new InetSocketAddress(
                "localhost", 4444);
        channel.connect(inetSocketAddress);
        PerfMonMetricGetter instance = new PerfMonMetricGetter(
                new OshiMetrics(),
                new PerfMonWorker(), channel, inetSocketAddress);
        instance.addCommandString(toString);
        instance.processNextCommand();
    }

    public void testProcessCommand_udp_transmitter() throws IOException {
        System.out.println("UDP transmitter");
        String cmd = "udp-transmitter:localhost:3333:cpu\tmemory\ttcp\n";
        final DatagramChannel channel = DatagramChannelEmul.open();
        channel.configureBlocking(false);
        final InetSocketAddress inetSocketAddress = new InetSocketAddress(
                "localhost", 4444);
        channel.connect(inetSocketAddress);
        PerfMonMetricGetter instance = new PerfMonMetricGetter(
                new OshiMetrics(),
                new PerfMonWorker(), channel, inetSocketAddress);
        instance.addCommandString(cmd);
        instance.processNextCommand();
    }

    public void testMisconfiguredRowsDoNotDiscardValidMetrics() throws Exception {
        DatagramChannel channel = DatagramChannel.open();
        PerfMonMetricGetter instance = new PerfMonMetricGetter(
                new OshiMetrics(), new PerfMonWorker(), channel);
        instance.addCommandString("metrics-single:cpu\texec:\tjmx\tnot-a-metric\tmemory\n");
        assertTrue(instance.processNextCommand());
        assertTrue(instance.isStarted());

        ByteBuffer buffer = instance.getMetricsLine();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String line = new String(bytes, "UTF-8").replace("\r", "").replace("\n", "");
        String[] values = line.split("\t", -1);
        assertEquals("one output slot per requested metric plus trailing tab", 6, values.length);
        double cpu = Double.parseDouble(values[0]);
        assertTrue("cpu sample must remain a valid percentage", cpu >= 0d && cpu <= 100d);
        assertEquals("empty exec is skipped", "", values[1]);
        assertEquals("unavailable jmx is skipped", "", values[2]);
        assertEquals("unknown metric is skipped", "", values[3]);
        assertTrue("memory metric after the failures must still be sampled",
                Double.parseDouble(values[4]) > 0d);
        assertEquals("", values[5]);
        channel.close();
    }

    public void testFractionalIntervalCommand() throws Exception {
        DatagramChannel channel = DatagramChannel.open();
        PerfMonWorker worker = new PerfMonWorker();
        PerfMonMetricGetter instance = new PerfMonMetricGetter(
                new OshiMetrics(), worker, channel);
        instance.addCommandString("interval:0.5\n");
        assertTrue(instance.processNextCommand());
        if (AgentEdition.extendedProtocol()) {
            assertEquals(500L, worker.getInterval());
        } else {
            assertEquals("legacy 2.2.4 must ignore the 3.0.0-only fractional interval",
                    1000L, worker.getInterval());
        }
        instance.addCommandString("interval:1\n");
        assertTrue(instance.processNextCommand());
        assertEquals(1000L, worker.getInterval());
        channel.close();
        worker.shutdownConnections();
    }
}
