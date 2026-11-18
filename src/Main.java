import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    public static void main(String[] args) throws IOException {
        String outputFile = "output.txt";

        BufferedReader reader = new BufferedReader(new FileReader("input.txt" ));

        String line1 = reader.readLine();
        String line2 = reader.readLine();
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
        System.out.println("Результат:");
        System.out.println(report);

        saveToFile(outputFile, report);

    }

    private static void saveToFile(String fileName, String content) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(fileName));
        writer.write(content);
        writer.close();
        System.out.println("Результат записан в файл \"" + fileName + "\"");
    }
}
