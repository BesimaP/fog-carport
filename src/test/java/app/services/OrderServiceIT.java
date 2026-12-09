package app.services;

import app.entities.Order;
import app.entities.Status;
import app.entities.User;
import app.exceptions.DatabaseException;
import app.exceptions.WrongLoginException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mindrot.jbcrypt.BCrypt;
import app.persistence.TestDatabase;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

public class OrderServiceIT extends TestDatabase {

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
            fail("Der skulle være kastet en WrongLoginException");
        } catch (WrongLoginException e) {
            assertEquals("Forkert e-mail eller adgangskode", e.getMessage());
        }
    }

    @Test
    void payOrderSavesStatusAsPaid() throws Exception {
        orderService.payOrder(2);
        Order order = orderMapper.getOrderById(2);
        assertEquals(Status.PAID, order.getStatus());
    }

    // Order 1 is an inquiry and order 3 is already paid, so neither can be paid
    @ParameterizedTest
    @CsvSource({
            "1, INQUIRY",
            "3, PAID"
    })
    void payOrderThrowsWhenStatusIsNotOfferSent(int orderId, Status expectedStatus) throws Exception {
        assertThrows(DatabaseException.class, () -> orderService.payOrder(orderId));
        Order order = orderMapper.getOrderById(orderId);
        assertEquals(expectedStatus, order.getStatus());
    }

    // Checks that sending an offer on a new inquiry saves the sales price and the status "Tilbud sendt"
    @Test
    void sendOfferSavesSalesPriceAndStatus() throws DatabaseException {
        orderService.sendOffer(1, 15000.0);
        Order order = orderMapper.getOrderById(1);
        assertEquals(Status.OFFER_SENT, order.getStatus());
        assertEquals(15000.0, order.getSalesPrice(), 0.001);
    }

    // Checks that an offer can only be sent on an inquiry, and that the status does not change
    @ParameterizedTest
    @CsvSource({
            "2, OFFER_SENT",   // order 2 already has an offer
            "3, PAID"          // order 3 is already paid
    })
    void sendOfferThrowsWhenStatusIsNotInquiry(int orderId, Status expectedStatus) throws DatabaseException {
        // sendOffer must throw, because the order is not a new inquiry
        assertThrows(DatabaseException.class, () -> orderService.sendOffer(orderId, 15000.0));

        // The status in the database must be the same as before
        Order order = orderMapper.getOrderById(orderId);
        assertEquals(expectedStatus, order.getStatus());
    }

    // Checks that sending an offer on an order that does not exist throws an error
    @Test
    void sendOfferThrowsWhenOrderDoesNotExist() {
        // There is no order 99 in the test data
        assertThrows(DatabaseException.class, () -> orderService.sendOffer(99, 15000.0));
    }

    }

