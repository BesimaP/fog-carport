package app.exceptions;

// Thrown when a mail to the customer could not be sent
public class MailException extends Exception {
    public MailException() {
        super("Mailen til kunden kunne ikke sendes");
    }
}
