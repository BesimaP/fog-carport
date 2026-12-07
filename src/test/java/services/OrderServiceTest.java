    package services;

    import app.entities.Order;
    import app.entities.User;
    import app.exceptions.DatabaseException;
    import org.junit.jupiter.api.Test;
    import org.mindrot.jbcrypt.BCrypt;
    import persistence.TestDatabase;

    import java.sql.Connection;

    import static org.junit.jupiter.api.Assertions.*;

    public class OrderServiceTest extends TestDatabase {

        @Test
        void placeOrderWithNewEmailCreatesUserWithHashedPassword() throws Exception {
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
        void placeOrderWhenLoggedInCreatesNoNewUser() throws Exception {
            try (Connection connection = connectionPool.getConnection()) {
                User user = userMapper.getUserByEmail("kunde@test.dk", connection);
                Order order = new Order(user, 600, 780, 210, null, null, null);
                orderService.placeOrder(order, null);
                assertEquals(4, order.getOrderId());
                assertEquals(1, order.getUser().getUserId());
            }
        }

        @Test
        void placeOrderWithKnownEmailAndWrongPasswordThrows() throws Exception {
            User user = new User("Test", "kunde@test.dk", "12345678", "Testvej 1", null);
            Order order = new Order(user, 600, 780, 210, null, null, null);
            try {
                orderService.placeOrder(order, "forkert");
                fail("Der skulle være kastet en DatabaseException");
            } catch (DatabaseException e) {
                assertEquals("Forkert e-mail eller adgangskode", e.getMessage());
            }
        }
    }
