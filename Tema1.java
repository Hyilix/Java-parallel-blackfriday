import java.io.IOException;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.ArrayList;

public class Tema1 {
    public static void main(String[] args) throws IOException {
        // Handle parameters
        String inputFolder = args[0];
        int P = Integer.parseInt(args[1]);

        // Thread list
        Thread[] threads = new Thread[3 * P];

        // Handle the order_products_list by making them into an object list visible to all
        List<OrderProductItem> order_products_list = new ArrayList<>();

        for (String line : InputFile.readLines(inputFolder, "order_products.txt")) {
            order_products_list.add(new OrderProductItem(line));
        }

        Buffer buff = new Buffer(1024);

        // Assign shared resources for agents
        // Create output files
        ThreadPayload.ordersOut = new OutputFile("orders_out.txt");
        ThreadPayload.orderProductsOut = new OutputFile("order_products_out.txt");
        ThreadPayload.statsOut = new OutputFile("stats_out.txt");
        ThreadPayload.reportOut = new OutputFile("raport_out.txt");

        ThreadPayload.buffer = buff;
        ThreadPayload.ramp = new LoadingRamp();

        // Create the list to count of products
        // Each thread will only add to it's designated spot in the list
        ThreadPayload.shipped = new ArrayList<>();
        for (int i = 0; i < P; i++) {
            ThreadPayload.shipped.add(new ArrayList<>());
        }

        ThreadPayload.inputFolder = inputFolder;
        ThreadPayload.inputFile = "orders.txt";

        // Assign the order products list
        ThreadPayload.order_products_list = order_products_list;

        // Assign useful info for threads
        ThreadPayload.P = P;
        ThreadPayload.N = InputFile.countLines(inputFolder, "orders.txt"); // This is used to count N beforehand

        ThreadPayload.barrier = new CyclicBarrier(P);

        // Create the threads
        // Level 1
        for (int i = 0; i < P; i++) {
            threads[i] = new Thread(new OrderAgent(new ThreadPayload(i)));
            threads[i].start();
        }

        // Level 2
        for (int i = 0; i < P; i++) {
            threads[P + i] = new Thread(new WarehouseAgent(new ThreadPayload(i)));
            threads[P + i].start();
        }

        // Level 3
        for (int i = 0; i < P; i++) {
            threads[2 * P + i] = new Thread(new CourierAgent(new ThreadPayload(i)));
            threads[2 * P + i].start();
        }

        // Join the threads
        for (int i = 0; i < 3 * P; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Close the files
        ThreadPayload.ordersOut.close();
        ThreadPayload.orderProductsOut.close();
        ThreadPayload.statsOut.close();
        ThreadPayload.reportOut.close();
    }
}
