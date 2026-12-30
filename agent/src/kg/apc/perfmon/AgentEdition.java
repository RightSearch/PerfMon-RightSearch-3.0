/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Build-time edition switch. 2.2.4 preserves the original Agent protocol for old
 * plugins; 3.0.0 enables the extensions used by the locally developed client.
 */
public final class AgentEdition {

    private static final boolean EXTENSIONS = loadExtensions();

    private AgentEdition() {
    }

    public static boolean extendedProtocol() {
        return EXTENSIONS;
    }

    private static boolean loadExtensions() {
        Properties properties = new Properties();
        InputStream stream = AgentEdition.class.getResourceAsStream("edition.properties");
        if (stream == null) {
            return false;
        }
        try {
            properties.load(stream);
            return Boolean.parseBoolean(properties.getProperty("extensions", "false"));
        } catch (IOException ex) {
            return false;
        } finally {
            try {
                stream.close();
            } catch (IOException ignored) {
            }
        }
    }
}
