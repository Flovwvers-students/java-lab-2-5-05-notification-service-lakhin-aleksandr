public final class DeadlineReminderNotification extends Notification {
    private final String assignment;
    private final String deadline;

    public DeadlineReminderNotification(String assignment, String deadline) {
        super("Напоминание");
        this.assignment = assignment;
        this.deadline = deadline;
    }

    @Override
    protected String formatBody() {
        return "Срок сдачи работы „%s“ — %s".formatted(assignment, deadline);
    }
}
