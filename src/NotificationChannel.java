public interface NotificationChannel {
    String id();

    void send(User recipient, String message) throws NotificationDeliveryException;
}
