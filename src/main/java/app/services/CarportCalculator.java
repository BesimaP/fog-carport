package app.services;

public class CarportCalculator {

    public static final int FRONT_OVERHANG = 100;
    public static final int BACK_OVERHANG  = 30;
    public static final int BURIED_DEPTH   = 90;

    private final int width;
    private final int length;
    private final int height;
    private final int shedWidth;   // tool shed width (0 = no tool shed)
    private final int shedDepth;   // tool shed depth  (0 = no tool shed)

    // For drawing
    public CarportCalculator(int width, int length) {
        this(width, length, 0, 0, 0);
    }

    // Carport without a tool shed
    public CarportCalculator(int width, int length, int height) {
        this(width, length, height, 0, 0);
    }
    public CarportCalculator(int width, int length, int height, int shedWidth, int shedDepth) {
        this.width = width;
        this.length = length;
        this.height = height;
        this.shedWidth = shedWidth;
        this.shedDepth = shedDepth;
    }

    // Has a tool shed?
    public boolean hasShed() {
        return shedWidth > 0 && shedDepth > 0;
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

    // Posts count
    public int getTotalPosts(){
        int span = length - FRONT_OVERHANG - BACK_OVERHANG;
        int postsPerSide = (int) Math.ceil((double) span / getMaxPostDistance()) + 1;
        int numberOfPosts = postsPerSide * 2;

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

    // Rafters count
    public int getRafterCount() {
        return (int) Math.ceil((double) length / 55);
    }

    // Rafters length
    public int getRafterLength() {
        return width;
    }
}
