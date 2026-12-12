package lt.tripbuddy.exception;

public class UnknownTenantException extends RuntimeException {
    public UnknownTenantException() {
        super("Klientas nežinomas");
    }
}
