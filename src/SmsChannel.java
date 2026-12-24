public final class SmsChannel extends ContactChannel {
    public static final String ID = "sms";

    public SmsChannel() {
        super(ID);
    }

    @Override
    protected String getAddress(User recipient) {
        return recipient.getPhoneNumber();
    }
}
