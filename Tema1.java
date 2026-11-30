import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class Tema1 {
    public static void main(String[] args) throws IOException {
        // Handle parameters
        String inputFolder = args[0];
        int P = Integer.parseInt(args[1]);

        // Handle the order_products_list by making them into an object list visible to all
        List<OrderProductItem> order_products_list = new ArrayList<>();

        for (String line : InputFile.readLines(inputFolder, "order_products.txt")) {
            order_products_list.add(new OrderProductItem(line));
        }

        // Create the threads
        for (int i = 0; i < P; i++) {
        // Level 1
        // Level 2
        // Level 3
        }

        // Create output files
        OutputFile ordersOut = new OutputFile("orders_out.txt");
        OutputFile orderProductsOut = new OutputFile("order_products_out.txt");
        OutputFile statsOut = new OutputFile("stats_out.txt");
        OutputFile raportOut = new OutputFile("raport_out.txt");
    }
}
