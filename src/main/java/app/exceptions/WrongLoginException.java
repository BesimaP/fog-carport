package app.exceptions;

// Thrown when the email or password is wrong (a user error, not a database error)
public class WrongLoginException extends Exception {

    public WrongLoginException() {
        super("Forkert e-mail eller adgangskode");
    }
}
