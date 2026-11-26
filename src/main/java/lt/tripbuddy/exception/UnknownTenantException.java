package lt.tripbuddy.exception;

public class UnknownTenantException extends RuntimeException {
    public UnknownTenantException() {
        super("Trūksta X-Tenant-Id antraštės arba klientas nežinomas");
    }
}
