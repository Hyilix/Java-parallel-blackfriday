import java.util.ArrayList;
import java.util.List;
import java.io.*;

public class InputFile {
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

        return lines;
    }
}
