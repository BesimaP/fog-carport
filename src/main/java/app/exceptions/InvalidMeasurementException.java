package app.exceptions;

// Thrown when the measurements are wrong (a user error, not a database error)
public class InvalidMeasurementException extends Exception {

    public InvalidMeasurementException(String message) {
        super(message);
    }
}