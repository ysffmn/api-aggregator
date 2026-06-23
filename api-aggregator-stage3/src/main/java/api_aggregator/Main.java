package api_aggregator;

import api_aggregator.processing.AutoModProcessor;
import api_aggregator.processing.InteractiveModProcessor;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0 || (args.length == 1 && args[0].equalsIgnoreCase("INTERACTIVE"))) {
            InteractiveModProcessor.userRun();
        } else if (args.length >= 5 && args[0].equalsIgnoreCase("AUTO")) {
            AutoModProcessor.autoRun(args);
        } else {
            System.err.println("""
                    Usage:
                      (no args)            -- interactive mode (default)
                      INTERACTIVE          -- interactive mode
                      AUTO <apis> <format> <n> <t>
                    
                    Examples:
                      AUTO all json 2 5
                      AUTO weatherApi,cryptoApi csv 3 10
                    
                    Where:
                      apis   : comma-separated list or 'all' (no spaces)
                      format : json or csv
                      n      : maximum concurrent requests (positive integer)
                      t      : interval between requests to same API (seconds, non-negative)
                    
                    Available API names: weatherApi, cryptoApi, newsApi
                    """);
        }
    }
}