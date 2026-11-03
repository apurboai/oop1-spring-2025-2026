package foodmanagementsystem.gui;

import foodmanagementsystem.entity.Food;
import foodmanagementsystem.fileio.FoodFileIO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class FoodGUI extends JFrame {

    private JTextField  idField;
    private JTextField  nameField;
    private JTextField  searchField;
    private JLabel      priceLabel;

    private JComboBox<String> categoryBox;

    private JTable            table;
    private DefaultTableModel tableModel;

    private static final String[] CATEGORIES = {
        "Burger",
        "Pizza",
        "Pasta",
        "Sushi",
        "Salad",
        "Sandwich",
        "Fried Rice",
        "Noodles",
        "Soup",
        "Steak",
        "Tacos",
        "Ice Cream",
        "Cake",
        "Beverage",
        "Snacks"
    };

    private static final String[] FIXED_PRICES = {
        "250 Tk",
        "500 Tk",
        "300 Tk",
        "600 Tk",
        "150 Tk",
        "180 Tk",
        "200 Tk",
        "180 Tk",
        "120 Tk",
        "800 Tk",
        "200 Tk",
        "120 Tk",
        "350 Tk",
        "100 Tk",
        "130 Tk"
    };

    public FoodGUI() {
        setTitle("Food Management System");
        setSize(870, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search (by ID or Name)"));
        searchField = new JTextField();
        JButton searchBtn = new JButton("Search");
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchBtn,   BorderLayout.EAST);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Food Details"));

        inputPanel.add(new JLabel("ID (exactly 8 digits):"));
        idField = new JTextField();
        inputPanel.add(idField);

        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Category:"));
        categoryBox = new JComboBox<>(CATEGORIES);
        inputPanel.add(categoryBox);

        inputPanel.add(new JLabel("Price (Taka):"));
        priceLabel = new JLabel(FIXED_PRICES[0]);
        priceLabel.setFont(priceLabel.getFont().deriveFont(Font.BOLD, 14f));
        priceLabel.setForeground(new Color(0, 120, 0));
        inputPanel.add(priceLabel);

        categoryBox.addActionListener(e -> {
            int idx = categoryBox.getSelectedIndex();
            if (idx >= 0) {
                priceLabel.setText(FIXED_PRICES[idx]);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addBtn     = new JButton("Add");
        JButton updateBtn  = new JButton("Update");
        JButton deleteBtn  = new JButton("Delete");
        JButton viewAllBtn = new JButton("View All");
        JButton clearBtn   = new JButton("Clear");
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(viewAllBtn);
        buttonPanel.add(clearBtn);

        JPanel formWrapper = new JPanel(new BorderLayout(5, 5));
        formWrapper.add(inputPanel,  BorderLayout.CENTER);
        formWrapper.add(buttonPanel, BorderLayout.SOUTH);

        String[] columns = {"ID", "Name", "Category", "Price"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(22);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 250));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Food Records"));

        add(searchPanel, BorderLayout.NORTH);
        add(formWrapper, BorderLayout.CENTER);
        add(scrollPane,  BorderLayout.SOUTH);

        addBtn    .addActionListener(e -> addFood());
        updateBtn .addActionListener(e -> updateFood());
        deleteBtn .addActionListener(e -> deleteFood());
        searchBtn .addActionListener(e -> searchFood());
        viewAllBtn.addActionListener(e -> { searchField.setText(""); viewAll(); });
        clearBtn  .addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                idField  .setText(String.valueOf(tableModel.getValueAt(row, 0)));
                nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));

                String cat = String.valueOf(tableModel.getValueAt(row, 2));
                categoryBox.setSelectedItem(cat);
            }
        });

        try {
            FoodFileIO.createFileIfNotExists();
        } catch (IOException ex) {
            showError("Error creating data file: " + ex.getMessage());
        }
        viewAll();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private String getSelectedPrice() {
        int idx = categoryBox.getSelectedIndex();
        return (idx >= 0) ? FIXED_PRICES[idx] : FIXED_PRICES[0];
    }

    private boolean isValidId(String id) {
        if (id.isEmpty()) {
            showError("ID is required!");
            return false;
        }
        if (!id.matches("\\d{8}")) {
            showError("ID must be exactly 8 digits (numbers only).\nExample: 10000001");
            return false;
        }
        return true;
    }

    private boolean isValidAllFields(String id, String name) {
        if (name.isEmpty()) {
            showError("Name is required!");
            return false;
        }
        if (!isValidId(id)) return false;
        if (name.contains(",")) {
            showError("Commas are not allowed in the Name field!");
            return false;
        }
        return true;
    }

    private void addFood() {
        String id       = idField.getText().trim();
        String name     = nameField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String price    = getSelectedPrice();

        if (!isValidAllFields(id, name)) return;

        if (FoodFileIO.idExists(id)) {
            showError("Duplicate ID! A food item with ID " + id + " already exists.");
            return;
        }
        try {
            FoodFileIO.addFood(new Food(id, name, category, price));
            showInfo("Food item added successfully!");
            clearFields();
            viewAll();
        } catch (IOException ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void updateFood() {
        String id       = idField.getText().trim();
        String name     = nameField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String price    = getSelectedPrice();

        if (!isValidAllFields(id, name)) return;

        try {
            boolean updated = FoodFileIO.updateFood(new Food(id, name, category, price));
            if (updated) {
                showInfo("Food item updated successfully!");
                clearFields();
                viewAll();
            } else {
                showError("Food ID not found!");
            }
        } catch (IOException ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void deleteFood() {
        String id = idField.getText().trim();
        if (!isValidId(id)) return;

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete food item ID: " + id + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = FoodFileIO.deleteFood(id);
            if (deleted) {
                showInfo("Food item deleted successfully!");
                clearFields();
                viewAll();
            } else {
                showError("Food ID not found!");
            }
        } catch (IOException ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void searchFood() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) { showError("Enter ID or Name to search!"); return; }

        Object[][] results = FoodFileIO.searchFoods(keyword);
        tableModel.setRowCount(0);
        for (int i = 0; i < results.length; i++) tableModel.addRow(results[i]);
        if (results.length == 0) showInfo("No matching food item found.");
    }

    private void viewAll() {
        Object[][] rows = FoodFileIO.getAllFoods();
        tableModel.setRowCount(0);
        for (int i = 0; i < rows.length; i++) {
            if (rows[i][0] != null) tableModel.addRow(rows[i]);
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        categoryBox.setSelectedIndex(0);
        priceLabel.setText(FIXED_PRICES[0]);
        searchField.setText("");
        table.clearSelection();
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}