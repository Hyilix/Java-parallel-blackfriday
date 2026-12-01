// Level 2 thread

import java.io.IOException;

public class WarehouseAgent implements Runnable {
    public static final int capacity = 20;

    private ThreadPayload info;

    public WarehouseAgent(ThreadPayload p) {
        info = p;
    }

    @Override
    public void run() {
        while (true) {
            PackageTask task = ThreadPayload.buffer.get();
            if (task == PackageTask.POISON) {
                break;
            }

            // Print
            try {
                ThreadPayload.orderProductsOut.writeLine(task.getIdOrder() + "," + task.getIdWarehouse() + ",shipped");
            } catch(IOException e) {
                e.printStackTrace();
            }

            // TODO: keep in mind the 20 order limit
            task.productDone();
        }

    }
}
