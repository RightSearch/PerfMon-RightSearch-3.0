/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.perfmon;

import kg.apc.jmeter.JMeterPluginsUtils;
import kg.apc.jmeter.vizualizers.CorrectedResultCollector;
import kg.apc.perfmon.PerfMonMetricGetter;
import kg.apc.perfmon.client.Transport;
import kg.apc.perfmon.client.TransportFactory;
import kg.apc.perfmon.metrics.MetricParams;
import org.apache.jmeter.gui.GuiPackage;
import org.apache.jmeter.samplers.SampleEvent;
import org.apache.jmeter.samplers.SampleSaveConfiguration;
import org.apache.jmeter.testelement.property.CollectionProperty;
import org.apache.jmeter.testelement.property.JMeterProperty;
import org.apache.jmeter.util.JMeterUtils;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.awt.GraphicsEnvironment;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class PerfMonCollector extends CorrectedResultCollector implements Runnable, PerfMonSampleGenerator {
    private static boolean autoGenerateFiles = false;
    private static final String PERFMON = "PerfMon";
    private static final Logger log = LoggerFactory.getLogger(PerfMonCollector.class);
    public static final String DATA_PROPERTY = "metricConnections";
    public static final String COLOR_PROPERTY = "metricColors";
    public static final String UI_LANGUAGE_PROPERTY = "uiLanguage";
    public static final String INTERVAL_PROPERTY = "intervalMs";
    private long intervalMs;
    private Thread workerThread = null;
    private Map<Object, PerfMonAgentConnector> connectors = new ConcurrentHashMap<>();
    private HashMap<String, Long> oldValues = new HashMap<>();
    private static String autoFileBaseName = null;
    private static int counter = 0;
    private static final LinkedList<String> filesList = new LinkedList<>();
    private static String workerHost = null;

    static {
        autoGenerateFiles = (JMeterUtils.getPropDefault("forcePerfmonFile", "false")).trim().equalsIgnoreCase("true");
    }

    private static synchronized String getAutoFileName() {
        String ret = "";
        counter++;
        if (autoFileBaseName == null) {
            Calendar now = Calendar.getInstance();
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd-HHmmss");
            autoFileBaseName = "perfMon_" + formatter.format(now.getTime());
        }
        ret = ret + autoFileBaseName;
        if (counter > 1) {
            ret = ret + "_" + counter;
        }
        ret = ret + ".csv";

        return ret;
    }

    public PerfMonCollector() {
        intervalMs = normalizeIntervalMs(JMeterUtils.getPropDefault("jmeterPlugin.perfmon.interval", 1000L));
    }

    public void setIntervalMs(long intervalMs) {
        this.intervalMs = normalizeIntervalMs(intervalMs);
        setProperty(INTERVAL_PROPERTY, this.intervalMs);
    }

    public long getIntervalMs() {
        JMeterProperty intervalProperty = getProperty(INTERVAL_PROPERTY);
        if (intervalProperty != null && intervalProperty.getStringValue() != null
                && intervalProperty.getStringValue().trim().length() > 0) {
            try {
                intervalMs = normalizeIntervalMs(Long.parseLong(intervalProperty.getStringValue().trim()));
            } catch (NumberFormatException ex) {
                log.warn("Invalid stored refresh interval: " + intervalProperty.getStringValue());
            }
        }
        return intervalMs;
    }

    private static long normalizeIntervalMs(long intervalMs) {
        return Math.max(100L, intervalMs);
    }

    public void setData(CollectionProperty rows) {
        setProperty(rows);
    }

    public JMeterProperty getMetricSettings() {
        return getProperty(DATA_PROPERTY);
    }

    public void sampleOccurred(SampleEvent event) {
        // just dropping regular test samples
    }

    @Override
    public synchronized void run() {
        // JMX loading fills properties directly, so synchronize the working field first.
        intervalMs = getIntervalMs();
        while (true) {
            processConnectors();
            try {
                this.wait(intervalMs);
            } catch (InterruptedException ex) {
                log.debug("Monitoring thread was interrupted", ex);
                break;
            }
        }
    }

    //ensure we start only on one host (if multiple slaves)
    private synchronized static boolean isWorkingHost(String host) {
        if (workerHost == null) {
            workerHost = host;
            return true;
        } else {
            return host.equals(workerHost);
        }
    }

    @Override
    public void testStarted(String host) {
        if (!isWorkingHost(host)) {
            return;
        }

        // Tell beginners clearly when the Agent is not running, before any error
        // samples or Java stack traces can appear. GUI runs get a dialog;
        // command-line runs get a bilingual message on stdout.
        List<String> unavailableAgents = findUnavailableAgents();
        if (!unavailableAgents.isEmpty()) {
            notifyAgentUnavailable(unavailableAgents);
            return;
        }

        //ensure the data will be saved
        if (getProperty(FILENAME) == null || getProperty(FILENAME).getStringValue().trim().length() == 0) {
            if (autoGenerateFiles) {
                setupSaving(getAutoFileName());
            } else {
                try {
                    File tmpFile = File.createTempFile("perfmon_", ".jtl");
                    tmpFile.delete(); // required to have CSV header
                    setupSaving(tmpFile.getAbsolutePath());
                } catch (IOException ex) {
                    log.info("PerfMon metrics will not be recorded! Please run the test with -JforcePerfmonFile=true", ex);
                }
            }
        }

        log.debug("PerfMon metrics will be stored in " + getPropertyAsString(FILENAME));
        if (!getSaveConfig().saveAsXml() && getSaveConfig().saveFieldNames()) {
            filesList.add(getPropertyAsString(FILENAME));
        } else {
            log.warn("Perfmon file saving setting is not CSV with header line: " + getPropertyAsString(FILENAME));
        }
        initiateConnectors();

        workerThread = new Thread(this);
        workerThread.start();

        super.testStarted(host);
    }

    List<String> findUnavailableAgents() {
        List<String> unavailable = new ArrayList<String>();
        JMeterProperty prop = getMetricSettings();
        if (!(prop instanceof CollectionProperty)) {
            return unavailable;
        }
        CollectionProperty rows = (CollectionProperty) prop;
        Set<String> checked = new LinkedHashSet<String>();
        for (int i = 0; i < rows.size(); i++) {
            Object val = rows.get(i).getObjectValue();
            if (!(val instanceof List)) {
                continue;
            }
            List<?> row = (List<?>) val;
            if (row.size() < 2) {
                continue;
            }
            String host = propertyText(row.get(0)).trim();
            int port;
            try {
                port = Integer.parseInt(propertyText(row.get(1)).trim());
            } catch (NumberFormatException ex) {
                port = 4444;
            }
            if (host.length() == 0) {
                host = "localhost";
            }
            if (port <= 0) {
                port = 4444;
            }
            String endpoint = host + ":" + port;
            if (!checked.add(endpoint)) {
                continue;
            }
            Socket socket = new Socket();
            try {
                socket.connect(new InetSocketAddress(host, port), 800);
            } catch (IOException ex) {
                unavailable.add(endpoint);
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }
        return unavailable;
    }

    private static String propertyText(Object value) {
        if (value instanceof JMeterProperty) {
            return ((JMeterProperty) value).getStringValue();
        }
        return value == null ? "" : value.toString();
    }

    public static String buildAgentUnavailableMessage(List<String> endpoints) {
        StringBuilder message = new StringBuilder();
        message.append("【中文】无法连接 ServerAgent：下面这些地址没有启动 PerfMon Agent。\n");
        message.append("请先启动 ServerAgent（例如运行 startAgent.bat --tcp-port 4444），然后重新运行测试。本次性能监控未启动。\n");
        message.append("[English] Cannot connect to ServerAgent: the PerfMon Agent is not running at the addresses below.\n");
        message.append("Please start ServerAgent first (for example: startAgent.bat --tcp-port 4444), then run the test again. Performance monitoring was not started for this run.\n\n");
        message.append("无法连接的地址 / Unreachable addresses:\n");
        for (String endpoint : endpoints) {
            message.append("  • 无法连接 / Cannot connect: ").append(endpoint).append('\n');
        }
        message.append("\n");
        message.append("【中文】如果正在监控本机：请把 Host / IP 改为 localhost（或 127.0.0.1），并确认本机的 ServerAgent 已启动。\n");
        message.append("如果正在监控远程机器（例如上面列出的 IP）：ServerAgent 必须运行在那台机器上，并确认那台机器的防火墙允许该 TCP 端口；只在当前电脑启动 Agent 不能采集另一台机器的指标。\n");
        message.append("[English] If monitoring this computer: set Host / IP to localhost (or 127.0.0.1) and make sure ServerAgent is running on this computer.\n");
        message.append("If monitoring a remote machine (for example, the IP listed above): ServerAgent must be running on that machine and its firewall must allow the TCP port. Starting the Agent only on this computer cannot collect another machine's metrics.\n");
        return message.toString().trim();
    }

    private void notifyAgentUnavailable(List<String> endpoints) {
        final String message = buildAgentUnavailableMessage(endpoints);
        log.warn(message);
        boolean gui = GuiPackage.getInstance() != null && !GraphicsEnvironment.isHeadless();
        if (gui) {
            Runnable show = new Runnable() {
                @Override
                public void run() {
                    JOptionPane.showMessageDialog(
                            GuiPackage.getInstance() == null ? null : GuiPackage.getInstance().getMainFrame(),
                            message,
                            "PerfMon — ServerAgent 未启动或无法连接 / ServerAgent is not running or unreachable",
                            JOptionPane.WARNING_MESSAGE);
                }
            };
            if (SwingUtilities.isEventDispatchThread()) {
                show.run();
            } else {
                SwingUtilities.invokeLater(show);
            }
        } else {
            System.out.println();
            System.out.println(message);
            System.out.flush();
        }
    }

    private void setupSaving(String fileName) {
        SampleSaveConfiguration config = getSaveConfig();
        JMeterPluginsUtils.doBestCSVSetup(config);
        setSaveConfig(config);
        setFilename(fileName);
        log.info("PerfMon metrics will be stored in " + new File(fileName).getAbsolutePath());
    }

    @Override
    public void testEnded(String host) {
        if (workerThread == null) {
            // testStarted may have returned early after showing the "Agent not
            // running" warning; release the working-host lock for the next run.
            workerHost = null;
            return;
        }
        workerHost = null;
        workerThread.interrupt();
        shutdownConnectors();

        //reset autoFileName for next test run
        autoFileBaseName = null;
        counter = 0;
        super.testEnded(host);
    }

    private void initiateConnectors() {
        oldValues.clear();
        JMeterProperty prop = getMetricSettings();
        connectors.clear();
        if (!(prop instanceof CollectionProperty)) {
            log.warn("Got unexpected property: " + prop);
            return;
        }
        CollectionProperty rows = (CollectionProperty) prop;

        for (int i = 0; i < rows.size(); i++) {
            Object val = rows.get(i).getObjectValue();
            if (val instanceof ArrayList) {
                ArrayList<JMeterProperty> row = (ArrayList<JMeterProperty>) val;
                String host = row.get(0).getStringValue();
                int port = row.get(1).getIntValue();
                String metric = row.get(2).getStringValue();
                String params = row.get(3).getStringValue();
                initiateConnector(host, port, i, metric, params);
            }
        }

        for (Object key : connectors.keySet()) {
            try {
                connectors.get(key).connect();
            } catch (IOException ex) {
                log.error("Error connecting to agent", ex);
                connectors.put(key, new UnavailableAgentConnector(ex));
            }
        }
    }

    private void initiateConnector(String host, int port, int index, String metric, String params) {
        InetSocketAddress addr = new InetSocketAddress(host, port);
        String stringKey = addr.toString() + "#" + index;

        // handle label parameter
        MetricParams paramsParsed = MetricParams.createFromString(params);
        String label = buildMetricLabel(host, metric, params, paramsParsed);
        if (!paramsParsed.getLabel().isEmpty()) {

            String[] tokens = params.split("(?<!\\\\)" + PerfMonMetricGetter.DVOETOCHIE);

            params = "";

            for (String token : tokens) {
                if (!token.startsWith("label=")) {
                    if (params.length() != 0) {
                        params = params + PerfMonMetricGetter.DVOETOCHIE;
                    }
                    params = params + token;
                }
            }
        }

        try {
            if (connectors.containsKey(addr)) {
                connectors.get(addr).addMetric(metric, params, label);
            } else {
                PerfMonAgentConnector connector = getConnector(host, port);
                connector.addMetric(metric, params, label);
                connectors.put(addr, connector);
            }
        } catch (IOException e) {
            log.error("Problems creating connector", e);
            connectors.put(stringKey, new UnavailableAgentConnector(e));
        }
    }

    /**
     * Builds the chart/sample label for one UI row. The GUI uses the same method when
     * mapping a saved row color to the chart series, so both sides always agree.
     */
    public static String buildMetricLabel(String host, String metric, String params) {
        return buildMetricLabel(host, metric, params, MetricParams.createFromString(params));
    }

    private static String buildMetricLabel(String host, String metric, String params, MetricParams paramsParsed) {
        String labelHostname = host;
        String useHostnameProp = JMeterUtils.getProperty("jmeterPlugin.perfmon.label.useHostname");
        if (useHostnameProp != null && Boolean.parseBoolean(useHostnameProp)) {
            labelHostname = JMeterPluginsUtils.getShortHostname(host);
        }
        if (paramsParsed.getLabel().isEmpty()) {
            String label = labelHostname + " " + metric;
            if (!params.isEmpty()) {
                label = label + " " + params;
            }
            return label;
        }
        return labelHostname + " " + metric + " " + paramsParsed.getLabel();
    }

    protected PerfMonAgentConnector getConnector(String host, int port) throws IOException {
        log.debug("Trying new connector");
        SocketAddress addr = new InetSocketAddress(host, port);
        Transport transport;
        try {
            transport = TransportFactory.TCPInstance(addr);
            if (!transport.test()) {
                throw new IOException("Agent is unreachable via TCP");
            }
        } catch (IOException e) {
            log.info("Can't connect TCP transport for host: " + addr.toString(), e);
            boolean useUDP = JMeterUtils.getPropDefault("jmeterPlugin.perfmon.useUDP", false);
            if (!useUDP) {
                throw e;
            } else {
                try {
                    log.debug("Connecting UDP");
                    transport = TransportFactory.UDPInstance(addr);
                    if (!transport.test()) {
                        throw new IOException("Agent is unreachable via UDP");
                    }
                } catch (IOException ex) {
                    log.info("Can't connect UDP transport for host: " + addr.toString(), ex);
                    throw ex;
                }
            }
        }
        NewAgentConnector conn = new NewAgentConnector();
        conn.setTransport(transport);
        // testStarted() initialises connectors before the worker thread starts. Read
        // the persisted property here as well, otherwise a JMX-loaded 0.5s interval
        // would only be applied to the client loop while the first Agent command
        // still carried the constructor's default one-second value.
        intervalMs = getIntervalMs();
        configureInterval(transport, intervalMs);
        return conn;
    }

    private static void configureInterval(Transport transport, long intervalMs) throws IOException {
        if (intervalMs % 1000L == 0L) {
            // Keep the original integer-second command for compatibility with old Agents.
            transport.setInterval(intervalMs / 1000L);
        } else {
            // New Agents accept fractional seconds (for example 0.5) for sub-second refresh.
            String seconds = BigDecimal.valueOf(intervalMs, 3).stripTrailingZeros().toPlainString();
            transport.writeln("interval:" + seconds);
        }
    }

    private void shutdownConnectors() {
        log.debug("Shutting down connectors");
        Iterator<Object> it = connectors.keySet().iterator();
        while (it.hasNext()) {
            Object key = it.next();
            final PerfMonAgentConnector conn = connectors.get(key);
            log.debug("Shutting down " + conn.toString());
            //Fix ConcurrentModificationException if more than one host
            //connectors.remove(key);
            it.remove();
            conn.disconnect();
        }
    }

    private void processConnectors() {
        for (Object key : connectors.keySet()) {
            PerfMonAgentConnector connector = connectors.get(key);
            try {
                connector.generateSamples(this);
            } catch (IOException e) {
                log.error(e.getMessage());
                connectors.put(key, new UnavailableAgentConnector(e));
            }
        }
    }

    //need floating point precision for memory and cpu
    @Override
    public void generateSample(double value, String label) {
        PerfMonSampleResult res = new PerfMonSampleResult();
        res.setSampleLabel(label);
        res.setValue(value);
        res.setSuccessful(true);
        SampleEvent e = new SampleEvent(res, PERFMON);
        super.sampleOccurred(e);
    }

    @Override
    public void generateErrorSample(String label, String errorMsg) {
        PerfMonSampleResult res = new PerfMonSampleResult();
        res.setSampleLabel(label);
        res.setValue(-1L);
        res.setResponseMessage(errorMsg);
        res.setSuccessful(false);
        SampleEvent e = new SampleEvent(res, PERFMON);
        super.sampleOccurred(e);
        log.error("Perfmon plugin error: " + errorMsg);
    }

    @Override
    public void generate2Samples(long[] values, String label1, String label2) {
        generate2Samples(values, label1, label2, 1d);
    }

    //float precision required for net io
    @Override
    public void generate2Samples(long[] values, String label1, String label2, double dividingFactor) {
        if (oldValues.containsKey(label1) && oldValues.containsKey(label2)) {
            generateSample(((double) (values[0] - oldValues.get(label1))) / dividingFactor, label1);
            generateSample(((double) (values[1] - oldValues.get(label2))) / dividingFactor, label2);
        }
        oldValues.put(label1, values[0]);
        oldValues.put(label2, values[1]);
    }

    public static LinkedList<String> getFiles() {
        return filesList;
    }

    public static void clearFiles() {
        filesList.clear();
    }
}
