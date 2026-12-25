public abstract class ContactChannel implements NotificationChannel {
    private final String identifier;

    protected ContactChannel(String identifier) {
        this.identifier = identifier;
    }

    @Override
    public final String id() {
        return identifier;
    }

    @Override
    public final void send(User recipient, String message) throws NotificationDeliveryException {
        String address = getAddress(recipient);

        if (address == null || address.isBlank()) {
            throw new NotificationDeliveryException("не указан адрес доставки");
        }

        System.out.printf("%s | %s | %s | %s%n", recipient.getName(), id(), address, message);
    }

    protected abstract String getAddress(User recipient);
}
