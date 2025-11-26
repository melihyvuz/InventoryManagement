import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataPersistence {
    private static final String ITEMS_FILE = "inventory_items.dat";
    private static final String SUPPLIERS_FILE = "suppliers.dat";

    public static void saveItems(List<InventoryItem> items, Map<String, String> suppliers) {
        try (ObjectOutputStream itemsOut = new ObjectOutputStream(new FileOutputStream(ITEMS_FILE));
             ObjectOutputStream suppliersOut = new ObjectOutputStream(new FileOutputStream(SUPPLIERS_FILE))) {

            itemsOut.writeObject(items);
            suppliersOut.writeObject(suppliers);
            System.out.println("Data saved successfully.");

        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<InventoryItem> loadItems() {
        File file = new File(ITEMS_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ITEMS_FILE))) {
            return (List<InventoryItem>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, String> loadSuppliers() {
        File file = new File(SUPPLIERS_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(SUPPLIERS_FILE))) {
            return (Map<String, String>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading supplier data: " + e.getMessage());
            return new HashMap<>();
        }
    }
}

