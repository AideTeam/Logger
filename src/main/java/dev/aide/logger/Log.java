package dev.aide.logger;

import java.util.Map;
import java.util.Set;

public class Log implements LogInterface {
    private static final String LOG_FORMAT_INFO = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${colorRgb:100,149,237}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_WARN = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${color:yellow}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_ERROR = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${color:red}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_DEBUG = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${colorRgb:181,181,239}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_TRACE = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${colorRgb:135,206,235}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_FATAL = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${colorRgb:128,0,0}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_THROWABLE_INFO = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${colorRgb:100,149,237}${level}${color:reset}${color256:240}]${color:reset} ${colorRgb:100,149,237}${message}${color:reset}";
    private static final String LOG_FORMAT_THROWABLE_WARN = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${color:yellow}${level}${color:reset}${color256:240}]${color:reset} ${color:yellow}${message}${color:reset}";
    private static final String LOG_FORMAT_THROWABLE_ERROR = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${color:red}${level}${color:reset}${color256:240}]${color:reset} ${color:red}${message}${color:reset}";
    private static final String LOG_FORMAT_THROWABLE_DEBUG = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${colorRgb:181,181,239}${level}${color:reset}${color256:240}]${color:reset} ${colorRgb:181,181,239}${message}${color:reset}";
    private static final String LOG_FORMAT_THROWABLE_TRACE = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${colorRgb:135,206,235}${level}${color:reset}${color256:240}]${color:reset} ${colorRgb:181,181,239}${message}${color:reset}";
    private static final String LOG_FORMAT_THROWABLE_FATAL = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${colorRgb:128,0,0}${level}${color:reset}${color256:240}]${color:reset} ${colorRgb:181,181,239}${message}${color:reset}";

    private static volatile boolean LOG_COLOR = Boolean.parseBoolean(System.getProperty("Log.color", "true"));
    private static volatile boolean LOG_INFO = Boolean.parseBoolean(System.getProperty("Log.info", "true"));
    private static volatile boolean LOG_WARN = Boolean.parseBoolean(System.getProperty("Log.warn", "true"));
    private static volatile boolean LOG_ERROR = Boolean.parseBoolean(System.getProperty("Log.error", "true"));
    private static volatile boolean LOG_DEBUG = Boolean.parseBoolean(System.getProperty("Log.debug", "false"));
    private static volatile boolean LOG_TRACE = Boolean.parseBoolean(System.getProperty("Log.trace", "false"));
    private static volatile boolean LOG_FATAL = Boolean.parseBoolean(System.getProperty("Log.fatal", "true"));

    private static void log(LogLevelEnum level, String handle, String message, Throwable t) {
        String format;
        format = switch (level) {
            case INFO -> LOG_FORMAT_INFO;
            case WARN -> LOG_FORMAT_WARN;
            case ERROR -> LOG_FORMAT_ERROR;
            case DEBUG -> LOG_FORMAT_DEBUG;
            case TRACE -> LOG_FORMAT_TRACE;
            case FATAL -> LOG_FORMAT_FATAL;
        };

        Map<String, String> vars = TemplateParse.buildVars(level.name(), handle, message);
        String logLine = TemplateParse.render(format, vars, LOG_COLOR);

        IO.println(logLine);
        renderThrowable(t, level, handle);
    }

    private static void logArgs(LogLevelEnum level, String handle, String format, Object... args) {
        int argCount = (args == null) ? 0 : args.length;
        Throwable throwable = null;
        if (argCount > 0 && args[argCount - 1] instanceof Throwable) {
            throwable = (Throwable) args[--argCount];
        }
        log(level, handle, Fmt.fmt(format, args, argCount), throwable);
    }

    private static void renderThrowable(Throwable throwable, LogLevelEnum level, String handle) {
        if (throwable == null) return;

        String throwableFormat = switch (level) {
            case INFO -> LOG_FORMAT_THROWABLE_INFO;
            case WARN -> LOG_FORMAT_THROWABLE_WARN;
            case ERROR -> LOG_FORMAT_THROWABLE_ERROR;
            case DEBUG -> LOG_FORMAT_THROWABLE_DEBUG;
            case TRACE -> LOG_FORMAT_THROWABLE_TRACE;
            case FATAL -> LOG_FORMAT_THROWABLE_FATAL;
        };

        Set<Throwable> visited = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

        Throwable current = throwable;
        boolean first = true;
        int i = 4;
        while (current != null && !visited.contains(current)) {
            visited.add(current);

            String msg;
            if (first) {
                msg = current.toString();
            } else {
                msg = " ".repeat(i) + "Caused by: " + current;
                i += 4;
            }

            if (!first) {
                Map<String, String> vars1 = TemplateParse.buildVars(level.name(), handle, "");
                IO.println(TemplateParse.render(throwableFormat, vars1, LOG_COLOR));
            }

            Map<String, String> vars = TemplateParse.buildVars(level.name(), handle, msg);
            IO.println(TemplateParse.render(throwableFormat, vars, LOG_COLOR));

            for (StackTraceElement ste : current.getStackTrace()) {
                Map<String, String> stackVar = TemplateParse.buildVars(level.name(), handle, (first) ? "    at " + ste : " ".repeat(i) + "at " + ste);
                IO.println(TemplateParse.render(throwableFormat, stackVar, LOG_COLOR));
            }

            first = false;
            current = current.getCause();
        }
    }

    @Override
    public Logger getLogger(String handle) {
        return new Logger() {
            @Override
            public void info(String message) {
                if (LOG_INFO) log(LogLevelEnum.INFO, handle, message, null);
            }

            @Override
            public void info(String format, Object... args) {
                if (LOG_INFO) logArgs(LogLevelEnum.INFO, handle, format, args);
            }

            @Override
            public void warn(String message) {
                if (LOG_WARN) log(LogLevelEnum.WARN, handle, message, null);
            }

            @Override
            public void warn(String format, Object... args) {
                if (LOG_WARN) logArgs(LogLevelEnum.WARN, handle, format, args);
            }

            @Override
            public void error(String message) {
                if (LOG_ERROR) log(LogLevelEnum.ERROR, handle, message, null);
            }

            @Override
            public void error(String format, Object... args) {
                if (LOG_ERROR) logArgs(LogLevelEnum.ERROR, handle, format, args);
            }

            @Override
            public void debug(String message) {
                if (LOG_DEBUG) log(LogLevelEnum.DEBUG, handle, message, null);
            }

            @Override
            public void debug(String format, Object... args) {
                if (LOG_DEBUG) logArgs(LogLevelEnum.DEBUG, handle, format, args);
            }

            @Override
            public void trace(String message) {
                if (LOG_TRACE) log(LogLevelEnum.TRACE, handle, message, null);
            }

            @Override
            public void trace(String format, Object... args) {
                if (LOG_TRACE) logArgs(LogLevelEnum.TRACE, handle, format, args);
            }

            @Override
            public void fatal(String message) {
                if (LOG_FATAL) log(LogLevelEnum.FATAL, handle, message, null);
            }

            @Override
            public void fatal(String format, Object... args) {
                if (LOG_FATAL) logArgs(LogLevelEnum.FATAL, handle, format, args);
            }
        };
    }

    @Override
    public Logger getLogger(Class<?> clazz) {
        return getLogger(clazz.getName());
    }

    @Override
    public void setColor(boolean b) {
        LOG_COLOR = b;
    }

    @Override
    public void set(LogLevelEnum lle, boolean b) {
        switch (lle) {
            case INFO -> LOG_INFO = b;
            case WARN -> LOG_WARN = b;
            case ERROR -> LOG_ERROR = b;
            case DEBUG -> LOG_DEBUG = b;
            case TRACE -> LOG_TRACE = b;
            case FATAL -> LOG_FATAL = b;
        };
    }

    @Override
    public boolean isEnableColor() {
        return LOG_COLOR;
    }

    @Override
    public boolean isEnable(LogLevelEnum lle) {
        return switch (lle) {
            case INFO -> LOG_INFO;
            case WARN -> LOG_WARN;
            case ERROR -> LOG_ERROR;
            case DEBUG -> LOG_DEBUG;
            case TRACE -> LOG_TRACE;
            case FATAL -> LOG_FATAL;
        };
    }
}
