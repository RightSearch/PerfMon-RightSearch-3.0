/* SPDX-License-Identifier: Apache-2.0 */
package kg.apc.perfmon.metrics;

import org.apache.jorphan.logging.LoggingManager;
import org.apache.log.Logger;
import oshi.software.os.OSProcess;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses metric parameters, including process name and PTQL-like process selectors.
 */
public class MetricParamsOshi extends MetricParams {

    private static final Logger log = LoggingManager.getLoggerForClass();
    private static final Pattern PTQL_CLAUSE = Pattern.compile(
            "^\\s*([A-Za-z]+)\\.([A-Za-z*]+)\\.([A-Za-z]+)\\s*=\\s*(.*?)\\s*$");
    private final OshiMetrics metrics;

    static MetricParamsOshi createFromString(String metricParamsStr, OshiMetrics metrics) {
        MetricParamsOshi inst = new MetricParamsOshi(metrics);
        parseParams(metricParamsStr, inst);
        return inst;
    }

    protected MetricParamsOshi(OshiMetrics metrics) {
        this.metrics = metrics;
    }

    @Override
    protected void populateParams(String token, List params) throws NumberFormatException {
        if (token.startsWith("name=")) {
            this.PID = getPIDByName(token);
        } else if (token.startsWith("ptql=")) {
            this.PID = getPIDByPTQL(token);
        } else {
            super.populateParams(token, params);
        }
    }

    private long getPIDByName(String token) {
        String name = token.substring(token.indexOf('=') + 1);
        String[] parts = name.split("#");
        try {
            long index = parts.length > 1 ? Long.parseLong(parts[1]) : 0;
            if (index < 0) {
                log.warn("Invalid process index in: " + name);
                return -1;
            }
            PID = getPIDByProcName(parts[0], index);
            if (PID <= 0) {
                log.warn("Unable to find process from name: " + name);
            }
        } catch (NumberFormatException e) {
            log.warn("Error processing token: " + token, e);
            PID = -1;
        }
        return PID;
    }

    private long getPIDByPTQL(String token) {
        String query = token.substring(token.indexOf('=') + 1);
        try {
            String[] rawClauses = query.split(",");
            List<PtqlClause> clauses = new ArrayList<PtqlClause>();
            for (String rawClause : rawClauses) {
                PtqlClause clause = PtqlClause.parse(rawClause);
                if (clause == null) {
                    log.warn("Unsupported PTQL query: " + query);
                    return -1;
                }
                clauses.add(clause);
            }
            if (clauses.isEmpty() || metrics == null) {
                return -1;
            }
            List<OSProcess> processes = sortedProcesses();
            for (OSProcess process : processes) {
                boolean matches = true;
                for (PtqlClause clause : clauses) {
                    if (!clause.matches(process)) {
                        matches = false;
                        break;
                    }
                }
                if (matches) {
                    return process.getProcessID();
                }
            }
            log.warn("Unable to find process from query: " + query);
            return -1;
        } catch (RuntimeException ex) {
            log.warn("Error querying PTQL: " + query, ex);
            return -1;
        }
    }

    private long getPIDByProcName(String name, long index) {
        List<OSProcess> list = sortedProcesses();
        long procIndex = 0;
        for (OSProcess proc : list) {
            if (matchesName(proc, name)) {
                if (procIndex == index) {
                    return proc.getProcessID();
                }
                procIndex++;
            }
        }
        return -1;
    }

    private boolean matchesName(OSProcess proc, String name) {
        if (proc == null || name.length() == 0) {
            return false;
        }
        if (name.equalsIgnoreCase(proc.getName())) {
            return true;
        }
        String path = proc.getPath();
        if (path == null || path.length() == 0) {
            return false;
        }
        String normalizedPath = path.replace('/', File.separatorChar).replace('\\', File.separatorChar);
        String suffix = File.separator + name.replace('/', File.separatorChar).replace('\\', File.separatorChar);
        return normalizedPath.toLowerCase(Locale.ROOT).endsWith(suffix.toLowerCase(Locale.ROOT));
    }

    private List<OSProcess> sortedProcesses() {
        List<OSProcess> list = new ArrayList<OSProcess>();
        if (metrics == null) {
            return list;
        }
        try {
            List<OSProcess> processes = metrics.getOperatingSystem().getProcesses();
            if (processes != null) {
                for (OSProcess process : processes) {
                    if (process != null) {
                        list.add(process);
                    }
                }
            }
            Collections.sort(list, new Comparator<OSProcess>() {
                @Override
                public int compare(OSProcess left, OSProcess right) {
                    return Integer.compare(left.getProcessID(), right.getProcessID());
                }
            });
        } catch (RuntimeException ex) {
            log.error("Failed to get process list", ex);
            list.clear();
        }
        return list;
    }

