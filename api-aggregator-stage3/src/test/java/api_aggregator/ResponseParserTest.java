package api_aggregator;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResponseParserTest {

    @Test
    void parseResponseToObject_validJson_returnsRecord() {
        String source = "weatherApi";
        String json = "{\"temp\":20}";
        ApiDataStorage record = ResponseParser.parseResponseToObject(source, json);
        assertNotNull(record);
        assertEquals(source, record.source());
        assertNotNull(record.id());
        assertNotNull(record.timestamp());
        JsonNode data = record.data();
        assertEquals(20, data.get("temp").asInt());
    }

    @Test
    void parseResponseToObject_nullResponse_returnsNull() {
        assertNull(ResponseParser.parseResponseToObject("test", null));
    }

    @Test
    void parseResponseToObject_invalidJson_returnsNull() {
        assertNull(ResponseParser.parseResponseToObject("test", "{not json"));
    }
}