import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.stream.Collectors;
import java.io.IOException;
import java.util.ArrayList;

// Level 1 thread
public class OrderAgent implements Runnable {
    private ThreadPayload info;

    List<OrderItem> items;

    public OrderAgent(ThreadPayload p) {
        info = p;
        items = new ArrayList<>();
    }

    @Override
    public void run() {
        // Open the input file and take only what is needed
        // This is a bit redundant, since the threads with the lowest id will finish
        // reading first and get to execution quicker, since all threads must skip some lines
        // by reading them, the last reading the whole file by the end. Not a big deal,
        // since I/O optimization is optional, but still...
        try {
            List<String> lines = InputFile.readRange(ThreadPayload.inputFolder, ThreadPayload.inputFile, info.getStart(), info.getEnd());
            for (String line : lines) {
                OrderItem item = new OrderItem(line);
                if (item.isValid()) {
                    items.add(item);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Process all 3 waves
        // This should take the tiers in the expected order
        for (OrderItem.Tier tier : OrderItem.Tier.values()) {
            processWave(tier);

            // Wait for all threads to finish the current wave
            try {
                ThreadPayload.barrier.await();
            } catch (BrokenBarrierException | InterruptedException e) {
                e.printStackTrace();
            }

            // End of the wave
            // Only thread with id can trigger the end of a wave
            if (info.getId() == 0) {
                ThreadPayload.ramp.endWave();
            }

            // Hold on, wait thread with id 0 end the wave
            try {
                ThreadPayload.barrier.await();
            } catch (BrokenBarrierException | InterruptedException e) {
                e.printStackTrace();
            }
        }
        // Put poison to make a Warehouse agent stop execution
        ThreadPayload.buffer.put(PackageTask.POISON);

        if (info.getId() == 0) {
            ThreadPayload.ramp.close();
            for (OrderItem.Tier t : OrderItem.Tier.values()) {
                try {
                    ThreadPayload.statsOut.writeLine(Stats.toLine(t));
                } catch(IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void processWave(OrderItem.Tier tier) {
        List<OrderItem> waveOrders = new ArrayList<>();
        List<OrderHandler> waveHandlers = new ArrayList<>();

        // Send all tasks
        for (OrderItem order : items) {
            // Check for correct tier
            if (order.getTier() != tier) {
                continue;
            }

            OrderHandler handler = new OrderHandler(order.getCount());

            waveOrders.add(order);
            waveHandlers.add(handler);

            // Get products that have the same id as the current order processed
            // Better performance may be obtained from sorting the list first or using hashmaps
            List<OrderProductItem> products =
                ThreadPayload.order_products_list
                .stream()
                .filter(p -> p.getIdCommand().equals(order.getIdCommand()))
                .collect(Collectors.toList());

            for (OrderProductItem p : products) {
                PackageTask task = new PackageTask(tier, p.getIdCommand(), p.getIdProduct(), handler);
                ThreadPayload.buffer.put(task);
            }
        }

        // Wait for each order and write when all its products are shipped
        for (int i = 0; i < waveHandlers.size(); i++) {
            waveHandlers.get(i).awaitAll();
            OrderItem item = waveOrders.get(i);
            try {
                ThreadPayload.ordersOut.writeLine(item.getIdCommand() + "," + item.getCount() + ",shipped");
                Stats.addOrder(tier, item.getCount());
            } catch(IOException e) {
                e.printStackTrace();
            }
        }
    }
}
