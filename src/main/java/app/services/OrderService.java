package app.services;

import app.entities.*;
import app.exceptions.DatabaseException;
import app.exceptions.MailException;
import app.exceptions.WrongLoginException;
import app.persistence.*;
import org.mindrot.jbcrypt.BCrypt;
import app.dto.OrderDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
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
    private static final Logger logger =
            LoggerFactory.getLogger(OrderService.class);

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
    public Order placeOrder(Order order, String password) throws DatabaseException, WrongLoginException {
        // Check the measurements on the server too, so a changed request cannot save wrong sizes
        checkMeasurements(order.getWidth(), order.getLength(), order.getHeight(),
                order.getShedWidth(), order.getShedLength());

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
                            throw new WrongLoginException();
                        }
                    }
                }

                orderMapper.createOrder(order, connection);
                createPartsList(order, materials, connection);
                connection.commit();
                return order;
            } catch (DatabaseException | WrongLoginException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            logger.error("Kunne ikke gemme bestillingen", e);
            throw new DatabaseException("Kunne ikke gemme bestillingen");
        }
    }

    // Returns all orders, or only orders with the given status.
    public List<OrderDto> getOrders(Status status) throws DatabaseException {
        if (status == null) {
            return orderMapper.getAllOrders();
        }
        return orderMapper.getOrdersByStatus(status);
    }

    // Counts the new requests (status INQUIRY) for the "Nye" tab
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

    // Calculates the parts list and saves it with the cost price. Returns the cost price.
    // Uses the connection from the service, so it is part of the same transaction
    private double createPartsList(Order order, List<Material> materials, Connection connection) throws DatabaseException {
        // The shed is optional, so use 0 when there is no shed
        int shedWidth = 0;
        int shedLength = 0;
        if (order.getShedWidth() != null) {
            shedWidth = order.getShedWidth();
            shedLength = order.getShedLength();
        }

        CarportCalculator calculator = new CarportCalculator(
                order.getWidth(), order.getLength(), order.getHeight(), shedWidth, shedLength);

        // Make the lines of the parts list from the calculator's numbers
        List<OrderItem> items = new ArrayList<>();
        addFrame(items, calculator, materials);
        addStern(items, calculator, materials);
        addRoof(items, calculator, materials);

        double costPrice = calcCostPrice(items);
        orderItemMapper.createOrderItems(order.getOrderId(), items, connection);
        orderMapper.updateCostPrice(order.getOrderId(), costPrice, connection);
        return costPrice;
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
        orderMapper.updateSalesPriceAndStatus(orderId, salesPrice, Status.OFFER_SENT);
    }

    // Sends a mail to the customer when the offer is ready
    public void sendOfferMail(Order order) throws MailException {
        try {
            SendGridEmailSender sender = new SendGridEmailSender();
            boolean sent = sender.sendMail(order.getUser().getEmail(), order.getUser().getName(), order.getOrderId(), "http://localhost:7070/my-orders", "d-7e96cc4d418a4a67979e891f1f0fdf0b");
            // SendGrid answers 202 when the mail is accepted. Anything else means the mail was not sent
            if (!sent) {
                logger.warn("SendGrid did not accept the offer mail");
                throw new MailException();
            }
        } catch (IOException e) {
            logger.warn("Could not send offer mail", e);
            throw new MailException();
        } catch (IllegalStateException e) {
            logger.warn("Mail is not set up", e);
            throw new MailException();
        }
    }
    // Sets the order to "Betalt" if the offer has been sent
    public void payOrder(int orderId) throws DatabaseException {
        Order order = orderMapper.getOrderById(orderId);
        if (order == null || order.getStatus() != Status.OFFER_SENT) {
            throw new DatabaseException("Ordren kan kun betales, når du har fået et tilbud");
        }
        orderMapper.updateStatus(orderId, Status.PAID);
    }

    // Sends a mail to the customer when the order is paid
    public void sendPaidMail(Order order) throws MailException {
        try {
            SendGridEmailSender sender = new SendGridEmailSender();
            boolean sent = sender.sendMail(order.getUser().getEmail(), order.getUser().getName(), order.getOrderId(), "http://localhost:7070/my-orders", "d-374df58419eb4ef2a0b0b1b09c2d78c5");
            // SendGrid answers 202 when the mail is accepted. Anything else means the mail was not sent
            if (!sent) {
                logger.warn("SendGrid did not accept the paid mail");
                throw new MailException();
            }
        } catch (IOException e) {
            logger.warn("Could not send paid mail", e);
            throw new MailException();
        } catch (IllegalStateException e) {
            logger.warn("Mail is not set up", e);
            throw new MailException();
        }
    }

    // Saves new measurements and makes a new parts list, cost price and sales price in one transaction.
    // The tool shed is kept as it is. Only a new request (INQUIRY) can be changed
    public void updateMeasurements(int orderId, int width, int length, int height) throws DatabaseException {
        Order existing = orderMapper.getOrderById(orderId);
        if (existing == null) {
            throw new DatabaseException("Forespørgslen findes ikke");
        }

        // The measurements can only be changed before the offer is sent
        if (existing.getStatus() != Status.INQUIRY) {
            throw new DatabaseException("Målene kan ikke rettes, når tilbuddet er sendt");
        }

        // The new measurements must follow the same rules as the order form (the shed is kept)
        checkMeasurements(width, length, height, existing.getShedWidth(), existing.getShedLength());

        // Same order, but with the new measurements
        Order updated = new Order(orderId, existing.getUser(), width, length, height,
                existing.getShedWidth(), existing.getShedLength(), existing.getComment(),
                existing.getStatus(), 0, 0, existing.getCreatedAt());

        List<Material> materials = materialMapper.getAllMaterials();

        try (Connection connection = connectionPool.getConnection()) {
            try {
                connection.setAutoCommit(false);
                orderMapper.updateMeasurements(updated, connection);
                orderItemMapper.deleteOrderItems(orderId, connection);
                double costPrice = createPartsList(updated, materials, connection);
                orderMapper.updateSalesPrice(orderId, Math.round(costPrice * Order.MARKUP), connection);
                connection.commit();
            } catch (DatabaseException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            logger.error("Målene kunne ikke gemmes", e);
            throw new DatabaseException("Målene kunne ikke gemmes");
        }
    }

    // Checks that the measurements are inside the limits of the dropdowns.
    // Used by both placeOrder and updateMeasurements, so the rules are only written one place
    private void checkMeasurements(int width, int length, int height, Integer shedWidth, Integer shedLength)
            throws DatabaseException {
        if (width < CarportCalculator.MIN_WIDTH || width > CarportCalculator.MAX_WIDTH
                || length < CarportCalculator.MIN_LENGTH || length > CarportCalculator.MAX_LENGTH
                || height < CarportCalculator.MIN_HEIGHT || height > CarportCalculator.MAX_HEIGHT) {
            throw new DatabaseException("Vælg mål fra listerne");
        }

        // The shed is optional, so it is only checked when the customer chose one
        if (shedWidth != null && shedLength != null) {
            if (shedWidth < CarportCalculator.MIN_SHED || shedLength < CarportCalculator.MIN_SHED
                    || shedLength > CarportCalculator.MAX_SHED_LENGTH) {
                throw new DatabaseException("Vælg mål fra listerne");
            }
            if (height < CarportCalculator.MIN_HEIGHT_WITH_SHED) {
                throw new DatabaseException("Med redskabsrum skal højden være mindst 240 cm");
            }
            if (shedWidth > width) {
                throw new DatabaseException("Redskabsrummet må ikke være bredere end carporten");
            }
            if (shedLength > length) {
                throw new DatabaseException("Redskabsrummet må ikke være dybere end carporten");
            }
        }
    }

    // Posts, beams and rafters
    private void addFrame(List<OrderItem> items, CarportCalculator calculator, List<Material> materials)
            throws DatabaseException {
        Material post = findMaterial(materials, "1001");
        Material wood = findMaterial(materials, "1002");

        items.add(new OrderItem(post, calculator.getPostLength(), calculator.getTotalPosts(),
                "Stolper, graves 90 cm ned i jorden"));
        items.add(new OrderItem(wood, calculator.getBeamLength(), calculator.getBeamCount(),
                "Remme i siderne, sadles ned i stolperne"));
        items.add(new OrderItem(wood, calculator.getRafterLength(), calculator.getRafterCount(),
                "Spær, monteres på remmen ca. 55 cm fra hinanden"));
    }

    // Under stern, over stern and water board
    private void addStern(List<OrderItem> items, CarportCalculator calculator, List<Material> materials)
            throws DatabaseException {
        Material underStern = findMaterial(materials, "1003");
        Material overStern = findMaterial(materials, "1004");
        Material waterBoard = findMaterial(materials, "1005");

        int frontLength = calculator.getFrontSternLength();
        int sideLength = calculator.getSideSternLength();

        items.add(new OrderItem(underStern, frontLength, calculator.getUnderSternFrontBackCount(),
                "Understernbrædder til for- og bagende"));
        items.add(new OrderItem(underStern, sideLength, calculator.getUnderSternSideCount(),
                "Understernbrædder til siderne"));
        items.add(new OrderItem(overStern, frontLength, calculator.getOverSternFrontCount(),
                "Oversternbrædder til forenden"));
        items.add(new OrderItem(overStern, sideLength, calculator.getOverSternSideCount(),
                "Oversternbrædder til siderne"));
        items.add(new OrderItem(waterBoard, frontLength, calculator.getOverSternFrontCount(),
                "Vandbrædt på stern i forenden"));
        items.add(new OrderItem(waterBoard, sideLength, calculator.getOverSternSideCount(),
                "Vandbrædt på stern i siderne"));
    }

    // Roof plates: one long plate per row, and a short one if the carport is longer than 600 cm
    private void addRoof(List<OrderItem> items, CarportCalculator calculator, List<Material> materials)
            throws DatabaseException {
        Material longPlate = findMaterial(materials, "1006");
        Material shortPlate = findMaterial(materials, "1007");

        items.add(new OrderItem(longPlate, CarportCalculator.LONG_PLATE, calculator.getLongPlateCount(),
                "Tagplader monteres på spær"));
        if (calculator.getShortPlateCount() > 0) {
            items.add(new OrderItem(shortPlate, CarportCalculator.SHORT_PLATE, calculator.getShortPlateCount(),
                    "Tagplader monteres på spær"));
        }
    }

    // Creates the top-view drawing of the carport for an order (used by the seller and the customer)
    public String createDrawing(Order order) {
        return new CarportSvg(order.getWidth(), order.getLength(),
                order.getShedWidth(), order.getShedLength()).toString();
    }
}
