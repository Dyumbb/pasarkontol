package id.pasarkita.order;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminOrderControllerTest {

    @Test
    void kontrakJsonDaftarOrderTetapTerjaga() throws Exception {
        OrderRepository repo = mock(OrderRepository.class);

        when(repo.findOrderRows(any(PageRequest.class)))
                .thenReturn(List.<Object[]>of(new Object[]{
                        99L, 10L, "Budi Santoso",
                        new BigDecimal("150000.00"), "PAID",
                        Instant.parse("2026-11-20T10:00:00Z")
                }));
        when(repo.countAllOrders()).thenReturn(1L);
        when(repo.findLineIdsByOrderIds(List.of(99L)))
                .thenReturn(List.of(new Object[]{99L, 1L}, new Object[]{99L, 2L}));

        AdminOrderController controller = new AdminOrderController(repo);
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        JsonNode root = mapper.readTree(mapper.writeValueAsString(controller.list(null, 0, 20)));

        assertEquals(0, root.path("number").asInt());
        assertEquals(1, root.path("totalPages").asInt());
        JsonNode item = root.path("content").get(0);
        assertEquals(99L, item.path("id").asLong());
        assertEquals("Budi Santoso", item.path("customer").path("name").asText());
        assertEquals(0, new BigDecimal("150000.00").compareTo(item.path("total").decimalValue()));
        assertEquals("PAID", item.path("status").asText());
        assertTrue(item.hasNonNull("createdAt"));
        assertTrue(item.path("lines").isArray());
        assertEquals(2, item.path("lines").size());
    }
}