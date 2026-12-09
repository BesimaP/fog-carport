package app.services;

import app.entities.User;
import app.exceptions.WrongLoginException;
import app.persistence.TestDatabase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceIT extends TestDatabase {

    @Test
    void loginWithCorrectPasswordReturnsUser() throws Exception {
        User user = userService.login("kunde@test.dk", TEST_PASSWORD);
        assertNotNull(user);
        assertEquals("Test Kunde", user.getName());
    }

    @Test
    void loginWithWrongPasswordThrowsException() {
        assertThrows(WrongLoginException.class, () -> userService.login("kunde@test.dk", "forkert"));
    }
}
