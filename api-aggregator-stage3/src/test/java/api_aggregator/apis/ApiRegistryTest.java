package api_aggregator.apis;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ApiRegistryTest {

    @Test
    void getAll_returnsThreeApis() {
        Map<String, ApiClient> all = ApiRegistry.getAll();
        assertEquals(3, all.size());
        assertTrue(all.containsKey("weatherApi"));
        assertTrue(all.containsKey("cryptoApi"));
        assertTrue(all.containsKey("newsApi"));
    }

    @Test
    void getByName_existingName_returnsClient() {
        assertNotNull(ApiRegistry.getByName("weatherApi"));
        assertNotNull(ApiRegistry.getByName("cryptoApi"));
        assertNotNull(ApiRegistry.getByName("newsApi"));
    }

    @Test
    void getByName_nonExistingName_returnsNull() {
        assertNull(ApiRegistry.getByName("unknown"));
    }

    @Test
    void contains_existingName_returnsTrue() {
        assertTrue(ApiRegistry.contains("weatherApi"));
        assertFalse(ApiRegistry.contains("fake"));
    }
}