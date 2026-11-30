// What is found in order_products
public class OrderProductItem {
    private String id_command;
    private String id_product;

    public OrderProductItem(String line) {
        String[] parts = line.split(",");
        id_command = parts[0];
        id_product = parts[1].trim();
    }

    public String getIdCommand() {
        return id_command;
    }

    public String getIdProduct() {
        return id_product;
    }
}
