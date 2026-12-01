import java.io.Serial;

public final class InvalidFileFormatException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidFileFormatException(int lineNumber) {
        super("Строка %d словаря должна иметь формат «слово или выражение | перевод».".formatted(lineNumber));
    }
}