    /**
     * Returns a fresh process snapshot, or null if the selected PID no longer exists.
     */
    OSProcess getProcessSnapshot() {
        if (metrics == null || PID < 0 || PID > Integer.MAX_VALUE) {
            return null;
        }
        try {
            OSProcess process = metrics.getOperatingSystem().getProcess((int) PID);
            if (process == null || process.getProcessID() != PID
                    || process.getState() == OSProcess.State.INVALID) {
                return null;
            }
            return process;
        } catch (RuntimeException ex) {
            log.warn("Unable to read process " + PID + ": " + ex.getMessage());
            return null;
        }
    }

    static void logAvailableProcesses(OshiMetrics metrics) {
        log.info("*** Logging available processes ***");
        if (metrics == null) {
            return;
        }
        List<OSProcess> list = new ArrayList<OSProcess>();
        try {
            List<OSProcess> processes = metrics.getOperatingSystem().getProcesses();
            if (processes != null) {
                list.addAll(processes);
            }
        } catch (RuntimeException ex) {
            log.error("Failed to get process list", ex);
        }
        Collections.sort(list, new Comparator<OSProcess>() {
            @Override
            public int compare(OSProcess left, OSProcess right) {
                return Integer.compare(left.getProcessID(), right.getProcessID());
            }
        });
        for (OSProcess proc : list) {
            if (proc == null) {
                continue;
            }
            StringBuffer str = new StringBuffer("Process: ");
            str.append("pid=").append(proc.getProcessID()).append(' ');
            try {
                String path = proc.getPath();
                String name = proc.getName();
                if ((name == null || name.length() == 0) && path != null) {
                    int pos = Math.max(path.lastIndexOf('\\'), path.lastIndexOf('/'));
                    name = pos >= 0 ? path.substring(pos + 1) : path;
                }
                if (name != null) {
                    str.append("name=").append(name.toLowerCase(Locale.ROOT));
                }
                if (path != null && path.length() != 0) {
                    str.append(" path=").append(path);
                }
                str.append(" args=").append(proc.getCommandLine());
            } catch (RuntimeException ex) {
                log.debug("Can't get process args for pid " + proc.getProcessID(), ex);
            }
            log.info(str.toString());
        }
    }

    private static final class PtqlClause {
        private static final Pattern NUMERIC = Pattern.compile("^[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)$");
        private final String attribute;
        private final String operator;
        private final String expected;

        private PtqlClause(String attribute, String operator, String expected) {
            this.attribute = attribute;
            this.operator = operator;
            this.expected = expected;
        }

        static PtqlClause parse(String raw) {
            Matcher matcher = PTQL_CLAUSE.matcher(raw);
            if (!matcher.matches()) {
                return null;
            }
            String attribute = matcher.group(1) + "." + matcher.group(2);
            String operator = matcher.group(3).toLowerCase(Locale.ROOT);
            if (!isSupportedAttribute(attribute) || !isSupportedOperator(operator)) {
                return null;
            }
            return new PtqlClause(attribute, operator, matcher.group(4));
        }

        private static boolean isSupportedOperator(String operator) {
            return "eq".equals(operator) || "ne".equals(operator) || "gt".equals(operator)
                    || "ge".equals(operator) || "lt".equals(operator) || "le".equals(operator)
                    || "sw".equals(operator) || "ew".equals(operator) || "ct".equals(operator)
                    || "ni".equals(operator) || "re".equals(operator);
        }

        private static boolean isSupportedAttribute(String attribute) {
            return "State.Name".equalsIgnoreCase(attribute) || "State.Path".equalsIgnoreCase(attribute)
                    || "State.Args".equalsIgnoreCase(attribute) || "State.User".equalsIgnoreCase(attribute)
                    || "Pid.Pid".equalsIgnoreCase(attribute) || "Pid.Ppid".equalsIgnoreCase(attribute)
                    || "Mem.Size".equalsIgnoreCase(attribute) || "Mem.Resident".equalsIgnoreCase(attribute)
                    || "Mem.MinorFaults".equalsIgnoreCase(attribute) || "Mem.MajorFaults".equalsIgnoreCase(attribute)
                    || "Cpu.User".equalsIgnoreCase(attribute) || "Cpu.Sys".equalsIgnoreCase(attribute)
                    || "Cpu.Total".equalsIgnoreCase(attribute) || "Time.Start".equalsIgnoreCase(attribute)
                    || "Time.Elapsed".equalsIgnoreCase(attribute);
        }

