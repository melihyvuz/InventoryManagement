import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class InventoryManager<T extends Trackable> {

    private List<InventoryItem> allItems = new ArrayList<>();
    private Map<String, String> supplierInfo = new HashMap<>();

    public InventoryManager() {
        loadData();
    }

    private void loadData() {
        allItems = DataPersistence.loadItems();
        supplierInfo = DataPersistence.loadSuppliers();
    }

    public void saveData() {
        DataPersistence.saveItems(allItems, supplierInfo);
    }

    public void addItem(InventoryItem item, String supplier) {
        allItems.add(item);
        supplierInfo.put(item.getName(), supplier);
        saveData();
    }

    public boolean removeItem(String itemID) {
        boolean removed = allItems.removeIf(item -> item.itemID.equals(itemID));
        if (removed) {
            saveData();
        }
        return removed;
    }

    public boolean updateItem(String itemID, String newName, double newPrice, int newStock, String newSpecific) {
        for (InventoryItem item : allItems) {
            if (item.itemID.equals(itemID)) {
                String oldName = item.name;
                item.name = newName;
                item.price = newPrice;
                item.stockQuantity = newStock;

                if (item instanceof Electronic) {
                    ((Electronic) item).setWarrantyPeriod(newSpecific);
                } else if (item instanceof Furniture) {
                    ((Furniture) item).setMaterial(newSpecific);
                }

                String supplier = supplierInfo.get(oldName);
                supplierInfo.remove(oldName);
                supplierInfo.put(newName, supplier != null ? supplier : "Unknown");

                saveData();
                return true;
            }
        }
        return false;
    }

    public List<InventoryItem> filterItems(Predicate<InventoryItem> condition) {
        return allItems.stream()
                .filter(condition)
                .collect(Collectors.toList());
    }

    public List<InventoryItem> getAllItems() {
        return allItems;
    }
}
