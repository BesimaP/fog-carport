package app.services;

import app.entities.User;
import app.exceptions.DatabaseException;
import app.exceptions.WrongLoginException;
import app.persistence.ConnectionPool;
import app.persistence.UserMapper;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class UserService {

    private final ConnectionPool connectionPool;
    private final UserMapper userMapper;
    private static final Logger logger =
            LoggerFactory.getLogger(UserService.class);

    // The connection pool and mapper are given from outside (dependency injection)
    public UserService(ConnectionPool connectionPool, UserMapper userMapper) {
        this.connectionPool = connectionPool;
        this.userMapper = userMapper;
    }


    // Checks email and password. Returns the user if they match
    public User login(String email, String password) throws DatabaseException, WrongLoginException {
        try (Connection connection = connectionPool.getConnection()) {
            User user = userMapper.getUserByEmail(email, connection);
            if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
                throw new WrongLoginException();
            }
            return user;
        } catch (SQLException e) {
            logger.error("Kunne ikke logge ind", e);
            throw new DatabaseException("Kunne ikke logge ind");
        }

    }


}
