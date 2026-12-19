package com.api;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;

/*
 * ============================================================================
 * LEARNED NOTES (summary)
 * ============================================================================
 * 1. volatile gives VISIBILITY, not ATOMICITY. Two volatile fields in
 *    LogConfig can be read as a torn snapshot (isEnabled reads `level`,
 *    getSink reads `sink` — possibly from different config states).
 *    True consistency needs an immutable LogConfig swapped via one volatile
 *    reference.
 *
 * 2. Enum constants can carry fields via a constructor. `Log(int level)`
 *    stores a per-constant final int. O(1) comparison via getLevel().
 *    CAUTION: the number encodes ORDER; the filtering comparator in
 *    LogConfig must agree with it (currently `<=`, likely inverted).
 *
 * 3. DI vs Singleton in tests:
 *    - DI: new Logger(new LogConfig(DEBUG, new MemoryLogger(100))) gives
 *      each test an isolated instance — parallel-safe, no shared state.
 *    - Singleton (LoggerHolder): INSTANCE is private static final with no
 *      reset hook, so any test that mutates it pollutes every later test
 *      (order-dependent, flaky).
 *    Keep singleton BEHAVIOR (create once, pass around) without singleton
 *    COUPLING (static getInstance everywhere).
 *
 * 4. How to make a class singleton (thread-safe, lazy):
 *    - Non-public constructor + single static accessor.
 *    - Holder idiom (preferred): static nested class with static final field;
 *      JVM class-init lock makes it lazy + thread-safe, no explicit locking.
 *    - Double-checked locking: needs `volatile` on the instance field;
 *      without it the JVM may publish a partially constructed object.
 *
 * 5. Enum singleton (Effective Java Item 3): enum Singleton { INSTANCE; }
 *    is JVM-init-safe, reflection-proof, serialization-proof. Best for
 *    STATELESS/IMMUTABLE singletons. Does NOT solve mutable global state —
 *    this logger's setLevel/setSink testability problem remains.
 *
 * 6. Other lessons:
 *    - Chain of Responsibility: check isEnabled ONCE at the entry point,
 *      not inside every LogProcessor. An early `return` inside the chain can
 *      terminate traversal before the matching processor is reached
 *      (config=WARN, message=ERROR -> InfoLogProcessor sees isEnabled(ERROR)
 *      = false and returns, never reaching ErrorLogProcessor).
 *    - DateTimeFormatter is immutable + thread-safe (unlike SimpleDateFormat).
 *    - FileLogger: Files.writeString APPEND is not atomic across processes on
 *      all filesystems; synchronized(lock) only serializes writers sharing
 *      the SAME FileLogger instance.
 *    - MemoryLogger: ConcurrentLinkedDeque.size() is O(n) (traverses chain);
 *      calling it in the trim loop on every write is a hot-path cost.
 *      Use a bounded ArrayBlockingQueue (O(1) size) or AtomicInteger.
 *    - Sink is @FunctionalInterface -> lambdas: setSink((lvl,msg)->...).
 *    - volatile on Logger.chain/config is redundant: assigned once in the
 *      constructor and never reassigned. Smell that reassignment was
 *      intended but not implemented.
 * ============================================================================
 */

enum Log {
    // LEARNED: Java enums can declare instance fields + a constructor.
    // Each constant is constructed once with its numeric severity, stored in
    // a per-constant final field. O(1) comparison via getLevel().
    // The constructor is implicitly private.
    // CAUTION: this number encodes ORDER — changing it changes filtering.
    // LogConfig.isEnabled must use a comparator consistent with this order.
    INFO(0), DEBUG(1), WARN(2), ERROR(3);
    private final int level;
    Log(int level) { this.level = level; }
    public int getLevel() { return level; }
}

