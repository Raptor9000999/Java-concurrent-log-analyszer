import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * High-Performance Concurrent Log Analyzer
 * Designed to demonstrate advanced multi-threading, NIO, and stream processing in Java.
 */
public class LogAnalyzer {

    // Thread-safe containers for metrics aggregation
    private final Map<String, AtomicInteger> logLevelCounts = new ConcurrentHashMap<>();
    private static final Pattern LOG_PATTERN = Pattern.compile("^\\[(INFO|WARN|ERROR|DEBUG)\\]\\s+(.*)$");

    public void processLogFileParallel(String filePath) throws IOException, InterruptedException {
        // Initialize an optimal fixed thread pool based on the host system's hardware capabilities
        int coreCount = Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(coreCount);

        // Lazily read file lines using Java NIO to prevent OutOfMemory errors
        Files.lines(Paths.get(filePath)).forEach(line -> {
            executor.submit(() -> parseLine(line));
        });

        // Orderly shutdown of the thread pool
        executor.shutdown();
        if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
    }

    private void parseLine(String line) {
        if (line == null || line.isBlank()) return;

        Matcher matcher = LOG_PATTERN.matcher(line);
        if (matcher.matches()) {
            String level = matcher.group(1);
            
            // Atomically increment the frequency count for the identified log level
            logLevelCounts.computeIfAbsent(level, k -> new AtomicInteger(0))
                          .incrementAndGet();
        }
    }

    public void displayReport() {
        System.out.println("====== LOG ANALYSIS REPORT ======");
        logLevelCounts.forEach((level, count) -> 
            System.out.printf("Log Level: %-7s | Occurrences: %d%n", level, count.get())
        );
        System.out.println("=================================");
    }

    public static void main(String[] args) {
        // Entry point for local testing execution
        System.out.println("Initializing Concurrent Log Analyzer...");
        LogAnalyzer analyzer = new LogAnalyzer();
        
        // This is a placeholder executing on local configuration; actual production runs take an argument path
        if(args.length > 0) {
            try {
                analyzer.processLogFileParallel(args[0]);
                analyzer.displayReport();
            } catch (Exception e) {
                System.err.println("Execution failed: " + e.getMessage());
            }
        } else {
            System.out.println("Application armed. To run, pass a valid log file path via command line arguments.");
        }
    }
}
