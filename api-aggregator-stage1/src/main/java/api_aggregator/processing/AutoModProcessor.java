package api_aggregator.processing;

import api_aggregator.ApiDataStorage;
import api_aggregator.io.FileIO;
import java.util.List;

public class AutoModProcessor {
    public static void autoRun(String[] cliArgs) {
        if (cliArgs.length < 3) {
            System.err.println("Usage: AUTO <apis> <format>");
            System.err.println("  apis   : comma-separated list (e.g. weatherApi,cryptoApi) or 'all'");
            System.err.println("  apis   : no whitespace allowed!!");
            System.err.println("  format : json or csv");
            return;
        }

        String apiArg = cliArgs[1];
        String format = cliArgs[2];

        if (!format.equalsIgnoreCase("json") && !format.equalsIgnoreCase("csv")) {
            System.err.println("Unsupported format: " + format + ". Use json or csv.");
            return;
        }

        String[] apis = GeneralProcessor.parseApiPreferences(apiArg);
        if (apis.length == 0) {
            System.err.println("No valid API sources specified.");
            return;
        }

        List<ApiDataStorage> data = GeneralProcessor.collectResponsesFromApis(apis);
        if (data.isEmpty()) {
            System.err.println("No data received. File not created.");
            return;
        }

        FileIO.writeData(data, format, false);
        System.out.println("Done. Results saved to result." + format.toLowerCase());
    }
}
