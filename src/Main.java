import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        String fileName = args.length == 0 ? "dictionary.txt" : args[0];

        try {
            Translator translator = Translator.fromFile(fileName);
            try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
                System.out.println("Введите текст для перевода. Пустая строка завершает работу.");
                while (true) {
                    if (!scanner.hasNextLine()) {
                        break;
                    }
                    String text = scanner.nextLine();
                    if (text.isEmpty()) {
                        break;
                    }
                    System.out.println(translator.translate(text));
                }
            }
        } catch (FileReadException | InvalidFileFormatException exception) {
            System.err.println(exception.getMessage());
            System.exit(1);
        }
    }
}
