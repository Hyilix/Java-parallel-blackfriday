public class OrderHandler {
    private int amount;

    public OrderHandler(int val) {
        amount = val;
    }

    public synchronized void productDone() {
        amount--;
        if (amount == 0) {
            notifyAll();
        }
    }

    public synchronized void awaitAll() {
        while (amount > 0) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
