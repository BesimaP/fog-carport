package service;

import app.services.CarportCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CarportCalculatorTest {
    private CarportCalculator calculator;

    // Creates a new calculator with CP01's measurements (600 x 780, height 230) before every test
    @BeforeEach
    void setup(){
        calculator = new CarportCalculator(600, 780, 230);
    }

    // Checks that the post length is the carport height plus 90 cm buried in the ground
    @Test
    void postLengthIsHeightPlusBuriedDepth(){
        assertEquals(320, calculator.getPostLength());
    }





}
