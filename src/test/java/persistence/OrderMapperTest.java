    package persistence;

    import app.entities.Order;
    import app.entities.User;
    import org.junit.jupiter.api.Test;
    import java.sql.Connection;
    import static org.junit.jupiter.api.Assertions.assertEquals;

    public class OrderMapperTest extends TestDatabase{

        @Test
        void createOrder_newOrder_getsId() throws Exception {
            try(Connection connection = connectionPool.getConnection()){
                User user = userMapper.getUserByEmail("kunde@test.dk", connection);
                Order order = new Order(user, 600, 780, 210, null, null, null);
                orderMapper.createOrder(order, connection);
                assertEquals(4, order.getOrderId());
            }
        }
    }
