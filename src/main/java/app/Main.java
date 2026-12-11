package app;

import app.configuration.ThymeleafConfig;
import app.controllers.AdminController;
import app.controllers.OrderController;
import app.controllers.UserController;
import app.persistence.*;
import app.services.mail.EmailSender;
import app.services.OrderService;
import app.services.mail.SendGridEmailSender;
import app.services.UserService;
import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;

public class Main {

    public static void main(String[] args) {
        // Local database settings
        String user = "postgres";
        String password = "postgres";
        String url = "jdbc:postgresql://localhost:5432/%s?currentSchema=public";
        String db = "carport";

        // On the server (Digital Ocean) the settings come from environment variables
        if (System.getenv("DEPLOYED") != null) {
            user = System.getenv("JDBC_USER");
            password = System.getenv("JDBC_PASSWORD");
            url = System.getenv("JDBC_CONNECTION_STRING");
            db = System.getenv("JDBC_DB");
        }

        ConnectionPool connectionPool = new ConnectionPool(user, password, url, db);

        // Create the objects once (mappers -> service -> controller)
        UserMapper userMapper = new UserMapper(connectionPool);
        OrderMapper orderMapper = new OrderMapper(connectionPool);
        MaterialMapper materialMapper = new MaterialMapper(connectionPool);
        OrderItemMapper orderItemMapper = new OrderItemMapper(connectionPool);
        EmailSender emailSender = new SendGridEmailSender();
        OrderService orderService = new OrderService(connectionPool, userMapper, orderMapper, materialMapper, orderItemMapper, emailSender);
        OrderController orderController = new OrderController(orderService);
        AdminController adminController = new AdminController(orderService);
        UserService userService = new UserService(connectionPool, userMapper);
        UserController userController = new UserController(userService);

        Javalin.create(config -> {

            config.staticFiles.add("/public");
            config.fileRenderer(new JavalinThymeleaf(ThymeleafConfig.templateEngine()));

            // Each controller registers its own routes
            orderController.addRoutes(config);
            adminController.addRoutes(config);
            userController.addRoutes(config);

            // Unknown addresses show our own error page instead of Javalin's white page
            config.routes.error(404, ctx -> {
                ctx.attribute("errorMessage", "Siden findes ikke");
                ctx.render("error");
            });

        }).start(7070);
    }
}
