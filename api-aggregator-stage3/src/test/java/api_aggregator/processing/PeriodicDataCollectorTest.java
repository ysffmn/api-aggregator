package api_aggregator.processing;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PeriodicDataCollectorTest {

    @Test
    void startAndStop_doesNotThrow() {
        List<String> sources = List.of("weatherApi");
        PeriodicDataCollector collector = new PeriodicDataCollector(sources, 2, 1, "json", true);
        collector.start();
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        collector.stop();
        assertTrue(true);
    }
}