final class LogFormatter {
    // LEARNED: DateTimeFormatter is immutable and thread-safe (unlike the
    // legacy SimpleDateFormat). static final is safe to share across threads.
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
interface Sink {
    // LEARNED: @FunctionalInterface allows lambda sinks, e.g.
    //   logger.setSink((lvl, msg) -> System.out.println(msg));
    void write(Log level, String message);
}

class ConsoleLogger implements Sink {
    @Override public void write(Log level, String message) {
        // System.out.println is internally synchronized (PrintStream).
        System.out.println("CONSOLE: " + LogFormatter.getLogStatement(level, message));
    }
}

class FileLogger implements Sink {
    private final Path path;
    private final Object lock = new Object();
    public FileLogger(Path path) { this.path = path; }
    @Override public void write(Log level, String message) {
        // LEARNED: synchronized(lock) only serializes writers that share the
        // SAME FileLogger instance. Two FileLoggers on the same path still
        // race. Also Files.writeString with APPEND is not guaranteed atomic
        // across processes on all filesystems. Acceptable for one JVM/sink,
        // but not "lock-free" — this sink's writes are serialized.
        String line = LogFormatter.getLogStatement(level, message) + System.lineSeparator();
        synchronized (lock) {
            try {
                Files.writeString(path, line,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                // LEARNED: logging must never throw into business code;
                // failures are reported to stderr and swallowed.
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
        // LEARNED: ConcurrentLinkedDeque is lock-free, BUT size() is O(n) —
        // it traverses the whole chain. Calling size() in the trim loop on
        // every write is a hot-path cost. Prefer a bounded ArrayBlockingQueue
        // (O(1) size) or an AtomicInteger counter alongside the deque.
        buffer.addLast(LogFormatter.getLogStatement(level, message));
        while (buffer.size() > capacity) buffer.pollFirst();
    }
    // LEARNED: snapshot() returns an immutable copy — safe to hand to tests
    // without exposing the live mutable buffer.
    public List<String> snapshot() { return List.copyOf(buffer); }
}

class LogConfig {
    // LEARNED: `volatile` guarantees VISIBILITY — a write by one thread is
    // seen by later reads on other threads. It does NOT guarantee atomicity.
    // `level` and `sink` are TWO independent volatile fields, so a reader can
    // observe a torn snapshot: isEnabled() reads one value of `level`, then
    // getSink() reads a `sink` from a possibly different config state.
    // True thread-safety needs the whole config to be immutable and swapped
    // as one reference, e.g. `private volatile LogConfig config;` and
    // `config = new LogConfig(newLevel, newSink);`. Also setLevel + setSink
    // are two separate writes — a transition can be seen half-done.
    private volatile Log level;
    private volatile Sink sink;
    public LogConfig(Log level, Sink sink) { this.level = level; this.sink = sink; }
    /** True if a message at {@code currentLevel} should be emitted. */
    public boolean isEnabled(Log currentLevel) {
        // LEARNED: BUG — comparator direction. With INFO=0..ERROR=3,
        // `current <= configured` means a HIGHER configured level enables
        // MORE verbose output. Setting config=ERROR(3) enables DEBUG too;
        // config=INFO(0) suppresses WARN and ERROR. This is inverted from
        // SLF4J/Log4j. Conventionally: `current.getLevel() >= level.getLevel()`
        // so config=WARN emits only WARN + ERROR.
        return currentLevel.getLevel() <= level.getLevel();   // NOTE: confirm verbosity direction
    }
    public void setConfigLevel(Log level) { this.level = level; }
    public void setSink(Sink sink) { this.sink = sink; }
    public Sink getSink() { return sink; }
}

// --- Pure routing chain; NO isEnabled check inside ---
/*
 * LEARNED (Chain of Responsibility fix):
 * The original design checked isEnabled inside EVERY processor with an early
 * `return`. That is a bug: config=WARN(2), message=ERROR(3) — InfoLogProcessor
 * sees isEnabled(ERROR) = (3 <= 2) = false and returns immediately, so
 * ErrorLogProcessor is NEVER reached and the ERROR is silently dropped.
 * The fix here: the gate is checked ONCE at the Logger facade; the chain is
 * pure routing via handles(level). Each processor either handles the level or
 * delegates to next; no early return based on config.
 */
abstract class LogProcessor {
    protected final LogProcessor next;
    protected final LogConfig logConfig;
    protected LogProcessor(LogProcessor next, LogConfig logConfig) {
        this.next = next; this.logConfig = logConfig;
    }
    public final void log(Log level, String message) {
        // LEARNED: final template method — routing is fixed, subclasses only
        // supply handles(). No config check here (see note above).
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
    // LEARNED: private constructor + static factory = utility class, not
    // instantiable. Builds the chain head-to-tail (Info -> Debug -> Warn ->
    // Error -> null). Each processor holds the SAME LogConfig reference, so
    // runtime config changes are visible to all of them (modulo the torn-read
    // caveat in LogConfig).
    private LoggerFactory() {}
    public static LogProcessor build(LogConfig config) {
        LogProcessor error = new ErrorLogProcessor(null, config);
        LogProcessor warn  = new WarnLogProcessor(error, config);
        LogProcessor debug = new DebugLogProcessor(warn, config);
        return new InfoLogProcessor(debug, config);
    }
}

class Logger {
    // LEARNED: Constructor injection is the TESTABLE path.
    //   new Logger(new LogConfig(Log.DEBUG, new MemoryLogger(100)))
    // gives each test an isolated instance — no shared state, parallel-safe.
    // The singleton path (LoggerHolder) is NOT resettable: INSTANCE is
    // private static final with no reset hook, so any test that mutates it
    // via setLevel/setSink pollutes every later test (order-dependent, flaky).
    //
    // LEARNED: `volatile` on chain/config is REDUNDANT — both are assigned
    // once in the constructor and never reassigned. volatile implies the
    // author intended reassignment but didn't implement it. (config's FIELDS
    // are mutated via setters, but the reference itself never changes.)
    private final LogConfig config;
    private final LogProcessor chain;

    public Logger(LogConfig config) {
        this.config = config;
        this.chain  = LoggerFactory.build(config);
    }

    // LEARNED: this is a SECOND un-resettable global alongside LoggerHolder.
    // Two static singletons with identical config is redundant/confusing —
    // pick ONE access point. Both are un-resettable global state.
    private static final Logger DEFAULT = new Logger(
            new LogConfig(Log.WARN, new ConsoleLogger()));
    public static Logger getDefault() { return DEFAULT; }

    // LEARNED: the gate is checked ONCE here (at the facade), then the chain
    // does pure routing. This is the correct placement — see the Chain of
    // Responsibility note above.
    public void info(String msg)  { if (config.isEnabled(Log.INFO))  chain.log(Log.INFO, msg); }
    public void debug(String msg) { if (config.isEnabled(Log.DEBUG)) chain.log(Log.DEBUG, msg); }
    public void warn(String msg)  { if (config.isEnabled(Log.WARN))  chain.log(Log.WARN, msg); }
    public void error(String msg) { if (config.isEnabled(Log.ERROR)) chain.log(Log.ERROR, msg); }

    // LEARNED: runtime reconfiguration mutates the shared LogConfig in place.
    // Combined with the torn-read caveat, a concurrent log call may see the
    // new level but the old sink, or vice versa. Benign for best-effort
    // logging, but not "completely thread-safe".
    public void setLevel(Log level) { config.setConfigLevel(level); }
    public void setSink(Sink sink)  { config.setSink(sink); }
}

final class LoggerHolder {
    // LEARNED: the holder idiom is the correct lazy, thread-safe singleton.
    // JLS §12.4.2 guarantees the static initializer runs exactly once under
    // a class-initialization lock, visible to all threads — no double-checked
    // locking needed, no visibility pitfalls.
    //
    // Its STRENGTH (init-once) is also its TESTING WEAKNESS:
    // INSTANCE is private static final, so there is NO way to reset it.
    // Any test that calls getInstance() and mutates it (setLevel/setSink)
    // permanently pollutes global state for the whole test run.
    // Fix options: (a) tests never touch getInstance() and only use
    // new Logger(...); or (b) add a package-private resetForTests().
    //
    // LEARNED (enum singleton alternative): enum Singleton { INSTANCE; } is
    // JVM-init-safe, reflection-proof, serialization-proof — "best" for
    // STATELESS/IMMUTABLE singletons. It would NOT fix this logger's mutable
    // global state + testability problem; setLevel/setSink would still be
    // un-resettable shared state.
    private LoggerHolder() {}
    private static final Logger INSTANCE = new Logger(
            new LogConfig(Log.WARN, new ConsoleLogger()));
    public static Logger getInstance() { return INSTANCE; }
}

//public class Main {
//    public static void main(String[] args) {
//        Logger logger = LoggerHolder.getInstance();
//        logger.error("This is Error");
//        logger.warn("This is Warn");
//        logger.info("This is info");
//
//    }
//}

public class ThreadSafeSingleTonLogger {
    // LEARNED: the class is named "ThreadSafeSingleTonLogger", but the audit
    // shows it is PARTIALLY thread-safe:
    //   - Lazy init (holder idiom): SAFE.
    //   - Field visibility (volatile): SAFE.
    //   - Atomic config consistency (isEnabled + getSink): NOT SAFE (torn read).
    //   - setLevel + setSink transition: NOT atomic.
    //   - File sink writes: serialized per-instance, not lock-free.
    //   - Memory sink: size() is O(n) on the hot path.
    //   - Testability: injectable path is good; static singleton is un-resettable.
}