package app.services;

public class CarportSvg {
    private static final double MAX_POST_DISTANCE = 220; // rem table, 6 m width
    private static final double FRONT_OVERHANG = 100;    // CP01 p. 10
    private static final double BACK_OVERHANG = 30;      // CP01 p. 10
    private static final double RAFTER_DISTANCE = 55;    // CP01 p. 10
    private static final String MEASURE_STYLE = "stroke:black; stroke-width:1";
    private int width;
    private int length;
    private Svg svg;

    // Creates the drawing of the carport seen from above, based on its width and length in cm
    public CarportSvg(int width, int length) {
        this.width = width;
        this.length = length;
        // The viewBox starts at -80 -50, so there is room for the measurements
        // to the left of and above the carport, which still starts at (0, 0)
        svg = new Svg("-80 -50 " + (length + 100) + " " + (width + 130), "100%");
        addRafters();
        addBeams();
        addPosts();
        addPerforatedStrap();
        addMeasurements();
    }

    // Returns the finished drawing as svg text
    @Override
    public String toString() {
        return svg.toString();
    }

    // CP01 p. 10: 5,30 m between the outer sides of the posts at 6,00 m width
    // -> posts and beams sit 35 cm in from each side
    // Draws the two beams along the sides of the carport
    private void addBeams(){
        svg.addRectangle(0, 35, 4.5, length, "fill:#bbb; stroke:black");
        svg.addRectangle(0, width - 35 - 4.5, 4.5, length, "fill:#bbb; stroke:black");
    }

    // Draws a rafter every 55 cm along the length (CP01)
    private void addRafters(){
        for(double x = 0; x < length; x += RAFTER_DISTANCE){
            svg.addRectangle(x, 0, width, 4.5, "fill:#ddd; stroke:black");
        }
    }

    // Calculates the number of spaces between the posts on one side (max 220 cm each)
    private int getPostSpaces() {
        return (int) Math.ceil((length - FRONT_OVERHANG - BACK_OVERHANG) / MAX_POST_DISTANCE);
    }

    // Draws the posts on both beams, evenly spaced between the front and back overhang
    private void addPosts(){
        int spaces = getPostSpaces();
        double distance = (length - FRONT_OVERHANG - BACK_OVERHANG) / spaces;

        for (int i = 0; i <= spaces; i++) {
            double x = FRONT_OVERHANG + i * distance;
            svg.addRectangle(x, 35, 10, 10, "fill:#013d7a");
            svg.addRectangle(x, width - 35 - 10, 10, 10, "fill:#013d7a");
        }
    }

    // Draws the perforated strap (hulbånd) as two dashed lines crossing between
    // the centers of the first and last posts (CP01 p. 10)
    private void addPerforatedStrap() {
        double firstPost = FRONT_OVERHANG + 5;
        double lastPost = length - BACK_OVERHANG + 5;
        String style = "stroke:#555; stroke-width:2; stroke-dasharray:10 6";
        svg.addLine(firstPost, 40, lastPost, width - 40, style);
        svg.addLine(firstPost, width - 40, lastPost, 40, style);
    }

    // Draws the measurements: rafter distances on top, length below and width to the left
    private void addMeasurements() {
        // Rafter distances on top, one "55" between each pair of rafters
        svg.addLine(0, -20, length, -20, MEASURE_STYLE);
        for (double x = 0; x < length; x += RAFTER_DISTANCE) {
            svg.addLine(x, -28, x, -12, MEASURE_STYLE);
            if (x + RAFTER_DISTANCE < length) {
                svg.addText(x + RAFTER_DISTANCE / 2, -26, 0, "55");
            }
        }

        // Length below the carport
        svg.addLine(0, width + 35, length, width + 35, MEASURE_STYLE);
        svg.addLine(0, width + 25, 0, width + 45, MEASURE_STYLE);
        svg.addLine(length, width + 25, length, width + 45, MEASURE_STYLE);
        svg.addText(length / 2.0, width + 65, 0, length + " cm");

        // Width to the left of the carport
        svg.addLine(-35, 0, -35, width, MEASURE_STYLE);
        svg.addLine(-45, 0, -25, 0, MEASURE_STYLE);
        svg.addLine(-45, width, -25, width, MEASURE_STYLE);
        svg.addText(-50, width / 2.0, -90, width + " cm");
    }
}
