public final class PushChannel extends ContactChannel {
    public static final String ID = "push";

    public PushChannel() {
        super(ID);
    }

    @Override
    protected String getAddress(User recipient) {
        return recipient.getPushToken();
    }
}
