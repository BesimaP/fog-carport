    package services;

    import app.entities.Order;
    import app.entities.User;
    import org.junit.jupiter.api.Test;
    import org.mindrot.jbcrypt.BCrypt;
    import persistence.TestDatabase;

    import java.sql.Connection;

    import static org.junit.jupiter.api.Assertions.*;

    public class OrderServiceTest extends TestDatabase {

        @Test
        void placeOrder_newEmail_createsUserWithHashedPassword() throws Exception {
            User user = new User("Ny Kunde", "ny@test.dk", "33333333", "Nyvej 3", null);
            Order order = new Order(user, 600, 780, 210, null, null, null);
            orderService.placeOrder(order, "hemmelig");
            try (Connection connection = connectionPool.getConnection()) {
                User saved = userMapper.getUserByEmail("ny@test.dk", connection);
                assertNotNull(saved);
                assertNotEquals("hemmelig", saved.getPasswordHash());
                assertTrue(BCrypt.checkpw("hemmelig", saved.getPasswordHash()));
            }
        }

        @Test
        void placeOrder_loggedIn_noNewUser() throws Exception {
            try (Connection connection = connectionPool.getConnection()) {
                User user = userMapper.getUserByEmail("kunde@test.dk", connection);
                Order order = new Order(user, 600, 780, 210, null, null, null);
                orderService.placeOrder(order, null);
                assertEquals(4, order.getOrderId());
                assertEquals(1, order.getUser().getUserId());
            }
        }
    }
