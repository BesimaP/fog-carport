package app.services.svg;

import app.services.CarportCalculator;

public class CarportSvg {
    private static final String MEASURE_STYLE = "stroke:black; stroke-width:1";
    private int width;
    private int length;
    private Svg svg;
    private CarportCalculator calculator;
    private Integer shedWidth;   // null when the customer has not chosen a tool shed
    private Integer shedLength;  // null when the customer has not chosen a tool shed

    // Creates the drawing of the carport seen from above, based on its measurements in cm
    // shedWidth and shedLength are null when there is no tool shed
    public CarportSvg(int width, int length, Integer shedWidth, Integer shedLength) {
        this.width = width;
        this.length = length;
        this.shedWidth = shedWidth;
        this.shedLength = shedLength;
        calculator = new CarportCalculator(width, length);
        // The viewBox starts at -80 -50, so there is room for the measurements
        // to the left of and above the carport, which still starts at (0, 0)
        svg = new Svg("-80 -50 " + (length + 100) + " " + (width + 130), "100%");
        addRafters();
        addBeams();
        addShed();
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
    private void addBeams() {
        svg.addRectangle(0, 35, 4.5, length, "fill:#bbb; stroke:black");
        svg.addRectangle(0, width - 35 - 4.5, 4.5, length, "fill:#bbb; stroke:black");
    }

    // Calculates the distance between the rafters, so the first and last rafter sit at the ends
    private double getRafterDistance() {
        return (length - 4.5) / (calculator.getRafterCount() - 1);
    }

    // Draws the rafters evenly along the length, as many as the calculator says (about 55 cm apart, CP01)
    private void addRafters() {
        int rafters = calculator.getRafterCount();
        double distance = getRafterDistance();

        for (int i = 0; i < rafters; i++) {
            double x = i * distance;
            svg.addRectangle(x, 0, width, 4.5, "fill:#ddd; stroke:black");
        }
    }

    // Calculates the number of spaces between the posts on one side (the calculator chooses the max distance from the width)
    private int getPostSpaces() {
        return calculator.getPostsPerSide() - 1;
    }

    // Draws the posts on both beams, evenly spaced between the front and back overhang
    private void addPosts() {
        int spaces = getPostSpaces();
        double distance = (double) (length - CarportCalculator.FRONT_OVERHANG - CarportCalculator.BACK_OVERHANG) / spaces;

        for (int i = 0; i <= spaces; i++) {
            double x = CarportCalculator.FRONT_OVERHANG + i * distance;
            svg.addRectangle(x, 35, 10, 10, "fill:#013d7a");
            svg.addRectangle(x, width - 35 - 10, 10, 10, "fill:#013d7a");
        }
    }

    // Draws the tool shed at the back of the carport, between the beams, with a post in each
    // front corner and a door post in the middle (the back wall uses the last carport posts)
    private void addShed() {
        if (shedWidth == null || shedLength == null) {
            return;
        }
        double backX = length - CarportCalculator.BACK_OVERHANG + 10;
        double frontX = Math.max(0, backX - shedLength);
        double depth = backX - frontX;
        double sideWidth = Math.min(shedWidth, width - 70); // the shed cannot be wider than the space between the beams

        svg.addRectangle(frontX, 35, sideWidth, depth, "fill:#f2a900; fill-opacity:0.25; stroke:black; stroke-width:2");
        svg.addText(frontX + depth / 2, 35 + sideWidth / 2, 0, "Redskabsrum");

        svg.addRectangle(frontX, 35, 10, 10, "fill:#013d7a");
        svg.addRectangle(frontX, 35 + sideWidth - 10, 10, 10, "fill:#013d7a");
        svg.addRectangle(frontX, 35 + sideWidth / 2 - 5, 10, 10, "fill:#013d7a");
    }

    // Draws the perforated strap (hulbånd) as two dashed lines crossing between
    // the centers of the first and last posts (CP01 p. 10)
    private void addPerforatedStrap() {
        double firstPost = CarportCalculator.FRONT_OVERHANG + 5;
        double lastPost = length - CarportCalculator.BACK_OVERHANG + 5;
        String style = "stroke:#555; stroke-width:2; stroke-dasharray:10 6";
        svg.addLine(firstPost, 40, lastPost, width - 40, style);
        svg.addLine(firstPost, width - 40, lastPost, 40, style);
    }

    // Draws the measurements: rafter distances on top, length below and width to the left
    private void addMeasurements() {
        // Rafter distances on top, the distance written between each pair of rafters
        int rafters = calculator.getRafterCount();
        double distance = getRafterDistance();
        svg.addLine(0, -20, length, -20, MEASURE_STYLE);
        for (int i = 0; i < rafters; i++) {
            double x = i * distance;
            svg.addLine(x, -28, x, -12, MEASURE_STYLE);
            if (i < rafters - 1) {
                svg.addText(x + distance / 2, -26, 0, String.valueOf(Math.round(distance)));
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
