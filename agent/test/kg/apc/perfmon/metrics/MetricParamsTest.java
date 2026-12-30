/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import oshi.software.os.OperatingSystem;
import oshi.software.os.OSProcess;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Tests for common and OSHI-specific parameter parsing.
 *
 * <p>These tests use an in-memory process list because enumerating every real process
 * on Windows is expensive. Real-OSHI integration tests live in the metric test classes.</p>
 */
public class MetricParamsTest extends TestCase {

    private static final OSProcess JAVA_0 = OshiTestDoubles.process(
            100, "java", "C:\\Program Files\\Java\\bin\\java.exe", "java -jar app.jar");
    private static final OSProcess JAVA_1 = OshiTestDoubles.process(
            200, "java", "C:\\other\\java.exe", "java -version");
    private static final OSProcess NOTES = OshiTestDoubles.process(
            300, "notes", "C:\\Tools\\notes.exe", "notes --open");
    private static final OshiMetrics METRICS = OshiTestDoubles.metrics(
            Arrays.asList(JAVA_0, JAVA_1, NOTES));
    private static final OperatingSystem OPERATING_SYSTEM = METRICS.getOperatingSystem();

    public MetricParamsTest(String testName) {
        super(testName);
    }

    public static Test suite() {
        return new TestSuite(MetricParamsTest.class);
    }

    public void testCreateFromString_ptqlNumeric() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("ptql=Pid.Pid.gt=150", METRICS);
        assertEquals(200, result.PID);
    }

    public void testCreateFromString_ptqlAndMultipleClauses() {
        MetricParamsOshi result = MetricParamsOshi.createFromString(
                "ptql=State.Name.eq=JAVA,Pid.Pid.lt=150", METRICS);
        assertEquals(100, result.PID);
    }

    public void testCreateFromString_ptqlStringOperators() {
        assertEquals(100, MetricParamsOshi.createFromString("ptql=State.Name.sw=jav", METRICS).PID);
        assertEquals(300, MetricParamsOshi.createFromString("ptql=State.Name.ct=ote", METRICS).PID);
        assertEquals(-1, MetricParamsOshi.createFromString("ptql=State.Name.ew=python", METRICS).PID);
        assertEquals(300, MetricParamsOshi.createFromString("ptql=State.Name.re=^not", METRICS).PID);
    }

    public void testCreateFromString_ptqlUnsupported() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("ptql=Something.Unknown.eq=1", METRICS);
        assertEquals(-1, result.PID);
    }

    public void testCreateFromString_nameUsesZeroBasedMatchIndex() {
        MetricParamsOshi first = MetricParamsOshi.createFromString("name=java#0", METRICS);
        MetricParamsOshi second = MetricParamsOshi.createFromString("name=java#1", METRICS);
        assertEquals(100, first.PID);
        assertEquals(200, second.PID);
        assertEquals(-1, MetricParamsOshi.createFromString("name=java#2", METRICS).PID);
    }

    public void testCreateFromString_nameWithExeAndCaseInsensitivePath() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("name=JAVA.EXE#1", METRICS);
        assertEquals(200, result.PID);
        OSProcess matched = OPERATING_SYSTEM.getProcess((int) result.PID);
        assertNotNull(matched);
        assertTrue(matched.getPath().toLowerCase().endsWith("java.exe"));
    }

    public void testCreateFromString_missingProcess() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("name=this-process-name-does-not-exist#0", METRICS);
        assertEquals(-1, result.PID);
        assertEquals(-1, MetricParamsOshi.createFromString("name=java#-1", METRICS).PID);
    }

    public void testCreateFromString_escaping() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("exec:testcolon\\:attr:next", METRICS);
        assertEquals("exec", result.params[0]);
        assertEquals("testcolon:attr", result.params[1]);
        assertEquals("next", result.params[2]);
    }

    public void testCreateFromString_escaping_issue101() {
        MetricParamsOshi result = MetricParamsOshi.createFromString(
                "exec:/bin/sh:-c:wget http\\://localhost\\:8000", METRICS);
        assertEquals("exec", result.params[0]);
        assertEquals("/bin/sh", result.params[1]);
        assertEquals("-c", result.params[2]);
        assertEquals("wget http://localhost:8000", result.params[3]);
    }

    public void testCreateFromString_multicore() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("core=1", METRICS);
        assertEquals(1, result.coreID);
    }

    public void testCreateFromString_invalidCoreDoesNotThrow() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("core=not-a-number", METRICS);
        assertEquals(Integer.MIN_VALUE, result.coreID);
    }

    public void testCreateFromString_diskSelectors() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("used:fs=C\\::disk=0", METRICS);
        assertEquals("C:", result.fs);
        assertEquals("0", result.disk);
        assertEquals("used", result.type);
    }

    public void testCreateFromString() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("pid=4242", METRICS);
        assertEquals(4242, result.PID);
    }

    public void testCreateFromString_unknownProcessPidDoesNotThrow() {
        MetricParamsOshi result = MetricParamsOshi.createFromString("pid=999999", METRICS);
        assertEquals(999999, result.PID);
        assertNull(result.getProcessSnapshot());
    }

    public void testLogAvailableProcesses() {
        MetricParamsOshi.logAvailableProcesses(METRICS);
    }

    public void testParseParams() {
        String metricParams = "";
        MetricParams inst = MetricParams.createFromString(metricParams);
        MetricParams.parseParams(metricParams, inst);
    }

    public void testPopulateParams() {
        String token = "";
        List params = new LinkedList();
        MetricParams instance = new MetricParams();
        instance.populateParams(token, params);
    }

    public void testTokenizeString() {
        String metricParams = "";
        StringTokenizer result = MetricParams.tokenizeString(metricParams);
        assertEquals(0, result.countTokens());
    }

    public void testJoin() {
        StringBuffer buff = new StringBuffer();
        Object[] array = {"a", "b"};
        String result = MetricParams.join(buff, array, "");
        assertEquals("ab", result);
    }

    public void testGetLabel() {
        MetricParams instance = new MetricParams();
        assertEquals("", instance.getLabel());
    }

    public void testGetUnit() {
        MetricParams instance = new MetricParams();
        assertEquals("", instance.getUnit());
    }

    public void testGetParamValue() {
        String token = "";
        String result = MetricParams.getParamValue(token);
        assertEquals("", result);
    }
}
