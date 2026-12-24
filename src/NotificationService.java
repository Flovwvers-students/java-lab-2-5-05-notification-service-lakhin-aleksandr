import java.util.List;

public final class NotificationService {
    public void broadcast(List<User> recipients, Notification notification, List<NotificationChannel> channels) {
        String message = notification.format();
        broadcast(recipients, message, channels);
    }

    public void broadcast(List<User> recipients, String message, List<NotificationChannel> channels) {
        for (User recipient : recipients) {
            for (NotificationChannel channel : channels) {
                deliver(recipient, channel, message);
            }
        }
    }

    private void deliver(User recipient, NotificationChannel channel, String message) {
        if (!recipient.isNotificationEnabled(channel.id())) {
            System.out.printf("%s | %s | пропущено%n", recipient.getName(), channel.id());
            return;
        }

        try {
            channel.send(recipient, message);
        } catch (NotificationDeliveryException exception) {
            System.out.printf("%s | %s | ошибка — %s%n", recipient.getName(), channel.id(), exception.getMessage());
        }
    }
}
