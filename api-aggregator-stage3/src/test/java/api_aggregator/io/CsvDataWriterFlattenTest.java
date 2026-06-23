package api_aggregator.io;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class CsvDataWriterFlattenTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private Map<String, String> invokeFlattenJson(String prefix, JsonNode node) throws Exception {
        Method method = CsvDataWriter.class.getDeclaredMethod("flattenJson", String.class, JsonNode.class);
        method.setAccessible(true);
        return (Map<String, String>) method.invoke(null, prefix, node);
    }

    @Test
    void flattenJson_simpleObject_returnsFlatMap() throws Exception {
        JsonNode node = mapper.readTree("{\"a\":1, \"b\":{\"c\":\"hello\"}}");
        Map<String, String> flat = invokeFlattenJson("", node);
        assertEquals(2, flat.size());
        assertEquals("1", flat.get("a"));
        assertEquals("hello", flat.get("b.c"));
    }

    @Test
    void flattenJson_array_returnsJsonString() throws Exception {
        JsonNode node = mapper.readTree("{\"arr\":[1,2,3]}");
        Map<String, String> flat = invokeFlattenJson("", node);
        assertEquals("[1,2,3]", flat.get("arr"));
    }

    @Test
    void flattenJson_nullValue_noException() throws Exception {
        JsonNode node = mapper.readTree("{\"nullable\":null}");
        assertDoesNotThrow(() -> invokeFlattenJson("", node));
    }
}
}
}