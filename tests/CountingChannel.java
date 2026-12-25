final class CountingChannel implements NotificationChannel {
    private final String identifier;
    private int calls;

    CountingChannel(String identifier) {
        this.identifier = identifier;
    }

    int getCalls() {
        return calls;
    }

    @Override
    public String id() {
        return identifier;
    }

    @Override
    public void send(User recipient, String message) {
        calls++;
    }
}
