/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.vizualizers;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListMap;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import kg.apc.charting.AbstractGraphRow;
import kg.apc.charting.ChartSettings;
import kg.apc.charting.DateTimeRenderer;
import kg.apc.charting.GraphPanelChart;
import kg.apc.jmeter.JMeterPluginsUtils;
import kg.apc.jmeter.graphs.AbstractOverTimeVisualizer;
import kg.apc.jmeter.graphs.GraphRendererInterface;
import kg.apc.jmeter.gui.ButtonPanelAddCopyRemove;
import kg.apc.jmeter.perfmon.PerfMonCollector;
import kg.apc.jmeter.perfmon.PerfMonSampleResult;
import org.apache.jmeter.gui.util.PowerTableModel;
import org.apache.jmeter.samplers.SampleResult;
import org.apache.jmeter.testelement.TestElement;
import org.apache.jmeter.testelement.property.CollectionProperty;
import org.apache.jmeter.testelement.property.JMeterProperty;
import org.apache.jmeter.testelement.property.NullProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PerfMonGui
        extends AbstractOverTimeVisualizer {

    public static final List<String> metrics = Arrays.asList("CPU", "Memory", "Swap", "Disks I/O", "Network I/O");
    private static final Logger log = LoggerFactory.getLogger(PerfMonGui.class);
    public static final String[] columnIdentifiers = new String[]{
            "Host / IP", "Port", "Metric to collect", "Metric parameter (see help)"
    };
    public static final Class[] columnClasses = new Class[]{
            String.class, String.class, String.class, String.class
    };
    static final int PARAMETER_COLUMN_INDEX = 3;
    static final int LABEL_COLUMN_INDEX = 4;
    static final int COLOR_COLUMN_INDEX = 5;
    static final String COLOR_COLUMN_IDENTIFIER = "Chart Color (click)";

    private static final String[] baseUiColumnIdentifiers = new String[]{
            "Host / IP", "Port", "Metric to collect", "Metric parameter", "Label (optional)", COLOR_COLUMN_IDENTIFIER
    };
    private static final Class[] uiColumnClasses = new Class[]{
            String.class, String.class, String.class, String.class, String.class, String.class
    };
    private static final long[] INTERVAL_OPTIONS_MS = new long[]{500L, 1000L, 2000L, 5000L};
    private static final Color DEFAULT_PICKER_COLOR = new Color(37, 99, 235);

    private PowerTableModel tableModel;
    private JTable grid;
    private JTextArea errorTextArea;
    private JScrollPane errorPane;
    private JMenuItem hideMessagesMenu;
    private JPanel controlsPanel;
    private JComboBox languageBox;
    private JComboBox intervalBox;
    private JButton colorButton;
    private JLabel languageLabel;
    private JLabel intervalLabel;
    private boolean chinese = false;
    private boolean updatingControls = false;
    private boolean hasErrors = false;
    private long selectedIntervalMs = 1000L;
    private boolean adjustingParameter = false;
    private final Map<Integer, String> lastMetricByRow = new LinkedHashMap<Integer, String>();
    private JLabel titleLabel;

    private CategoryChartsTab categoryChartsTab;
    private CategoryChartListPanel categoryListPanel;
    private JLabel emptyChartsHint;
    private final Map<String, CategoryChart> categoryCharts = new LinkedHashMap<String, CategoryChart>();

    private static String[] defaultValues() {
        return new String[]{"localhost", "4444", "CPU", "combined", "", ""};
    }

    public PerfMonGui() {
        super();
        setGranulation(1000);
        graphPanel.getGraphObject().setYAxisLabel("Performance Metrics");
        graphPanel.getGraphObject().getChartSettings().setExpendRows(true);
        chinese = PerfMonLanguage.isChineseDefault();
        installCategoryChartsTab();
        simplifyFilePanel();
        removeUpstreamHelpAndFindTitle();
        applyLanguage();
    }

    @Override
    protected JSettingsPanel createSettingsPanel() {
        // The old settings/rows panels (with their preview and filter controls) are removed.
        return new JSettingsPanel(this, 0);
    }

    @Override
    public String getWikiPage() {
        return "RightSearch-PerfMon";
    }

    @Override
    public String getLabelResource() {
        return getClass().getSimpleName();
    }

    @Override
    public String getStaticLabel() {
        return JMeterPluginsUtils.prefixLabel("PerfMon Metrics Collector — modified by RightSearch for beginners");
    }

    @Override
    protected JPanel getGraphPanelContainer() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel innerTopPanel = new JPanel(new BorderLayout());

        errorPane = new JScrollPane();
        errorPane.setMinimumSize(new Dimension(100, 58));
        errorPane.setPreferredSize(new Dimension(100, 68));

        errorTextArea = new JTextArea();
        errorTextArea.setForeground(new Color(153, 27, 27));
        errorTextArea.setBackground(new Color(254, 242, 242));
        errorTextArea.setEditable(false);
        errorTextArea.setLineWrap(true);
        errorTextArea.setWrapStyleWord(true);
        errorTextArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        errorPane.setBorder(BorderFactory.createLineBorder(new Color(248, 190, 190)));
        errorPane.setViewportView(errorTextArea);

        registerPopup();

        innerTopPanel.add(createConnectionsPanel(), BorderLayout.NORTH);
        innerTopPanel.add(errorPane, BorderLayout.SOUTH);
        innerTopPanel.add(getFilePanel(), BorderLayout.CENTER);

        panel.add(innerTopPanel, BorderLayout.NORTH);
        errorPane.setVisible(false);
        return panel;
    }

    private void addErrorMessage(String msg, long time) {
        errorPane.setVisible(true);
        SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
        StringBuilder text = new StringBuilder();
        if (hasErrors && errorTextArea.getText().length() != 0) {
            text.append(errorTextArea.getText()).append('\n');
        }
        text.append(formatter.format(time)).append(" - ")
                .append(PerfMonErrorFormatter.format(msg));
        errorTextArea.setText(text.toString());
        errorTextArea.setCaretPosition(0);
        hasErrors = true;
        updateGui();
    }

    public void clearErrorMessage() {
        if (errorTextArea != null) {
            errorTextArea.setText("");
        }
        if (errorPane != null) {
            errorPane.setVisible(false);
        }
        hasErrors = false;
    }

    String getErrorMessageForTest() {
        return errorTextArea == null ? "" : errorTextArea.getText();
    }

    boolean hasVisibleErrorForTest() {
        return hasErrors && errorPane != null && errorPane.isVisible();
    }

    private void registerPopup() {
        JPopupMenu popup = new JPopupMenu();
        hideMessagesMenu = new JMenuItem("Hide Error Panel");
        hideMessagesMenu.addActionListener(new HideAction());
        popup.add(hideMessagesMenu);
        errorTextArea.setComponentPopupMenu(popup);
    }

    @Override
    public void clearData() {
        clearErrorMessage();
        super.clearData();
        resetCategoryCharts();
        updateGui();
    }

    private Component createConnectionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Servers to Monitor (ServerAgent must be started, see help)"));
        panel.setPreferredSize(new Dimension(150, 185));
        controlsPanel = panel;

        JPanel optionsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        languageLabel = new JLabel("Language");
        languageBox = new JComboBox(new String[]{"中文", "English"});
        languageBox.setSelectedIndex(PerfMonLanguage.isChineseDefault() ? 0 : 1);
        languageBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (updatingControls) {
                    return;
                }
                setChinese(languageBox.getSelectedIndex() == 0);
            }
        });
        intervalLabel = new JLabel("Refresh interval");
        intervalBox = new JComboBox();
        for (long option : INTERVAL_OPTIONS_MS) {
            intervalBox.addItem(PerfMonLanguage.intervalDisplay(option, PerfMonLanguage.isChineseDefault()));
        }
        intervalBox.setSelectedIndex(indexOfInterval(selectedIntervalMs));
        intervalBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (updatingControls) {
                    return;
                }
                int index = intervalBox.getSelectedIndex();
                if (index >= 0 && index < INTERVAL_OPTIONS_MS.length) {
                    selectedIntervalMs = INTERVAL_OPTIONS_MS[index];
                }
            }
        });
        optionsBar.add(languageLabel);
        optionsBar.add(languageBox);
        optionsBar.add(intervalLabel);
        optionsBar.add(intervalBox);
        panel.add(optionsBar, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(createGrid());
        scroll.setPreferredSize(scroll.getMinimumSize());
        panel.add(scroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(4, 0));
        bottomPanel.add(new ButtonPanelAddCopyRemove(grid, tableModel, defaultValues()), BorderLayout.CENTER);
        JPanel styleButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        colorButton = new JButton("Color");
        colorButton.setToolTipText("Set or reset the line color of the selected row");
        colorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showColorMenu(colorButton);
            }
        });
        styleButtons.add(colorButton);
        bottomPanel.add(styleButtons, BorderLayout.EAST);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void showColorMenu(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem choose = new JMenuItem(PerfMonLanguage.translate("Choose color...", chinese));
        choose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                chooseColorForRow(grid.getSelectedRow());
            }
        });
        JMenuItem auto = new JMenuItem(PerfMonLanguage.translate("Restore automatic color", chinese));
        auto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearColorForRow(grid.getSelectedRow());
            }
        });
        menu.add(choose);
        menu.add(auto);
        menu.show(invoker, 0, invoker.getHeight());
    }

    private JTable createGrid() {
        grid = new JTable();
        createTableModel();
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.setMinimumSize(new Dimension(200, 100));
        grid.getColumnModel().getColumn(0).setPreferredWidth(140);
        grid.getColumnModel().getColumn(1).setPreferredWidth(55);
        grid.getColumnModel().getColumn(2).setPreferredWidth(175);
        grid.getColumnModel().getColumn(3).setPreferredWidth(295);
        grid.getColumnModel().getColumn(4).setPreferredWidth(160);
        grid.getColumnModel().getColumn(5).setPreferredWidth(130);
        grid.getColumnModel().getColumn(2).setCellRenderer(new MetricCellRenderer());
        grid.getColumnModel().getColumn(3).setCellRenderer(new ParameterCellRenderer());
        grid.getColumnModel().getColumn(3).setCellEditor(new ParameterCellEditor());
        grid.getColumnModel().getColumn(4).setCellRenderer(new LabelCellRenderer());
        grid.getColumnModel().getColumn(5).setCellRenderer(new ColorSwatchRenderer());
        grid.getTableHeader().setReorderingAllowed(false);

        JComboBox metricBox = new JComboBox(PerfMonMetricGroups.keys().toArray());
        metricBox.setRenderer(new MetricListRenderer());
        grid.getColumnModel().getColumn(2).setCellEditor(new MetricCellEditor(metricBox));

        tableModel.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                if (adjustingParameter) {
                    return;
                }
                adjustingParameter = true;
                try {
                    for (int row = 0; row < tableModel.getRowCount(); row++) {
                        String metric = stringValue(tableModel.getValueAt(row, 2));
                        String previousMetric = lastMetricByRow.put(row, metric);
                        PerfMonMetricGroups.Category category = categoryForRow(row);
                        String currentParameter = stringValue(tableModel.getValueAt(row, PARAMETER_COLUMN_INDEX));
                        boolean metricChanged = previousMetric != null && !previousMetric.equals(metric);
                        if (metricChanged || (category.hasChoices() && category.findChoice(currentParameter) == null)) {
                            tableModel.setValueAt(category.hasChoices() ? category.defaultParam : "", row, PARAMETER_COLUMN_INDEX);
                        }
                    }
                } finally {
                    adjustingParameter = false;
                }
            }
        });

        grid.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = grid.rowAtPoint(e.getPoint());
                int column = grid.columnAtPoint(e.getPoint());
                if (row >= 0 && column == COLOR_COLUMN_INDEX) {
                    chooseColorForRow(row);
                }
            }
        });
        return grid;
    }

    private void createTableModel() {
        tableModel = new PowerTableModel(translatedColumnTitles(), uiColumnClasses);
        grid.setModel(tableModel);
    }

    private String[] translatedColumnTitles() {
        String[] titles = new String[baseUiColumnIdentifiers.length];
        for (int i = 0; i < titles.length; i++) {
            titles[i] = PerfMonLanguage.translate(baseUiColumnIdentifiers[i], chinese);
        }
        return titles;
    }

    @Override
    public TestElement createTestElement() {
        TestElement te = new PerfMonCollector();
        modifyTestElement(te);
        te.setComment(chinese
                ? "RightSearch 为初学者修改的 PerfMon 插件；监听器顶部有内置使用说明。"
                : "PerfMon plugin modified by RightSearch for beginners; open Help at the top for the built-in guide.");
        return te;
    }

    @Override
    public void modifyTestElement(TestElement te) {
        super.modifyTestElement(te);
        if (grid.isEditing()) {
            grid.getCellEditor().stopCellEditing();
        }
        if (te instanceof PerfMonCollector) {
            PerfMonCollector pmte = (PerfMonCollector) te;
            writeRowsToCollector(pmte);
            pmte.setProperty(PerfMonCollector.UI_LANGUAGE_PROPERTY, chinese ? "zh" : "en");
            pmte.setIntervalMs(selectedIntervalMs);
        }
        super.configureTestElement(te);
    }

    private void writeRowsToCollector(PerfMonCollector pmte) {
        CollectionProperty rows = new CollectionProperty(PerfMonCollector.DATA_PROPERTY, new ArrayList<Object>());
        CollectionProperty colors = new CollectionProperty(PerfMonCollector.COLOR_PROPERTY, new ArrayList<Object>());
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            PerfMonMetricGroups.Category category = categoryForRow(row);
            ArrayList<Object> values = new ArrayList<Object>(4);
            values.add(stringValue(tableModel.getValueAt(row, 0)));
            values.add(stringValue(tableModel.getValueAt(row, 1)));
            values.add(category.metric);
            values.add(buildAgentParams(row, category));
            rows.addItem(values);
            colors.addItem(PerfMonColorSupport.normalize(tableModel.getValueAt(row, COLOR_COLUMN_INDEX)));
        }
        pmte.setData(rows);
        pmte.setProperty(colors);
    }

    @Override
    public void configure(TestElement te) {
        super.configure(te);
        if (!(te instanceof PerfMonCollector)) {
            return;
        }
        PerfMonCollector pmte = (PerfMonCollector) te;
        JMeterProperty perfmonValues = pmte.getMetricSettings();
        if (perfmonValues instanceof CollectionProperty) {
            PowerTableModel legacyModel = new PowerTableModel(columnIdentifiers, columnClasses);
            JMeterPluginsUtils.collectionPropertyToTableModelRows((CollectionProperty) perfmonValues, legacyModel);
            List<String> colors = readColors(pmte);
            lastMetricByRow.clear();
            tableModel.clearData();
            Set<String> seen = new HashSet<String>();
            for (int row = 0; row < legacyModel.getRowCount(); row++) {
                Object[] legacyRow = legacyModel.getRowData(row);
                String host = stringValue(legacyRow[0]);
                String port = stringValue(legacyRow[1]);
                String rawParams = stringValue(legacyRow[3]);
                PerfMonRowParameters.Parsed parsed = PerfMonRowParameters.parse(rawParams);
                PerfMonMetricGroups.Category category = PerfMonMetricGroups.forMetric(stringValue(legacyRow[2]));
                if (category == null) {
                    // JMX/EXEC/TAIL and other advanced families are intentionally not
                    // exposed in this beginner edition. Drop them instead of silently
                    // changing their meaning to another metric family.
                    log.warn("Skipping unsupported PerfMon metric family from an old plan: " + legacyRow[2]);
                    continue;
                }
                PerfMonMetricGroups.Choice choice = category.findChoice(parsed.params);
                if (choice == null) {
                    choice = category.defaultChoice();
                }
                String parameterValue = choice.param;
                String key = host + '\u0000' + port + '\u0000' + category.metric
                        + '\u0000' + parameterValue + '\u0000' + parsed.label;
                if (!seen.add(key)) {
                    continue;
                }
                Object[] rowData = new Object[uiColumnClasses.length];
                rowData[0] = host;
                rowData[1] = port;
                rowData[2] = category.metric;
                rowData[PARAMETER_COLUMN_INDEX] = parameterValue;
                rowData[LABEL_COLUMN_INDEX] = parsed.label;
                rowData[COLOR_COLUMN_INDEX] = row < colors.size() ? colors.get(row) : "";
                tableModel.addRow(rowData);
            }
            tableModel.fireTableDataChanged();
        } else if (perfmonValues instanceof NullProperty) {
            tableModel.clearData();
            log.warn("Received null property instead of collection");
        } else {
            log.warn("Received unexpected metricConnections property: " + perfmonValues);
        }
        JMeterProperty language = pmte.getProperty(PerfMonCollector.UI_LANGUAGE_PROPERTY);
        if (language != null && language.getStringValue() != null && language.getStringValue().length() > 0) {
            chinese = "zh".equalsIgnoreCase(language.getStringValue());
        }
        selectedIntervalMs = pmte.getIntervalMs();
        applyLanguage();
        // Persist healed/converted rows back to the collector so Run without Save
        // already uses valid params instead of the old invalid ones.
        writeRowsToCollector(pmte);
    }

    private static String stringValue(Object value) {
        if (value instanceof JMeterProperty) {
            return ((JMeterProperty) value).getStringValue();
        }
        return value == null ? "" : value.toString();
    }

    private static List<String> readColors(PerfMonCollector collector) {
        List<String> colors = new ArrayList<String>();
        JMeterProperty colorProperty = collector.getProperty(PerfMonCollector.COLOR_PROPERTY);
        if (colorProperty instanceof CollectionProperty) {
            CollectionProperty savedColors = (CollectionProperty) colorProperty;
            for (int index = 0; index < savedColors.size(); index++) {
                colors.add(PerfMonColorSupport.normalize(savedColors.get(index).getStringValue()));
            }
        }
        return colors;
    }

    private PerfMonMetricGroups.Category categoryForRow(int row) {
        PerfMonMetricGroups.Category category = PerfMonMetricGroups.forMetric(
                stringValue(tableModel.getValueAt(row, 2)));
        return category == null ? PerfMonMetricGroups.defaultCategory() : category;
    }

    private PerfMonMetricGroups.Choice choiceForRow(int row, PerfMonMetricGroups.Category category) {
        if (!category.hasChoices()) {
            return null;
        }
        PerfMonMetricGroups.Choice choice = category.findChoice(
                stringValue(tableModel.getValueAt(row, PARAMETER_COLUMN_INDEX)));
        return choice == null ? category.defaultChoice() : choice;
    }

    private String buildAgentParams(int row, PerfMonMetricGroups.Category category) {
        String customLabel = stringValue(tableModel.getValueAt(row, LABEL_COLUMN_INDEX)).trim();
        if (category.hasChoices()) {
            PerfMonMetricGroups.Choice choice = choiceForRow(row, category);
            return PerfMonRowParameters.build(choice.paramsWithUnit(), customLabel, "");
        }
        String raw = stringValue(tableModel.getValueAt(row, PARAMETER_COLUMN_INDEX)).trim();
        return PerfMonRowParameters.build(raw, customLabel, "");
    }

    private String getRowAgentParams(int row) {
        return buildAgentParams(row, categoryForRow(row));
    }

    private String getRowLabel(int row) {
        PerfMonMetricGroups.Category category = categoryForRow(row);
        return PerfMonCollector.buildMetricLabel(
                stringValue(tableModel.getValueAt(row, 0)), category.metric, buildAgentParams(row, category));
    }

    private String unitForRow(int row) {
        PerfMonMetricGroups.Category category = categoryForRow(row);
        if (!category.hasChoices()) {
            return chinese ? "值" : "value";
        }
        return choiceForRow(row, category).unit;
    }

    private String groupKeyForRow(int row) {
        PerfMonMetricGroups.Category category = categoryForRow(row);
        return category.metric + "|" + unitForRow(row);
    }

    private String getLegendBaseLabel(int row) {
        PerfMonMetricGroups.Category category = categoryForRow(row);
        String host = stringValue(tableModel.getValueAt(row, 0)).trim();
        if (host.length() == 0) {
            host = "localhost";
        }
        String custom = stringValue(tableModel.getValueAt(row, LABEL_COLUMN_INDEX)).trim();
        String suffix = custom.length() == 0
                ? (category.hasChoices() ? choiceForRow(row, category).defaultLabel(chinese) : (chinese ? "原曲线" : "Legacy series"))
                : custom;
        return chinese ? host + "（" + suffix + "）" : host + " (" + suffix + ")";
    }

    private String getLegendLabel(int row) {
        String groupKey = groupKeyForRow(row);
        String base = getLegendBaseLabel(row);
        String candidate = base;
        int suffix = 2;
        for (int i = 0; i < row; i++) {
            if (groupKeyForRow(i).equals(groupKey) && getLegendBaseLabel(i).equals(candidate)) {
                candidate = base + " #" + suffix;
                suffix++;
                i = -1;
            }
        }
        return candidate;
    }

    private void chooseColorForRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this,
                    chinese ? "请先选择一个监控行，再设置曲线颜色。" : "Select a row first.",
                    chinese ? "曲线颜色" : "Chart color", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (grid.isEditing()) {
            grid.getCellEditor().stopCellEditing();
        }
        Color current = PerfMonColorSupport.parse(tableModel.getValueAt(row, COLOR_COLUMN_INDEX));
        Color chosen = JColorChooser.showDialog(this,
                chinese ? "选择曲线颜色" : "Select line color",
                current == null ? DEFAULT_PICKER_COLOR : current);
        if (chosen != null) {
            setRowColor(row, PerfMonColorSupport.toHex(chosen));
        }
    }

    private void clearColorForRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this,
                    chinese ? "请先选择一个监控行，再恢复自动配色。" : "Select a row first.",
                    chinese ? "曲线颜色" : "Chart color", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (grid.isEditing()) {
            grid.getCellEditor().stopCellEditing();
        }
        setRowColor(row, "");
    }

    private void setRowColor(int row, String color) {
        tableModel.setValueAt(PerfMonColorSupport.normalize(color), row, COLOR_COLUMN_INDEX);
        applyColorToExistingRow(row);
    }

    private void resetParameterForMetric(int row, String metric) {
        PerfMonMetricGroups.Category category = PerfMonMetricGroups.forMetric(metric);
        if (category == null) {
            category = PerfMonMetricGroups.defaultCategory();
        }
        adjustingParameter = true;
        try {
            tableModel.setValueAt(category.hasChoices() ? category.defaultParam : "", row, PARAMETER_COLUMN_INDEX);
            lastMetricByRow.put(row, category.metric);
        } finally {
            adjustingParameter = false;
        }
    }

    void setMetricForRowForTest(int row, String metric) {
        tableModel.setValueAt(metric, row, 2);
        resetParameterForMetric(row, metric);
    }

    private void applyColorToExistingRow(int row) {
        AbstractGraphRow graphRow = model.get(getRowLabel(row));
        if (graphRow == null) {
            return;
        }
        Color customColor = PerfMonColorSupport.parse(tableModel.getValueAt(row, COLOR_COLUMN_INDEX));
        graphRow.setColor(customColor == null ? colors.getNextColor() : customColor);
        updateGui(null);
    }

    Color getConfiguredColorForLabel(String label) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (getRowLabel(row).equals(label)) {
                Color color = PerfMonColorSupport.parse(tableModel.getValueAt(row, COLOR_COLUMN_INDEX));
                if (color != null) {
                    return color;
                }
            }
        }
        return null;
    }

    PowerTableModel getTableModel() {
        return tableModel;
    }

    JTable getGrid() {
        return grid;
    }

    boolean isChinese() {
        return chinese;
    }

    void setChinese(boolean chinese) {
        if (this.chinese != chinese) {
            this.chinese = chinese;
            applyLanguage();
        }
    }

    long getSelectedIntervalMs() {
        return selectedIntervalMs;
    }

    void setSelectedIntervalMs(long selectedIntervalMs) {
        this.selectedIntervalMs = selectedIntervalMs;
        applyLanguage();
    }

    private void applyLanguage() {
        if (updatingControls) {
            return;
        }
        updatingControls = true;
        try {
            if (languageBox != null) {
                languageBox.setSelectedIndex(chinese ? 0 : 1);
            }
            if (intervalBox != null) {
                intervalBox.removeAllItems();
                for (long option : INTERVAL_OPTIONS_MS) {
                    intervalBox.addItem(PerfMonLanguage.intervalDisplay(option, chinese));
                }
                intervalBox.setSelectedIndex(indexOfInterval(selectedIntervalMs));
            }
            if (controlsPanel != null) {
                PerfMonLanguage.translateTree(this, chinese);
            }
            applyTitleLanguage();
            if (hideMessagesMenu != null) {
                hideMessagesMenu.setText(PerfMonLanguage.translate("Hide Error Panel", chinese));
            }
            if (grid != null && grid.getTableHeader() != null) {
                for (int i = 0; i < baseUiColumnIdentifiers.length; i++) {
                    grid.getColumnModel().getColumn(i).setHeaderValue(
                            PerfMonLanguage.translate(baseUiColumnIdentifiers[i], chinese));
                }
                grid.getTableHeader().repaint();
                grid.repaint();
            }
            if (graphPanel != null) {
                for (int i = 0; i < graphPanel.getTabCount(); i++) {
                    if (graphPanel.getComponentAt(i) == categoryChartsTab) {
                        graphPanel.setTitleAt(i, PerfMonLanguage.translate("Chart", chinese));
                    }
                }
            }
            rebuildCategoryCharts();
            revalidate();
            repaint();
        } finally {
            updatingControls = false;
        }
    }

    private static int indexOfInterval(long ms) {
        for (int i = 0; i < INTERVAL_OPTIONS_MS.length; i++) {
            if (INTERVAL_OPTIONS_MS[i] == ms) {
                return i;
            }
        }
        return 1;
    }

    private void installCategoryChartsTab() {
        for (ChangeListener listener : graphPanel.getChangeListeners()) {
            graphPanel.removeChangeListener(listener);
        }
        graphPanel.removeAll();
        categoryListPanel = new CategoryChartListPanel();
        categoryListPanel.setLayout(new BoxLayout(categoryListPanel, BoxLayout.Y_AXIS));
        categoryListPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        emptyChartsHint = new JLabel(emptyChartsText(), SwingConstants.CENTER);
        emptyChartsHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyChartsHint.setBorder(BorderFactory.createEmptyBorder(30, 10, 30, 10));
        categoryListPanel.add(emptyChartsHint);
        categoryChartsTab = new CategoryChartsTab(categoryListPanel);
        graphPanel.addTab("Chart", categoryChartsTab);
        graphPanel.setTitleAt(0, PerfMonLanguage.translate("Chart", chinese));
        graphPanel.setSelectedIndex(0);
    }

    /** Remove unused ResultCollector options so the mixed-language save dialog never appears. */
    private void simplifyFilePanel() {
        Component filePanel = getFilePanel();
        if (filePanel != null) {
            hideUnusedFilePanelChildren(filePanel);
        }
    }

    private void hideUnusedFilePanelChildren(Component component) {
        if (component instanceof JCheckBox) {
            component.setVisible(false);
        } else if (component instanceof JButton) {
            JButton button = (JButton) component;
            String action = button.getActionCommand();
            String text = button.getText();
            if ("Configure".equalsIgnoreCase(action) || "配置".equals(text)
                    || (text != null && text.toLowerCase(java.util.Locale.ROOT).contains("configur"))) {
                component.setVisible(false);
            }
        } else if (component instanceof JLabel) {
            String text = ((JLabel) component).getText();
            if (text != null && (text.startsWith("Log/Display") || text.contains("日志内容"))) {
                component.setVisible(false);
            }
        }
        if (component instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) component).getComponents()) {
                hideUnusedFilePanelChildren(child);
            }
        }
    }

    private void removeUpstreamHelpAndFindTitle() {
        titleLabel = findLabel(this, "modified by RightSearch", false);
        JLabel originalHelp = findLabel(this, "Help on this plugin", true);
        if (originalHelp != null && originalHelp.getParent() != null) {
            // Remove the upstream help link/icon row entirely: this edition has no
            // separate help or author banner.
            Component helpRow = originalHelp.getParent();
            java.awt.Container owner = helpRow.getParent();
            if (owner != null) {
                owner.remove(helpRow);
            }
        }
        revalidate();
        repaint();
    }

    private static JLabel findLabel(Component root, String needle, boolean exact) {
        if (root instanceof JLabel) {
            String text = ((JLabel) root).getText();
            if (text != null && (exact ? needle.equals(text) : text.contains(needle))) {
                return (JLabel) root;
            }
        }
        if (root instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) root).getComponents()) {
                JLabel found = findLabel(child, needle, exact);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void applyTitleLanguage() {
        if (titleLabel != null) {
            titleLabel.setText(JMeterPluginsUtils.prefixLabel(chinese
                    ? "性能监控 PerfMon Collector — RightSearch 初学者修改版"
                    : "PerfMon Metrics Collector — modified by RightSearch for beginners"));
        }
    }

    private String emptyChartsText() {
        return chinese
                ? "等待采样数据…… 同一类指标的多条曲线会显示在同一张图里，可向下滚动查看其他类别。"
                : "Waiting for samples... Same-metric series are grouped in one chart; scroll for other metric classes.";
    }

    private void resetCategoryCharts() {
        if (categoryListPanel == null) {
            return;
        }
        categoryCharts.clear();
        categoryListPanel.removeAll();
        if (emptyChartsHint == null) {
            emptyChartsHint = new JLabel(emptyChartsText(), SwingConstants.CENTER);
            emptyChartsHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        emptyChartsHint.setText(emptyChartsText());
        categoryListPanel.add(emptyChartsHint);
        categoryListPanel.revalidate();
        categoryListPanel.repaint();
    }

    private void rebuildCategoryCharts() {
        if (categoryListPanel == null) {
            return;
        }
        categoryCharts.clear();
        categoryListPanel.removeAll();
        if (emptyChartsHint == null) {
            emptyChartsHint = new JLabel(emptyChartsText(), SwingConstants.CENTER);
            emptyChartsHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        emptyChartsHint.setText(emptyChartsText());
        categoryListPanel.add(emptyChartsHint);
        for (Map.Entry<String, AbstractGraphRow> entry : new ArrayList<Map.Entry<String, AbstractGraphRow>>(model.entrySet())) {
            addRowToCategoryChart(entry.getKey(), entry.getValue(), false);
        }
        categoryListPanel.revalidate();
        categoryListPanel.repaint();
    }

    private int findConfiguredRowForLabel(String label) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (getRowLabel(row).equals(label)) {
                return row;
            }
        }
        return -1;
    }

    private CategoryChart ensureCategoryChart(PerfMonMetricGroups.Category category, String unit) {
        String groupKey = category.metric + "|" + unit;
        CategoryChart categoryChart = categoryCharts.get(groupKey);
        if (categoryChart != null) {
            return categoryChart;
        }
        GraphPanelChart chart = new GraphPanelChart(false, false);
        ConcurrentSkipListMap<String, AbstractGraphRow> chartRows = new ConcurrentSkipListMap<String, AbstractGraphRow>();
        chart.setRows(chartRows);
        chart.setPrecisionLabel(getGranulation());
        chart.setDisplayPrecision(false);
        chart.setxAxisLabelRenderer(new DateTimeRenderer(DateTimeRenderer.HHMMSS));
        chart.setxAxisLabel(chinese ? "时间" : "Time");
        chart.setYAxisLabel(unit);
        chart.setChartType("%".equals(unit) ? GraphPanelChart.CHART_PERCENTAGE : GraphPanelChart.CHART_DEFAULT);
        ChartSettings settings = chart.getChartSettings();
        settings.setConfigOptimizeYAxis(true);
        settings.setExpendRows(false);
        settings.setDrawGradient(false);
        chart.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED,
                Color.lightGray, Color.darkGray));

        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 213, 226)),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)));
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(7, 9, 2, 11));
        JLabel titleLabel = new JLabel(category.titleForUnit(unit, chinese));
        titleLabel.setFont(titleLabel.getFont().deriveFont(java.awt.Font.BOLD, titleLabel.getFont().getSize2D() + 2f));
        JLabel unitLabel = new JLabel((chinese ? "单位：" : "Unit: ") + unit);
        unitLabel.setForeground(new Color(79, 89, 102));
        header.add(titleLabel, BorderLayout.WEST);
        header.add(unitLabel, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(800, 365));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 365));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (emptyChartsHint != null && emptyChartsHint.getParent() == categoryListPanel) {
            categoryListPanel.remove(emptyChartsHint);
        }
        categoryListPanel.add(card);
        categoryListPanel.add(Box.createVerticalStrut(12));
        categoryChart = new CategoryChart(category, unit, chart, chartRows, card, titleLabel, unitLabel);
        categoryCharts.put(groupKey, categoryChart);
        categoryListPanel.revalidate();
        categoryListPanel.repaint();
        return categoryChart;
    }

    private void addRowToCategoryChart(String sampleLabel, AbstractGraphRow sharedRow, boolean refresh) {
        int rowIndex = findConfiguredRowForLabel(sampleLabel);
        if (rowIndex < 0 || sharedRow == null) {
            return;
        }
        PerfMonMetricGroups.Category category = categoryForRow(rowIndex);
        String unit = unitForRow(rowIndex);
        CategoryChart categoryChart = ensureCategoryChart(category, unit);
        categoryChart.rows.put(getLegendLabel(rowIndex), sharedRow);
        categoryChart.chart.setRows(categoryChart.rows);
        categoryChart.chart.setTestStartTime(relativeStartTime);
        categoryChart.chart.setForcedMinX(relativeStartTime);
        if (refresh) {
            categoryChart.chart.invalidateCache();
            categoryChart.chart.repaint();
        }
    }

    private void addCategorySample(String rowName, AbstractGraphRow sharedRow) {
        addRowToCategoryChart(rowName, sharedRow, true);
    }

    @Override
    public void updateGui() {
        if (categoryCharts != null) {
            for (CategoryChart chart : categoryCharts.values()) {
                chart.chart.invalidateCache();
                chart.chart.repaint();
            }
        }
        super.updateGui();
    }

    @Override
    public void add(SampleResult res) {
        if (res.isSuccessful()) {
            if (isSampleIncluded(res)) {
                if (hasErrors) {
                    clearErrorMessage();
                }
                super.add(res);
                addPerfMonRecord(res.getSampleLabel(), normalizeTime(res.getStartTime()), PerfMonSampleResult.getValue(res));
                updateGui(null);
            }
        } else {
            addErrorMessage(res.getResponseMessage(), res.getStartTime());
        }
    }

    private void addPerfMonRecord(String rowName, long time, double value) {
        AbstractGraphRow row = model.get(rowName);
        Color customColor = getConfiguredColorForLabel(rowName);
        if (row == null) {
            row = getNewRow(model, AbstractGraphRow.ROW_AVERAGES, rowName,
                    AbstractGraphRow.MARKER_SIZE_NONE, false, false, false, true, true);
        }
        if (row != null) {
            if (customColor != null) {
                row.setColor(customColor);
            }
            row.add(time, value);
            addCategorySample(rowName, row);
        }
    }

    int getCategoryChartCountForTest() {
        return categoryCharts.size();
    }

    int getSeriesCountForCategoryForTest(String groupKey) {
        CategoryChart chart = categoryCharts.get(groupKey);
        return chart == null ? 0 : chart.rows.size();
    }

    int getGraphTabCountForTest() {
        return graphPanel.getTabCount();
    }

    String getRowLabelForTest(int row) {
        return getRowLabel(row);
    }

    String getRowAgentParamsForTest(int row) {
        return getRowAgentParams(row);
    }

    String getRowUnitForTest(int row) {
        return unitForRow(row);
    }

    Set<String> getLegendLabelsForCategoryForTest(String groupKey) {
        CategoryChart chart = categoryCharts.get(groupKey);
        return chart == null ? new java.util.LinkedHashSet<String>() : new java.util.LinkedHashSet<String>(chart.rows.keySet());
    }

    String getCategoryTitleForTest(String groupKey) {
        CategoryChart chart = categoryCharts.get(groupKey);
        return chart == null ? "" : chart.titleLabel.getText();
    }

    String getCategoryUnitForTest(String groupKey) {
        CategoryChart chart = categoryCharts.get(groupKey);
        return chart == null ? "" : chart.unit;
    }

    List<String> getGraphTabTitlesForTest() {
        List<String> titles = new ArrayList<String>();
        for (int i = 0; i < graphPanel.getTabCount(); i++) {
            titles.add(graphPanel.getTitleAt(i));
        }
        return titles;
    }

    String getTitleTextForTest() {
        return titleLabel == null ? "" : titleLabel.getText();
    }

    boolean hasHelpOrAuthorRowForTest() {
        return findLabel(this, "Author:", false) != null
                || findLabel(this, "使用说明", false) != null
                || findLabel(this, "Help on this plugin", false) != null;
    }

    private static final class CategoryChart {
        final PerfMonMetricGroups.Category category;
        final String unit;
        final GraphPanelChart chart;
        final ConcurrentSkipListMap<String, AbstractGraphRow> rows;
        final JPanel card;
        final JLabel titleLabel;
        final JLabel unitLabel;

        private CategoryChart(PerfMonMetricGroups.Category category, String unit, GraphPanelChart chart,
                              ConcurrentSkipListMap<String, AbstractGraphRow> rows, JPanel card,
                              JLabel titleLabel, JLabel unitLabel) {
            this.category = category;
            this.unit = unit;
            this.chart = chart;
            this.rows = rows;
            this.card = card;
            this.titleLabel = titleLabel;
            this.unitLabel = unitLabel;
        }
    }

    private final class MetricListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(javax.swing.JList list, Object value,
                                                       int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            PerfMonMetricGroups.Category category = PerfMonMetricGroups.forMetric(String.valueOf(value));
            setText(category == null ? String.valueOf(value) : category.display(chinese));
            return this;
        }
    }

    private final class MetricCellEditor extends DefaultCellEditor {
        private int editRow = -1;
        private String originalMetric = "";

        private MetricCellEditor(JComboBox metricBox) {
            super(metricBox);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            editRow = table.convertRowIndexToModel(row);
            originalMetric = stringValue(value);
            return super.getTableCellEditorComponent(table, value, isSelected, row, column);
        }

        @Override
        public boolean stopCellEditing() {
            boolean stopped = super.stopCellEditing();
            if (stopped && editRow >= 0) {
                String newMetric = stringValue(getCellEditorValue());
                if (!originalMetric.equals(newMetric)) {
                    resetParameterForMetric(editRow, newMetric);
                }
            }
            return stopped;
        }
    }

    private final class MetricCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            PerfMonMetricGroups.Category category = PerfMonMetricGroups.forMetric(String.valueOf(value));
            setText(category == null ? String.valueOf(value) : category.display(chinese));
            return this;
        }
    }

    private final class ParameterCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int modelRow = table.convertRowIndexToModel(row);
            PerfMonMetricGroups.Category category = categoryForRow(modelRow);
            if (category.hasChoices()) {
                PerfMonMetricGroups.Choice choice = category.findChoice(stringValue(value));
                if (choice == null) {
                    choice = category.defaultChoice();
                }
                setText(choice.name(chinese));
            } else {
                String raw = stringValue(value);
                setText(raw.length() == 0 ? (chinese ? "（高级：手动填写原参数）" : "(advanced: raw parameter)") : raw);
            }
            return this;
        }
    }

    private final class ParameterCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JComboBox comboBox;
        private final JTextField textField;
        private PerfMonMetricGroups.Category editingCategory;

        private ParameterCellEditor() {
            comboBox = new JComboBox();
            comboBox.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(javax.swing.JList list, Object value,
                                                               int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    PerfMonMetricGroups.Choice choice = editingCategory == null ? null : editingCategory.findChoice(String.valueOf(value));
                    setText(choice == null ? String.valueOf(value) : choice.name(chinese));
                    return this;
                }
            });
            textField = new JTextField();
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            editingCategory = categoryForRow(table.convertRowIndexToModel(row));
            if (editingCategory.hasChoices()) {
                comboBox.removeAllItems();
                for (PerfMonMetricGroups.Choice choice : editingCategory.choices) {
                    comboBox.addItem(choice.param);
                }
                PerfMonMetricGroups.Choice current = editingCategory.findChoice(stringValue(value));
                comboBox.setSelectedItem(current == null ? editingCategory.defaultParam : current.param);
                return comboBox;
            }
            textField.setText(stringValue(value));
            return textField;
        }

        @Override
        public Object getCellEditorValue() {
            if (editingCategory != null && editingCategory.hasChoices()) {
                return comboBox.getSelectedItem() == null ? editingCategory.defaultParam : comboBox.getSelectedItem().toString();
            }
            return textField.getText();
        }
    }

    private final class LabelCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String label = stringValue(value).trim();
            if (label.length() == 0) {
                int modelRow = table.convertRowIndexToModel(row);
                PerfMonMetricGroups.Category category = categoryForRow(modelRow);
                String defaultLabel = category.hasChoices()
                        ? choiceForRow(modelRow, category).defaultLabel(chinese)
                        : (chinese ? "原曲线" : "Legacy series");
                setText((chinese ? "默认：" : "Default: ") + defaultLabel);
                if (!isSelected) {
                    setForeground(new Color(105, 112, 125));
                }
            }
            return this;
        }
    }

    private final class ColorSwatchRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            Color color = PerfMonColorSupport.parse(value);
            if (color == null) {
                label.setText(chinese ? "自动" : "Auto");
                label.setIcon(null);
                label.setToolTipText(chinese ? "自动配色。点击选择自定义颜色。"
                        : "Automatic color. Click to choose a custom color.");
            } else {
                label.setText(PerfMonColorSupport.toHex(color));
                label.setIcon(new ColorSwatchIcon(color));
                label.setToolTipText(chinese ? "自定义曲线颜色。点击修改。"
                        : "Custom chart line color. Click to change.");
            }
            return label;
        }
    }

    private static final class ColorSwatchIcon implements Icon {
        private final Color color;

        private ColorSwatchIcon(Color color) {
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics copy = graphics.create();
            try {
                copy.setColor(color);
                copy.fillRoundRect(x, y, 15, 13, 4, 4);
                copy.setColor(color.darker());
                copy.drawRoundRect(x, y, 14, 12, 4, 4);
            } finally {
                copy.dispose();
            }
        }
    }

    private static final class CategoryChartListPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(800, 420);
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(48, visibleRect.height - 24);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static final class CategoryChartsTab extends JScrollPane implements GraphRendererInterface {
        private final JPanel unusedGraphContainer = new JPanel();

        private CategoryChartsTab(CategoryChartListPanel content) {
            super(content, VERTICAL_SCROLLBAR_AS_NEEDED, HORIZONTAL_SCROLLBAR_NEVER);
            getVerticalScrollBar().setUnitIncrement(24);
            setBorder(null);
        }

        @Override
        public JPanel getGraphDisplayPanel() {
            return unusedGraphContainer;
        }

        @Override
        public boolean isPreview() {
            return false;
        }
    }

    private class HideAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            errorPane.setVisible(false);
            updateGui();
        }
    }
}
