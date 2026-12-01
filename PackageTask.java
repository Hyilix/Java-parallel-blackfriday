// This is what is passed from lvl 1 to lvl 2
public class PackageTask {
    private OrderItem.Tier tier;
    private String id_order;
    private String id_warehouse;
    private OrderHandler order_handler;

    public static final PackageTask POISON = createGarbage();

    public PackageTask(OrderItem.Tier t, String id_o, String id_w, OrderHandler handler) {
        tier = t;
        id_order = id_o;
        id_warehouse = id_w;
        order_handler = handler;
    }

    static public PackageTask createGarbage() {
        return new PackageTask(null, null, null, null);
    }

    public OrderItem.Tier getTier() {
        return tier;
    }

    public String getIdOrder() {
        return id_order;
    }

    public String getIdWarehouse() {
        return id_warehouse;
    }

    public void productDone() {
        order_handler.productDone();
    }
}
