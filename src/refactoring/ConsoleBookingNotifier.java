public final class ConsoleBookingNotifier implements BookingNotifier {
    @Override
    public void notify(User user, String message) {
        System.out.println("Push notification to user device: " + message);
    }
}
