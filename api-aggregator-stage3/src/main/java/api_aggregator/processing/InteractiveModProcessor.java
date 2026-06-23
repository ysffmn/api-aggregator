package api_aggregator.processing;

import api_aggregator.ApiDataStorage;
import api_aggregator.apis.ApiRegistry;
import api_aggregator.apis.RequestSender;
import api_aggregator.io.FileIO;
import java.util.List;
import java.util.Scanner;

public class InteractiveModProcessor {
    public static void userRun() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("API Data Aggregator — Interactive Mode");

        List<String> keys = List.copyOf(ApiRegistry.getAll().keySet());
        System.out.println("Available APIs:");
        for (int i = 0; i < keys.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, keys.get(i));
        }
        System.out.print("Select APIs (e.g. 1,3 or A for all): ");
        String apiInput = scanner.nextLine().trim();
        String[] apis = GeneralProcessor.parseApiPreferences(apiInput);
        if (apis.length == 0) {
            System.out.println("No APIs selected. Exiting.");
            scanner.close();
            return;
        }

        String format;
        while (true) {
            System.out.print("Output format (json/csv): ");
            format = scanner.nextLine().trim().toLowerCase();
            if (format.equals("json") || format.equals("csv")) {
                break;
            }
            System.err.println("Please enter 'json' or 'csv'.");
        }

        boolean append;
        while (true) {
            System.out.print("File mode — (N)ew file or (A)ppend to existing? [N/A]: ");
            String mode = scanner.nextLine().trim().toUpperCase();
            if (mode.equals("N") || mode.isEmpty()) {
                append = false;
                break;
            } else if (mode.equals("A")) {
                append = true;
                break;
            }
            System.err.println("Please enter N or A.");
        }

        int maxConcurrent;
        long intervalSec;
        while (true) {
            System.out.print("Maximum concurrent requests (n): ");
            try {
                maxConcurrent = Integer.parseInt(scanner.nextLine().trim());
                if (maxConcurrent > 0) break;
                else System.err.println("n must be positive.");
            } catch (NumberFormatException e) {
                System.err.println("Invalid number.");
            }
        }
        while (true) {
            System.out.print("Interval between requests to same API (t, seconds): ");
            try {
                intervalSec = Long.parseLong(scanner.nextLine().trim());
                if (intervalSec >= 0) break;
                else System.err.println("t must be non-negative.");
            } catch (NumberFormatException e) {
                System.err.println("Invalid number.");
            }
        }

        System.out.println("\nStarting periodic data collection...");
        List<String> sourceNames = List.of(apis);
        PeriodicDataCollector collector = new PeriodicDataCollector(
                sourceNames, maxConcurrent, intervalSec, format, true
        );

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down collector...");
            collector.stop();
            RequestSender.closeHttpClient();
        }));

        collector.start();
        System.out.println("Collector running. Type 'stop' to stop and exit.");

        while (true) {
            String cmd = scanner.nextLine().trim().toLowerCase();
            if (cmd.equals("stop")) {
                collector.stop();
                break;
            } else {
                System.out.println("Unknown command. Type 'stop'.");
            }
        }

        System.out.print("\nPrint file contents? (Y/N) [N]: ");
        String printAnswer = scanner.nextLine().trim().toUpperCase();
        if (printAnswer.equals("Y")) {
            System.out.println("Filter by source:");
            for (int i = 0; i < keys.size(); i++) {
                System.out.printf("  %d. %s%n", i + 1, keys.get(i));
            }
            System.out.println("  A. All sources");
            System.out.print("Select filter: ");
            String filterInput = scanner.nextLine().trim();
            String sourceFilter = FileIO.resolveSourceFilter(filterInput);
            if (sourceFilter == null) {
                System.err.println("Invalid filter. Showing all.");
                sourceFilter = "";
            }
            System.out.println();
            FileIO.printData(format, sourceFilter);
        }

        scanner.close();
        RequestSender.closeHttpClient();
        System.out.println("Goodbye!");
    }
}