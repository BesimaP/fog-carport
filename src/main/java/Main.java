    import app.configuration.ThymeleafConfig;
    import app.controllers.AdminController;
    import app.controllers.OrderController;
    import app.controllers.UserController;
    import app.persistence.*;
    import app.services.OrderService;
    import app.services.UserService;
    import io.javalin.Javalin;
    import io.javalin.rendering.template.JavalinThymeleaf;

    public class Main {
        private static final String USER = "postgres";
        private static final String PASSWORD = "postgres";
        private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=public";
        private static final String DB = "carport";
        private static final ConnectionPool connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);

        public static void main(String[] args) {
            // Create the objects once (mappers -> service -> controller)
            UserMapper userMapper = new UserMapper(connectionPool);
            OrderMapper orderMapper = new OrderMapper(connectionPool);
            MaterialMapper materialMapper = new MaterialMapper(connectionPool);
            OrderItemMapper orderItemMapper = new OrderItemMapper(connectionPool);
            OrderService orderService = new OrderService(connectionPool, userMapper, orderMapper, materialMapper, orderItemMapper);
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

            }).start(7070);

        }
    }
