import java.util.concurrent.ArrayBlockingQueue;

public class Buffer {
    private ArrayBlockingQueue<PackageTask> buff;

    public Buffer(int size) {
        buff = new ArrayBlockingQueue<>(size);
    }

    void put(PackageTask value) {
        try {
            buff.put(value);
        } catch(InterruptedException e) {
            e.printStackTrace();
        }
    }

    PackageTask get() {
        try {
            return buff.take();
        } catch(InterruptedException e) {
            e.printStackTrace();
            return PackageTask.createGarbage();
        }
    }
}
