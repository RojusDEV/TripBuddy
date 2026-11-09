package lt.tripbuddy.debt;

final class Cents {
    private Cents() {}
    static String format(long cents) {
        String sign = cents < 0 ? "-" : "";
        long abs = Math.abs(cents);
        return String.format("%s%d.%02d €", sign, abs / 100, abs % 100);
    }
}
