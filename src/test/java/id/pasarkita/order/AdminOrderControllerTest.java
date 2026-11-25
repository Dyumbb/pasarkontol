package id.pasarkita.order;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.pasarkita.catalog.Product;
import id.pasarkita.customer.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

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

        Customer customer = mock(Customer.class);
        when(customer.getId()).thenReturn(10L);
        when(customer.getName()).thenReturn("Budi Santoso");

        Product product = mock(Product.class);
        Order order = new Order(customer, new BigDecimal("150000.00"), new BigDecimal("150000.00"));
        ReflectionTestUtils.setField(order, "id", 99L);
        ReflectionTestUtils.setField(order, "createdAt", Instant.parse("2026-11-20T10:00:00Z"));
        order.addLine(new OrderLine(product, 2, new BigDecimal("50000.00")));
        order.addLine(new OrderLine(product, 1, new BigDecimal("50000.00")));

        PageRequest pageable = PageRequest.of(0, 20);
        when(repo.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(order), pageable, 1));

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