public final class EmailChannel extends ContactChannel {
    public static final String ID = "email";

    public EmailChannel() {
        super(ID);
    }

    @Override
    protected String getAddress(User recipient) {
        return recipient.getEmail();
    }
}
