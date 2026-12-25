import java.util.Set;

public final class Subscriber extends User {
    private final Set<String> subscriptions;

    public Subscriber(int identifier, String name, String email, String phoneNumber, String pushToken,
            Set<String> subscriptions) {
        super(identifier, name, email, phoneNumber, pushToken);
        this.subscriptions = Set.copyOf(subscriptions);
    }

    @Override
    public boolean isNotificationEnabled(String channelId) {
        return subscriptions.contains(channelId);
    }
}
