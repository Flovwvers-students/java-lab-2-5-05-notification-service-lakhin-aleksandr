final class CountingNotification extends Notification {
    private int calls;

    CountingNotification() {
        super("Проверка");
    }

    int getCalls() {
        return calls;
    }

    @Override
    protected String formatBody() {
        calls++;
        return "Сообщение";
    }
}
