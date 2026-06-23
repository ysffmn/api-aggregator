package api_aggregator.processing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeneralProcessorTest {

    @Test
    void parseApiPreferences_allInput_returnsAllKeys() {
        String[] result = GeneralProcessor.parseApiPreferences("all");
        assertEquals(3, result.length);
        assertArrayEquals(new String[]{"weatherApi", "cryptoApi", "newsApi"}, result);
    }

    @Test
    void parseApiPreferences_AInput_returnsAllKeys() {
        String[] result = GeneralProcessor.parseApiPreferences("A");
        assertEquals(3, result.length);
    }

    @Test
    void parseApiPreferences_indexCommaList_returnsCorrectNames() {
        assertArrayEquals(new String[]{"weatherApi", "newsApi"}, GeneralProcessor.parseApiPreferences("1,3"));
    }

    @Test
    void parseApiPreferences_nameCommaList_returnsCorrectNames() {
        assertArrayEquals(new String[]{"cryptoApi", "weatherApi"}, GeneralProcessor.parseApiPreferences("cryptoApi,weatherApi"));
    }

    @Test
    void parseApiPreferences_mixedIndexAndName_returnsValid() {
        assertArrayEquals(new String[]{"cryptoApi", "newsApi"}, GeneralProcessor.parseApiPreferences("2,newsApi"));
    }

    @Test
    void parseApiPreferences_invalidIndex_skipsAndContinues() {
        assertArrayEquals(new String[]{"weatherApi", "newsApi"}, GeneralProcessor.parseApiPreferences("1,5,3"));
    }

    @Test
    void parseApiPreferences_unknownName_skips() {
        assertArrayEquals(new String[]{"weatherApi"}, GeneralProcessor.parseApiPreferences("weatherApi,unknownApi"));
    }

    @Test
    void parseApiPreferences_emptyTokens_ignored() {
        assertArrayEquals(new String[]{"weatherApi", "cryptoApi"}, GeneralProcessor.parseApiPreferences("1,,2"));
    }
}