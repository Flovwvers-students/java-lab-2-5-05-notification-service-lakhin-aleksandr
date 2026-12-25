import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class NotificationTests {
    private static final int NO_CALLS = 0;
    private static final int SINGLE_CALL = 1;
    private static final String SKIPPED_EMAIL = "Борис | email | пропущено";
    private static final String ADDRESS = "test@example.com";
    private static final String PHONE = "+70000000000";
    private static final String TOKEN = "device";
    private static final String LINE_END = System.lineSeparator();
    private static final int FIRST_IDENTIFIER = 1;
    private static final int SECOND_IDENTIFIER = 2;

    private static int checks;

    private NotificationTests() {
    }

    public static void main(String[] arguments) {
        checkDemo();
        checkOutput("", NotificationTests::checkMissingContacts);
        checkOrder();
        checkDisabledChannel();
        checkPermissions();
        System.out.println("Пройдено проверок: " + checks);
    }

    private static void checkDemo() {
        String schedule = "Расписание — Пара перенесена в аудиторию 304";
        String deadline = "Напоминание — Срок сдачи работы „Лабораторная № 5“ — 13 ноября";
        String annaMail = "Анна | email | anna@example.com | ";
        String annaError = "Анна | sms | ошибка — не указан адрес доставки";
        String borisPhone = "Борис | sms | +79990000002 | ";
        String expected = String.join(LINE_END,
                annaMail + schedule,
                annaError,
                SKIPPED_EMAIL,
                borisPhone + schedule,
                "",
                annaMail + deadline,
                annaError,
                "Анна | push | пропущено",
                SKIPPED_EMAIL,
                borisPhone + deadline,
                "Борис | push | user-2 | " + deadline) + LINE_END;
        checkOutput(expected, () -> Main.main(new String[0]));
    }

    private static void checkMissingContacts() {
        String[] invalid = {null, "", "   "};

        for (String value : invalid) {
            expectDeliveryError(new EmailChannel(), value, PHONE, TOKEN);
            expectDeliveryError(new SmsChannel(), ADDRESS, value, TOKEN);
            expectDeliveryError(new PushChannel(), ADDRESS, PHONE, value);
        }
    }

    private static void expectDeliveryError(NotificationChannel channel, String email, String phone, String token) {
        String name = "Тест";
        String message = "Тест доставки";
        User recipient = new Subscriber(FIRST_IDENTIFIER, name, email, phone, token, Set.of(channel.id()));

        try {
            channel.send(recipient, message);
        } catch (NotificationDeliveryException exception) {
            check("не указан адрес доставки".equals(exception.getMessage()), channel.id());
            return;
        }

        throw new AssertionError("Принят отсутствующий контакт " + channel.id());
    }

    private static void checkOrder() {
        String firstName = "Вера";
        String secondName = "Иван";
        Set<String> firstChannels = Set.of(SmsChannel.ID, PushChannel.ID);
        User first = new Subscriber(FIRST_IDENTIFIER, firstName, null, null, TOKEN, firstChannels);
        User second = new Subscriber(SECOND_IDENTIFIER, secondName, ADDRESS, PHONE, TOKEN, Set.of(EmailChannel.ID));
        List<NotificationChannel> channels = List.of(new SmsChannel(), new PushChannel(), new EmailChannel());
        CountingNotification notification = new CountingNotification();
        NotificationService service = new NotificationService();
        String expected = String.join(LINE_END,
                "Вера | sms | ошибка — не указан адрес доставки",
                "Вера | push | device | Проверка — Сообщение",
                "Вера | email | пропущено",
                "Иван | sms | пропущено",
                "Иван | push | пропущено",
                "Иван | email | test@example.com | Проверка — Сообщение") + LINE_END;
        checkOutput(expected, () -> service.broadcast(List.of(first, second), notification, channels));
        check(notification.getCalls() == SINGLE_CALL, "Текст должен формироваться один раз");
    }

    private static void checkDisabledChannel() {
        CountingChannel channel = new CountingChannel(EmailChannel.ID);
        User boris = Main.createBoris();
        String expectedEmail = "boris@example.com";
        check(expectedEmail.equals(boris.getEmail()), "Почта Бориса должна быть заполнена");
        String message = "Письмо";
        NotificationService service = new NotificationService();
        String expected = SKIPPED_EMAIL + LINE_END;
        checkOutput(expected, () -> service.broadcast(List.of(boris), message, List.of(channel)));
        check(channel.getCalls() == NO_CALLS, "Вызван отключённый канал");

        User enabled = new Subscriber(boris.getId(), boris.getName(), boris.getEmail(),
                boris.getPhoneNumber(), boris.getPushToken(), Set.of(channel.id()));
        service.broadcast(List.of(enabled), message, List.of(channel));
        check(channel.getCalls() == SINGLE_CALL, "Разрешённый канал должен получить один вызов");
    }

    private static void checkPermissions() {
        Set<String> preferences = new HashSet<>(Set.of(EmailChannel.ID));
        String name = "Олег";
        User user = new Subscriber(FIRST_IDENTIFIER, name, ADDRESS, PHONE, TOKEN, preferences);
        preferences.clear();
        preferences.add(SmsChannel.ID);
        boolean onlyEmail = user.isNotificationEnabled(EmailChannel.ID) && !user.isNotificationEnabled(SmsChannel.ID);
        check(onlyEmail, "Изменились настройки");
        NotificationService service = new NotificationService();
        List<NotificationChannel> channels = List.of(new EmailChannel(), new SmsChannel());
        String expected = "Олег | email | test@example.com | Текст" + LINE_END + "Олег | sms | пропущено" + LINE_END;
        String message = "Текст";
        checkOutput(expected, () -> service.broadcast(List.of(user), message, channels));
        checkOutput("", () -> service.broadcast(List.of(), message, channels));
        checkOutput("", () -> service.broadcast(List.of(user), message, List.of()));
    }

    private static void checkOutput(String expected, Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try (PrintStream output = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(output);
            action.run();
        } finally {
            System.setOut(original);
        }

        String actual = buffer.toString(StandardCharsets.UTF_8);
        check(expected.equals(actual), "Ожидалось\n" + expected + "Получено\n" + actual);
    }

    private static void check(boolean passed, String reason) {
        if (!passed) {
            throw new AssertionError(reason);
        }

        checks++;
    }
}
