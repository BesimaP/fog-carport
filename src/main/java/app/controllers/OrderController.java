package app.controllers;

import app.entities.Order;
import app.entities.Status;
import app.entities.User;
import app.exceptions.*;
import app.services.CarportCalculator;
import app.services.svg.CarportSvg;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.util.ArrayList;
import java.util.List;

public class OrderController {

    private final OrderService orderService;

    // The service is given from outside (constructor injection), like in OrderService
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Registers the routes this controller handles
    public void addRoutes(JavalinConfig config) {
        config.routes.get("/", ctx -> showOrderForm(ctx));
        config.routes.post("/order", ctx -> createOrder(ctx));
        config.routes.get("/my-orders", ctx -> showMyOrders(ctx));
        config.routes.get("/my-orders/{id}", ctx -> showOrderDetails(ctx));
        config.routes.post("/my-orders/{id}/pay", ctx -> payOrder(ctx));
        config.routes.get("/drawing", ctx -> showDrawing(ctx));
    }

    // Shows the order form (GET /) with the lists of measurements for the dropdowns
    private void showOrderForm(Context ctx) {
        List<Integer> widths = new ArrayList<>();
        for (int width = CarportCalculator.MIN_WIDTH; width <= CarportCalculator.MAX_WIDTH; width += CarportCalculator.STEP) {
            widths.add(width);
        }
        List<Integer> lengths = new ArrayList<>();
        for (int length = CarportCalculator.MIN_LENGTH; length <= CarportCalculator.MAX_LENGTH; length += CarportCalculator.STEP) {
            lengths.add(length);
        }
        List<Integer> heights = new ArrayList<>();
        for (int height = CarportCalculator.MIN_HEIGHT; height <= CarportCalculator.MAX_HEIGHT; height += CarportCalculator.HEIGHT_STEP) {
            heights.add(height);
        }

        // Shed: width and depth (the limits must be agreed in the group)
        List<Integer> shedWidths = new ArrayList<>();
        for (int shedWidth = CarportCalculator.MIN_SHED; shedWidth <= CarportCalculator.MAX_WIDTH; shedWidth += CarportCalculator.STEP) {
            shedWidths.add(shedWidth);
        }
        List<Integer> shedLengths = new ArrayList<>();
        for (int shedLength = CarportCalculator.MIN_SHED; shedLength <= CarportCalculator.MAX_SHED_LENGTH; shedLength += CarportCalculator.STEP) {
            shedLengths.add(shedLength);
        }

        ctx.attribute("widths", widths);
        ctx.attribute("lengths", lengths);
        ctx.attribute("heights", heights);
        ctx.attribute("shedWidths", shedWidths);
        ctx.attribute("shedLengths", shedLengths);
        ctx.render("index");

    }

