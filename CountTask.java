import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.RecursiveTask;

public class CountTask extends RecursiveTask<Map<String, Integer>> {
    private List<List<String>> lists;
    private int high;
    private int low;

    public CountTask(List<List<String>> lists, int high, int low) {
        this.lists = lists;
        this.high = high;
        this.low = low;
    }

    @Override
    public Map<String, Integer> compute() {
        Map<String, Integer> result = new HashMap<>();
        List<CountTask> tasks = new ArrayList<>();

        // One element in list
        if (high == low + 1) {
            for (String product : lists.get(low)) {
                result.merge(product, 1, Integer::sum);
            }
            return result;
        }

        int mid = (high + low) / 2;
        CountTask right = new CountTask(lists, high, mid);
        CountTask left = new CountTask(lists, mid, low);
        tasks.add(right);
        tasks.add(left);
        right.fork();
        left.fork();

        // Merge the tasks
        for (CountTask t : tasks) {
            for (Map.Entry<String, Integer> p : t.join().entrySet()) {
                result.merge(p.getKey(), p.getValue(), Integer::sum);
            }
        }

        return result;
    }
}
