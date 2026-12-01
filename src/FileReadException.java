import java.io.Serial;

public final class FileReadException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public FileReadException(String fileName, Throwable cause) {
        super("Не удалось прочитать словарь «%s». %s".formatted(fileName, cause.getMessage()), cause);
    }
}
