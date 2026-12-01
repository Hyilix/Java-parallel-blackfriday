import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;

public class LoadingRamp {
    private List<PackageTask> items;
    private int ramp_size = 20;
    private int batch_size = 10;

    private boolean wave_ending = false;
    private boolean closed = false;

    public LoadingRamp() {
        items = new ArrayList<>();
    }

    // Can only have 20 packets on cargo, wait if it's full
    public synchronized void put(PackageTask value) {
        while (items.size() >= ramp_size) {
            try {
                wait();
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }
        items.add(value);
        notifyAll();
    }

    // Take a batch of 10, or smaller if it's the last batch
    public synchronized List<PackageTask> getBatch() {
        // Can I take batch?
        while (!canTakeBatch()) {
            // Sorry, shop's closed
            if (closed) {
                return null;
            }

            try {
                wait();
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Take a batch
        int n = Math.min(batch_size, items.size());
        List<PackageTask> batch = new ArrayList<>(items.subList(0, n));
        items.subList(0, n).clear();

        // Update trip stat
        Stats.addTrip(batch.get(0).getTier());

        notifyAll();
        return batch;
    }

    // Check if can take batch
    public boolean canTakeBatch() {
        if (items.size() >= batch_size) {
            return true;
        }
        return wave_ending && !items.isEmpty();
    }

    public synchronized void endWave() {
        // Last wave
        wave_ending = true;
        // Wake everyone up, try to take the last batch
        notifyAll();
        while (!items.isEmpty()) {
            try {
                wait();
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }
        // No more items on ramp, toggle wave_ending off
        wave_ending = false;
    }

    // Everything is done here
    public synchronized void close() {
        closed = true;
        notifyAll();
    }
}
