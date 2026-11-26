package lt.tripbuddy.exception;

public class TripNotFoundException extends RuntimeException {
    public TripNotFoundException(Long tripId) {
        super("Kelionė " + tripId + " nerasta");
    }
}
