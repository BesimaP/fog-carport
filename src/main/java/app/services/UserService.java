package app.services;

import app.entities.User;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.UserMapper;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.SQLException;

public class UserService {

    private final ConnectionPool connectionPool;
    private final UserMapper userMapper;

    // The connection pool and mapper are given from outside (dependency injection)
    public UserService(ConnectionPool connectionPool, UserMapper userMapper) {
        this.connectionPool = connectionPool;
        this.userMapper = userMapper;
    }


    // Checks email and password. Returns the user if they match
    public User login(String email, String password) throws DatabaseException {
        try (Connection connection = connectionPool.getConnection()) {
            User user = userMapper.getUserByEmail(email, connection);
            if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
                throw new DatabaseException("Forkert e-mail eller adgangskode");
            }
            return user;
        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke logge ind", e.getMessage());
        }

    }


}
