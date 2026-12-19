import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;

enum Log {
    INFO(0), DEBUG(1), WARN(2), ERROR(3);
    private final int level;
    Log(int level) { this.level = level; }
    public int getLevel() { return level; }
}

final class LogFormatter {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private LogFormatter() {}
    public static String getLogStatement(Log level, String message) {
        return String.format("[%s] [%s] [%s] %s",
                LocalDateTime.now().format(FORMATTER),
                level, Thread.currentThread().getName(), message);
    }
}

@FunctionalInterface
interface Sink { void write(Log level, String message); }

class ConsoleLogger implements Sink {
    @Override public void write(Log level, String message) {
        System.out.println("CONSOLE: " + LogFormatter.getLogStatement(level, message));
    }
}

class FileLogger implements Sink {
    private final Path path;
    private final Object lock = new Object();
    public FileLogger(Path path) { this.path = path; }
    @Override public void write(Log level, String message) {
        String line = LogFormatter.getLogStatement(level, message) + System.lineSeparator();
        synchronized (lock) {
            try {
                Files.writeString(path, line,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                System.err.println("FileLogger failed: " + e.getMessage());
            }
        }
    }
}

class MemoryLogger implements Sink {
    private final Deque<String> buffer = new ConcurrentLinkedDeque<>();
    private final int capacity;
    public MemoryLogger(int capacity) { this.capacity = capacity; }
    @Override public void write(Log level, String message) {
        buffer.addLast(LogFormatter.getLogStatement(level, message));
        while (buffer.size() > capacity) buffer.pollFirst();
    }
    public List<String> snapshot() { return List.copyOf(buffer); }
}

class LogConfig {
    private volatile Log level;
    private volatile Sink sink;
    public LogConfig(Log level, Sink sink) { this.level = level; this.sink = sink; }
    /** True if a message at {@code currentLevel} should be emitted. */
    public boolean isEnabled(Log currentLevel) {
        return currentLevel.getLevel() <= level.getLevel();   // NOTE: confirm verbosity direction
    }
    public void setConfigLevel(Log level) { this.level = level; }
    public void setSink(Sink sink) { this.sink = sink; }
    public Sink getSink() { return sink; }
}

// --- Pure routing chain; NO isEnabled check inside ---
abstract class LogProcessor {
    protected final LogProcessor next;
    protected final LogConfig logConfig;
    protected LogProcessor(LogProcessor next, LogConfig logConfig) {
        this.next = next; this.logConfig = logConfig;
    }
    public final void log(Log level, String message) {
        if (handles(level)) {
            logConfig.getSink().write(level, message);
        } else if (next != null) {
            next.log(level, message);
        }
    }
    protected abstract boolean handles(Log level);
}

class InfoLogProcessor  extends LogProcessor {
    public InfoLogProcessor(LogProcessor n, LogConfig c)  { super(n, c); }
    @Override protected boolean handles(Log l) { return l == Log.INFO; }
}
class DebugLogProcessor extends LogProcessor {
    public DebugLogProcessor(LogProcessor n, LogConfig c) { super(n, c); }
    @Override protected boolean handles(Log l) { return l == Log.DEBUG; }
}
class WarnLogProcessor  extends LogProcessor {
    public WarnLogProcessor(LogProcessor n, LogConfig c)  { super(n, c); }
    @Override protected boolean handles(Log l) { return l == Log.WARN; }
}
class ErrorLogProcessor extends LogProcessor {
    public ErrorLogProcessor(LogProcessor n, LogConfig c) { super(n, c); }
    @Override protected boolean handles(Log l) { return l == Log.ERROR; }
}

final class LoggerFactory {
    private LoggerFactory() {}
    public static LogProcessor build(LogConfig config) {
        LogProcessor error = new ErrorLogProcessor(null, config);
        LogProcessor warn  = new WarnLogProcessor(error, config);
        LogProcessor debug = new DebugLogProcessor(warn, config);
        return new InfoLogProcessor(debug, config);
    }
}

class Logger {
    private final LogConfig config;
    private final LogProcessor chain;

    public Logger(LogConfig config) {
        this.config = config;
        this.chain  = LoggerFactory.build(config);
    }

    private static final Logger DEFAULT = new Logger(
            new LogConfig(Log.WARN, new ConsoleLogger()));
    public static Logger getDefault() { return DEFAULT; }

    public void info(String msg)  { if (config.isEnabled(Log.INFO))  chain.log(Log.INFO, msg); }
    public void debug(String msg) { if (config.isEnabled(Log.DEBUG)) chain.log(Log.DEBUG, msg); }
    public void warn(String msg)  { if (config.isEnabled(Log.WARN))  chain.log(Log.WARN, msg); }
    public void error(String msg) { if (config.isEnabled(Log.ERROR)) chain.log(Log.ERROR, msg); }

    public void setLevel(Log level) { config.setConfigLevel(level); }
    public void setSink(Sink sink)  { config.setSink(sink); }
}

final class LoggerHolder {
    private LoggerHolder() {}
    private static final Logger INSTANCE = new Logger(
            new LogConfig(Log.WARN, new ConsoleLogger()));
    public static Logger getInstance() { return INSTANCE; }
}

public class Main {
    public static void main(String[] args) {
        Logger logger = LoggerHolder.getInstance();
        logger.error("This is Error");
        logger.warn("This is Warn");
        logger.info("This is info");

    }
}