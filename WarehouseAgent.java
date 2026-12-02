// Level 2 thread

import java.io.IOException;

public class WarehouseAgent implements Runnable {
    private ThreadPayload info;

    public WarehouseAgent(ThreadPayload p) {
        info = p;
    }

    @Override
    public void run() {
        while (true) {
            PackageTask task = ThreadPayload.buffer.get();

            // Stop here, nothing more to process
            if (task == PackageTask.POISON) {
                break;
            }

            // Print
            try {
                ThreadPayload.orderProductsOut.writeLine(task.getIdOrder() + "," + task.getIdWarehouse() + ",shipped");
            } catch(IOException e) {
                e.printStackTrace();
            }

            // Put stuff on the ramp, and mark that task as done
            ThreadPayload.ramp.put(task);
            // This thread will add the id in the shared shipped list
            ThreadPayload.shipped.get(info.getId()).add(task.getIdWarehouse());
            task.productDone();
        }
    }
}
