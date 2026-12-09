package app.services;

import app.entities.Order;
import app.entities.Status;
import app.exceptions.DatabaseException;
import app.persistence.TestDatabase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderServiceIT extends TestDatabase {

    @Test
    void payOrderSavesStatusAsPaid() throws Exception {
        orderService.payOrder(2);
        Order order = orderMapper.getOrderById(2);
        assertEquals(Status.PAID, order.getStatus());
    }

    @Test
    void payOrderThrowsWhenOrderHasNoOffer() throws Exception {
        assertThrows(DatabaseException.class, () -> orderService.payOrder(1));
        Order order = orderMapper.getOrderById(1);
        assertEquals(Status.INQUIRY, order.getStatus());
    }
}
