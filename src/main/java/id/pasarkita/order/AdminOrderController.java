package id.pasarkita.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
class AdminOrderController {

    private final OrderRepository orders;

    AdminOrderController(OrderRepository orders) {
        this.orders = orders;
    }

    @GetMapping("/api/admin/orders")
    Page<AdminOrderResponse> list(@RequestParam(required = false) String status,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        List<Object[]> rows = (status == null)
                ? orders.findOrderRows(pageable)
                : orders.findOrderRowsByStatus(status, pageable);

        if (rows.isEmpty()) {
            long total = (status == null) ? 0L : orders.countOrdersByStatus(status);
            return new PageImpl<>(List.of(), pageable, total);
        }

        List<Long> orderIds = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            orderIds.add(((Number) row[0]).longValue());
        }

        Map<Long, List<OrderLineSummary>> linesByOrderId = new HashMap<>(rows.size());
        for (Object[] lineRow : orders.findLineIdsByOrderIds(orderIds)) {
            Long orderId = ((Number) lineRow[0]).longValue();
            Long lineId = ((Number) lineRow[1]).longValue();
            linesByOrderId.computeIfAbsent(orderId, k -> new ArrayList<>())
                    .add(new OrderLineSummary(lineId));
        }

        List<AdminOrderResponse> content = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            Long orderId = ((Number) row[0]).longValue();
            Long customerId = ((Number) row[1]).longValue();
            String customerName = (String) row[2];
            BigDecimal total = (BigDecimal) row[3];
            String orderStatus = (String) row[4];
            Instant createdAt = (Instant) row[5];

            content.add(new AdminOrderResponse(
                    orderId,
                    new CustomerSummary(customerId, customerName),
                    orderStatus,
                    total,
                    createdAt,
                    linesByOrderId.getOrDefault(orderId, List.of())
            ));
        }

        long totalElements = (status == null)
                ? orders.countAllOrders()
                : orders.countOrdersByStatus(status);

        return new PageImpl<>(content, pageable, totalElements);
    }

    record AdminOrderResponse(
            Long id,
            CustomerSummary customer,
            String status,
            BigDecimal total,
            Instant createdAt,
            List<OrderLineSummary> lines
    ) {}

    record CustomerSummary(Long id, String name) {}

    record OrderLineSummary(Long id) {}
}