package app.persistence;

import app.entities.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

public class UserMapperTest extends TestDatabase {

    @ParameterizedTest
    @CsvSource({
            "kunde@test.dk,   Test Kunde,  false",
            "saelger@test.dk, Test Sælger, true"
    })
    void getUserByEmailReturnsUserWhenEmailExists(String email, String expectedName, boolean expectedAdmin) throws Exception {
        try (Connection connection = connectionPool.getConnection()) {
            User user = userMapper.getUserByEmail(email, connection);
            assertNotNull(user);
            assertEquals(expectedName, user.getName());
            assertEquals(expectedAdmin, user.isAdmin());
        }
    }

    @Test
    void getUserByEmailReturnsNullWhenEmailDoesNotExist() throws Exception {
        try (Connection connection = connectionPool.getConnection()) {
            User user = userMapper.getUserByEmail("findes@ikke.dk", connection);
            assertNull(user);
        }
    }

    @Test
    void createUserGivesNewUserAnId() throws Exception {
        try (Connection connection = connectionPool.getConnection()) {
            User user = new User("Ny Kunde", "ny@test.dk", "33333333", "Nyvej 3", "hash");
            User created = userMapper.createUser(user, connection);
            assertEquals(3, created.getUserId());
        }
    }
}
