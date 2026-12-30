/*
 * Copyright 2013 undera.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package kg.apc.jmeter.perfmon;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import kg.apc.emulators.TestJMeterUtils;
import org.apache.jmeter.samplers.SampleEvent;
import org.apache.jmeter.testelement.property.CollectionProperty;
import org.apache.jmeter.testelement.property.JMeterProperty;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class PerfMonCollectorTest {

    public PerfMonCollectorTest() {
    }

    @BeforeClass
    public static void setUpClass() {
        TestJMeterUtils.createJmeterEnv();
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
    }

    @After
    public void tearDown() {
    }

    /**
     * Test of setData method, of class PerfMonCollector.
     */
    @Test
    public void testSetData() {
        System.out.println("setData");
        CollectionProperty rows = new CollectionProperty();
        PerfMonCollector instance = new PerfMonCollector();
        instance.setData(rows);
        // TODO review the generated test code and remove the default call to fail.

    }

    /**
     * Test of getMetricSettings method, of class PerfMonCollector.
     */
    @Test
    public void testGetMetricSettings() {
        System.out.println("getMetricSettings");
        PerfMonCollector instance = new PerfMonCollector();
        JMeterProperty expResult = null;
        JMeterProperty result = instance.getMetricSettings();
    }

    /**
     * Test of sampleOccurred method, of class PerfMonCollector.
     */
    @Test
    public void testSampleOccurred() {
        System.out.println("sampleOccurred");
        SampleEvent event = new SampleEvent(new PerfMonSampleResult(), "test");
        PerfMonCollector instance = new PerfMonCollector();
        instance.sampleOccurred(event);
        // TODO review the generated test code and remove the default call to fail.

    }

    /**
     * Test of run method, of class PerfMonCollector.
     */
    @Test
    public void testRun() {
        System.out.println("run");
        PerfMonCollector instance = new PerfMonCollector();
        //        instance.run(); don't do it, because it will loop eternally   
    }

    /**
     * Test of testStarted method, of class PerfMonCollector.
     */
    @Test
    public void testTestStarted() {
        System.out.println("testStarted");
        String host = "";
        PerfMonCollector instance = new PerfMonCollector();
        instance.testStarted(host);
        // TODO review the generated test code and remove the default call to fail.

    }

    /**
     * Test of testEnded method, of class PerfMonCollector.
     */
    @Test
    public void testTestEnded() {
        System.out.println("testEnded");
        String host = "";
        PerfMonCollector instance = new PerfMonCollector();
        instance.testEnded(host);
        // TODO review the generated test code and remove the default call to fail.

    }

    /**
     * Test of getConnector method, of class PerfMonCollector.
     */
    @Test
    public void testGetConnector() throws Exception {
        System.out.println("getConnector");
        String host = "";
        int port = 0;
        PerfMonCollector instance = new PerfMonCollector();
        PerfMonAgentConnector expResult = null;
        try {
            PerfMonAgentConnector result = instance.getConnector(host, port);
            fail();
        } catch (IOException e) {
        }
    }

    /**
     * Test of generateSample method, of class PerfMonCollector.
     */
    @Test
    public void testGenerateSample() {
        System.out.println("generateSample");
        double value = 0.0;
        String label = "";
        PerfMonCollector instance = new PerfMonCollector();
        instance.generateSample(value, label);
        // TODO review the generated test code and remove the default call to fail.

    }

    /**
     * Test of generateErrorSample method, of class PerfMonCollector.
     */
    @Test
    public void testGenerateErrorSample() {
        System.out.println("generateErrorSample");
        String label = "";
        String errorMsg = "";
        PerfMonCollector instance = new PerfMonCollector();
        instance.generateErrorSample(label, errorMsg);
        // TODO review the generated test code and remove the default call to fail.

    }

    /**
     * Test of generate2Samples method, of class PerfMonCollector.
     */
    @Test
    public void testGenerate2Samples_3args() {
        System.out.println("generate2Samples");
        long[] values = {1L, 2L};
        String label1 = "";
        String label2 = "";
        PerfMonCollector instance = new PerfMonCollector();
        instance.generate2Samples(values, label1, label2);
        // TODO review the generated test code and remove the default call to fail.

    }

    /**
     * Test of generate2Samples method, of class PerfMonCollector.
     */
    @Test
    public void testGenerate2Samples_4args() {
        System.out.println("generate2Samples");
        long[] values = {1L, 2L};
        String label1 = "";
        String label2 = "";
        double dividingFactor = 0.0;
        PerfMonCollector instance = new PerfMonCollector();
        instance.generate2Samples(values, label1, label2, dividingFactor);
        // TODO review the generated test code and remove the default call to fail.

    }

    @Test
    public void testBuildMetricLabelMatchesGuiAndRuntime() {
        assertEquals("localhost CPU", PerfMonCollector.buildMetricLabel("localhost", "CPU", ""));
        assertEquals("host Memory usedperc", PerfMonCollector.buildMetricLabel("host", "Memory", "usedperc"));
        assertEquals("host CPU 使用率%", PerfMonCollector.buildMetricLabel("host", "CPU", "label=使用率%"));
        assertEquals("host CPU 我的CPU", PerfMonCollector.buildMetricLabel("host", "CPU", "combined:label=我的CPU"));
    }

    @Test
    public void testRefreshIntervalIsStoredInMilliseconds() {
        PerfMonCollector collector = new PerfMonCollector();
        collector.setIntervalMs(500L);
        assertEquals(500L, collector.getIntervalMs());
        assertEquals("500", collector.getProperty(PerfMonCollector.INTERVAL_PROPERTY).getStringValue());
        PerfMonCollector cloned = (PerfMonCollector) collector.clone();
        assertEquals("loaded clones must retain the interval property", 500L, cloned.getIntervalMs());
        collector.setIntervalMs(10L);
        assertEquals("sub-100ms values are clamped to avoid busy-looping", 100L, collector.getIntervalMs());
    }

    @Test
    public void testNotRunningAgentIsDetectedAndGetsBilingualMessage() throws Exception {
        int closedPort;
        ServerSocket socket = new ServerSocket(0);
        try {
            closedPort = socket.getLocalPort();
        } finally {
            socket.close();
        }
        PerfMonCollector collector = new PerfMonCollector();
        CollectionProperty rows = new CollectionProperty(PerfMonCollector.DATA_PROPERTY, new ArrayList<Object>());
        ArrayList<Object> row = new ArrayList<Object>();
        row.add("127.0.0.1");
        row.add(String.valueOf(closedPort));
        row.add("CPU");
        row.add("combined");
        rows.addItem(row);
        collector.setData(rows);
        List<String> missing = collector.findUnavailableAgents();
        assertEquals(Arrays.asList("127.0.0.1:" + closedPort), missing);
        String message = PerfMonCollector.buildAgentUnavailableMessage(missing);
        assertTrue(message.contains("无法连接 ServerAgent"));
        assertTrue(message.contains("下面这些地址没有启动 PerfMon Agent"));
        assertTrue(message.contains("Cannot connect to ServerAgent"));
        assertTrue(message.contains("is not running at the addresses below"));
        assertTrue(message.contains("本次性能监控未启动"));
        assertTrue(message.contains("Performance monitoring was not started"));
        assertTrue(message.contains("127.0.0.1:" + closedPort));
        assertTrue(message.contains("startAgent.bat --tcp-port 4444"));
        assertTrue(message.contains("无法连接的地址 / Unreachable addresses"));
        assertTrue(message.contains("无法连接 / Cannot connect: 127.0.0.1:" + closedPort));
        assertTrue(message.contains("请把 Host / IP 改为 localhost（或 127.0.0.1）"));
        assertTrue(message.contains("set Host / IP to localhost (or 127.0.0.1)"));
        assertTrue(message.contains("ServerAgent 必须运行在那台机器上"));
        assertTrue(message.contains("ServerAgent must be running on that machine"));
    }
}
