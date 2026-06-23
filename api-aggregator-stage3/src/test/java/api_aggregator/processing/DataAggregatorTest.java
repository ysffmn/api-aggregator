package api_aggregator.processing;

import api_aggregator.ApiDataStorage;
import api_aggregator.apis.RequestSender;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DataAggregatorTest {

    private MockedStatic<RequestSender> requestSenderMock;

    @BeforeEach
    void setUp() {
        requestSenderMock = mockStatic(RequestSender.class);
    }

    @AfterEach
    void tearDown() {
        requestSenderMock.close();
    }

    @Test
    void fetchData_successfulResponses_returnsRecords() {
        requestSenderMock.when(() -> RequestSender.sendRequest(any(HttpGet.class)))
                .thenReturn("{\"test\":\"data\"}");

        List<ApiDataStorage> result = DataAggregator.fetchData(List.of("weatherApi", "cryptoApi"));
        assertEquals(2, result.size());
        assertEquals("weatherApi", result.get(0).source());
        assertEquals("cryptoApi", result.get(1).source());
    }

    @Test
    void fetchData_oneApiFails_returnsOnlySuccessful() {
        requestSenderMock.when(() -> RequestSender.sendRequest(any(HttpGet.class)))
                .thenReturn(null)
                .thenReturn("{\"ok\":true}");

        List<ApiDataStorage> result = DataAggregator.fetchData(List.of("weatherApi", "cryptoApi"));
        assertEquals(1, result.size());
        assertEquals("cryptoApi", result.get(0).source());
    }

    @Test
    void fetchData_unknownApi_skips() {
        List<ApiDataStorage> result = DataAggregator.fetchData(List.of("unknownApi"));
        assertTrue(result.isEmpty());
        requestSenderMock.verifyNoInteractions();
    }
}