        boolean matches(OSProcess process) {
            boolean numeric = "Pid.Pid".equalsIgnoreCase(attribute) || "Pid.Ppid".equalsIgnoreCase(attribute)
                    || "Mem.Size".equalsIgnoreCase(attribute) || "Mem.Resident".equalsIgnoreCase(attribute)
                    || "Mem.MinorFaults".equalsIgnoreCase(attribute) || "Mem.MajorFaults".equalsIgnoreCase(attribute)
                    || "Cpu.User".equalsIgnoreCase(attribute) || "Cpu.Sys".equalsIgnoreCase(attribute)
                    || "Cpu.Total".equalsIgnoreCase(attribute) || "Time.Start".equalsIgnoreCase(attribute)
                    || "Time.Elapsed".equalsIgnoreCase(attribute);
            if (numeric) {
                return matchesNumber(process);
            }
            String actual = stringValue(process);
            if (actual == null) {
                actual = "";
            }
            String left = actual.toLowerCase(Locale.ROOT);
            String right = expected.toLowerCase(Locale.ROOT);
            if ("eq".equals(operator)) {
                return left.equals(right);
            }
            if ("ne".equals(operator)) {
                return !left.equals(right);
            }
            if ("sw".equals(operator)) {
                return left.startsWith(right);
            }
            if ("ew".equals(operator)) {
                return left.endsWith(right);
            }
            if ("ct".equals(operator)) {
                return left.contains(right);
            }
            if ("ni".equals(operator)) {
                return !left.contains(right);
            }
            if ("re".equals(operator)) {
                return Pattern.compile(expected, Pattern.CASE_INSENSITIVE).matcher(actual).find();
            }
            return false;
        }

        private String stringValue(OSProcess process) {
            if ("State.Name".equalsIgnoreCase(attribute)) {
                return process.getName();
            }
            if ("State.Path".equalsIgnoreCase(attribute)) {
                return process.getPath();
            }
            if ("State.Args".equalsIgnoreCase(attribute)) {
                String commandLine = process.getCommandLine();
                return commandLine == null || commandLine.length() == 0
                        ? MetricParams.join(null, process.getArguments().toArray(), " ") : commandLine;
            }
            if ("State.User".equalsIgnoreCase(attribute)) {
                return process.getUser();
            }
            return null;
        }

        private boolean matchesNumber(OSProcess process) {
            double actual;
            if ("Pid.Pid".equalsIgnoreCase(attribute)) {
                actual = process.getProcessID();
            } else if ("Pid.Ppid".equalsIgnoreCase(attribute)) {
                actual = process.getParentProcessID();
            } else if ("Mem.Size".equalsIgnoreCase(attribute)) {
                actual = process.getVirtualSize();
            } else if ("Mem.Resident".equalsIgnoreCase(attribute)) {
                actual = process.getResidentSetSize();
            } else if ("Mem.MinorFaults".equalsIgnoreCase(attribute)) {
                actual = process.getMinorFaults();
            } else if ("Mem.MajorFaults".equalsIgnoreCase(attribute)) {
                actual = process.getMajorFaults();
            } else if ("Cpu.User".equalsIgnoreCase(attribute)) {
                actual = process.getUserTime();
            } else if ("Cpu.Sys".equalsIgnoreCase(attribute)) {
                actual = process.getKernelTime();
            } else if ("Cpu.Total".equalsIgnoreCase(attribute)) {
                actual = process.getUserTime() + process.getKernelTime();
            } else if ("Time.Start".equalsIgnoreCase(attribute)) {
                actual = process.getStartTime();
            } else if ("Time.Elapsed".equalsIgnoreCase(attribute)) {
                actual = process.getUpTime();
            } else {
                return false;
            }
            if (!NUMERIC.matcher(expected).matches()) {
                return false;
            }
            double wanted = Double.parseDouble(expected);
            if ("eq".equals(operator)) {
                return Double.compare(actual, wanted) == 0;
            }
            if ("ne".equals(operator)) {
                return Double.compare(actual, wanted) != 0;
            }
            if ("gt".equals(operator)) {
                return actual > wanted;
            }
            if ("ge".equals(operator)) {
                return actual >= wanted;
            }
            if ("lt".equals(operator)) {
                return actual < wanted;
            }
            if ("le".equals(operator)) {
                return actual <= wanted;
            }
            return false;
        }
    }
}
