package api_aggregator.processing;

import api_aggregator.ApiDataStorage;
import api_aggregator.ResponseParser;
import api_aggregator.apis.ApiClient;
import api_aggregator.apis.ApiRegistry;
import api_aggregator.io.FileIO;

import java.util.List;
import java.util.concurrent.*;

public class PeriodicDataCollector {
    private final List<String> sourceNames;
    private final int maxConcurrent;
    private final long intervalSeconds;
    private final String outputFormat;
    private final boolean appendToFile;

    private ExecutorService workerPool;
    private ScheduledExecutorService scheduler;
    private volatile boolean running = false;

    public PeriodicDataCollector(List<String> sourceNames, int maxConcurrent,
                                 long intervalSeconds, String outputFormat, boolean appendToFile) {
        this.sourceNames = sourceNames;
        this.maxConcurrent = maxConcurrent;
        this.intervalSeconds = intervalSeconds;
        this.outputFormat = outputFormat;
        this.appendToFile = appendToFile;
    }

    public void start() {
        if (running) {
            System.out.println("Collector is already running.");
            return;
        }
        running = true;
        workerPool = new ThreadPoolExecutor(
                maxConcurrent, maxConcurrent,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>()
        );
        scheduler = Executors.newScheduledThreadPool(sourceNames.size());

        for (String source : sourceNames) {
            ApiClient client = ApiRegistry.getByName(source);
            if (client == null) {
                System.err.println("Unknown API source: " + source);
                continue;
            }
            Runnable task = () -> {
                if (!running) return;
                try {
                    System.out.println("[" + source + "] Fetching...");
                    String response = client.getStringResponse();
                    ApiDataStorage record = ResponseParser.parseResponseToObject(source, response);
                    if (record != null) {
                        FileIO.writeData(List.of(record), outputFormat, appendToFile);
                        System.out.println("[" + source + "] OK, saved.");
                    } else {
                        System.err.println("[" + source + "] FAIL: no data.");
                    }
                } catch (Exception e) {
                    System.err.println("[" + source + "] ERROR: " + e.getMessage());
                }
            };
            scheduler.scheduleWithFixedDelay(() -> {
                if (running) {
                    workerPool.submit(task);
                }
            }, 0, intervalSeconds, TimeUnit.SECONDS);
        }
    }

    public void stop() {
        if (!running) return;
        running = false;
        System.out.println("Stopping collector...");
        scheduler.shutdown();
        workerPool.shutdown();
        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            if (!workerPool.awaitTermination(30, TimeUnit.SECONDS)) {
                workerPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Collector stopped.");
    }
}