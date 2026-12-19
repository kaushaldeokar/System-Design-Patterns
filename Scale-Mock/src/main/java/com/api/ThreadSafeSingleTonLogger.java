package com.api;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

enum Log {
    INFO(0),
    DEBUG(1),
    WARN(2),
    ERROR(3);

    private final int severity;

    Log(int severity) {
        this.severity = severity;
    }

    public int severity() {
        return severity;
    }

    public boolean isAtLeast(Log minimum) {
        return this.severity >= minimum.severity;
    }
}

class LogFormatter {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static String getLogStatement(String message, Log logLevel) {
        return String.format("[%s] [%s] [%s] %s",
                LocalDateTime.now().format(FORMATTER),
                logLevel,
                Thread.currentThread().getName(),
                message);
    }
}

@FunctionalInterface
interface Sink {
    void write(String message, Log level);
}

class ConsoleSink implements Sink {

    @Override
    public void write(String message, Log level) {
        System.out.println(LogFormatter.getLogStatement(message, level));
    }
}

/**
 * A composite sink that fans out to every registered sink.
 * Supports adding/removing sinks at runtime.
 */
class CompositeSink implements Sink {

    private final Set<Sink> sinks = new CopyOnWriteArraySet<>();

    public void add(Sink sink) {
        sinks.add(Objects.requireNonNull(sink, "sink"));
    }

    public void remove(Sink sink) {
        sinks.remove(sink);
    }

    public void clear() {
        sinks.clear();
    }

    @Override
    public void write(String message, Log level) {
        for (Sink sink : sinks) {
            sink.write(message, level);
        }
    }
}

class LogProcessor {
    private final LogProcessor next;
    protected final CompositeSink sink;

    public LogProcessor(LogProcessor next, CompositeSink sink) {
        this.next = next;
        this.sink = sink;
    }

    public void log(String message, Log logLevel) {
        if (next != null) {
            next.log(message, logLevel);
        }
    }
}

class InfoLogProcessor extends LogProcessor {

    public InfoLogProcessor(LogProcessor next, CompositeSink sink) {
        super(next, sink);
    }

    @Override
    public void log(String message, Log logLevel) {
        if (logLevel == Log.INFO) {
            sink.write(message, logLevel);
        } else {
            super.log(message, logLevel);
        }
    }
}

class DebugLogProcessor extends LogProcessor {

    public DebugLogProcessor(LogProcessor next, CompositeSink sink) {
        super(next, sink);
    }

    @Override
    public void log(String message, Log logLevel) {
        if (logLevel == Log.DEBUG) {
            sink.write(message, logLevel);
        } else {
            super.log(message, logLevel);
        }
    }
}

class WarnLogProcessor extends LogProcessor {

    public WarnLogProcessor(LogProcessor next, CompositeSink sink) {
        super(next, sink);
    }

    @Override
    public void log(String message, Log logLevel) {
        if (logLevel == Log.WARN) {
            sink.write(message, logLevel);
        } else {
            super.log(message, logLevel);
        }
    }
}

class ErrorLogProcessor extends LogProcessor {

    public ErrorLogProcessor(LogProcessor next, CompositeSink sink) {
        super(next, sink);
    }

    @Override
    public void log(String message, Log logLevel) {
        if (logLevel == Log.ERROR) {
            sink.write(message, logLevel);
        } else {
            super.log(message, logLevel);
        }
    }
}

/**
 * Facade for logging. All mutable state (minimum level, sink set) can be
 * changed at runtime and is thread-safe.
 */
class LoggerService {

    private LoggerService() {}

    private static final CompositeSink SINKS = new CompositeSink();

    private static final LogProcessor CHAIN = new InfoLogProcessor(
            new DebugLogProcessor(
                    new WarnLogProcessor(
                            new ErrorLogProcessor(null, SINKS),
                            SINKS),
                    SINKS),
            SINKS);

    private static volatile Log minimumLevel = Log.DEBUG;

    static {
        SINKS.add(new ConsoleSink());
    }

    public static void log(String message, Log logLevel) {
        if (logLevel != null && logLevel.isAtLeast(minimumLevel)) {
            CHAIN.log(message, logLevel);
        }
    }

    public static void setMinimumLevel(Log level) {
        minimumLevel = Objects.requireNonNull(level, "level");
    }

    public static Log getMinimumLevel() {
        return minimumLevel;
    }

    public static void addSink(Sink sink) {
        SINKS.add(sink);
    }

    public static void removeSink(Sink sink) {
        SINKS.remove(sink);
    }

    public static void clearSinks() {
        SINKS.clear();
    }
}

//public class Main {
//    public static void main(String[] args) {
//        LoggerService.log("Application starting", Log.INFO);
//        LoggerService.log("Loading configuration", Log.DEBUG);
//        LoggerService.log("Deprecated API used", Log.WARN);
//        LoggerService.log("Failed to connect to database", Log.ERROR);
//
//        // Raise the minimum level at runtime: DEBUG and below are now dropped.
//        LoggerService.setMinimumLevel(Log.WARN);
//        LoggerService.log("This DEBUG is now filtered out", Log.DEBUG);
//        LoggerService.log("This WARN passes", Log.WARN);
//
//        // Add a second sink at runtime.
//        Sink fileLikeSink = (message, level) ->
//                System.err.println("FILE: " + LogFormatter.getLogStatement(message, level));
//        LoggerService.addSink(fileLikeSink);
//        LoggerService.log("Goes to console and file sink", Log.ERROR);
//
//        // Remove it again.
//        LoggerService.removeSink(fileLikeSink);
//        LoggerService.log("Back to console only", Log.ERROR);
//    }
//}


public class ThreadSafeSingleTonLogger {
}


