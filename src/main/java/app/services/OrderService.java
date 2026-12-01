package app.services;

import app.entities.Order;
import app.entities.User;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;
import app.persistence.UserMapper;
import org.mindrot.jbcrypt.BCrypt;
import app.dto.OrderDto;
import app.entities.Status;
import java.util.List;

import java.sql.Connection;
import java.sql.SQLException;

public class OrderService {
    private final ConnectionPool connectionPool;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;

    // The connection pool and mappers are given from outside (dependency injection)
    public OrderService(ConnectionPool connectionPool, UserMapper userMapper, OrderMapper orderMapper) {
        this.connectionPool = connectionPool;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
    }

    // Saves the user and the order in one transaction (all or nothing)
    public Order placeOrder(Order order, String password) throws DatabaseException {
        try (Connection connection = connectionPool.getConnection()){
            try {
                connection.setAutoCommit(false);
                User existing = userMapper.getUserByEmail(order.getUser().getEmail(), connection);
                if(existing == null){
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

                orderMapper.createOrder(order,connection);
                connection.commit();
                return order;
            } catch (DatabaseException e){
                connection.rollback();
                throw e;
            }
        } catch (SQLException e){
            throw new DatabaseException("Kunne ikke gemme bestillingen", e.getMessage());
        }
    }

    // Returns all orders, or only orders with the given status.
    public List<OrderDto> getOrders(Status status) throws DatabaseException {
        if (status == null){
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
        if (order != null && order.getSalesPrice() == 0){
            order.setSalesPrice(order.getSuggestedSalesPrice());
        }
        return order;
    }

    // Returns all orders for the logged in customer
    public List<Order> getOrdersByUser(User user) throws DatabaseException {
        return orderMapper.getOrdersByUser(user);
    }

    // Saves the sales price and sets the status to "Tilbud sendt"
    public void sendOffer(int orderId, double salesPrice) throws DatabaseException {
        Order order = orderMapper.getOrderById(orderId);
        if (order == null || order.getStatus() != Status.INQUIRY){
            throw new DatabaseException("Tilbud kan kun sendes på en ny forespørgsel");
        }
        orderMapper.updateSalesPrice(orderId, salesPrice, Status.OFFER_SENT);
    }

}
