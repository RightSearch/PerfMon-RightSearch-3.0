/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.jmeter.vizualizers;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JTextField;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class JPerfmonParamsPanelTest {

    public JPerfmonParamsPanelTest() {
    }

    @BeforeClass
    public static void setUpClass() throws Exception {
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
    }

    @Before
    public void setUp() {
    }

    @After
    public void tearDown() {
    }

    @Test
    public void testSomeMethod() {
        JPerfmonParamsPanel instance = new JPerfmonParamsPanel("CPU", new JTextField("core=2:pid=1234:label=myLabel:total"));
        assertNotNull(instance);
    }

    @Test
    public void testAllMetricDescriptionsAreUseful() throws Exception {
        String[] fields = {"cpuMetricsPrimary", "cpuProcessMetricsPrimary", "cpuMetricsAdditional",
                "memMetricsPrimary", "memMetricsAdditional", "memProcessMetricsPrimary",
                "memProcessMetricsAdditional", "diskIOMetricsPrimary", "diskIOMetricsAdditional",
                "netIOMetricsPrimary", "netIOMetricsAdditional", "tcpMetricsPrimary",
                "tcpMetricsAdditional", "swapMetricsPrimary", "jmxMetricsPrimary"};
        for (String fieldName : fields) {
            Field field = JPerfmonParamsPanel.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            String[] pairs = (String[]) field.get(null);
            assertEquals(fieldName + " must contain key/description pairs", 0, pairs.length % 2);
            for (int i = 1; i < pairs.length; i += 2) {
                assertNotNull(fieldName + " description", pairs[i]);
                assertFalse(fieldName + " still has a placeholder: " + pairs[i],
                        pairs[i].toLowerCase().contains("description to update"));
                assertTrue(fieldName + " description is too short", pairs[i].trim().length() > 3);
            }
        }
        String[] networkFields = {"netIOMetricsPrimary", "netIOMetricsAdditional"};
        Set<String> networkKeys = new HashSet<String>();
        for (String fieldName : networkFields) {
            Field field = JPerfmonParamsPanel.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            String[] pairs = (String[]) field.get(null);
            for (int i = 0; i < pairs.length; i += 2) {
                String key = pairs[i];
                if (key.endsWith(" (default)")) {
                    key = key.substring(0, key.length() - " (default)".length());
                }
                networkKeys.add(key);
            }
        }
        assertTrue(networkKeys.contains("rxpackets"));
        assertTrue(networkKeys.contains("txpackets"));
        assertTrue(networkKeys.containsAll(Arrays.asList("rx", "tx", "bytesrecv", "bytessent")));
    }
}
