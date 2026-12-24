public final class ClassroomChangeNotification extends Notification {
    private final int roomNumber;

    public ClassroomChangeNotification(int roomNumber) {
        super("Расписание");
        this.roomNumber = roomNumber;
    }

    @Override
    protected String formatBody() {
        return "Пара перенесена в аудиторию " + roomNumber;
    }
}
