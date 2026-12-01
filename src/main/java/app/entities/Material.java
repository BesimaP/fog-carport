package app.entities;

public class Material {
    private int materialId;
    private String itemNumber;
    private String name;
    private String unit; //  "m" = price per meter, "stk" = price per piece
    private double price;

    public Material(int materialId, String itemNumber, String name, String unit, double price) {
        this.materialId = materialId;
        this.itemNumber = itemNumber;
        this.name = name;
        this.unit = unit;
        this.price = price;
    }

    public int getMaterialId() {
        return materialId;
    }

    public String getItemNumber() {
        return itemNumber;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public double getPrice() {
        return price;
    }
}
