package app.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import app.exceptions.InvalidMeasurementException;

import static org.junit.jupiter.api.Assertions.*;

// Most tests are @ParameterizedTest: the same test runs once for every row in @CsvSource.
// Each row is "input,expected", e.g. "210,300" means input 210 should give 300.
public class CarportCalculatorTest {
    private CarportCalculator calculator;

    // Creates a new calculator with CP01's measurements (600 x 780, height 230) before every test
    @BeforeEach
    void setup() {
        // width 600, length 780, height 230 (the standard carport from Fog's example CP01)
        calculator = new CarportCalculator(600, 780, 230);
    }

    // ---------- Posts ----------

    // Checks that the post length is the carport height plus 90 cm buried in the ground
    @ParameterizedTest
    @CsvSource({"210,300", "230,320", "240,330"})   // height, expected post length
    void postLengthIsHeightPlusBuriedDepth(int height, int expected) {
        // Only the height matters here, so width and length are fixed
        CarportCalculator c = new CarportCalculator(600, 780, height);
        // 210 + 90 = 300, 230 + 90 = 320, 240 + 90 = 330
        assertEquals(expected, c.getPostLength());
    }

    // Checks the max post distance in each width group and at the boundaries where it changes
    @ParameterizedTest
    @CsvSource({"200,320", "300,280", "301,250", "400,250", "401,230", "500,230", "501,220", "600,220"})   // width, expected distance
    void maxPostDistanceForWidth(int width, int expected) {
        // One value per group (equivalence partitioning) + the values just over each boundary
        CarportCalculator c = new CarportCalculator(width, 780, 230);
        // e.g. 300 is still in the "<= 300" group (280), but 301 is in the next group (250)
        assertEquals(expected, c.getMaxPostDistance());
    }

    // Checks the number of posts per side for a short, a medium and the longest carport
    @ParameterizedTest
    @CsvSource({"240,2", "480,3", "780,4"})   // length, expected posts per side
    void postsPerSideForLength(int length, int expected) {
        // Width 600 gives max post distance 220
        CarportCalculator c = new CarportCalculator(600, length, 230);
        // e.g. 780: (780 - 100 - 30) = 650 cm between posts -> 650 / 220 = 2.95 -> rounded up 3 -> + 1 = 4
        assertEquals(expected, c.getPostsPerSide());
    }

    // Checks that the shed adds 3 extra posts (2 corners + 1 door post) to the total
    @ParameterizedTest
    @CsvSource({"0,0,8", "200,200,11"})   // shed width, shed length, expected total posts
    void totalPostsWithAndWithoutShed(int shedWidth, int shedLength, int expected) {
        // 0,0 means no shed
        CarportCalculator c = new CarportCalculator(600, 780, 230, shedWidth, shedLength);
        // Without shed: 4 per side x 2 sides = 8. With shed: 8 + 3 = 11
        assertEquals(expected, c.getTotalPosts());
    }

    // ---------- Tool shed ----------

    // Checks that hasShed is only true when both shed width and shed length are set
    @ParameterizedTest
    @CsvSource({"0,0,false", "200,0,false", "0,200,false", "200,200,true"})   // shed width, shed length, expected
    void hasShedOnlyWithBothMeasurements(int shedWidth, int shedLength, boolean expected) {
        CarportCalculator c = new CarportCalculator(600, 780, 230, shedWidth, shedLength);
        // Only the last row has both measurements, so only that one has a shed
        assertEquals(expected, c.hasShed());
    }

    // ---------- Rafters ----------

    // Checks that the rafter length is the same as the carport width
    @ParameterizedTest
    @CsvSource({"240,240", "420,420", "600,600"})   // width, expected rafter length
    void rafterLengthIsCarportWidth(int width, int expected) {
        // Smallest, middle and largest width from the order form
        CarportCalculator c = new CarportCalculator(width, 780, 230);
        // The rafters go across the carport, so they are as long as the width
        assertEquals(expected, c.getRafterLength());
    }

    // Checks the rafter count (about 55 cm apart, with a rafter at both ends)
    @ParameterizedTest
    @CsvSource({"240,5", "600,12", "780,15"})   // length, expected rafter count
    void rafterCountForLength(int length, int expected) {
        CarportCalculator c = new CarportCalculator(600, length, 230);
        // e.g. 780 / 55 = 14.18 -> rounded 14 -> + 1 (rafter at the end) = 15
        assertEquals(expected, c.getRafterCount());
    }

    // ---------- Stern boards ----------

    // Checks that the front board uses the short board length
    @Test
    void frontSternLengthIsShortBoard() {
        // Uses the standard calculator from setup (width 600).
        // A normal @Test is enough: the width is max 600, so half of it (300) is never over 360
        assertEquals(360, calculator.getFrontSternLength());
    }

    // Checks the side board length around the boundary edge/2 > 360.
    // Uses length (not width), since only the length can go above 720 in the order form
    @ParameterizedTest
    @CsvSource({"600,360", "720,360", "750,540", "780,540"})   // length, expected board length
    void sideSternLengthForLength(int length, int expected) {
        CarportCalculator c = new CarportCalculator(600, length, 230);
        // 720 / 2 = 360 is not over 360 -> short board (360). 750 / 2 = 375 is over -> long board (540)
        assertEquals(expected, c.getSideSternLength());
    }

    // ---------- Roof plates ----------

    // Checks the number of roof plate rows, rounded up so the whole roof is covered
    @ParameterizedTest
    @CsvSource({"240,3", "330,4", "600,6"})   // width, expected rows
    void roofRowsForWidth(int width, int expected) {
        CarportCalculator c = new CarportCalculator(width, 780, 230);
        // One row covers 100 cm: 240 / 100 = 2.4 -> 3 rows, 330 / 100 = 3.3 -> 4 rows, 600 / 100 = 6 rows
        assertEquals(expected, c.getRoofRows());
    }

    // Checks that a short plate is only added per row when the carport is longer than 600 cm
    @ParameterizedTest
    @CsvSource({"600,0", "630,6", "780,6"})   // length, expected short plates
    void shortPlateCountForLength(int length, int expected) {
        // Width 600 gives 6 rows
        CarportCalculator c = new CarportCalculator(600, length, 230);
        // 600 is not longer than 600 -> 0. 630 and 780 are longer -> 1 short plate per row = 6
        assertEquals(expected, c.getShortPlateCount());
    }

    // ---------- Check measurements ----------

    // Width 240 and 600 are allowed
    @ParameterizedTest
    @CsvSource({"240", "600"})
    void checkMeasurementsAcceptsValidWidth(int width) throws InvalidMeasurementException {
        // If the measurements are wrong, an exception is thrown and the test fails
        CarportCalculator.checkMeasurements(width, 480, 230, null, null);
    }

    // Width 239 and 601 are not allowed
    @ParameterizedTest
    @CsvSource({"239", "601"})
    void checkMeasurementsRejectsInvalidWidth(int width) {
        try {
            CarportCalculator.checkMeasurements(width, 480, 230, null, null);
            fail("The width should not be allowed");
        } catch (InvalidMeasurementException e) {
            // The exception was thrown, so the test passes
        }
    }

    // With a shed the height must be at least 240 cm
    @Test
    void checkMeasurementsRejectsLowHeightWithShed() {
        try {
            CarportCalculator.checkMeasurements(600, 780, 230, 200, 200);
            fail("Height 230 should not be allowed with a shed");
        } catch (InvalidMeasurementException e) {
            // The exception was thrown, so the test passes
        }
    }

}