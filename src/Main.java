import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    private static final String OUTPUT_FILE = "output.txt";

    public static void main(String[] args) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Введите первую строку (лексемы):");
            String line1 = reader.readLine();

            System.out.println("Введите вторую строку (разделители):");
            String line2 = reader.readLine();

            System.out.println("Введите третью строку (символы для удаления подстроки):");
            String line3 = reader.readLine();

            if (line1 == null || line2 == null) {
                System.out.println("Ошибка: строки не были введены.");
                return;
            }
            if (line3 == null) {
                line3 = "";
            }

            LexemeProcessor processor = new LexemeProcessor();
            ProcessingResult result = processor.process(line1, line2, line3);

            String report = result.buildReport(line1);

            System.out.println();
            System.out.println("РЕЗУЛЬТАТ:");
            System.out.println(report);

            saveToFile(OUTPUT_FILE, report);

            System.out.println("Чтение сохраненного файла \"" + OUTPUT_FILE + "\":");
            printFile(OUTPUT_FILE);

        } catch (IOException e) {
            System.out.println("Ошибка ввода-вывода: " + e.getMessage());
        }
    }

    private static void saveToFile(String fileName, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(content);
        }
        System.out.println("Результат записан в файл \"" + fileName + "\"");
    }

    private static void printFile(String fileName) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }
}
