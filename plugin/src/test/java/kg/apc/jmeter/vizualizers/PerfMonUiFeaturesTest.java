/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.vizualizers;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListMap;
import kg.apc.charting.AbstractGraphRow;
import kg.apc.emulators.TestJMeterUtils;
import kg.apc.jmeter.perfmon.PerfMonCollector;
import kg.apc.jmeter.perfmon.PerfMonSampleResult;
import org.apache.jmeter.gui.util.PowerTableModel;
import org.apache.jmeter.testelement.property.CollectionProperty;
import org.apache.jmeter.testelement.property.JMeterProperty;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class PerfMonUiFeaturesTest {

    private static class TestablePerfMonGui extends PerfMonGui {
        ConcurrentSkipListMap<String, AbstractGraphRow> rows() {
            return model;
        }
    }

    @BeforeClass
    public static void setUpClass() throws Exception {
        TestJMeterUtils.createJmeterEnv();
    }

    @Test
    public void testOriginalMetricFamiliesAndBeginnerMeasurementsArePresent() {
        assertEquals(Arrays.asList("CPU", "Memory", "Swap", "Disks I/O", "Network I/O", "TCP"),
                PerfMonMetricGroups.keys());
        PerfMonMetricGroups.Category cpu = PerfMonMetricGroups.forMetric("CPU");
        PerfMonMetricGroups.Category memory = PerfMonMetricGroups.forMetric("Memory");
        PerfMonMetricGroups.Category swap = PerfMonMetricGroups.forMetric("Swap");
        PerfMonMetricGroups.Category disk = PerfMonMetricGroups.forMetric("Disks I/O");
        PerfMonMetricGroups.Category network = PerfMonMetricGroups.forMetric("Network I/O");
        PerfMonMetricGroups.Category tcp = PerfMonMetricGroups.forMetric("TCP");
        assertEquals(2, cpu.choices.size());
        assertEquals(2, memory.choices.size());
        assertEquals(1, swap.choices.size());
        assertEquals(2, disk.choices.size());
        assertEquals(2, network.choices.size());
        assertEquals(2, tcp.choices.size());
        for (String name : new String[]{"combined", "idle"}) {
            assertNotNull(cpu.findChoice(name));
        }
        for (String name : new String[]{"usedperc", "used"}) {
            assertNotNull(memory.findChoice(name));
        }
        for (String name : new String[]{"readbytes", "writebytes"}) {
            assertNotNull(disk.findChoice(name));
        }
        for (String name : new String[]{"bytesrecv", "bytessent"}) {
            assertNotNull(network.findChoice(name));
        }
        for (String name : new String[]{"estab", "close_wait"}) {
            assertNotNull(tcp.findChoice(name));
        }
        // Deliberately removed from the beginner UI.
        for (String name : new String[]{"system", "user", "iowait", "irq", "nice", "softirq", "stolen"}) {
            assertNull(cpu.findChoice(name));
        }
        assertNull(network.findChoice("speed"));
        assertNull(network.findChoice("rxdrops"));
        assertNull(PerfMonMetricGroups.forMetric("JMX"));
        assertNull(PerfMonMetricGroups.forMetric("EXEC"));
        assertNull(PerfMonMetricGroups.forMetric("TAIL"));
        assertEquals("%", cpu.defaultChoice().unit);
        assertEquals("%", memory.defaultChoice().unit);
        assertEquals("GB", memory.findChoice("used").unit);
        assertEquals("MB/s", disk.findChoice("readbytes").unit);
        assertEquals("MB/s", network.findChoice("bytesrecv").unit);
        assertEquals("个", tcp.defaultChoice().unit);
        assertEquals("used:unit=gb", memory.findChoice("used").paramsWithUnit());
    }

    @Test
    public void testSixColumnConfigurationPersistsMetricParameterLabelAndColor() {
        TestablePerfMonGui gui = new TestablePerfMonGui();
        gui.setChinese(true);
        gui.setSelectedIntervalMs(500L);
        assertEquals(6, gui.getTableModel().getColumnCount());
        assertEquals("主机 / IP", header(gui, 0));
        assertEquals("端口", header(gui, 1));
        assertEquals("监控指标", header(gui, 2));
        assertEquals("指标参数", header(gui, 3));
        assertEquals("曲线标签（可不填）", header(gui, 4));
        assertEquals("曲线颜色（点击）", header(gui, 5));
        gui.getTableModel().addRow(new Object[]{"192.0.2.1", "4444", "CPU", "combined", "", "#2563EB"});
        gui.getTableModel().addRow(new Object[]{"192.0.2.1", "4444", "Memory", "used", "内存容量", "#16A34A"});
        PerfMonCollector collector = new PerfMonCollector();
        gui.modifyTestElement(collector);

        CollectionProperty rows = (CollectionProperty) collector.getMetricSettings();
        CollectionProperty colors = (CollectionProperty) collector.getProperty(PerfMonCollector.COLOR_PROPERTY);
        assertEquals(2, rows.size());
        assertEquals(4, ((List<?>) rows.get(0).getObjectValue()).size());
        assertEquals("CPU", stringField(rows, 0, 2));
        assertEquals("combined", stringField(rows, 0, 3));
        assertEquals("Memory", stringField(rows, 1, 2));
        assertEquals("used:unit=gb:label=内存容量", stringField(rows, 1, 3));
        assertEquals("#2563EB", colors.get(0).getStringValue());
        assertEquals("#16A34A", colors.get(1).getStringValue());
        assertEquals("zh", collector.getProperty(PerfMonCollector.UI_LANGUAGE_PROPERTY).getStringValue());
        assertEquals(500L, collector.getIntervalMs());

        TestablePerfMonGui loaded = new TestablePerfMonGui();
        loaded.setChinese(false);
        loaded.configure(collector);
        assertTrue(loaded.isChinese());
        assertEquals(500L, loaded.getSelectedIntervalMs());
        assertEquals("CPU", loaded.getTableModel().getValueAt(0, 2));
        assertEquals("combined", loaded.getTableModel().getValueAt(0, 3));
        assertEquals("Memory", loaded.getTableModel().getValueAt(1, 2));
        assertEquals("used", loaded.getTableModel().getValueAt(1, 3));
        assertEquals("内存容量", loaded.getTableModel().getValueAt(1, 4));
        assertEquals("#16A34A", loaded.getTableModel().getValueAt(1, 5));
        assertEquals("主机 / IP", header(loaded, 0));
    }

    @Test
    public void testBrokenLegacyMemoryRowIsAutoHealedAndWrittenBackForRun() {
        PerfMonCollector collector = new PerfMonCollector();
        CollectionProperty rows = new CollectionProperty(PerfMonCollector.DATA_PROPERTY, new ArrayList<Object>());
        addLegacyRow(rows, "localhost", "4444", "Memory", "只能怪:label=中国");
        addLegacyRow(rows, "localhost", "4444", "CPU", "unit=mb");
        addLegacyRow(rows, "localhost", "4444", "Network I/O", "unit=mb");
        addLegacyRow(rows, "localhost", "4444", "CPU", "unit=mb");
        addLegacyRow(rows, "localhost", "4444", "Memory", "label=90:unit=mb");
        collector.setData(rows);
        CollectionProperty colors = new CollectionProperty(PerfMonCollector.COLOR_PROPERTY, new ArrayList<Object>());
        for (String color : new String[]{"#8A5E5D", "#536EA9", "#F61B05", "#8BA1D3", "#2563EB"}) {
            colors.addItem(color);
        }
        collector.setProperty(colors);

        TestablePerfMonGui gui = new TestablePerfMonGui();
        gui.configure(collector);
        PowerTableModel model = gui.getTableModel();
        assertEquals("duplicate CPU row is removed; invalid Memory parameter is healed", 4, model.getRowCount());
        assertEquals("Memory", model.getValueAt(0, 2));
        assertEquals("usedperc", model.getValueAt(0, 3));
        assertEquals("中国", model.getValueAt(0, 4));
        assertEquals("CPU", model.getValueAt(1, 2));
        assertEquals("combined", model.getValueAt(1, 3));
        assertEquals("Network I/O", model.getValueAt(2, 2));
        assertEquals("bytesrecv", model.getValueAt(2, 3));
        assertEquals("Memory", model.getValueAt(3, 2));
        assertEquals("usedperc", model.getValueAt(3, 3));
        assertEquals("90", model.getValueAt(3, 4));

        CollectionProperty healedInCollector = (CollectionProperty) collector.getMetricSettings();
        assertEquals("configure() must write healed rows back for Run without Save", 4, healedInCollector.size());
        assertEquals("usedperc:label=中国", stringField(healedInCollector, 0, 3));
        assertEquals("combined", stringField(healedInCollector, 1, 3));
        assertEquals("bytesrecv:unit=mb", stringField(healedInCollector, 2, 3));
        CollectionProperty healedColors = (CollectionProperty) collector.getProperty(PerfMonCollector.COLOR_PROPERTY);
        assertEquals("colors must be remapped after duplicate removal", 4, healedColors.size());
        assertEquals("#8A5E5D", healedColors.get(0).getStringValue());
        assertEquals("#2563EB", healedColors.get(3).getStringValue());

        startCollecting(gui);
        String healedMemoryLabel = gui.getRowLabelForTest(0);
        assertEquals("localhost Memory 中国", healedMemoryLabel);
        addSuccessful(gui, healedMemoryLabel, 55.5d);
        assertNotNull(gui.rows().get(healedMemoryLabel));
        assertEquals(55.5d, gui.rows().get(healedMemoryLabel).getElement(firstElementTime(gui.rows().get(healedMemoryLabel))).getValue(), 0.001d);
        assertEquals(1, gui.getCategoryChartCountForTest());
        assertEquals(new HashSet<String>(Arrays.asList("localhost（中国）")),
                gui.getLegendLabelsForCategoryForTest("Memory|%"));
    }

    @Test
    public void testLegacyUnitsAreNormalizedToAutomaticStandardUnits() {
        PerfMonCollector collector = new PerfMonCollector();
        CollectionProperty rows = new CollectionProperty(PerfMonCollector.DATA_PROPERTY, new ArrayList<Object>());
        addLegacyRow(rows, "host", "4444", "Memory", "used:unit=mb:label=已用");
        addLegacyRow(rows, "host", "4444", "Disks I/O", "readbytes:unit=kb:label=读取");
        addLegacyRow(rows, "host", "4444", "Network I/O", "bytesrecv:unit=kb:label=接收");
        collector.setData(rows);

        TestablePerfMonGui gui = new TestablePerfMonGui();
        gui.configure(collector);
        assertEquals("Memory", gui.getTableModel().getValueAt(0, 2));
        assertEquals("used", gui.getTableModel().getValueAt(0, 3));
        assertEquals("GB", gui.getRowUnitForTest(0));
        assertEquals("used:unit=gb:label=已用", gui.getRowAgentParamsForTest(0));
        assertEquals("readbytes", gui.getTableModel().getValueAt(1, 3));
        assertEquals("MB/s", gui.getRowUnitForTest(1));
        assertEquals("readbytes:unit=mb:label=读取", gui.getRowAgentParamsForTest(1));
        assertEquals("bytesrecv", gui.getTableModel().getValueAt(2, 3));
        assertEquals("MB/s", gui.getRowUnitForTest(2));
        assertEquals("bytesrecv:unit=mb:label=接收", gui.getRowAgentParamsForTest(2));
    }

    @Test
    public void testOriginalSubMetricsOfSameFamilyShareAChartAndAreShortInLegend() {
        TestablePerfMonGui gui = new TestablePerfMonGui();
        gui.setChinese(true);
        startCollecting(gui);
        gui.getTableModel().addRow(new Object[]{"localhost", "4444", "CPU", "combined", "总使用率", "#2563EB"});
        gui.getTableModel().addRow(new Object[]{"localhost", "4444", "CPU", "idle", "空闲率", "#16A34A"});
        gui.getTableModel().addRow(new Object[]{"localhost", "4444", "Memory", "usedperc", "", "#D97706"});
        gui.getTableModel().addRow(new Object[]{"192.0.2.10", "4444", "Memory", "used", "已用", "#7C3AED"});
        String cpuUsed = gui.getRowLabelForTest(0);
        String cpuIdle = gui.getRowLabelForTest(1);
        String memoryUsage = gui.getRowLabelForTest(2);
        String memoryCapacity = gui.getRowLabelForTest(3);

        addSuccessful(gui, cpuUsed, 25.0d);
        addSuccessful(gui, cpuIdle, 70.0d);
        addSuccessful(gui, memoryUsage, 48.0d);
        addSuccessful(gui, memoryCapacity, 12.5d);
        addSuccessful(gui, cpuUsed, 31.0d);

        assertEquals(3, gui.getCategoryChartCountForTest());
        assertEquals(2, gui.getSeriesCountForCategoryForTest("CPU|%"));
        assertEquals(1, gui.getSeriesCountForCategoryForTest("Memory|%"));
        assertEquals(1, gui.getSeriesCountForCategoryForTest("Memory|GB"));
        assertEquals(new HashSet<String>(Arrays.asList("localhost（总使用率）", "localhost（空闲率）")),
                gui.getLegendLabelsForCategoryForTest("CPU|%"));
        assertEquals(new HashSet<String>(Arrays.asList("localhost（内存使用率）")),
                gui.getLegendLabelsForCategoryForTest("Memory|%"));
        assertEquals(new HashSet<String>(Arrays.asList("192.0.2.10（已用）")),
                gui.getLegendLabelsForCategoryForTest("Memory|GB"));
        assertEquals("CPU 使用率", gui.getCategoryTitleForTest("CPU|%"));
        assertEquals("%", gui.getCategoryUnitForTest("CPU|%"));
        assertEquals("Memory 内存使用率", gui.getCategoryTitleForTest("Memory|%"));
        assertEquals("Memory 内存容量", gui.getCategoryTitleForTest("Memory|GB"));
        assertEquals("GB", gui.getCategoryUnitForTest("Memory|GB"));
        assertEquals(new Color(37, 99, 235), gui.rows().get(cpuUsed).getColor());
        assertEquals(2, gui.rows().get(cpuUsed).size());
        gui.clearData();
        assertEquals(0, gui.getCategoryChartCountForTest());
    }

    @Test
    public void testBilingualSwitchUpdatesHeadersOriginalNamesChartTitlesAndLegends() {
        TestablePerfMonGui gui = new TestablePerfMonGui();
        gui.setChinese(true);
        startCollecting(gui);
        gui.getTableModel().addRow(new Object[]{"localhost", "4444", "CPU", "combined", "", ""});
        addSuccessful(gui, gui.getRowLabelForTest(0), 20.0d);
        assertEquals("监控指标", header(gui, 2));
        assertEquals("指标参数", header(gui, 3));
        assertEquals("CPU（处理器）", PerfMonMetricGroups.forMetric("CPU").display(true));
        assertEquals("CPU 使用率", gui.getCategoryTitleForTest("CPU|%"));
        assertEquals(new HashSet<String>(Arrays.asList("localhost（使用率）")),
                gui.getLegendLabelsForCategoryForTest("CPU|%"));
        assertEquals(Arrays.asList("图表"), gui.getGraphTabTitlesForTest());

        gui.setChinese(false);
        assertEquals("Metric to collect", header(gui, 2));
        assertEquals("Metric parameter", header(gui, 3));
        assertEquals("Label (optional)", header(gui, 4));
        assertEquals("CPU", PerfMonMetricGroups.forMetric("CPU").display(false));
        assertEquals("CPU usage", gui.getCategoryTitleForTest("CPU|%"));
        assertEquals(new HashSet<String>(Arrays.asList("localhost (Usage)")),
                gui.getLegendLabelsForCategoryForTest("CPU|%"));
        assertEquals(Arrays.asList("Chart"), gui.getGraphTabTitlesForTest());
        assertEquals("CPU usage (%)", PerfMonMetricGroups.forMetric("CPU").findChoice("combined").name(false));
    }

    @Test
    public void testChangingMetricFamilyResetsParameterToOriginalDefault() {
        TestablePerfMonGui gui = new TestablePerfMonGui();
        gui.getTableModel().addRow(new Object[]{"localhost", "4444", "CPU", "combined", "", ""});
        gui.setMetricForRowForTest(0, "Memory");
        assertEquals("usedperc", gui.getTableModel().getValueAt(0, 3));
        gui.setMetricForRowForTest(0, "Network I/O");
        assertEquals("bytesrecv", gui.getTableModel().getValueAt(0, 3));
        gui.setMetricForRowForTest(0, "TCP");
        assertEquals("estab", gui.getTableModel().getValueAt(0, 3));
        gui.setMetricForRowForTest(0, "Swap");
        assertEquals("used", gui.getTableModel().getValueAt(0, 3));
        gui.setMetricForRowForTest(0, "Disks I/O");
        assertEquals("readbytes", gui.getTableModel().getValueAt(0, 3));
    }

    @Test
    public void testRightSearchTitleOnlyWithoutHelpOrAuthorRow() {
        TestablePerfMonGui gui = new TestablePerfMonGui();
        assertTrue(gui.getStaticLabel().contains("modified by RightSearch for beginners"));
        assertFalse("the removed help/author row must not exist", gui.hasHelpOrAuthorRowForTest());
        gui.setChinese(true);
        assertTrue(gui.getTitleTextForTest().contains("RightSearch 初学者修改版"));
        assertTrue(gui.getTitleTextForTest().contains("性能监控"));
        assertFalse("help/author row remains removed in Chinese mode", gui.hasHelpOrAuthorRowForTest());
        gui.setChinese(false);
        assertTrue(gui.getTitleTextForTest().contains("modified by RightSearch for beginners"));
        assertFalse("help/author row remains removed in English mode", gui.hasHelpOrAuthorRowForTest());
    }

    @Test
    public void testRemovedAdvancedFamiliesAreSkippedInsteadOfBecomingCpu() {
        PerfMonCollector collector = new PerfMonCollector();
        CollectionProperty rows = new CollectionProperty(PerfMonCollector.DATA_PROPERTY, new ArrayList<Object>());
        addLegacyRow(rows, "localhost", "4444", "CPU", "combined");
        addLegacyRow(rows, "localhost", "4444", "JMX", "url=service:jmx:rmi:///jndi/rmi://localhost:4711/jmxrmi");
        addLegacyRow(rows, "localhost", "4444", "EXEC", "cmd:/c:echo 1");
        addLegacyRow(rows, "localhost", "4444", "Network I/O", "rxdrops");
        collector.setData(rows);
        TestablePerfMonGui gui = new TestablePerfMonGui();
        gui.configure(collector);
        PowerTableModel model = gui.getTableModel();
        assertEquals("JMX/EXEC are dropped; CPU and Network remain", 2, model.getRowCount());
        assertEquals("CPU", model.getValueAt(0, 2));
        assertEquals("combined", model.getValueAt(0, 3));
        assertEquals("Network I/O", model.getValueAt(1, 2));
        assertEquals("dropped network counter falls back to the common receive rate", "bytesrecv", model.getValueAt(1, 3));
    }

    @Test
    public void testFriendlyErrorsAreBilingualAndClearAutomaticallyWhenDataReturns() {
        TestablePerfMonGui gui = new TestablePerfMonGui();
        startCollecting(gui);
        gui.getTableModel().addRow(new Object[]{"localhost", "4444", "CPU", "combined", "", "#2563EB"});
        PerfMonSampleResult failed = new PerfMonSampleResult();
        failed.setSuccessful(false);
        failed.setResponseMessage("java.net.UnknownHostException: bad-agent-host");
        gui.add(failed);
        String message = gui.getErrorMessageForTest();
        assertTrue(message.contains("无法解析主机名"));
        assertTrue(message.contains("Cannot resolve the host name"));
        assertTrue(message.contains("UnknownHostException"));
        assertTrue(gui.hasVisibleErrorForTest());

        addSuccessful(gui, gui.getRowLabelForTest(0), 12.5d);
        assertEquals("stale error must disappear after a successful sample", "", gui.getErrorMessageForTest());
        assertFalse(gui.hasVisibleErrorForTest());
        assertEquals(1, gui.getCategoryChartCountForTest());
    }

    @Test
    public void testCommonErrorsHaveChineseAndEnglishGuidance() {
        String refused = PerfMonErrorFormatter.format("java.io.IOException: Agent is unreachable via TCP");
        assertTrue(refused.contains("无法连接 ServerAgent"));
        assertTrue(refused.contains("Cannot connect to ServerAgent"));
        String timeout = PerfMonErrorFormatter.format("java.net.SocketTimeoutException: Read timed out");
        assertTrue(timeout.contains("超时"));
        assertTrue(timeout.contains("timed out"));
        String generic = PerfMonErrorFormatter.format("something unexpected");
        assertTrue(generic.contains("采集失败"));
        assertTrue(generic.contains("Collection failed"));
    }

    @Test
    public void testRowParameterSplitAndRoundTrip() {
        PerfMonRowParameters.Parsed parsed = PerfMonRowParameters.parse("usedperc:label=内存使用率\\:百分比:unit=kb");
        assertEquals("usedperc", parsed.params);
        assertEquals("内存使用率:百分比", parsed.label);
        assertEquals("KB", parsed.unit);
        assertEquals("usedperc:label=内存使用率\\:百分比:unit=kb",
                PerfMonRowParameters.build(parsed.params, parsed.label, parsed.unit));
        PerfMonRowParameters.Parsed large = PerfMonRowParameters.parse("used:unit=gb");
        assertEquals("used", large.params);
        assertEquals("GB", large.unit);
        assertEquals("used:unit=gb", PerfMonRowParameters.build(large.params, large.label, large.unit));
    }

    @Test
    public void testColorParsingAcceptsOnlySixDigitHex() {
        assertEquals("#FF00AA", PerfMonColorSupport.normalize("ff00aa"));
        assertEquals("#12ABEF", PerfMonColorSupport.normalize(" #12abef "));
        assertEquals("", PerfMonColorSupport.normalize("red"));
        assertEquals("", PerfMonColorSupport.normalize("#fff"));
        assertEquals("", PerfMonColorSupport.normalize(null));
        assertEquals(new Color(18, 171, 239), PerfMonColorSupport.parse("#12abef"));
        assertEquals("#000000", PerfMonColorSupport.toHex(Color.BLACK));
    }

    private static void startCollecting(TestablePerfMonGui gui) {
        gui.setUpFiltering(new PerfMonCollector());
    }

    private static void addSuccessful(TestablePerfMonGui gui, String label, double value) {
        TimedResult sample = new TimedResult();
        sample.setSampleLabel(label);
        sample.setTimes(nextSampleTime, nextSampleTime + (long) (value * 1000d));
        nextSampleTime += 1000L;
        sample.setSuccessful(true);
        gui.add(sample);
    }

    private static long nextSampleTime = System.currentTimeMillis();

    private static final class TimedResult extends PerfMonSampleResult {
        void setTimes(long start, long end) {
            super.setStartTime(start);
            super.setEndTime(end);
        }
    }

    private static long firstElementTime(AbstractGraphRow row) {
        return ((Long) row.iterator().next().getKey()).longValue();
    }

    private static String header(TestablePerfMonGui gui, int column) {
        return String.valueOf(gui.getGrid().getColumnModel().getColumn(column).getHeaderValue());
    }

    private static void addLegacyRow(CollectionProperty rows, String host, String port, String metric, String params) {
        ArrayList<Object> row = new ArrayList<Object>();
        row.add(host);
        row.add(port);
        row.add(metric);
        row.add(params);
        rows.addItem(row);
    }

    private static String stringField(CollectionProperty rows, int row, int field) {
        List<?> fields = (List<?>) rows.get(row).getObjectValue();
        Object value = fields.get(field);
        return value instanceof JMeterProperty
                ? ((JMeterProperty) value).getStringValue()
                : String.valueOf(value);
    }
}
