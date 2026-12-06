package services;

import app.entities.Material;
import app.entities.OrderItem;
import app.services.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CostPriceTest {

    private OrderService orderService;
    private Material post;   // price per meter
    private Material plate;  // price per piece

    @BeforeEach
    void setUp() {
        // calcCostPrice does not use the connection pool or the mappers, so they can be null
        orderService = new OrderService(null, null, null, null, null);
        post = new Material(1, "1001", "97x97 mm trykimp. stolpe", "m", 45.00);
        plate = new Material(6, "1006", "Plastmo Ecolite blåtonet 600 cm", "stk", 350.00);
    }

    @Test
    void calcCostPrice_unitMeter_usesLengthInMeters() {
        // Arrange: 4 posts of 300 cm at 45 kr per meter
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(post, 300, 4, "Stolper"));

        // Act
        double costPrice = orderService.calcCostPrice(items);

        // Assert: 45 * 3 m * 4 = 540
        assertEquals(540.00, costPrice, 0.001);
    }

    @Test
    void calcCostPrice_unitPiece_ignoresLength() {
        // Arrange: 6 roof plates at 350 kr per piece
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(plate, 600, 6, "Tagplader"));

        // Act
        double costPrice = orderService.calcCostPrice(items);

        // Assert: 350 * 6 = 2100 (the length does not matter for "stk")
        assertEquals(2100.00, costPrice, 0.001);
    }

    @Test
    void calcCostPrice_severalLines_addsAllLines() {
        // Arrange: one post line (per meter) and one plate line (per piece)
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(post, 300, 4, "Stolper"));
        items.add(new OrderItem(plate, 600, 6, "Tagplader"));

        // Act
        double costPrice = orderService.calcCostPrice(items);

        // Assert: 540 + 2100 = 2640
        assertEquals(2640.00, costPrice, 0.001);
    }

}
