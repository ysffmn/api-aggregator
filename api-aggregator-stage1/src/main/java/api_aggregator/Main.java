package api_aggregator;

import api_aggregator.processing.AutoModProcessor;
import api_aggregator.processing.InteractiveModProcessor;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0 || (args.length == 1 && args[0].equalsIgnoreCase("INTERACTIVE"))) {
            InteractiveModProcessor.userRun();
        } else if (args.length >= 3 && args[0].equalsIgnoreCase("AUTO")) {
            AutoModProcessor.autoRun(args);
        } else {
            System.err.println("""
                    Usage:
                      (no args)            -- interactive mode (default)
                      INTERACTIVE          -- interactive mode
                      AUTO <apis> <format>
                    
                    Examples:
                      AUTO all json
                      AUTO weatherApi,cryptoApi csv
                    
                    Available API names: weatherApi, cryptoApi, newsApi
                    Available formats:   json, csv
                    """);
        }
    }
}