import java.io.Serializable;

public abstract class InventoryItem implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String itemID;
    protected String name;
    protected double price;
    protected int stockQuantity;

    public InventoryItem(String itemID, String name, double price, int stockQuantity) {
        this.itemID = itemID;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }

    public abstract String getCategoryInfo();

    public Object[] toTableRow() {
        return new Object[]{itemID, name, price, stockQuantity, getCategoryInfo().split(": ")[1]};
    }
}

