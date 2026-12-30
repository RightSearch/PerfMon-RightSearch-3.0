/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.vizualizers;

import java.awt.Component;
import java.awt.Container;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

/**
 * Small bilingual dictionary for the PerfMon client UI. Test-plan data stays canonical
 * English metric names; only visible controls, headers and messages are translated.
 */
final class PerfMonLanguage {

    private static final Map<String, String> EN_TO_ZH = new HashMap<String, String>();
    private static final Map<String, String> ZH_TO_EN = new HashMap<String, String>();

    private PerfMonLanguage() {
    }

    private static void pair(String english, String chinese) {
        EN_TO_ZH.put(english, chinese);
        ZH_TO_EN.put(chinese, english);
    }

    static {
        // Main configuration panel and new controls
        pair("Host / IP", "主机 / IP");
        pair("Servers to Monitor (ServerAgent must be started, see help)", "监控的服务器（需先启动 ServerAgent，见帮助）");
        pair("Port", "端口");
        pair("Metric to collect", "监控指标");
        pair("Metric", "监控项目");
        pair("Metric parameter (see help)", "指标参数");
        pair("Metric parameter", "指标参数");
        pair("Label (optional)", "曲线标签（可不填）");
        pair("Label", "曲线标签");
        pair("Unit", "单位");
        pair("Chart Color (click)", "曲线颜色（点击）");
        pair("Add Row", "添加行");
        pair("Copy Row", "复制行");
        pair("Delete Row", "删除行");
        pair("Color", "曲线颜色");
        pair("Auto Color", "自动配色");
        pair("Choose color...", "选择颜色…");
        pair("Restore automatic color", "恢复自动配色");
        pair("Set or reset the line color of the selected row", "设置或恢复选中行的曲线颜色");
        pair("Choose a standard metric; units are fixed automatically.", "请选择标准监控项目；单位会自动匹配。");
        pair("Templates", "常用模板");
        pair("Parameter Helper", "参数助手");
        pair("Refresh interval", "刷新间隔");
        pair("Language", "语言");
        pair("Chart", "图表");
        pair("Rows", "曲线");
        pair("Settings", "设置");
        pair("Separate Charts", "分图");
        pair("Hide Error Panel", "隐藏错误面板");
        pair("Select line color", "选择曲线颜色");
        pair("Auto", "自动");
        pair("Clear data", "清除数据");
        pair("(default)", "（默认）");

        // Parameter helper static controls
        pair("Additional Metrics", "更多指标");
        pair("CPU Cores", "CPU 核心");
        pair("Custom Exec Command", "自定义 EXEC 命令");
        pair("Custom Tail Command", "自定义 TAIL 命令");
        pair("Filesystem Filter", "文件系统筛选");
        pair("JMX Connection Parameters", "JMX 连接参数");
        pair("Metric Label", "曲线标签");
        pair("Metric Unit", "指标单位");
        pair("Network Interface Filter", "网卡筛选");
        pair("Primary Metrics", "主要指标");
        pair("Process Identification", "进程选择");
        pair("Scope", "采集范围");
        pair("All Cores (default)", "全部核心（默认）");
        pair("All", "全部");
        pair("Apply", "应用");
        pair("Cancel", "取消");
        pair("Chart label name (if empty, will be 'Metric parameter' value):", "曲线显示名称（留空则使用指标参数）：");
        pair("Command to run:", "要执行的命令：");
        pair("Custom CPU Index (0 based)", "自定义 CPU 序号（从 0 开始）");
        pair("Help", "帮助");
        pair("Host:", "主机：");
        pair("If no host/port specified, local to agent on port 4711", "未填写主机/端口时，默认连接 Agent 本机的 4711 端口");
        pair("Password:", "密码：");
        pair("Path of the file to tail:", "要跟踪的文件路径：");
        pair("Per Process", "按进程");
        pair("Port:", "端口：");
        pair("Process ID", "进程 ID");
        pair("Process Name", "进程名");
        pair("PTQL Query", "PTQL 查询");
        pair("Quick help:", "快速帮助：");
        pair("Retrieve metric from agent in:", "从 Agent 获取指标时使用的单位：");
        pair("User:", "用户名：");
        pair("Bytes (b)", "字节 (B)");
        pair("Kilobytes (Kb)", "千字节 (KB)");
        pair("Megabytes (Mb)", "兆字节 (MB)");
        pair("Host", "主机");
    }

    static boolean isChineseDefault() {
        return Locale.getDefault().getLanguage().toLowerCase(Locale.ROOT).startsWith("zh");
    }

    static String translate(String text, boolean chinese) {
        if (text == null) {
            return null;
        }
        String translated = chinese ? EN_TO_ZH.get(text) : ZH_TO_EN.get(text);
        return translated == null ? text : translated;
    }

    static void translateTree(Component component, boolean chinese) {
        if (component == null) {
            return;
        }
        if (component instanceof JLabel) {
            JLabel label = (JLabel) component;
            label.setText(translate(label.getText(), chinese));
        } else if (component instanceof AbstractButton) {
            AbstractButton button = (AbstractButton) component;
            button.setText(translate(button.getText(), chinese));
        }
        if (component instanceof javax.swing.JComponent) {
            javax.swing.JComponent swing = (javax.swing.JComponent) component;
            if (swing.getToolTipText() != null) {
                swing.setToolTipText(translate(swing.getToolTipText(), chinese));
            }
        }
        if (component instanceof JPanel) {
            Border border = ((JPanel) component).getBorder();
            if (border instanceof TitledBorder) {
                TitledBorder titled = (TitledBorder) border;
                titled.setTitle(translate(titled.getTitle(), chinese));
            }
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                translateTree(child, chinese);
            }
        }
    }

    static String metricDisplay(String metric, boolean chinese) {
        if (!chinese || metric == null) {
            return metric;
        }
        if ("CPU".equals(metric)) {
            return "CPU（处理器）";
        }
        if ("Memory".equals(metric)) {
            return "Memory（内存）";
        }
        if ("Swap".equals(metric)) {
            return "Swap（交换空间）";
        }
        if ("Disks I/O".equals(metric)) {
            return "Disks I/O（磁盘读写）";
        }
        if ("Network I/O".equals(metric)) {
            return "Network I/O（网络流量）";
        }
        if ("TCP".equals(metric)) {
            return "TCP（连接状态）";
        }
        if ("JMX".equals(metric)) {
            return "JMX（Java 监控）";
        }
        if ("EXEC".equals(metric)) {
            return "EXEC（自定义命令）";
        }
        if ("TAIL".equals(metric)) {
            return "TAIL（跟踪文件）";
        }
        return metric;
    }

    static String intervalDisplay(long intervalMs, boolean chinese) {
        if (intervalMs % 1000L == 0L) {
            long seconds = intervalMs / 1000L;
            return seconds + (chinese ? " 秒" : " s");
        }
        return String.format(Locale.ROOT, "%.1f%s", intervalMs / 1000d, chinese ? " 秒" : " s");
    }
}