    // Receives the form (POST /order), saves the customer and the order, and shows the confirmation
    private void createOrder(Context ctx) {

        // A measurement is empty if the customer did not choose anything ("Vælg ...")
        if (ctx.formParam("width").isEmpty()) {
            ctx.attribute("errorMessage", "Vælg en bredde");
            ctx.attribute("errorField", "width");
            keepFormValues(ctx);
            showOrderForm(ctx);
            return;
        }

        if (ctx.formParam("length").isEmpty()) {
            ctx.attribute("errorMessage", "Vælg en længde");
            ctx.attribute("errorField", "length");
            keepFormValues(ctx);
            showOrderForm(ctx);
            return;
        }

        if (ctx.formParam("height").isEmpty()) {
            ctx.attribute("errorMessage", "Vælg en højde");
            ctx.attribute("errorField", "height");
            keepFormValues(ctx);
            showOrderForm(ctx);
            return;
        }

        if (ctx.formParam("hasShed") != null && ctx.formParam("shedWidth").isEmpty()) {
            ctx.attribute("errorMessage", "Vælg en bredde på redskabsrummet");
            ctx.attribute("errorField", "shed");
            keepFormValues(ctx);
            showOrderForm(ctx);
            return;
        }

        if (ctx.formParam("hasShed") != null && ctx.formParam("shedLength").isEmpty()) {
            ctx.attribute("errorMessage", "Vælg en dybde på redskabsrummet");
            ctx.attribute("errorField", "shed");
            keepFormValues(ctx);
            showOrderForm(ctx);
            return;
        }

        // Read the measurements from the form (formParam gives a String, so we parse to int)
        int width = Integer.parseInt(ctx.formParam("width"));
        int length = Integer.parseInt(ctx.formParam("length"));
        int height = Integer.parseInt(ctx.formParam("height"));

        // Shed: only read the fields if the checkbox is checked (otherwise they stay null)
        Integer shedWidth = null;
        Integer shedLength = null;
        if (ctx.formParam("hasShed") != null) {
            shedWidth = Integer.parseInt(ctx.formParam("shedWidth"));
            shedLength = Integer.parseInt(ctx.formParam("shedLength"));
        }

        String comment = ctx.formParam("comment");
        String password = null;
        User user = ctx.sessionAttribute("currentUser");

        // Not logged in: read the customer details from the form

        if (user == null) {
            String name = ctx.formParam("name");
            String address = ctx.formParam("address");
            String email = ctx.formParam("email");
            String email2 = ctx.formParam("email2");
            String phone = ctx.formParam("phone");
            password = ctx.formParam("password");


            // The two e-mails must be the same, otherwise show the form again with a message
            if (!email.equals(email2)) {
                ctx.attribute("errorMessage", "E-mailadresserne er ikke ens");
                ctx.attribute("errorField", "email");
                keepFormValues(ctx);
                showOrderForm(ctx);
                return;
            }
            user = new User(name, email, phone, address, null);
        }

        // Shed rules: only checked if the customer chose a shed
        if (shedWidth != null) {
            String shedError = null;
            if (height < CarportCalculator.MIN_HEIGHT_WITH_SHED) {
                shedError = "Med redskabsrum skal højden være mindst 240 cm";
            } else if (shedWidth > width) {
                shedError = "Redskabsrummet må ikke være bredere end carporten";
            } else if (shedLength > length) {
                shedError = "Redskabsrummet må ikke være dybere end carporten";
            }
            if (shedError != null) {
                ctx.attribute("errorMessage", shedError);
                ctx.attribute("errorField", "shed");
                keepFormValues(ctx);
                showOrderForm(ctx);
                return;
            }
        }

        Order order = new Order(user, width, length, height, shedWidth, shedLength, comment);
        // Save the customer and the order in the database
        try {
            orderService.placeOrder(order, password);
            // The hash is not needed after the order, so it is not kept in the session
            order.getUser().setPasswordHash(null);
            ctx.sessionAttribute("currentUser", order.getUser());
            ctx.sessionAttribute("successMessage", "Tak for din forespørgsel. En sælger sender dig et tilbud på mail.");
            ctx.redirect("/my-orders");
        } catch (WrongLoginException e) {
            // Known e-mail with wrong password: mark the password field
            ctx.attribute("errorMessage", e.getMessage());
            ctx.attribute("errorField", "password");
            keepFormValues(ctx);
            showOrderForm(ctx);
        } catch (InvalidMeasurementException e) {
            // Wrong measurements: show the form again with the message
            ctx.attribute("errorMessage", e.getMessage());
            keepFormValues(ctx);
            showOrderForm(ctx);
        } catch (DatabaseException e) {
            // Show the form again with the message, so the customer only has to fix the error
            ctx.attribute("errorMessage", e.getMessage());
            keepFormValues(ctx);
            showOrderForm(ctx);
        }

    }

    // Shows the logged in customer's orders (GET /my-orders)
    private void showMyOrders(Context ctx) {
        // Only logged in users may see this page, others are sent to login
        User user = ctx.sessionAttribute("currentUser");
        if (user == null) {
            ctx.redirect("/login");
            return;
        }

        try {
            List<Order> orders = orderService.getOrdersByUser(user);
            ctx.attribute("orders", orders);
            ctx.attribute("successMessage", ctx.consumeSessionAttribute("successMessage"));
            ctx.render("order");
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("error");
        }
    }

