import java.util.Objects;

public abstract class Notification {
    private final String title;

    protected Notification(String title) {
        this.title = Objects.requireNonNull(title);
    }

    public final String getTitle() {
        return title;
    }

    public final String format() {
        return "%s — %s".formatted(title, formatBody());
    }

    protected abstract String formatBody();
}
