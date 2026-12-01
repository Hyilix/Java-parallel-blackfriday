public class Stats {
    // Should be just 3 tiers
    private static final int tiers = OrderItem.Tier.values().length;
    private static final int[] orders = new int[tiers];
    private static final int[] products = new int[tiers];
    private static final int[] trips = new int[tiers];

    public static synchronized void addOrder(OrderItem.Tier tier, int count) {
        orders[tier.ordinal()]++;
        products[tier.ordinal()] += count;
    }

    public static synchronized void addTrip(OrderItem.Tier tier) {
        trips[tier.ordinal()]++;
    }

    public static synchronized String toLine(OrderItem.Tier tier) {
        int i = tier.ordinal();
        return tier + "," + orders[i] + "," + products[i] + "," + trips[i];
    }
}
