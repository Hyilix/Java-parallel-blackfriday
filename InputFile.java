import java.util.ArrayList;
import java.util.List;
import java.io.*;

public class InputFile {
    // Function to read lines from a file at a folder
    public static List<String> readLines(String folder, String fileName) throws IOException {
        List<String> lines = new ArrayList<>();

        File file = new File(folder, fileName);

        BufferedReader reader =
            new BufferedReader(
                new InputStreamReader(
                    new FileInputStream(file)));

        try (reader) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }
                lines.add(line);
            }
        }

        reader.close();
        return lines;
    }

    // Function to count lines of a file at a folder
    public static int countLines(String folder, String filename) throws IOException {
        int n = 0;

        File f = new File(folder, filename);
        BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(f)));

        try (reader) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }
                n++;
            }
        }

        reader.close();
        return n;
    }

    // Read a file from a range
    public static List<String> readRange(String folder, String filename, int start, int end) throws IOException {
        List<String> lines = new ArrayList<>();

        File f = new File(folder, filename);
        BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(f)));

        try (reader) {
            // Skip lines that are not in my range
            for (int i = 0; i < start; i++) {
                if (reader.readLine() == null) {
                    return lines;
                }
            }

            // Read lines until out of range
            for (int i = start; i < end; i++) {
                String line = reader.readLine();

                if (line == null) {
                    break;
                }

                lines.add(line);
            }
        }

        reader.close();
        return lines;
    }
}
