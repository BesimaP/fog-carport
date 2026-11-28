package app.persistence;

import app.dto.OrderDto;
import app.entities.Status;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import app.entities.Order;
import app.exceptions.DatabaseException;
import java.sql.*;

public class OrderMapper {

    ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(OrderMapper.class);

    public OrderMapper(ConnectionPool connectionPool){
        this.connectionPool = connectionPool;
    }

    // Returns orders with the given status, newest first.
    public List<OrderDto> getOrdersByStatus(Status status) throws DatabaseException {
        List<OrderDto> orders = new ArrayList<>();

        String query = "SELECT orders.order_id, users.name, orders.width, orders.length, orders.height, " +
                "status.name AS status_name, orders.created_at " +
                "FROM orders " +
                "JOIN users ON orders.user_id = users.user_id " +
                "JOIN status ON orders.status_id = status.status_id " +
                "WHERE status.name = ? " +
                "ORDER BY orders.created_at DESC";

        try(Connection conn = connectionPool.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, status.name());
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

    public List<OrderDto> getAllOrders() throws DatabaseException {
        List<OrderDto> orders = new ArrayList<>();

        String query = "SELECT orders.order_id, users.name, orders.width, orders.length, orders.height, " +
                "status.name AS status_name, orders.created_at " +
                "FROM orders " +
                "JOIN users ON orders.user_id = users.user_id " +
                "JOIN status ON orders.status_id = status.status_id " +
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
        Status status = Status.valueOf(rs.getString("status_name"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        return new OrderDto(orderId, customerName, width, length, status, createdAt);
    }

}

    private final ConnectionPool connectionPool;

    // The connection pool is given from outside (dependency injection)
    public OrderMapper(ConnectionPool connectionPool) {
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
            throw new DatabaseException("Kunne ikke oprette ordre", e.getMessage());
        }
        return order;
    }
}