package app.persistence;

import app.entities.Material;
import app.entities.OrderItem;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderItemMapper {

    private final ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(OrderItemMapper.class);

    // The connection pool is given from outside (dependency injection)
    public OrderItemMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // Saves all lines of the parts list. Uses the connection from the service (transaction)
    public void createOrderItems(int orderId, List<OrderItem> items, Connection connection) throws DatabaseException {
        String query = "INSERT INTO order_item (order_id, material_id, length, " +
                "quantity, description) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            for (OrderItem item : items) {
                stmt.setInt(1, orderId);
                stmt.setInt(2, item.getMaterial().getMaterialId());
                stmt.setInt(3, item.getLength());
                stmt.setInt(4, item.getQuantity());
                stmt.setString(5, item.getDescription());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            logger.error("Styklisten kunne ikke gemmes", e);
            throw new DatabaseException("Styklisten kunne ikke gemmes.");
        }
    }

    // Returns the parts list for one order, with the material for each line
    public List<OrderItem> getOrderItemsByOrderId(int orderId) throws DatabaseException {
        String query = "SELECT * FROM order_item " +
                "JOIN material ON order_item.material_id = material.material_id " +
                "WHERE order_item.order_id = ? " +
                "ORDER BY order_item.item_id";
        List<OrderItem> items = new ArrayList<>();

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Material material = new Material(
                        rs.getInt("material_id"),
                        rs.getString("item_number"),
                        rs.getString("name"),
                        rs.getString("unit"),
                        rs.getDouble("price"));

                items.add(new OrderItem(
                        rs.getInt("item_id"),
                        rs.getInt("order_id"),
                        material,
                        rs.getInt("length"),
                        rs.getInt("quantity"),
                        rs.getString("description")));
            }
            return items;
        } catch (SQLException e) {
            logger.error("Styklisten kunne ikke hentes", e);
            throw new DatabaseException("Styklisten kunne ikke hentes.");
        }
    }

    // Deletes the parts list of one order, so a new one can be made. Uses the connection from the service (transaction)
    public void deleteOrderItems(int orderId, Connection connection) throws DatabaseException {
        String query = "DELETE FROM order_item WHERE order_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Styklisten kunne ikke slettes", e);
            throw new DatabaseException("Styklisten kunne ikke slettes.");
        }
    }

        }



