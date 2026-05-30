package course;

public enum Format {
    JSON("JSON"),
    CSV("CSV");

    private final String format;

    Format(String format) {
        this.format = format;
    }

    public String getFormat() {
        return format;
    }
}