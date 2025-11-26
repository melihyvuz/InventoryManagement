import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.function.Predicate;

public class InventoryGUI extends JFrame {

    private InventoryManager<Trackable> manager = new InventoryManager<>();
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, priceField, stockField, specificField, idField;
    private JComboBox<String> typeChooser;

    public InventoryGUI() {
        super("Inventory Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1000, 650);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                manager.saveData();
                System.out.println("Data saved. Closing application...");
                System.exit(0);
            }
        });

        String[] columnNames = {"ID", "Name", "Price ($)", "Stock", "Specific Info"};
        tableModel = new DefaultTableModel(columnNames, 0);
        inventoryTable = new JTable(tableModel);

        if (manager.getAllItems().isEmpty()) {
            loadInitialData();
        }

        setLayout(new BorderLayout());
        add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        add(createControlPanel(), BorderLayout.SOUTH);

        setVisible(true);
        updateTable(manager.getAllItems());

        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inventoryTable.getSelectedRow() != -1) {
                populateFieldsFromTable(inventoryTable.getSelectedRow());
            }
        });
    }

    private void loadInitialData() {
        manager.addItem(new Electronic("ELC001", "Laptop", 15000.0, 5, "2 Years"), "Tech Inc.");
        manager.addItem(new Furniture("FNT005", "Desk", 1200.0, 15, "Oak"), "Furniture Land");
        manager.addItem(new Electronic("ELC002", "Monitor", 3000.0, 2, "1 Year"), "Tech Inc.");
    }

    private void updateTable(List<InventoryItem> items) {
        tableModel.setRowCount(0);
        for (InventoryItem item : items) {
            tableModel.addRow(item.toTableRow());
        }
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1));
        JPanel inputPanel = new JPanel(new FlowLayout());

        idField = new JTextField(5);
        nameField = new JTextField(10);
        priceField = new JTextField(5);
        stockField = new JTextField(5);
        specificField = new JTextField(10);
        typeChooser = new JComboBox<>(new String[]{"Electronic", "Furniture"});

        inputPanel.add(new JLabel("ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Price:"));
        inputPanel.add(priceField);
        inputPanel.add(new JLabel("Stock:"));
        inputPanel.add(stockField);
        inputPanel.add(new JLabel("Type:"));
        inputPanel.add(typeChooser);
        inputPanel.add(new JLabel("Specific Info:"));
        inputPanel.add(specificField);

        JPanel actionPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Item");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton filterButton = new JButton("Filter Price > 5000");
        JButton showAllButton = new JButton("Show All");

        actionPanel.add(addButton);
        actionPanel.add(updateButton);
        actionPanel.add(deleteButton);
        actionPanel.add(filterButton);
        actionPanel.add(showAllButton);

        addButton.addActionListener(this::addItemAction);

        filterButton.addActionListener(e -> {
            Predicate<InventoryItem> condition = item -> item.getPrice() > 5000.0;
            List<InventoryItem> filtered = manager.filterItems(condition);
            updateTable(filtered);
        });

        showAllButton.addActionListener(e -> updateTable(manager.getAllItems()));

        updateButton.addActionListener(e -> updateItemAction());
        deleteButton.addActionListener(e -> deleteItemAction());

        panel.add(inputPanel);
        panel.add(actionPanel);
        return panel;
    }

    private void populateFieldsFromTable(int selectedRow) {
        idField.setText((String) tableModel.getValueAt(selectedRow, 0));
        nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
        priceField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 2)));
        stockField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 3)));
        specificField.setText((String) tableModel.getValueAt(selectedRow, 4));

        String idPrefix = ((String) tableModel.getValueAt(selectedRow, 0)).substring(0, 3);
        if (idPrefix.equals("ELC")) {
            typeChooser.setSelectedItem("Electronic");
        } else if (idPrefix.equals("FNT")) {
            typeChooser.setSelectedItem("Furniture");
        }
        idField.setEditable(false);
    }

    private void addItemAction(ActionEvent e) {
        try {
            String id = idField.getText();
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int stock = Integer.parseInt(stockField.getText());
            String specific = specificField.getText();
            String type = (String) typeChooser.getSelectedItem();

            if (id.isEmpty() || name.isEmpty() || specific.isEmpty()) {
                throw new IllegalArgumentException("ID, Name, and Specific Info cannot be empty.");
            }

            InventoryItem newItem;

            if (type.equals("Electronic")) {
                newItem = new Electronic(id, name, price, stock, specific);
            } else {
                newItem = new Furniture(id, name, price, stock, specific);
            }

            manager.addItem(newItem, "GUI Input");
            updateTable(manager.getAllItems());

            idField.setText("");
            nameField.setText("");
            priceField.setText("");
            stockField.setText("");
            specificField.setText("");
            idField.setEditable(true);

            JOptionPane.showMessageDialog(this, "Item added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Price and Stock fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteItemAction() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String itemID = (String) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete item with ID: " + itemID + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (manager.removeItem(itemID)) {
                JOptionPane.showMessageDialog(this, "Item deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                updateTable(manager.getAllItems());
                clearFields();
                idField.setEditable(true);
            } else {
                JOptionPane.showMessageDialog(this, "Deletion failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateItemAction() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to update from the table.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String itemID = (String) tableModel.getValueAt(selectedRow, 0);
            String newName = nameField.getText();
            double newPrice = Double.parseDouble(priceField.getText());
            int newStock = Integer.parseInt(stockField.getText());
            String newSpecific = specificField.getText();

            if (manager.updateItem(itemID, newName, newPrice, newStock, newSpecific)) {
                JOptionPane.showMessageDialog(this, "Item updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                updateTable(manager.getAllItems());
                clearFields();
                idField.setEditable(true);
            } else {
                JOptionPane.showMessageDialog(this, "Update failed (Item not found).", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Price and Stock fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred during update: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        stockField.setText("");
        specificField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InventoryGUI::new);
    }
}

