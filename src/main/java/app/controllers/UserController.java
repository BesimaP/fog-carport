package app.controllers;

import app.entities.User;
import app.exceptions.DatabaseException;
import app.exceptions.WrongLoginException;
import app.services.UserService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

public class UserController {

    private final UserService userService;

    // The service is given from outside (constructor injection), like in UserService
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Registers the routes this controller handles
    public void addRoutes(JavalinConfig config) {
        config.routes.get("/login", ctx -> showLoginPage(ctx));
        config.routes.post("/login", ctx -> login(ctx));
        config.routes.get("/logout", ctx -> logout(ctx));
    }

    // Shows the login page(GET /login)
    private void showLoginPage(Context ctx) {
        ctx.render("login");
    }

    // Logs the user in (POST /login) and saves the user in the session
    private void login(Context ctx) {
        // Read what the user typed in the form
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");

        try {
            User user = userService.login(email, password);
            // The hash is not needed after login, so it is not kept in the session
            user.setPasswordHash(null);
            // Remember the user while the browser is open
            ctx.sessionAttribute("currentUser", user);
            // Admins go to the request list, customers go to their own orders
            if (user.isAdmin()) {
                ctx.redirect("/admin/orders");
            } else {
                ctx.redirect("/my-orders");
            }
        } catch (WrongLoginException | DatabaseException e) {
            // Wrong login or database error: show the login page again with the message
            ctx.attribute("errorMessage", e.getMessage());
            ctx.attribute("email", email);
            ctx.render("login");
        }
    }

    // Logs the user out (GET /logout) by deleting the session
    private void logout(Context ctx) {
        ctx.req().getSession().invalidate();
        ctx.redirect("/");
    }
}

