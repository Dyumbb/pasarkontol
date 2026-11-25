package id.pasarkita.order;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
        SELECT o.id, c.id, c.name, o.total, o.status, o.createdAt
        FROM CustomerOrder o
        JOIN o.customer c
        """)
    List<Object[]> findOrderRows(Pageable pageable);

    @Query("""
        SELECT o.id, c.id, c.name, o.total, o.status, o.createdAt
        FROM CustomerOrder o
        JOIN o.customer c
        WHERE o.status = :status
        """)
    List<Object[]> findOrderRowsByStatus(@Param("status") String status, Pageable pageable);

    @Query(value = "SELECT count(*) FROM orders", nativeQuery = true)
    long countAllOrders();

    @Query(value = "SELECT count(*) FROM orders WHERE status = :status", nativeQuery = true)
    long countOrdersByStatus(@Param("status") String status);

    @Query(value = "SELECT order_id, id FROM order_line WHERE order_id IN (:orderIds)", nativeQuery = true)
    List<Object[]> findLineIdsByOrderIds(@Param("orderIds") List<Long> orderIds);
}