import java.util.Objects;

public abstract class User {
    private final int id;
    private final String name;
    private final String email;
    private final String phoneNumber;
    private final String pushToken;

    protected User(int identifier, String name, String email, String phoneNumber, String pushToken) {
        this.id = identifier;
        this.name = Objects.requireNonNull(name);
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.pushToken = pushToken;
    }

    public final int getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final String getEmail() {
        return email;
    }

    public final String getPhoneNumber() {
        return phoneNumber;
    }

    public final String getPushToken() {
        return pushToken;
    }

    public abstract boolean isNotificationEnabled(String channelId);
}
