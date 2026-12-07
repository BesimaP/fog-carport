package app.persistence;

import app.entities.Order;
import app.entities.User;
import app.exceptions.DatabaseException;

import java.sql.*;

import app.dto.OrderDto;
import app.entities.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class OrderMapper {

    private final ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(OrderMapper.class);

    // The connection pool is given from outside (dependency injection)
    public OrderMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // Saves a new order in the database and sets the generated id on the order
    public Order createOrder(Order order, Connection connection) throws DatabaseException {
        String sql = "INSERT INTO orders (user_id, width, length, height, shed_width, shed_length, comment, status_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUser().getUserId());
            ps.setInt(2, order.getWidth());
            ps.setInt(3, order.getLength());
            ps.setInt(4, order.getHeight());
            ps.setObject(5, order.getShedWidth());
            ps.setObject(6, order.getShedLength());
            ps.setString(7, order.getComment());
            ps.setInt(8, order.getStatus().getId());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                order.setOrderId(rs.getInt(1));
            }

        } catch (SQLException e) {
            logger.error("Kunne ikke oprette ordre", e);
            throw new DatabaseException("Kunne ikke oprette ordre", e.getMessage());
        }
        return order;
    }

    // Returns orders with the given status, newest first.
    public List<OrderDto> getOrdersByStatus(Status status) throws DatabaseException {
        List<OrderDto> orders = new ArrayList<>();
        String query = "SELECT orders.order_id, users.name, orders.width, orders.length, " +
                "orders.status_id, orders.created_at " +
                "FROM orders " +
                "JOIN users ON orders.user_id = users.user_id " +
                "WHERE orders.status_id = ? " +
                "ORDER BY orders.created_at DESC";

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, status.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orders.add(toOrderDto(rs));
            }

        } catch (SQLException e) {
            logger.error("Kunne ikke hente ordrer med status {}", status, e);
            throw new DatabaseException("Kunne ikke hente forespørgsler");
        }
        return orders;
    }

    // Returns all orders, newest first
    public List<OrderDto> getAllOrders() throws DatabaseException {
        List<OrderDto> orders = new ArrayList<>();
        String query = "SELECT orders.order_id, users.name, orders.width, orders.length, " +
                "orders.status_id, orders.created_at " +
                "FROM orders " +
                "JOIN users ON orders.user_id = users.user_id " +
                "ORDER BY orders.created_at DESC";


        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orders.add(toOrderDto(rs));
            }
        } catch (SQLException e) {
            logger.error("Kunne ikke hente alle ordrer", e);
            throw new DatabaseException("Kunne ikke hente forespørgsler");
        }

        return orders;
    }

    // Converts one database row into an OrderDto.
    private OrderDto toOrderDto(ResultSet rs) throws SQLException {
        int orderId = rs.getInt("order_id");
        String customerName = rs.getString("name");
        int width = rs.getInt("width");
        int length = rs.getInt("length");
        Status status = Status.fromId(rs.getInt("status_id"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        return new OrderDto(orderId, customerName, width, length, status, createdAt);
    }

    // Retrieves one order with its customer, or null if it does not exist
    public Order getOrderById(int orderId) throws DatabaseException {
        String query = "SELECT orders.*, users.name, users.email, users.phone_number, users.address, users.is_admin " +
                "FROM orders " +
                "JOIN users ON orders.user_id = users.user_id " +
                "WHERE orders.order_id = ?";

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone_number"),
                        rs.getString("address"),
                        null,                         // the password is not needed here
                        rs.getBoolean("is_admin"));

                return new Order(
                        rs.getInt("order_id"),
                        user,
                        rs.getInt("width"),
                        rs.getInt("length"),
                        rs.getInt("height"),
                        rs.getObject("shed_width", Integer.class),
                        rs.getObject("shed_length", Integer.class),
                        rs.getString("comment"),
                        Status.fromId(rs.getInt("status_id")),
                        rs.getDouble("cost_price"),
                        rs.getDouble("sales_price"),
                        rs.getTimestamp("created_at").toLocalDateTime());
            }
            return null;

        } catch (SQLException e) {
            logger.error("Ordredetaljerne kunne ikke hentes", e);
            throw new DatabaseException("Ordredetaljerne kunne ikke hentes.");
        }
    }

    // Returns all orders for one customer, newest first
    public List<Order> getOrdersByUser(User user) throws DatabaseException {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, user.getUserId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("order_id"),
                        user,
                        rs.getInt("width"),
                        rs.getInt("length"),
                        rs.getInt("height"),
                        rs.getObject("shed_width", Integer.class),
                        rs.getObject("shed_length", Integer.class),
                        rs.getString("comment"),
                        Status.fromId(rs.getInt("status_id")),
                        rs.getDouble("cost_price"),
                        rs.getDouble("sales_price"),
                        rs.getTimestamp("created_at").toLocalDateTime());
                orders.add(order);
            }
        } catch (SQLException e) {
            logger.error("Kunne ikke hente kundens ordrer", e);
            throw new DatabaseException("Kunne ikke hente dine ordrer");
        }
        return orders;
    }

    // Saves the sales price and changes the status (used when the offer is sent)
    public void updateSalesPriceAndStatus(int orderId, double salesPrice, Status status) throws DatabaseException {
        String query = "UPDATE orders SET sales_price = ?, status_id = ? WHERE order_id = ?";

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDouble(1, salesPrice);
            stmt.setInt(2, status.getId());
            stmt.setInt(3, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Salgsprisen kunne ikke gemmes", e);
            throw new DatabaseException("Salgsprisen kunne ikke gemmes.");
        }
    }

    // Saves the cost price. Uses the connection from the service (transaction)
    public void updateCostPrice(int orderId, double costPrice, Connection connection) throws DatabaseException {
        String query = "UPDATE orders SET cost_price = ? WHERE order_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setDouble(1, costPrice);
            stmt.setInt(2, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Kostprisen kunne ikke gemmes", e);
            throw new DatabaseException("Kostprisen kunne ikke gemmes.");
        }
    }

    // Changes the status of one order
    public void updateStatus(int orderId, Status status) throws DatabaseException {
        String query = "UPDATE orders SET status_id = ? WHERE order_id = ? ";

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, status.getId());
            stmt.setInt(2, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Status kunne ikke opdateres", e);
            throw new DatabaseException("Status kunne ikke opdateres");
        }
    }

    // Saves new measurements on an order. Uses the connection from the service (transaction)
    public void updateMeasurements(Order order, Connection connection) throws DatabaseException {
        String query = "UPDATE orders SET width = ?, length = ?, height = ?, shed_width = ?, shed_length = ? WHERE order_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, order.getWidth());
            stmt.setInt(2, order.getLength());
            stmt.setInt(3, order.getHeight());
            stmt.setObject(4, order.getShedWidth());
            stmt.setObject(5, order.getShedLength());
            stmt.setInt(6, order.getOrderId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Målene kunne ikke gemmes", e);
            throw new DatabaseException("Målene kunne ikke gemmes.");
        }
    }

    // Saves the sales price. Uses the connection from the service (transaction)
    public void updateSalesPrice(int orderId, double salesPrice, Connection connection) throws DatabaseException {
        String query = "UPDATE orders SET sales_price = ? WHERE order_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setDouble(1, salesPrice);
            stmt.setInt(2, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Salgsprisen kunne ikke gemmes", e);
            throw new DatabaseException("Salgsprisen kunne ikke gemmes.");
        }
    }
}