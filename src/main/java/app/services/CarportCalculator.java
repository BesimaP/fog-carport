package app.services;

public class CarportCalculator {

    public static final int FRONT_OVERHANG = 100;
    public static final int BACK_OVERHANG  = 30;
    public static final int BURIED_DEPTH   = 90;
    public static final int RAFTER_DISTANCE = 55;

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
    public int getTotalPosts(){
        int numberOfPosts = getPostsPerSide() * 2;

        if (hasShed()) {
            numberOfPosts += 2;  // tool shed (internal corners)
            numberOfPosts += 1;  // loose door post
        }

        return numberOfPosts;
    }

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
}
