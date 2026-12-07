package app.controllers;

import app.dto.OrderDto;
import app.entities.Order;
import app.entities.Status;
import app.entities.User;
import app.exceptions.DatabaseException;
import app.services.CarportSvg;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class AdminController {
    private final OrderService orderService;

    // Administrator sees all requests and these requests were made in orderservice
    public AdminController(OrderService orderService){
        this.orderService = orderService;
    }

    // Registers the routes this controller handles
    public void addRoutes(JavalinConfig app){
        app.routes.get("/admin/orders", ctx ->  showAdminOrders(ctx));
        app.routes.get("/admin/orders/{id}", ctx ->  showAdminOrderDetails(ctx));
        app.routes.post("/admin/orders/{id}/offer", ctx -> sendOffer(ctx));
        app.routes.get("/admin/orders/{id}/edit", ctx -> showEditMeasurements(ctx));
        app.routes.post("/admin/orders/{id}/measurements", ctx -> updateMeasurements(ctx));
    }

    // Shows the admin order list. Optional filter: ?status=INQUIRY / OFFER_SENT / PAID
    private void showAdminOrders(@NotNull Context ctx) {

        // Only logged-in admins may see this page
        User user = ctx.sessionAttribute("currentUser");
        if (user == null){
            ctx.redirect("/login");
            return;
        }

        if (!user.isAdmin()){
            ctx.status(403);
            ctx.attribute("errorMessage", "Du har ikke adgang til denne side");
            ctx.render("error");
            return;
        }

        // Depending on the status, requests are received or all requests are shown.
        try {
            String statusParam = ctx.queryParam("status");
            Status status = null;
            if (statusParam != null){
                status = Status.valueOf(statusParam);
            }
            List<OrderDto> orders = orderService.getOrders(status);
            int newCount = orderService.countNewOrders();

            ctx.attribute("orders", orders);
            ctx.attribute("newCount", newCount);
            ctx.attribute("selectedStatus", statusParam);
            ctx.render("admin-orders");
        } catch (IllegalArgumentException e) {
            ctx.redirect("/admin/orders");
        } catch (DatabaseException e){
            ctx.attribute("message", e.getMessage());
            ctx.render("admin-orders");
        }
    }

    // Shows one request with customer details
    private void showAdminOrderDetails(Context ctx) {

        // Only logged-in admins may see this page
        User user = ctx.sessionAttribute("currentUser");
        if (user == null) {
            ctx.redirect("/login");
            return;
        }

        if (!user.isAdmin()){
            ctx.status(403);
            ctx.attribute("errorMessage", "Du har ikke adgang til denne side");
            ctx.render("error");
            return;
        }

        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));
            Order order = orderService.getOrderById(orderId);

            if (order == null) {
                ctx.attribute("message", "Forespørgslen findes ikke");
                ctx.render("admin-order-details");
                return;
            }

            ctx.attribute("order", order);
            ctx.attribute("marginPercent", order.getMarginPercent());
            ctx.attribute("orderItems", orderService.getOrderItems(orderId));
            ctx.attribute("svgTop", createDrawing(order));
            ctx.render("admin-order-details");

        } catch (NumberFormatException e) {
            ctx.redirect("/admin/orders");
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("error");
        }
    }

    // Saves the sales price and sends the offer (status -> OFFER_SENT)
    private void sendOffer (Context ctx) {
        // Only logged-in admins may send offers
        User user = ctx.sessionAttribute("currentUser");
        if (user == null){
            ctx.redirect("/login");
            return;
        }

        if (!user.isAdmin()){
            ctx.status(403);
            ctx.attribute("errorMessage", "Du har ikke adgang til denne side");
            ctx.render("error");
            return;
        }

        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));
            String salesPriceParam = ctx.formParam("salesPrice");

            // The price field must not be empty
            if (salesPriceParam == null|| salesPriceParam.isBlank()){
                showPriceError(ctx, orderId, "Skriv en salgspris");
                return;
            }

            double salesPrice = Double.parseDouble(salesPriceParam);

            // The price must be a positive number
            if(salesPrice <= 0){
                showPriceError(ctx, orderId, "Salgsprisen skal være større end 0");
                return;
            }

            orderService.sendOffer(orderId, salesPrice);
            ctx.redirect("/admin/orders/" + orderId);

        } catch (NumberFormatException e){
            ctx.redirect("/admin/orders");
        } catch (DatabaseException e){
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("error");
        }

    }

    // Shows the details page again with an error message in the price box
    private void showPriceError(Context ctx, int orderId, String message) throws DatabaseException {
        Order order = orderService.getOrderById(orderId);
        if (order == null){
            ctx.redirect("/admin/orders");
            return;
        }

        ctx.attribute("order", order);
        ctx.attribute("marginPercent", order.getMarginPercent());
        ctx.attribute("orderItems", orderService.getOrderItems(orderId));
        ctx.attribute("priceError", message);
        ctx.attribute("svgTop", createDrawing(order));
        ctx.render("admin-order-details");
    }

    // Creates the top-view drawing of the carport for the order
    private String createDrawing(Order order) {
        return new CarportSvg(order.getWidth(), order.getLength(),
                order.getShedWidth(), order.getShedLength()).toString();
    }

    // Shows the page where the seller can change the measurements (GET /admin/orders/{id}/edit)
    private void showEditMeasurements(Context ctx) {
        // Only logged-in admins may see this page
        User user = ctx.sessionAttribute("currentUser");
        if (user == null){
            ctx.redirect("/login");
            return;
        }
        if (!user.isAdmin()){
            ctx.status(403);
            ctx.attribute("errorMessage", "Du har ikke adgang til denne side");
            ctx.render("error");
            return;
        }

        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));
            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                ctx.redirect("/admin/orders");
                return;
            }
            showEditPage(ctx, order, null);
        } catch (NumberFormatException e) {
            ctx.redirect("/admin/orders");
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("error");
        }
    }

    // Saves the new measurements and recalculates everything (POST /admin/orders/{id}/measurements)
    private void updateMeasurements(Context ctx) {
        // Only logged-in admins may change the measurements
        User user = ctx.sessionAttribute("currentUser");
        if (user == null){
            ctx.redirect("/login");
            return;
        }
        if (!user.isAdmin()){
            ctx.status(403);
            ctx.attribute("errorMessage", "Du har ikke adgang til denne side");
            ctx.render("error");
            return;
        }

        int orderId;
        try {
            orderId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.redirect("/admin/orders");
            return;
        }

        try {
            int width = Integer.parseInt(ctx.formParam("width"));
            int length = Integer.parseInt(ctx.formParam("length"));
            int height = Integer.parseInt(ctx.formParam("height"));

            orderService.updateMeasurements(orderId, width, length, height);
            ctx.redirect("/admin/orders/" + orderId);

        } catch (NumberFormatException e) {
            // Missing or wrong value (for example when the offer is sent or paid, and the fields are locked)
            ctx.redirect("/admin/orders/" + orderId + "/edit");
        } catch (DatabaseException e) {
            // For example "Målene kan ikke rettes, når tilbuddet er sendt": show the page again with the message
            try {
                Order order = orderService.getOrderById(orderId);
                if (order == null) {
                    ctx.redirect("/admin/orders");
                    return;
                }
                showEditPage(ctx, order, e.getMessage());
            } catch (DatabaseException ex) {
                ctx.attribute("errorMessage", ex.getMessage());
                ctx.render("error");
            }
        }
    }

    // Puts the order, the dropdown lists and the chosen measurements on the edit page
    private void showEditPage(Context ctx, Order order, String errorMessage) {
        List<Integer> widths = new ArrayList<>();
        for (int width = 240; width <= 600; width += 30) {
            widths.add(width);
        }
        List<Integer> lengths = new ArrayList<>();
        for (int length = 240; length <= 780; length += 30) {
            lengths.add(length);
        }
        List<Integer> heights = new ArrayList<>();
        for (int height = 210; height <= 240; height += 10) {
            heights.add(height);
        }

        ctx.attribute("order", order);
        ctx.attribute("widths", widths);
        ctx.attribute("lengths", lengths);
        ctx.attribute("heights", heights);
        ctx.attribute("selectedWidth", order.getWidth());
        ctx.attribute("selectedLength", order.getLength());
        ctx.attribute("selectedHeight", order.getHeight());
        ctx.attribute("errorMessage", errorMessage);
        ctx.render("admin-edit-measurements");
    }
}
