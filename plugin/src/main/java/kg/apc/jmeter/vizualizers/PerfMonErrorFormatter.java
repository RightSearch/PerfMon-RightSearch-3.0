/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.vizualizers;

import java.util.Locale;

/**
 * Turns common technical collection errors into a short bilingual explanation for
 * beginners, while preserving the original exception text for troubleshooting.
 */
final class PerfMonErrorFormatter {

    private PerfMonErrorFormatter() {
    }

    static String format(String rawMessage) {
        String raw = rawMessage == null ? "" : rawMessage.trim();
        String lower = raw.toLowerCase(Locale.ROOT);
        String zh;
        String en;
        if (lower.length() == 0) {
            zh = "采集器返回了错误，但没有附带详细信息。请查看 jmeter.log 或 ServerAgent 日志。";
            en = "The collector reported an error without details. Check jmeter.log or the ServerAgent log.";
        } else if (lower.contains("unknownhost") || lower.contains("unable to resolve")
                || lower.contains("name or service not known") || lower.contains("nodename nor servname")) {
            zh = "无法解析主机名。请检查“主机 / IP”是否填写正确，或暂时改用 IP 地址。";
            en = "Cannot resolve the host name. Check Host / IP or use an IP address instead.";
        } else if (lower.contains("connection refused") || lower.contains("agent is unreachable")
                || lower.contains("connectexception")) {
            zh = "无法连接 ServerAgent。请确认：① Agent 已启动；② 端口正确（默认 4444）；③ 防火墙允许连接。";
            en = "Cannot connect to ServerAgent. Make sure the Agent is running, the port is correct (default 4444), and the firewall allows the connection.";
        } else if (lower.contains("sockettimeout") || lower.contains("timed out") || lower.contains("timeout")) {
            zh = "连接或读取超时。请检查网络是否通畅、Agent 是否过载，以及防火墙或代理设置。";
            en = "The connection or read timed out. Check network reachability, Agent load, and firewall or proxy settings.";
        } else if (lower.contains("noroutetohost") || lower.contains("no route to host")) {
            zh = "无法路由到目标主机。请检查 IP 地址、子网和路由设置。";
            en = "No route to the target host. Check the IP address, subnet, and routing.";
        } else if (lower.contains("numberformatexception") || lower.contains("for input string")
                || lower.contains("not a number")) {
            zh = "Agent 返回了非数字内容。请确认插件、Agent 版本和指标参数是否匹配。";
            en = "The Agent returned a non-numeric value. Check that the plugin, Agent version, and metric parameters match.";
        } else if (lower.contains("arrayindexoutofbounds") || lower.contains("indexoutofbounds")) {
            zh = "Agent 返回的数值个数与配置的指标行数不一致。请重新打开监听器或重启测试计划。";
            en = "The number of values returned by the Agent does not match the configured metric rows. Reopen the listener or restart the test plan.";
        } else {
            zh = "采集失败。请查看下面的技术详情、jmeter.log 和 ServerAgent 日志。";
            en = "Collection failed. See the technical details below, jmeter.log, and the ServerAgent log.";
        }
        if (raw.length() > 600) {
            raw = raw.substring(0, 600) + "...";
        }
        StringBuilder result = new StringBuilder();
        result.append("【中文】").append(zh).append('\n');
        result.append("[English] ").append(en);
        if (raw.length() > 0) {
            result.append("\n技术详情 / Details: ").append(raw.replace('\r', ' ').replace('\n', ' '));
        }
        return result.toString();
    }
}
