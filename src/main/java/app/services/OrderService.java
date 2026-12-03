package app.services;

import app.entities.*;
import app.exceptions.DatabaseException;
import app.persistence.*;
import org.mindrot.jbcrypt.BCrypt;
import app.dto.OrderDto;

import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.SQLException;

public class OrderService {
    private final ConnectionPool connectionPool;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final MaterialMapper materialMapper;
    private final OrderItemMapper orderItemMapper;

    // The connection pool and mappers are given from outside (dependency injection)
    public OrderService(ConnectionPool connectionPool, UserMapper userMapper, OrderMapper orderMapper,
                        MaterialMapper materialMapper, OrderItemMapper orderItemMapper) {
        this.connectionPool = connectionPool;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
        this.materialMapper = materialMapper;
        this.orderItemMapper = orderItemMapper;
    }

    // Saves the user, the order and the parts list in one transaction (all or nothing)
    public Order placeOrder(Order order, String password) throws DatabaseException {
        List<Material> materials = materialMapper.getAllMaterials();
        try (Connection connection = connectionPool.getConnection()) {
            try {
                connection.setAutoCommit(false);

                // Only new customers are created. A logged-in user already has an id
                if (order.getUser().getUserId() == 0) {
                    User existing = userMapper.getUserByEmail(order.getUser().getEmail(), connection);
                    if (existing == null) {
                        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
                        order.getUser().setPasswordHash(hash);
                        userMapper.createUser(order.getUser(), connection);
                    } else {
                        if (BCrypt.checkpw(password, existing.getPasswordHash())) {
                            order.setUser(existing);
                        } else {
                            throw new DatabaseException("Forkert e-mail eller adgangskode");
                        }
                    }
                }

                orderMapper.createOrder(order, connection);
                createPartsList(order, materials, connection);
                connection.commit();
                return order;
            } catch (DatabaseException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke gemme bestillingen", e.getMessage());
        }
    }

    // Returns all orders, or only orders with the given status.
    public List<OrderDto> getOrders(Status status) throws DatabaseException {
        if (status == null) {
            return orderMapper.getAllOrders();
        }
        return orderMapper.getOrdersByStatus(status);
    }

    // It gets the request numbers from the database
    public int countNewOrders() throws DatabaseException {
        return orderMapper.getOrdersByStatus(Status.INQUIRY).size();
    }

    // Retrieves one order. If no sales price is set yet, the suggested price is used
    public Order getOrderById(int orderId) throws DatabaseException {
        Order order = orderMapper.getOrderById(orderId);
        if (order != null && order.getSalesPrice() == 0) {
            order.setSalesPrice(order.getSuggestedSalesPrice());

        }
        return order;

    }

    // Calculates the parts list and saves it with the cost price.
    // Uses the connection from placeOrder, so it is part of the same transaction
    private void createPartsList(Order order, List<Material> materials, Connection connection) throws DatabaseException {
        // The shed is optional, so use 0 when there is no shed
        int shedWidth = 0;
        int shedLength = 0;
        if (order.getShedWidth() != null) {
            shedWidth = order.getShedWidth();
            shedLength = order.getShedLength();
        }

        CarportCalculator calculator = new CarportCalculator(
                order.getWidth(), order.getLength(), order.getHeight(), shedWidth, shedLength);

        // Find the materials the calculator needs
        Material post = findMaterial(materials, "1001");
        Material wood = findMaterial(materials, "1002");

        // Make the lines of the parts list from the calculator's numbers
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(post, calculator.getPostLength(), calculator.getTotalPosts(),
                "Stolper, graves 90 cm ned i jorden"));
        items.add(new OrderItem(wood, calculator.getBeamLength(), calculator.getBeamCount(),
                "Remme i siderne, sadles ned i stolperne"));
        items.add(new OrderItem(wood, calculator.getRafterLength(), calculator.getRafterCount(),
                "Spær, monteres på remmen ca. 55 cm fra hinanden"));

        double costPrice = calcCostPrice(items);
        orderItemMapper.createOrderItems(order.getOrderId(), items, connection);
        orderMapper.updateCostPrice(order.getOrderId(), costPrice, connection);
    }

    // Finds one material in the list by its item number
    private Material findMaterial(List<Material> materials, String itemNumber) throws DatabaseException {
        for (Material material : materials) {
            if (material.getItemNumber().equals(itemNumber)) {
                return material;
            }
        }
        throw new DatabaseException("Materialet " + itemNumber + " findes ikke");
    }

    // Cost price = price of all lines. Price per meter for "m", per piece for "stk"
    public double calcCostPrice(List<OrderItem> items) {
        double total = 0;
        for (OrderItem item : items) {
            Material material = item.getMaterial();
            if (material.getUnit().equals("m")) {
                total += material.getPrice() * item.getLength() / 100.0 * item.getQuantity();
            } else {
                total += material.getPrice() * item.getQuantity();
            }
        }
        return total;
    }

    // Returns the parts list for one order
    public List<OrderItem> getOrderItems(int orderId) throws DatabaseException {
        return orderItemMapper.getOrderItemsByOrderId(orderId);
    }


    // Returns all orders for the logged in customer
    public List<Order> getOrdersByUser(User user) throws DatabaseException {
        return orderMapper.getOrdersByUser(user);
    }

    // Saves the sales price and sets the status to "Tilbud sendt"
    public void sendOffer(int orderId, double salesPrice) throws DatabaseException {
        Order order = orderMapper.getOrderById(orderId);
        if (order == null || order.getStatus() != Status.INQUIRY) {
            throw new DatabaseException("Tilbud kan kun sendes på en ny forespørgsel");
        }
        orderMapper.updateSalesPrice(orderId, salesPrice, Status.OFFER_SENT);
    }

    // Sets the order to "Betalt" if the offer has been sent
    public void payOrder(int orderId) throws DatabaseException {
        Order order = orderMapper.getOrderById(orderId);
        if (order == null || order.getStatus() != Status.OFFER_SENT) {
            throw new DatabaseException("Ordren kan kun betales, når du har fået et tilbud");
        }
        orderMapper.updateStatus(orderId, Status.PAID);
    }

}
