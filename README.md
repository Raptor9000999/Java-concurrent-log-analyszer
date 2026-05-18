# Java-concurrent-log-analyszer
# High-Performance Concurrent Log Analyzer (Java)

A high-throughput, multi-threaded Java application designed to parse, filter, and analyze massive volumes of system log data concurrently. This solution is engineered to minimize execution time when processing gigabytes of log files by maximizing multi-core CPU utilization.

## Core Features
*   **Asynchronous File I/O:** Uses Java NIO (`Files.lines`) to stream massive log files lazily without loading the entire file into memory, maintaining a microscopic memory footprint.
*   **ForkJoin Framework / Custom Thread Pooling:** Utilizes Java’s `ExecutorService` and parallel streams to distribute log chunk parsing across available CPU cores.
*   **Regex-Driven Parsing:** Leverages optimized regular expressions to rapidly isolate timestamps, log levels (INFO, WARN, ERROR), and error messages.
*   **Thread-Safe Metrics Aggregation:** Employs atomic variables (`AtomicInteger`) and concurrent collections (`ConcurrentHashMap`) to aggregate real-time error frequencies safely across multiple worker threads.

## Technical Stack
*   **Language:** Java 17+
*   **Concurrency Utilities:** `ExecutorService`, `Future`, `AtomicInteger`, `ConcurrentHashMap`
*   **I/O:** Java NIO (Non-blocking I/O)
*   **Data Processing:** Java Stream API (Parallel Streams)
