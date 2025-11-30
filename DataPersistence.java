import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataPersistence {
    private static final String ITEMS_FILE = "inventory_items.txt";
    private static final String SUPPLIERS_FILE = "suppliers.txt";

    public static void saveItems(List<InventoryItem> items, Map<String, String> suppliers) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ITEMS_FILE))) {
            for (InventoryItem item : items) {
                StringBuilder line = new StringBuilder();

                String type = (item instanceof Electronic) ? "Electronic" : "Furniture";

                line.append(type).append(",")
                        .append(item.itemID).append(",")
                        .append(item.getName()).append(",")
                        .append(item.getPrice()).append(",")
                        .append(item.stockQuantity).append(",");

                if (item instanceof Electronic) {

                    String info = item.getCategoryInfo();
                    String specificData = info.split(": ")[1];
                    line.append(specificData);
                } else if (item instanceof Furniture) {
                    String info = item.getCategoryInfo();
                    String specificData = info.split(": ")[1];
                    line.append(specificData);
                }

                writer.write(line.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving items: " + e.getMessage());
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SUPPLIERS_FILE))) {
            for (Map.Entry<String, String> entry : suppliers.entrySet()) {
                writer.write(entry.getKey() + "," + entry.getValue());
                writer.newLine();
            }
            System.out.println("Data saved successfully to text files.");
        } catch (IOException e) {
            System.err.println("Error saving suppliers: " + e.getMessage());
        }
    }

    public static List<InventoryItem> loadItems() {
        List<InventoryItem> items = new ArrayList<>();
        File file = new File(ITEMS_FILE);
        if (!file.exists()) return items;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 6) continue; 

                String type = parts[0];
                String id = parts[1];
                String name = parts[2];
                double price = Double.parseDouble(parts[3]);
                int stock = Integer.parseInt(parts[4]);
                String specific = parts[5];

                if (type.equals("Electronic")) {
                    items.add(new Electronic(id, name, price, stock, specific));
                } else if (type.equals("Furniture")) {
                    items.add(new Furniture(id, name, price, stock, specific));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading items: " + e.getMessage());
        }
        return items;
    }

    public static Map<String, String> loadSuppliers() {
        Map<String, String> suppliers = new HashMap<>();
        File file = new File(SUPPLIERS_FILE);
        if (!file.exists()) return suppliers;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    suppliers.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading suppliers: " + e.getMessage());
        }
        return suppliers;
    }
}
