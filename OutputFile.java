import java.io.*;

public class OutputFile {
    private final BufferedWriter writer;

    public OutputFile (String filename) throws IOException {
        FileOutputStream fos = new FileOutputStream(filename);

        // fos.write()
        writer = new BufferedWriter(new OutputStreamWriter(fos));
    }

    public synchronized void writeLine(String line) throws IOException {
        writer.write(line);
        writer.write("\r\n");
    }

    public synchronized void close() throws IOException {
        writer.close();
    }
}
