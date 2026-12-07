package app.entities;

public class OrderItem {
    private int itemId;
    private int orderId;
    private Material material;
    private int length;
    private int quantity;
    private String description;

    // Used by the calculator (the database creates itemId, orderId is given when saved)
    public OrderItem(Material material, int length, int quantity, String description) {
        this.material = material;
        this.length = length;
        this.quantity = quantity;
        this.description = description;
    }

    // Used when reading from the database
    public OrderItem(int itemId, int orderId, Material material, int length, int quantity, String description) {
        this.itemId = itemId;
        this.orderId = orderId;
        this.material = material;
        this.length = length;
        this.quantity = quantity;
        this.description = description;
    }

    public int getItemId() {
        return itemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public Material getMaterial() {
        return material;
    }

    public int getLength() {
        return length;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDescription() {
        return description;
    }
}
