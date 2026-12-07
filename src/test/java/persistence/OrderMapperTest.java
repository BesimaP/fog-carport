    package persistence;

    import app.dto.OrderDto;
    import app.entities.Order;
    import app.entities.OrderItem;
    import app.entities.Status;
    import app.entities.User;
    import app.exceptions.DatabaseException;
    import org.junit.jupiter.api.Test;
    import java.sql.Connection;
    import java.util.List;

    import static org.junit.jupiter.api.Assertions.assertEquals;
    import static org.junit.jupiter.api.Assertions.assertNull;

    public class OrderMapperTest extends TestDatabase{

        @Test
        void createOrderGivesNewOrderAnId() throws Exception {
            try(Connection connection = connectionPool.getConnection()){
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

        // Checks that only the order with status INQUIRY is returned
        @Test
        void getOrdersByStatusReturnsOnlyOrdersWithThatStatus() throws DatabaseException {
            List<OrderDto> orders = orderMapper.getOrdersByStatus(Status.INQUIRY);
            assertEquals(1, orders.size());
            assertEquals(1, orders.get(0).getOrderId());
        }

        // Checks that the filter also works for a different status (not just INQUIRY)
        @Test
        void getOrdersByStatusReturnsOrdersForOfferSent() throws DatabaseException {
            List<OrderDto> orders = orderMapper.getOrdersByStatus(Status.OFFER_SENT);
            assertEquals(1, orders.size());
            assertEquals(2, orders.get(0).getOrderId());
        }


    }
