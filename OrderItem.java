// What is found in OrderItem
public class OrderItem {
    public static enum Tier {
        EXPRESS,
        STANDARD,
        ECONOMY;
    };

    private String id_command;
    private int count;
    private Tier tier;

    public OrderItem(String line) {
        String[] parts = line.split(",");
        id_command = parts[0];
        count = Integer.parseInt(parts[1]);
        tier = Tier.valueOf(parts[2].trim());
    }

    public boolean isValid() {
        return count > 0;
    }

    public String getIdCommand() {
        return id_command;
    }

    public int getCount() {
        return count;
    }

    public Tier getTier() {
        return tier;
    }
}
