    package app.persistence;

    import app.dto.OrderDto;
    import app.entities.Order;
    import app.entities.Status;
    import app.entities.User;
    import app.exceptions.DatabaseException;
    import org.junit.jupiter.api.Test;
    import org.junit.jupiter.params.ParameterizedTest;
    import org.junit.jupiter.params.provider.CsvSource;

    import java.sql.Connection;
    import java.util.List;

    import static org.junit.jupiter.api.Assertions.assertEquals;
    import static org.junit.jupiter.api.Assertions.assertNull;

public class OrderMapperIT extends TestDatabase {

    @Test
    void createOrderGivesNewOrderAnId() throws Exception {
        try (Connection connection = connectionPool.getConnection()) {
            User user = userMapper.getUserByEmail("kunde@test.dk", connection);
            Order order = new Order(user, 600, 780, 210, null, null, null);
            orderMapper.createOrder(order, connection);
            assertEquals(4, order.getOrderId());
        }
    }

    // ---------- getOrderById ----------

    // Checks that the order's measurements, status, and customer name are read correctly

    @Test
    void getOrderByIdReturnsTheCorrectOrder() throws DatabaseException {
        Order order = orderMapper.getOrderById(1);
        assertEquals(600, order.getWidth());
        assertEquals(780, order.getLength());
        assertEquals(230, order.getHeight());
        assertEquals(Status.INQUIRY, order.getStatus());
        assertEquals("Test Kunde", order.getUser().getName());
    }

    // Checks that a missing order id returns null instead of throwing
    @Test
    void getOrderByIdReturnsNullWhenOrderDoesNotExist() throws DatabaseException {
        Order order = orderMapper.getOrderById(999);
        assertNull(order);
    }

    // ---------- getOrdersByStatus ----------

    // Each status has exactly one order in the test data
    @ParameterizedTest
    @CsvSource({
            "INQUIRY,    1",
            "OFFER_SENT, 2",
            "PAID,       3"
    })
    void getOrdersByStatusReturnsOnlyOrdersWithThatStatus(Status status, int expectedOrderId) throws DatabaseException {
        List<OrderDto> orders = orderMapper.getOrdersByStatus(status);
        assertEquals(1, orders.size());
        assertEquals(expectedOrderId, orders.get(0).getOrderId());
    }


}
