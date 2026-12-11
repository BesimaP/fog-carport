package app.services;

import app.exceptions.InvalidMeasurementException;

public class CarportCalculator {

    public static final int FRONT_OVERHANG = 100;
    public static final int BACK_OVERHANG  = 30;
    public static final int BURIED_DEPTH   = 90;
    public static final int RAFTER_DISTANCE = 55;
    public static final int SHORT_BOARD = 360;
    public static final int LONG_BOARD  = 540;
    public static final int SHORT_PLATE = 360;
    public static final int LONG_PLATE  = 600;
    public static final int PLATE_WIDTH = 100;   // one row of roof plates covers about 100 cm
    // Limits for the measurements the customer can choose (also used in the dropdowns)
    public static final int MIN_WIDTH = 240;
    public static final int MAX_WIDTH = 600;
    public static final int MIN_LENGTH = 240;
    public static final int MAX_LENGTH = 780;
    public static final int MIN_HEIGHT = 210;
    public static final int MAX_HEIGHT = 240;
    public static final int STEP = 30;
    public static final int HEIGHT_STEP = 10;
    public static final int MIN_SHED = 150;
    public static final int MAX_SHED_LENGTH = 300;
    public static final int MIN_HEIGHT_WITH_SHED = 240;

    private final int width;
    private final int length;
    private final int height;
    private final int shedWidth;   // tool shed width (0 = no tool shed)
    private final int shedLength;   // tool shed length (0 = no tool shed)

    // For drawing
    public CarportCalculator(int width, int length) {
        this(width, length, 0, 0, 0);
    }

    // Carport without a tool shed
    public CarportCalculator(int width, int length, int height) {
        this(width, length, height, 0, 0);
    }

    // Carport with all measurements, including an optional tool shed
    public CarportCalculator(int width, int length, int height, int shedWidth, int shedLength) {
        this.width = width;
        this.length = length;
        this.height = height;
        this.shedWidth = shedWidth;
        this.shedLength = shedLength;
    }

    // Has a tool shed?
    public boolean hasShed() {
        return shedWidth > 0 && shedLength > 0;
    }

    // ---------- Posts ----------
    // Maximum distance between posts
    public int getMaxPostDistance() {
        if (width <= 200) return 320;
        if (width <= 300) return 280;
        if (width <= 400) return 250;
        if (width <= 500) return 230;
        return 220;
    }

    // Post length = height + embedment depth
    public int getPostLength() {
        return height + BURIED_DEPTH;
    }

    // Posts on one side of the carport (without tool shed posts)
    public int getPostsPerSide() {
        int span = length - FRONT_OVERHANG - BACK_OVERHANG;
        return (int) Math.ceil((double) span / getMaxPostDistance()) + 1;
    }

    // Posts count
    public int getTotalPosts() {
        int numberOfPosts = getPostsPerSide() * 2;

        if (hasShed()) {
            numberOfPosts += 2;  // tool shed (internal corners)
            numberOfPosts += 1;  // loose door post
        }

        return numberOfPosts;
    }

    // ---------- Beams and rafters ----------
    // Beam count
    public int getBeamCount() {
        return 2;
    }

    // Beam length
    public int getBeamLength() {
        return length;
    }

    // Rafters count: about 55 cm apart, with a rafter at both ends
    public int getRafterCount() {
        return (int) Math.round(length / (double) RAFTER_DISTANCE) + 1;
    }

    // Rafters length
    public int getRafterLength() {
        return width;
    }

    // ---------- Stern and water board ----------
    // Each edge gets 2 boards, so one board must cover half the edge: 540 if half is over 360, else 360
    private int getBoardLengthForEdge(int edge) {
        return edge / 2 > SHORT_BOARD ? LONG_BOARD : SHORT_BOARD;
    }

    // Board length for the front and back (as long as the width). 600 -> 360
    public int getFrontSternLength() {
        return getBoardLengthForEdge(width);
    }

    // Board length for the sides (as long as the carport). 780 -> 540
    public int getSideSternLength() {
        return getBoardLengthForEdge(length);
    }

    // Under stern, front and back: 2 boards + 2 boards
    public int getUnderSternFrontBackCount() {
        return 4;
    }

    // Under stern, sides: 2 boards on each side
    public int getUnderSternSideCount() {
        return 4;
    }

    // Over stern, front: 2 boards (the back has none, like CP01)
    public int getOverSternFrontCount() {
        return 2;
    }

    // Over stern, sides: 2 boards on each side
    public int getOverSternSideCount() {
        return 4;
    }

    // ---------- Roof plates ----------
    // Rows of roof plates across the width, rounded up so the whole roof is covered. 600 -> 6
    public int getRoofRows() {
        return (int) Math.ceil((double) width / PLATE_WIDTH);
    }

    // Every row gets one long plate (600 cm)
    public int getLongPlateCount() {
        return getRoofRows();
    }

    // If the carport is longer than 600 cm, every row also gets a short plate (360 cm). 780 -> 6
    public int getShortPlateCount() {
        return length > LONG_PLATE ? getRoofRows() : 0;
    }

    // Checks that the measurements are inside the limits of the dropdowns.
    // Used by both placeOrder and updateMeasurements, so the rules are only written one place
    public static void checkMeasurements(int width, int length, int height, Integer shedWidth, Integer shedLength)
            throws InvalidMeasurementException {
        if (width < MIN_WIDTH || width > MAX_WIDTH
                || length < MIN_LENGTH || length > MAX_LENGTH
                || height < MIN_HEIGHT || height > MAX_HEIGHT) {
            throw new InvalidMeasurementException("Vælg mål fra listerne");
        }

        // The shed is optional, so it is only checked when the customer chose one
        if (shedWidth != null && shedLength != null) {
            if (shedWidth < MIN_SHED || shedLength < MIN_SHED
                    || shedLength > MAX_SHED_LENGTH) {
                throw new InvalidMeasurementException("Vælg mål fra listerne");
            }
            if (height < MIN_HEIGHT_WITH_SHED) {
                throw new InvalidMeasurementException("Med redskabsrum skal højden være mindst 240 cm");
            }
            if (shedWidth > width) {
                throw new InvalidMeasurementException("Redskabsrummet må ikke være bredere end carporten");
            }
            if (shedLength > length) {
                throw new InvalidMeasurementException("Redskabsrummet må ikke være dybere end carporten");
            }
        }
    }

}
