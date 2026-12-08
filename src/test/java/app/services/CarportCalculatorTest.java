package app.services;

import app.services.CarportCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CarportCalculatorTest {
    private CarportCalculator calculator;

    // Creates a new calculator with CP01's measurements (600 x 780, height 230) before every test
    @BeforeEach
    void setup() {
        calculator = new CarportCalculator(600, 780, 230);

    }

    // Checks that the post length is the carport height plus 90 cm buried in the ground
    @Test
    void postLengthIsHeightPlusBuriedDepth() {
        assertEquals(320, calculator.getPostLength());
    }

    // ---------- hasShed = true or false ----------

    // Checks that hasShed is false when no shed dimensions are given
    @Test
    void hasShedIsFalseWithoutShed() {
        assertFalse(calculator.hasShed());
    }

    // Checks that hasShed is true when both shed width and length are set
    @Test
    void hasShedIsTrueWithShed() {
        CarportCalculator withShed = new CarportCalculator(600, 780, 230, 200, 200);
        assertTrue(withShed.hasShed());
    }

    // ---------- Max post distance ----------

    // Checks the first branch of the step function (width <= 200)
    @Test
    void maxPostDistanceFor200Width() {
        CarportCalculator c = new CarportCalculator(200, 780, 230);
        assertEquals(320, c.getMaxPostDistance());
    }

    // Checks the second branch (width <= 300)
    @Test
    void maxPostDistanceFor300Width() {
        CarportCalculator c = new CarportCalculator(300, 780, 230);
        assertEquals(280, c.getMaxPostDistance());
    }

    // Checks the third branch (width <= 400)
    @Test
    void maxPostDistanceFor400Width() {
        CarportCalculator c = new CarportCalculator(400, 780, 230);
        assertEquals(250, c.getMaxPostDistance());
    }

    // Checks the fourth branch (width <= 500)
    @Test
    void maxPostDistanceFor500Width() {
        CarportCalculator c = new CarportCalculator(500, 780, 230);
        assertEquals(230, c.getMaxPostDistance());
    }

    // Checks the last branch (width > 500)
    @Test
    void maxPostDistanceFor600Width() {
        CarportCalculator c = new CarportCalculator(600, 780, 230);
        assertEquals(220, c.getMaxPostDistance());
    }

    // ---------- Posts ----------

    // Checks the number of posts per side for the standard carport
    @Test
    void postsPerSideForStandardCarport() {
        assertEquals(4, calculator.getPostsPerSide());
    }

    // Checks the total post count without a shed
    @Test
    void totalPostsWithoutShed() {
        assertEquals(8, calculator.getTotalPosts());
    }

    // Checks that the shed adds 3 extra posts (2 corners + 1 door post) to the total
    @Test
    void totalPostsWithShed() {
        CarportCalculator c = new CarportCalculator(600, 780, 230, 200, 200);
        assertEquals(11, c.getTotalPosts());
    }

    // ---------- Rafters ----------

    // Checks the rafter count for the standard carport
    @Test
    void rafterCountForStandardCarport() {
        assertEquals(15, calculator.getRafterCount());
    }

    // ---------- Stern boards ----------

    // Checks that the front board uses the short board length
    @Test
    void frontSternLengthIsShortBoard() {
        assertEquals(360, calculator.getFrontSternLength());
    }

    // Checks that the side board uses the long board length
    @Test
    void sideSternLengthIsLongBoard() {
        assertEquals(540, calculator.getSideSternLength());
    }

    // Uses length (not width), since the order form only allows width up to 600,
    // while length can go up to 780 - so these are the only realistic values that
    // can actually reach the edge/2 > 360 boundary a customer could submit.
    @Test
    void boardLengthBoundaryStillShort() {
        // length = 720 -> edge/2 = 360, not > 360, so SHORT_BOARD
        CarportCalculator c = new CarportCalculator(600, 720, 230);
        assertEquals(360, c.getSideSternLength());
    }

    @Test
    void boardLengthBoundaryBecomesLong() {
        // length = 750 -> edge/2 = 375, > 360, so LONG_BOARD
        CarportCalculator c = new CarportCalculator(600, 750, 230);
        assertEquals(540, c.getSideSternLength());
    }

    // ---------- Roof plates ----------

    // Checks the number of roof plate rows for the standard width
    @Test
    void roofRowsFor600Width() {
        assertEquals(6, calculator.getRoofRows());
    }

    // Checks that a short plate is added per row when the carport is longer than 600 cm
    @Test
    void shortPlateCountWhenLengthOver600() {
        assertEquals(6, calculator.getShortPlateCount());
    }

    // Checks that no short plates are added when the carport is 600 cm or shorter
    @Test
    void shortPlateCountWhenLengthNotOver600() {
        CarportCalculator c = new CarportCalculator(600, 600, 230);
        assertEquals(0, c.getShortPlateCount());
    }
}
