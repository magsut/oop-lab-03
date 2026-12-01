import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Translator {
    private final Map<String, String> dictionary;
    private final List<Integer> expressionLengths;

    private Translator(Map<String, String> dictionary) {
        this.dictionary = dictionary;
        this.expressionLengths = dictionary.keySet().stream()
                .map(String::length)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    public static Translator fromFile(String fileName) throws FileReadException, InvalidFileFormatException {
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(fileName), StandardCharsets.UTF_8);
        } catch (IOException | InvalidPathException | SecurityException exception) {
            throw new FileReadException(fileName, exception);
        }

        Map<String, String> dictionary = new HashMap<>();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (index == 0 && line.startsWith("\uFEFF")) {
                line = line.substring(1);
            }

            String[] parts = line.split("\\|", -1);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                throw new InvalidFileFormatException(index + 1);
            }
            dictionary.put(normalizeKey(parts[0].strip()), parts[1].strip());
        }
        return new Translator(dictionary);
    }

    public String translate(String text) {
        StringBuilder translated = new StringBuilder(text.length());
        int position = 0;
        while (position < text.length()) {
            int nextPosition = appendLongestMatch(text, position, translated);
            if (nextPosition == position) {
                int character = text.codePointAt(position);
                translated.appendCodePoint(character);
                nextPosition += Character.charCount(character);
            }
            position = nextPosition;
        }
        return translated.toString();
    }

    private int appendLongestMatch(String text, int start, StringBuilder translated) {
        if (start > 0 && isWordCharacter(text.codePointBefore(start))) {
            return start;
        }

        int remainingLength = text.length() - start;
        for (int length : expressionLengths) {
            if (length > remainingLength) {
                continue;
            }
            int end = start + length;
            if (end < text.length() && isWordCharacter(text.codePointAt(end))) {
                continue;
            }
            String key = normalizeKey(text.substring(start, end));
            String translation = dictionary.get(key);
            if (translation != null) {
                translated.append(translation);
                return end;
            }
        }
        return start;
    }

    private static String normalizeKey(String key) {
        StringBuilder normalized = new StringBuilder(key.length());
        key.codePoints().forEach(character -> {
            int upper = Character.toUpperCase(character);
            normalized.appendCodePoint(Character.toLowerCase(upper));
        });
        return normalized.toString();
    }

    private static boolean isWordCharacter(int character) {
        int type = Character.getType(character);
        return Character.isLetterOrDigit(character) || character == '_'
                || type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }
}
