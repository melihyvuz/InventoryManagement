import java.io.Serializable;

public class Electronic extends InventoryItem implements Trackable, Serializable {
    private static final long serialVersionUID = 1L;
    private String warrantyPeriod;

    public Electronic(String itemID, String name, double price, int stockQuantity, String warrantyPeriod) {
        super(itemID, name, price, stockQuantity);
        this.warrantyPeriod = warrantyPeriod;
    }

    public void setWarrantyPeriod(String warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    @Override
    public String getCategoryInfo() {
        return "Warranty Period: " + warrantyPeriod;
    }

    @Override
    public boolean checkStock(int quantity) {
        return stockQuantity >= quantity;
    }

    @Override
    public String getDetails() {
        return "Electronic Product - ID: " + itemID;
    }
}

