/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import junit.framework.TestCase;

/**
 * @author undera
 */
public class AbstractPerfMonMetricTest extends TestCase {

    public AbstractPerfMonMetricTest() {
    }

    /**
     * Test of getValue method, of class AbstractPerfMonMetric.
     */
    public void testGetValue() throws Exception {
        System.out.println("getValue");
        StringBuffer res = null;
        AbstractPerfMonMetric instance = new AbstractPerfMonMetricImpl();
        instance.getValue(res);
    }

    public class AbstractPerfMonMetricImpl extends AbstractPerfMonMetric {

        public AbstractPerfMonMetricImpl() {
            super(new OshiMetrics());

        }

        public void getValue(StringBuffer res) throws Exception {
        }
    }

    /**
     * Test of createMetric method, of class AbstractPerfMonMetric.
     */
    public void testCreateMetric() {
        System.out.println("createMetric");
        String metricType = "cpu";
        String metricParams = "idle";
        OshiMetrics metrics = new OshiMetrics();
        Class expResult = CPUTotalMetric.class;
        AbstractPerfMonMetric result = AbstractPerfMonMetric.createMetric(metricType, metricParams, metrics, false);
        assertNotNull(result);
        assertEquals(expResult, result.getClass());
    }
}
