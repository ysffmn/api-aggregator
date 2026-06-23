package api_aggregator.io;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FileIOTest {

    @Test
    void resolveSourceFilter_nullInput_returnsNull() {
        assertNull(FileIO.resolveSourceFilter(null));
    }

    @Test
    void resolveSourceFilter_allVariants_returnsEmpty() {
        assertEquals("", FileIO.resolveSourceFilter("A"));
        assertEquals("", FileIO.resolveSourceFilter("a"));
        assertEquals("", FileIO.resolveSourceFilter("all"));
        assertEquals("", FileIO.resolveSourceFilter("ALL"));
        assertEquals("", FileIO.resolveSourceFilter(""));
        assertEquals("", FileIO.resolveSourceFilter("   "));
    }

    @Test
    void resolveSourceFilter_numericIndex_returnsSourceName() {
        assertEquals("weatherApi", FileIO.resolveSourceFilter("1"));
        assertEquals("cryptoApi", FileIO.resolveSourceFilter("2"));
        assertEquals("newsApi", FileIO.resolveSourceFilter("3"));
        assertEquals("weatherApi", FileIO.resolveSourceFilter("  1  "));
    }

    @Test
    void resolveSourceFilter_outOfRangeIndex_returnsNull() {
        assertNull(FileIO.resolveSourceFilter("0"));
        assertNull(FileIO.resolveSourceFilter("4"));
    }

    @Test
    void resolveSourceFilter_directSourceName_returnsSame() {
        assertEquals("weatherApi", FileIO.resolveSourceFilter("weatherApi"));
        assertEquals("cryptoApi", FileIO.resolveSourceFilter("cryptoApi"));
        assertEquals("newsApi", FileIO.resolveSourceFilter("newsApi"));
    }

    @Test
    void resolveSourceFilter_unknownName_returnsNull() {
        assertNull(FileIO.resolveSourceFilter("unknown"));
    }
}