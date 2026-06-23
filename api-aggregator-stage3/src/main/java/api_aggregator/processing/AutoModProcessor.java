package api_aggregator.processing;

import api_aggregator.apis.RequestSender;
import java.util.List;

public class AutoModProcessor {
    public static void autoRun(String[] cliArgs) {
        if (cliArgs.length < 5) {
            System.err.println("Usage: AUTO <apis> <format> <maxConcurrent> <intervalSec>");
            System.err.println("  apis           : comma-separated list (e.g. weatherApi,cryptoApi) or 'all'");
            System.err.println("  format         : json or csv");
            System.err.println("  maxConcurrent  : maximum number of parallel requests (n)");
            System.err.println("  intervalSec    : delay between requests to the same API (t, seconds)");
            return;
        }

        String apiArg = cliArgs[1];
        String format = cliArgs[2];
        int maxConcurrent;
        long intervalSec;

        try {
            maxConcurrent = Integer.parseInt(cliArgs[3]);
            intervalSec = Long.parseLong(cliArgs[4]);
            if (maxConcurrent <= 0 || intervalSec < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            System.err.println("Invalid numeric parameters: n must be positive integer, t non-negative integer.");
            return;
        }

        if (!format.equalsIgnoreCase("json") && !format.equalsIgnoreCase("csv")) {
            System.err.println("Unsupported format: " + format + ". Use json or csv.");
            return;
        }

        String[] apis = GeneralProcessor.parseApiPreferences(apiArg);
        if (apis.length == 0) {
            System.err.println("No valid API sources specified.");
            return;
        }

        List<String> sourceNames = List.of(apis);
        System.out.println("Starting periodic collection with n=" + maxConcurrent + ", t=" + intervalSec + "s");
        PeriodicDataCollector collector = new PeriodicDataCollector(
                sourceNames, maxConcurrent, intervalSec, format, true
        );

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down...");
            collector.stop();
            RequestSender.closeHttpClient();
        }));

        collector.start();
        System.out.println("Collector started. Press Ctrl+C to stop.");
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}