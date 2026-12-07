package persistence;

import app.entities.User;
import org.junit.jupiter.api.Test;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

public class UserMapperTest extends TestDatabase {

    @Test
    void getUserByEmail_existingEmail_returnsUser() throws Exception {
        try (Connection connection = connectionPool.getConnection()) {
            User user = userMapper.getUserByEmail("kunde@test.dk", connection);
            assertNotNull(user);
            assertEquals("Test Kunde", user.getName());
        }
    }

    @Test
    void getUserByEmail_nonExistingEmail_returnsNull() throws Exception {
        try (Connection connection = connectionPool.getConnection()) {
            User user = userMapper.getUserByEmail("findes@ikke.dk", connection);
            assertNull(user);
        }
    }

    @Test
    void createUser_newUser_getsId() throws Exception {
        try (Connection connection = connectionPool.getConnection()) {
            User user = new User("Ny Kunde", "ny@test.dk", "33333333", "Nyvej 3", "hash");
            User created = userMapper.createUser(user, connection);
            assertEquals(3, created.getUserId());
        }
    }
}
