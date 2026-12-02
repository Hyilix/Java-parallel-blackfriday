import java.util.ArrayList;
import java.util.List;
import java.io.*;

// I don't want to catch exceptions everytime I use these functions
// So catch them here. It's ugly, but it's cleaner when used
public class InputFile {
    // Function to read lines from a file at a folder
    public static List<String> readLines(String folder, String fileName) {
        List<String> lines = new ArrayList<>();

        File file = new File(folder, fileName);

        try {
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
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lines;
    }

    // Function to count lines of a file at a folder
    public static int countLines(String folder, String filename) {
        int n = 0;

        File f = new File(folder, filename);

        try {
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
        } catch(IOException e) {
            e.printStackTrace();
        }
        return n;
    }

    // Read a file from a range
    public static List<String> readRange(String folder, String filename, int start, int end) {
        List<String> lines = new ArrayList<>();

        File f = new File(folder, filename);

        try {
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
        } catch(IOException e) {
            e.printStackTrace();
        }
        return lines;
    }
}
