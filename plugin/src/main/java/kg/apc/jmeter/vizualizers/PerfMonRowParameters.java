/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.vizualizers;

import java.util.Locale;

/**
 * Converts between the legacy single parameter string sent to the Agent and the
 * friendly separate Parameter / Label / Unit cells shown in the configuration table.
 */
final class PerfMonRowParameters {

    static final class Parsed {
        final String params;
        final String label;
        final String unit;

        private Parsed(String params, String label, String unit) {
            this.params = params;
            this.label = label;
            this.unit = unit;
        }
    }

    private PerfMonRowParameters() {
    }

    static Parsed parse(String raw) {
        if (raw == null || raw.length() == 0) {
            return new Parsed("", "", "");
        }
        String[] tokens = raw.split("(?<!\\\\):", -1);
        StringBuilder params = new StringBuilder();
        String label = "";
        String unit = "";
        for (String token : tokens) {
            if (token.startsWith("label=")) {
                label = unescape(token.substring("label=".length()));
            } else if (token.startsWith("unit=")) {
                unit = normalizeUnit(token.substring("unit=".length()));
            } else {
                if (params.length() > 0) {
                    params.append(':');
                }
                params.append(token);
            }
        }
        return new Parsed(params.toString(), label, unit);
    }

    static String build(String params, String label, String unit) {
        StringBuilder result = new StringBuilder(params == null ? "" : params.trim());
        String cleanLabel = label == null ? "" : label.trim();
        if (cleanLabel.length() > 0) {
            append(result, "label=" + escape(cleanLabel));
        }
        String cleanUnit = normalizeUnit(unit);
        if (cleanUnit.length() > 0) {
            append(result, "unit=" + cleanUnit.toLowerCase(Locale.ROOT));
        }
        return result.toString();
    }

    static String normalizeUnit(String unit) {
        if (unit == null) {
            return "";
        }
        String normalized = unit.trim().toLowerCase(Locale.ROOT);
        if ("kb".equals(normalized)) {
            return "KB";
        }
        if ("mb".equals(normalized)) {
            return "MB";
        }
        if ("gb".equals(normalized)) {
            return "GB";
        }
        return "";
    }

    private static void append(StringBuilder target, String token) {
        if (target.length() > 0) {
            target.append(':');
        }
        target.append(token);
    }

    private static String unescape(String value) {
        return value.replace("\\:", ":");
    }

    private static String escape(String value) {
        return value.replace(":", "\\:");
    }
}
