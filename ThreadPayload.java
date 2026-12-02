import java.util.List;
import java.util.concurrent.CyclicBarrier;

// This class is responsible for the info all threads may require
public class ThreadPayload {
    static public String inputFolder;
    static public String inputFile;

    static public OutputFile ordersOut;
    static public OutputFile orderProductsOut;
    static public OutputFile statsOut;
    static public OutputFile reportOut;

    static public Buffer buffer;

    static public List<OrderProductItem> order_products_list;

    static public int P;
    static public int N;

    static public CyclicBarrier barrier;
    static public LoadingRamp ramp;
    static public List<List<String>> shipped;

    private int thread_id;

    private int start;
    private int end;

    public ThreadPayload(int id) {
        thread_id = id;

        start = (int) (id * N / P);
        end = Math.min((int) ((id + 1) * N / P), N);
    }

    public int getId() {
        return thread_id;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }
}
