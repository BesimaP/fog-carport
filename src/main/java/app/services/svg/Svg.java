package app.services.svg;

public class Svg {
    private StringBuilder svg = new StringBuilder();

    // Starts the drawing with the svg start tag. viewBox sets the units (1 unit = 1 cm), width the size on screen
    public Svg(String viewBox, String width) {
        svg.append("<svg viewBox=\"");
        svg.append(viewBox);
        svg.append("\" width=\"");
        svg.append(width);
        svg.append("\">");
    }

    // Returns the whole drawing as text and closes the svg tag
    @Override
    public String toString() {
        return svg.toString() + "</svg>";
    }

    // Adds one rectangle (rect) to the drawing
    public void addRectangle(double x, double y, double height, double width, String style) {
        svg.append("<rect x=\"");
        svg.append(x);
        svg.append("\" y=\"");
        svg.append(y);
        svg.append("\" height=\"");
        svg.append(height);
        svg.append("\" width=\"");
        svg.append(width);
        svg.append("\" style=\"");
        svg.append(style);
        svg.append("\"/>");
    }

    // Adds a straight line from (x1, y1) to (x2, y2) to the drawing
    public void addLine(double x1, double y1, double x2, double y2, String style) {
        svg.append("<line x1=\"");
        svg.append(x1);
        svg.append("\" y1=\"");
        svg.append(y1);
        svg.append("\" x2=\"");
        svg.append(x2);
        svg.append("\" y2=\"");
        svg.append(y2);
        svg.append("\" style=\"");
        svg.append(style);
        svg.append("\"/>");
    }

    // Adds a text centered at (x, y), turned by rotation degrees (-90 = vertical)
    public void addText(double x, double y, int rotation, String text) {
        svg.append("<text style=\"text-anchor:middle; font-family:Arial; font-size:24px\" transform=\"translate(");
        svg.append(x);
        svg.append(",");
        svg.append(y);
        svg.append(") rotate(");
        svg.append(rotation);
        svg.append(")\">");
        svg.append(text);
        svg.append("</text>");
    }
}
