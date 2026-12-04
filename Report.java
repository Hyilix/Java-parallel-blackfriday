import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public class Report {
    public static void write() {
        // Let fjp count into report
        ForkJoinPool fjp = new ForkJoinPool(
            ThreadPayload.P,
            ForkJoinPool.defaultForkJoinWorkerThreadFactory,
            null,
            false,
            0,
            ThreadPayload.P,
            1,
            pool -> true,
            60, TimeUnit.SECONDS
        );
        Map<String, Integer> report = fjp.invoke(new CountTask(ThreadPayload.shipped, ThreadPayload.shipped.size(), 0));
        fjp.shutdown();
        fjp.close();

        // Sort and print the report
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(report.entrySet());
        entries.sort((a, b) -> {
            if (!a.getValue().equals(b.getValue())) {
                return b.getValue().compareTo(a.getValue());
            }
            return a.getKey().compareTo(b.getKey());
        });

        for (int i = 0; i < Math.min(5, entries.size()); i++) {
            ThreadPayload.reportOut.writeLine(entries.get(i).getKey() + "," + entries.get(i).getValue());
        }
    }
}
