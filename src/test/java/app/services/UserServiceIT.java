package app.services;

import app.entities.User;
import app.exceptions.WrongLoginException;
import app.persistence.TestDatabase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceIT extends TestDatabase {

    @Test
    void loginWithCorrectPasswordReturnsUser() throws Exception {
        User user = userService.login("kunde@test.dk", TEST_PASSWORD);
        assertNotNull(user);
        assertEquals("Test Kunde", user.getName());
    }

    // Row 1: right email, wrong password. Row 2: unknown email
    @ParameterizedTest
    @CsvSource({
            "kunde@test.dk, forkert",
            "findes@ikke.dk, test1234"
    })
    void loginWithWrongEmailOrPasswordThrowsException(String email, String password) {
        assertThrows(WrongLoginException.class, () -> userService.login(email, password));
    }
}
