// Level 3 thread

import java.util.List;

public class CourierAgent implements Runnable {
    private ThreadPayload info;

    public CourierAgent(ThreadPayload p) {
        info = p;
    }

    @Override
    public void run() {
        List<PackageTask> batch;
        while ((batch = ThreadPayload.ramp.getBatch()) != null) {

        }
    }
}
