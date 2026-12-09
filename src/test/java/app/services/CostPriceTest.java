package app.services;

import app.entities.Material;
import app.entities.OrderItem;
import app.services.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
        plate = new Material(6, "1006", "Plastmo Ecolite blåtonet", "stk", 350.00);
    }

    // Unit "m": price per meter × length in meters × quantity (45 kr per meter)
    @ParameterizedTest
    @CsvSource({
            "300, 4, 540.0",    // 45 * 3.0 m * 4
            "480, 2, 432.0",    // 45 * 4.8 m * 2
            "250, 1, 112.5",    // 45 * 2.5 m * 1
            "320, 8, 1152.0"    // 45 * 3.2 m * 8
    })
    void calcCostPriceUsesLengthInMetersForUnitMeter(int length, int quantity, double expected) {
        // Arrange
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(post, length, quantity, "Stolper"));

        // Act
        double costPrice = orderService.calcCostPrice(items);

        // Assert
        assertEquals(expected, costPrice, 0.001);
    }

    // Unit "stk": price per piece × quantity. The length must not matter (350 kr per piece)
    @ParameterizedTest
    @CsvSource({
            "600, 6, 2100.0",   // 350 * 6
            "300, 6, 2100.0",   // other length, same price
            "600, 1, 350.0"     // 350 * 1
    })
    void calcCostPriceIgnoresLengthForUnitPiece(int length, int quantity, double expected) {
        // Arrange
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(plate, length, quantity, "Tagplader"));

        // Act
        double costPrice = orderService.calcCostPrice(items);

        // Assert
        assertEquals(expected, costPrice, 0.001);
    }

    // Several lines are added together: post line (per meter) + plate line (per piece)
    @ParameterizedTest
    @CsvSource({
            "300, 4, 6, 2640.0",   // 540   + 2100
            "480, 2, 1, 782.0",    // 432   + 350
            "320, 8, 3, 2202.0",   // 1152  + 1050
            "250, 1, 2, 812.5"     // 112.5 + 700
    })
    void calcCostPriceAddsAllLines(int postLength, int postQuantity, int plateQuantity, double expected) {
        // Arrange: one post line (per meter) and one plate line (per piece)
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(post, postLength, postQuantity, "Stolper"));
        items.add(new OrderItem(plate, 600, plateQuantity, "Tagplader"));

        // Act
        double costPrice = orderService.calcCostPrice(items);

        // Assert
        assertEquals(expected, costPrice, 0.001);
    }

}