    // Shows one of the logged in customer's orders with the drawing (GET /my-orders/{id})
    private void showOrderDetails(Context ctx) {
        User user = ctx.sessionAttribute("currentUser");
        if (user == null) {
            ctx.redirect("/login");
            return;
        }
        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));
            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                ctx.attribute("errorMessage", "Forespørgslen findes ikke");
                ctx.render("error");
                return;
            }
            if (order.getUser().getUserId() != user.getUserId()) {
                ctx.redirect("/my-orders");
                return;
            }

            ctx.attribute("order", order);
            ctx.attribute("svgTop", orderService.createDrawing(order));

            if (order.getStatus() == Status.PAID) {
                ctx.attribute("orderItems", orderService.getOrderItems(orderId));
            }
            ctx.render("order-details");

        } catch (NumberFormatException e) {
            ctx.redirect("/my-orders");
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("error");
        }
    }

    // Puts what the customer wrote back on the page, so the form is not empty after an error
    // (the password is not put back, the customer types it again)
    private void keepFormValues(Context ctx) {
        if (!ctx.formParam("width").isEmpty()) {
            ctx.attribute("selectedWidth", Integer.parseInt(ctx.formParam("width")));
        }
        if (!ctx.formParam("length").isEmpty()) {
            ctx.attribute("selectedLength", Integer.parseInt(ctx.formParam("length")));
        }
        if (!ctx.formParam("height").isEmpty()) {
            ctx.attribute("selectedHeight", Integer.parseInt(ctx.formParam("height")));
        }
        ctx.attribute("hasShed", ctx.formParam("hasShed") != null);
        if (!ctx.formParam("shedWidth").isEmpty()) {
            ctx.attribute("selectedShedWidth", Integer.parseInt(ctx.formParam("shedWidth")));
        }
        if (!ctx.formParam("shedLength").isEmpty()) {
            ctx.attribute("selectedShedLength", Integer.parseInt(ctx.formParam("shedLength")));
        }
        ctx.attribute("name", ctx.formParam("name"));
        ctx.attribute("address", ctx.formParam("address"));
        ctx.attribute("email", ctx.formParam("email"));
        ctx.attribute("email2", ctx.formParam("email2"));
        ctx.attribute("phone", ctx.formParam("phone"));
        ctx.attribute("comment", ctx.formParam("comment"));
    }

    // Pays the offer and sets the order to "Betalt" (POST /my-orders/{id}/pay)
    private void payOrder(Context ctx) {
        User user = ctx.sessionAttribute("currentUser");
        if (user == null) {
            ctx.redirect("/login");
            return;
        }

        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));
            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                ctx.attribute("errorMessage", "Forespørgslen findes ikke");
                ctx.render("error");
                return;
            }
            // A customer may only pay their own order
            if (order.getUser().getUserId() != user.getUserId()) {
                ctx.redirect("/my-orders");
                return;
            }
            orderService.payOrder(orderId);
            try {
                orderService.sendPaidMail(order);
            } catch (MailException e) {
                // The order is paid, only the mail failed (the error is logged in OrderService)
            }
            ctx.redirect("/my-orders/" + orderId);
        } catch (NumberFormatException e) {
            ctx.redirect("/my-orders");
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("error");
        }
    }

    // Returns only the SVG drawing (GET /drawing). Used by index.js to update the drawing
    // while the customer chooses the measurements
    private void showDrawing(Context ctx) {
        try {
            int width = Integer.parseInt(ctx.queryParam("width"));
            int length = Integer.parseInt(ctx.queryParam("length"));

            Integer shedWidth = null;
            Integer shedLength = null;
            if (ctx.queryParam("shedWidth") != null && ctx.queryParam("shedLength") != null) {
                shedWidth = Integer.parseInt(ctx.queryParam("shedWidth"));
                shedLength = Integer.parseInt(ctx.queryParam("shedLength"));
            }

            // Same limits as the order form
            if (width < CarportCalculator.MIN_WIDTH || width > CarportCalculator.MAX_WIDTH
                    || length < CarportCalculator.MIN_LENGTH || length > CarportCalculator.MAX_LENGTH) {
                ctx.status(400);
                return;
            }
            if (shedWidth != null && (shedWidth < CarportCalculator.MIN_SHED || shedWidth > width
                    || shedLength < CarportCalculator.MIN_SHED || shedLength > CarportCalculator.MAX_SHED_LENGTH || shedLength > length)) {
                ctx.status(400);
                return;
            }

            String svg = new CarportSvg(width, length, shedWidth, shedLength).toString();
            ctx.result(svg);
        } catch (NumberFormatException e) {
            ctx.status(400);
        }
    }
}
