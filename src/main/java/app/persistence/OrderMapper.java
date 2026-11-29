package app.persistence;

import app.entities.Order;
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

    public OrderMapper(ConnectionPool connectionPool){
        this.connectionPool = connectionPool;
    }

    // Saves a new order in the database and sets the generated id on the order
    public Order createOrder(Order order, Connection connection) throws DatabaseException {
        String sql = "INSERT INTO orders (user_id, width, length, height, shed_width, shed_length, comment, status_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try(PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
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

        try(Connection conn = connectionPool.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, status.getId());
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                orders.add(toOrderDto(rs));
            }

        } catch (SQLException e){
            logger.error("Kunne ikke hente ordrer med status {}", status, e);
            throw new DatabaseException("Kunne ikke hente forespørgsler");
        }
        return orders;
    }

    // It retrieves all requests from the database.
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
            while (rs.next()){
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
}