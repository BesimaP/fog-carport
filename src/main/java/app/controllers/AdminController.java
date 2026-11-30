package app.controllers;

import app.dto.OrderDto;
import app.entities.Order;
import app.entities.Status;
import app.entities.User;
import app.exceptions.DatabaseException;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;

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
    }

    // Shows the admin order list. Optional filter: ?status=INQUIRY / OFFER_SENT / PAID
    private void showAdminOrders(@NotNull Context ctx) {

        // If the user is not logged in, they are directed to the login page. This is a check
        User user = ctx.sessionAttribute("currentUser");
        if (user == null || !user.isAdmin()){
            ctx.redirect("/login");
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
        if (user == null || !user.isAdmin()) {
            ctx.redirect("/login");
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
        if (user == null ||!user.isAdmin()){
            ctx.redirect("/login");
            return;
        }
        try {
            int orderId = Integer.parseInt(ctx.pathParam("id"));
            double salesPrice = Double.parseDouble(ctx.formParam("salesPrice"));
            if (salesPrice <= 0){
                ctx.redirect("/admin/orders/" + orderId);
                return;
            }

            orderService.sendOffer(orderId, salesPrice);
            ctx.redirect("/admin/orders/" + orderId);

        } catch (NumberFormatException | NullPointerException e){
            ctx.redirect("/admin/orders");
        } catch (DatabaseException e){
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("error");
        }

    }
}
