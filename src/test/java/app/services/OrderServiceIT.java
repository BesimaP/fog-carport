package app.services;

import app.entities.Order;
import app.entities.Status;
import app.exceptions.DatabaseException;
import app.persistence.TestDatabase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderServiceIT extends TestDatabase {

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
}
