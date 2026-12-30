/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.vizualizers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Beginner-friendly metric catalog. Only the common original PerfMon metric
 * families and the measurements that are useful for ordinary performance tests
 * are exposed. Units are automatic and never chosen by the user.
 */
final class PerfMonMetricGroups {

    static final class Choice {
        final String param;
        final String zhName;
        final String enName;
        final String unit;
        final String unitParam;
        final boolean percent;

        Choice(String param, String zhName, String enName, String unit, String unitParam, boolean percent) {
            this.param = param;
            this.zhName = zhName;
            this.enName = enName;
            this.unit = unit;
            this.unitParam = unitParam;
            this.percent = percent;
        }

        String name(boolean chinese) {
            return chinese ? zhName : enName;
        }

        String defaultLabel(boolean chinese) {
            String name = name(chinese);
            int paren = name.indexOf('（');
            if (paren < 0) {
                paren = name.indexOf(" (");
            }
            if (paren > 0) {
                name = name.substring(0, paren);
            }
            name = name.trim();
            for (String prefix : new String[]{"CPU ", "Memory ", "Swap ", "Disk ", "Network ", "TCP "}) {
                if (name.startsWith(prefix)) {
                    name = name.substring(prefix.length()).trim();
                    break;
                }
            }
            if (!chinese && name.length() > 0) {
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }
            return name;
        }

        String paramsWithUnit() {
            return unitParam.length() == 0 ? param : param + ":unit=" + unitParam;
        }
    }

    static final class Category {
        final String metric;
        final String zhDisplay;
        final String enDisplay;
        final List<Choice> choices;
        final String defaultParam;

        Category(String metric, String zhDisplay, String enDisplay, List<Choice> choices, String defaultParam) {
            this.metric = metric;
            this.zhDisplay = zhDisplay;
            this.enDisplay = enDisplay;
            this.choices = Collections.unmodifiableList(new ArrayList<Choice>(choices));
            this.defaultParam = defaultParam;
        }

        String display(boolean chinese) {
            return chinese ? zhDisplay : enDisplay;
        }

        boolean hasChoices() {
            return choices != null && !choices.isEmpty();
        }

        Choice defaultChoice() {
            return findChoice(defaultParam);
        }

        Choice findChoice(String param) {
            if (param == null) {
                return null;
            }
            for (Choice choice : choices) {
                if (choice.param.equalsIgnoreCase(param.trim())) {
                    return choice;
                }
            }
            return null;
        }

        String titleForUnit(String unit, boolean chinese) {
            if ("CPU".equals(metric)) {
                return chinese ? "CPU 使用率" : "CPU usage";
            }
            if ("Memory".equals(metric)) {
                return chinese ? ("%".equals(unit) ? "Memory 内存使用率" : "Memory 内存容量")
                        : ("%".equals(unit) ? "Memory usage" : "Memory capacity");
            }
            if ("Swap".equals(metric)) {
                return chinese ? "Swap 交换空间" : "Swap usage";
            }
            if ("Disks I/O".equals(metric)) {
                return chinese ? "Disks I/O 磁盘吞吐" : "Disks I/O throughput";
            }
            if ("Network I/O".equals(metric)) {
                return chinese ? "Network I/O 网络流量" : "Network I/O throughput";
            }
            if ("TCP".equals(metric)) {
                return chinese ? "TCP 连接数" : "TCP connections";
            }
            return chinese ? zhDisplay : enDisplay;
        }
    }

    private static final List<Category> CATEGORIES;
    private static final List<String> KEYS;

    private static Choice c(String param, String zh, String en, String unit, String unitParam, boolean percent) {
        return new Choice(param, zh, en, unit, unitParam, percent);
    }

    static {
        List<Category> categories = new ArrayList<Category>();

        List<Choice> cpu = new ArrayList<Choice>();
        cpu.add(c("combined", "CPU 使用率（%）", "CPU usage (%)", "%", "", true));
        cpu.add(c("idle", "CPU 空闲率（%）", "CPU idle (%)", "%", "", true));
        categories.add(new Category("CPU", "CPU（处理器）", "CPU", cpu, "combined"));

        List<Choice> memory = new ArrayList<Choice>();
        memory.add(c("usedperc", "内存使用率（%）", "Memory used (%)", "%", "", true));
        memory.add(c("used", "内存已用量（GB）", "Memory used (GB)", "GB", "gb", false));
        categories.add(new Category("Memory", "Memory（内存）", "Memory", memory, "usedperc"));

        List<Choice> swap = new ArrayList<Choice>();
        swap.add(c("used", "已用交换空间（GB）", "Swap used (GB)", "GB", "gb", false));
        categories.add(new Category("Swap", "Swap（交换空间）", "Swap", swap, "used"));

        List<Choice> disk = new ArrayList<Choice>();
        disk.add(c("readbytes", "磁盘读取速率（MB/s）", "Disk read rate (MB/s)", "MB/s", "mb", false));
        disk.add(c("writebytes", "磁盘写入速率（MB/s）", "Disk write rate (MB/s)", "MB/s", "mb", false));
        categories.add(new Category("Disks I/O", "Disks I/O（磁盘）", "Disks I/O", disk, "readbytes"));

        List<Choice> network = new ArrayList<Choice>();
        network.add(c("bytesrecv", "网络接收速率（MB/s）", "Network receive rate (MB/s)", "MB/s", "mb", false));
        network.add(c("bytessent", "网络发送速率（MB/s）", "Network send rate (MB/s)", "MB/s", "mb", false));
        categories.add(new Category("Network I/O", "Network I/O（网络）", "Network I/O", network, "bytesrecv"));

        List<Choice> tcp = new ArrayList<Choice>();
        tcp.add(c("estab", "TCP 已建立连接数", "TCP established connections", "个", "", false));
        tcp.add(c("close_wait", "TCP 等待关闭连接数", "TCP close-wait connections", "个", "", false));
        categories.add(new Category("TCP", "TCP（连接）", "TCP", tcp, "estab"));

        CATEGORIES = Collections.unmodifiableList(categories);
        List<String> keys = new ArrayList<String>();
        for (Category category : CATEGORIES) {
            keys.add(category.metric);
        }
        KEYS = Collections.unmodifiableList(keys);
    }

    private PerfMonMetricGroups() {
    }

    static List<Category> all() {
        return CATEGORIES;
    }

    static List<String> keys() {
        return KEYS;
    }

    static Category forMetric(String metric) {
        if (metric == null) {
            return null;
        }
        String normalized = normalizeMetric(metric);
        for (Category category : CATEGORIES) {
            if (category.metric.equalsIgnoreCase(normalized)) {
                return category;
            }
        }
        return null;
    }

    static String normalizeMetric(String metric) {
        if (metric == null) {
            return "";
        }
        String lower = metric.trim().toLowerCase(Locale.ROOT);
        if (lower.startsWith("cpu")) {
            return "CPU";
        }
        if (lower.startsWith("memory") || metric.contains("内存")) {
            return "Memory";
        }
        if (lower.startsWith("swap") || metric.contains("交换")) {
            return "Swap";
        }
        if (lower.startsWith("disk") || metric.contains("磁盘")) {
            return "Disks I/O";
        }
        if (lower.startsWith("network") || metric.contains("网络")) {
            return "Network I/O";
        }
        if (lower.startsWith("tcp")) {
            return "TCP";
        }
        return metric.trim();
    }

    static Category defaultCategory() {
        return CATEGORIES.get(0);
    }
}
