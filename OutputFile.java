import java.io.*;

public class OutputFile {
    private BufferedWriter writer;

    public OutputFile (String filename) {
        try {
            FileOutputStream fos = new FileOutputStream(filename);
            writer = new BufferedWriter(new OutputStreamWriter(fos));
        } catch(IOException e) {
            e.printStackTrace();
        }

    }

    public synchronized void writeLine(String line) {
        try {
            writer.write(line);
            writer.write("\n");
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void close() {
        try {
            writer.close();
        } catch(IOException e) {
            e.printStackTrace();
        }
    }
}
