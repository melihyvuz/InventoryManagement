import java.io.Serializable;

public class Furniture extends InventoryItem implements Trackable, Serializable {
    private static final long serialVersionUID = 1L;
    private String material;

    public Furniture(String itemID, String name, double price, int stockQuantity, String material) {
        super(itemID, name, price, stockQuantity);
        this.material = material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    @Override
    public String getCategoryInfo() {
        return "Material: " + material;
    }

    @Override
    public boolean checkStock(int quantity) {
        return stockQuantity >= quantity;
    }

    @Override
    public String getDetails() {
        return "Furniture Product - ID: " + itemID;
    }
}

