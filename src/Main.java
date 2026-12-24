import java.util.List;
import java.util.Set;

public final class Main {
    private Main() {
    }

    public static void main(String[] arguments) {
        List<User> recipients = List.of(createAnna(), createBoris());
        NotificationChannel email = new EmailChannel();
        NotificationChannel sms = new SmsChannel();
        NotificationChannel push = new PushChannel();
        NotificationService service = new NotificationService();

        int roomNumber = 304;
        Notification schedule = new ClassroomChangeNotification(roomNumber);
        service.broadcast(recipients, schedule, List.of(email, sms));

        System.out.println();
        String workTitle = "Лабораторная № 5";
        String dueDate = "13 ноября";
        Notification reminder = new DeadlineReminderNotification(workTitle, dueDate);
        service.broadcast(recipients, reminder, List.of(email, sms, push));
    }

    private static User createAnna() {
        int identifier = 1;
        String name = "Анна";
        String email = "anna@example.com";
        Set<String> subscriptions = Set.of(EmailChannel.ID, SmsChannel.ID);
        return new Subscriber(identifier, name, email, null, null, subscriptions);
    }

    static User createBoris() {
        int identifier = 2;
        String name = "Борис";
        String email = "boris@example.com";
        String phoneNumber = "+79990000002";
        String pushToken = "user-2";
        Set<String> subscriptions = Set.of(SmsChannel.ID, PushChannel.ID);
        return new Subscriber(identifier, name, email, phoneNumber, pushToken, subscriptions);
    }
}
