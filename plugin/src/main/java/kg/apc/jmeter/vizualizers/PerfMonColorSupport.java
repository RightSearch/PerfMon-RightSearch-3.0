/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.vizualizers;

import java.awt.Color;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Parses and formats the per-row chart colors stored in the test plan.
 * An empty value means "use the plugin's automatic color".
 */
final class PerfMonColorSupport {

    private static final Pattern HEX = Pattern.compile("#?[0-9a-fA-F]{6}");

    private PerfMonColorSupport() {
    }

    static String normalize(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString().trim();
        if (!HEX.matcher(text).matches()) {
            return "";
        }
        if (text.charAt(0) != '#') {
            text = "#" + text;
        }
        return text.toUpperCase(Locale.ROOT);
    }

    static Color parse(Object value) {
        String normalized = normalize(value);
        if (normalized.length() == 0) {
            return null;
        }
        return Color.decode(normalized);
    }

    static String toHex(Color color) {
        if (color == null) {
            return "";
        }
        return String.format(Locale.ROOT, "#%02X%02X%02X",
                color.getRed(), color.getGreen(), color.getBlue());
    }
}
