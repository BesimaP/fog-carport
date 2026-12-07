package app.entities;

import java.time.LocalDateTime;

public class Order {
    private int orderId;
    private User user;
    private int width;
    private int length;
    private int height;
    private Integer shedWidth;   // null when no shed
    private Integer shedLength;  // null when no shed
    private String comment;
    private Status status;
    private double costPrice;
    private double salesPrice;
    private LocalDateTime createdAt;
    public static final double MARKUP = 1.5; // 50 % markup on top of the cost price

    // Used when reading an order from the database
    public Order(int orderId, User user, int width, int length, int height,
                 Integer shedWidth, Integer shedLength, String comment, Status status,
                 double costPrice, double salesPrice, LocalDateTime createdAt) {
        this.orderId = orderId;
        this.user = user;
        this.width = width;
        this.length = length;
        this.height = height;
        this.shedWidth = shedWidth;
        this.shedLength = shedLength;
        this.comment = comment;
        this.status = status;
        this.costPrice = costPrice;
        this.salesPrice = salesPrice;
        this.createdAt = createdAt;
    }

    // Used when the customer sends a new request (the database creates id and createdAt)
    public Order(User user, int width, int length, int height,
                 Integer shedWidth, Integer shedLength, String comment) {
        this.user = user;
        this.width = width;
        this.length = length;
        this.height = height;
        this.shedWidth = shedWidth;
        this.shedLength = shedLength;
        this.comment = comment;
        this.status = Status.INQUIRY;
    }

    public int getOrderId() {
        return orderId;
    }
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public User getUser() {
        return user;
    }
    public int getWidth() {
        return width;
    }
    public int getLength() {
        return length;
    }
    public int getHeight() {
        return height;
    }
    public Integer getShedWidth() {
        return shedWidth;
    }
    public Integer getShedLength() {
        return shedLength;
    }
    public String getComment() {
        return comment;
    }
    public Status getStatus() {
        return status;
    }
    public double getCostPrice() {
        return costPrice;
    }
    public double getSalesPrice() {
        return salesPrice;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Contribution margin in percent: how much of the sales price is profit
    public int getMarginPercent() {
        if (salesPrice <= 0) {
            return 0;
        }
        return (int) Math.round((salesPrice - costPrice) / salesPrice * 100);
    }

    // Suggested sales price: cost price + 50 % markup
    public double getSuggestedSalesPrice() {
        return Math.round(costPrice * MARKUP);
    }

    public void setSalesPrice(double salesPrice) {
        this.salesPrice = salesPrice;
    }
}
