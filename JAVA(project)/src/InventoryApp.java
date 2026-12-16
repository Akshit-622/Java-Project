import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
// Main GUI window for the Inventory Management System.
// Extends JFrame (window) and implements ActionListener (button clicks).
public class InventoryApp extends JFrame implements ActionListener {

    // Text boxes and dropdown for product details
    private JTextField nameField;
    private JComboBox<String> categoryBox;
    private JTextField quantityField;
    private JTextField priceField;

    // Text box for searching
    private JTextField searchField;

    // Buttons
    private JButton addBtn, updateBtn, deleteBtn, clearBtn;
    private JButton searchBtn, showAllBtn;

    // Table and status bar label
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;

    // Saves the ID of the row clicked in the table (-1 means no row is selected)
    private int selectedId = -1;

    public InventoryApp() {
        // Basic window settings
        setTitle("Inventory Management System");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Opens window in the center of the screen
        setLayout(new BorderLayout(10, 10));

        // --- 1. TOP BANNER (NORTH) ---
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        headerPanel.setBackground(new Color(30, 78, 95));
        JLabel titleLabel = new JLabel("Store Inventory Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // --- 2. LEFT SIDEBAR FORM (WEST) ---
        JPanel leftPanel = new JPanel(new BorderLayout(8, 12));
        leftPanel.setPreferredSize(new Dimension(280, 0));
        leftPanel.setBackground(new Color(244, 247, 249));
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 10, 0, 0),// for padding or inner border 
            BorderFactory.createTitledBorder("Product Form")
        ));

        JPanel fieldsPanel = new JPanel(new GridLayout(0, 1, 4, 6));
        fieldsPanel.setBackground(new Color(244, 247, 249));
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));// for padding or inner border 

        fieldsPanel.add(new JLabel("Product Name:"));
        nameField = new JTextField();
        fieldsPanel.add(nameField);

        fieldsPanel.add(new JLabel("Category:"));
        String[] categories = {"Electronics", "Stationery", "Groceries", "Furniture", "Clothing", "Other"};
        categoryBox = new JComboBox<String>(categories);
        fieldsPanel.add(categoryBox);

        fieldsPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        fieldsPanel.add(quantityField);

        fieldsPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        fieldsPanel.add(priceField);

        // 2x2 button grid inside the left sidebar
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonPanel.setBackground(new Color(244, 247, 249));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        addBtn = new JButton("Add");
        updateBtn = new JButton("Update");
        deleteBtn = new JButton("Delete");
        clearBtn = new JButton("Clear");

        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        leftPanel.add(fieldsPanel, BorderLayout.NORTH);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        // --- 3. RIGHT WORKSPACE: SEARCH + TABLE (CENTER) ---
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Products"));
        searchPanel.add(new JLabel("Keyword:"));
        searchField = new JTextField(18);
        searchBtn = new JButton("Search");
        showAllBtn = new JButton("Show All");

        searchBtn.addActionListener(this);
        showAllBtn.addActionListener(this);

        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);

        String[] columns = {"ID", "Product Name", "Category", "Quantity", "Price"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        // When user clicks a table row, copy its values into the left form
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    nameField.setText(tableModel.getValueAt(row, 1).toString());
                    categoryBox.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                    quantityField.setText(tableModel.getValueAt(row, 3).toString());
                    priceField.setText(tableModel.getValueAt(row, 4).toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Inventory Records"));

        rightPanel.add(searchPanel, BorderLayout.NORTH);
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        // --- 4. BOTTOM STATUS BAR (SOUTH) ---
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        statusPanel.setBackground(new Color(235, 240, 244));
        statusLabel = new JLabel("Total Products Shown: 0");
        statusPanel.add(statusLabel);

        // Add all 4 sections to the main JFrame
        add(headerPanel, BorderLayout.NORTH);
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);

        // Load saved products from the database when the app opens
        loadAllProducts();
    }

    // Runs whenever any button is clicked
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) {
            addProduct();
        } else if (e.getSource() == updateBtn) {
            updateProduct();
        } else if (e.getSource() == deleteBtn) {
            deleteProduct();
        } else if (e.getSource() == clearBtn) {
            clearForm();
        } else if (e.getSource() == searchBtn) {
            searchProducts();
        } else if (e.getSource() == showAllBtn) {
            searchField.setText("");
            loadAllProducts();
        }
    }

    // Checks if the form inputs are valid and builds a Product object
    private Product getValidProductFromForm() {
        String name = nameField.getText().trim();
        String category = categoryBox.getSelectedItem().toString();
        String qtyText = quantityField.getText().trim();
        String priceText = priceField.getText().trim();

        // Check for empty fields
        if (name.isEmpty() || qtyText.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return null;
        }

        // Convert text to numbers
        int quantity;
        double price;
        try {
            quantity = Integer.parseInt(qtyText);
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number and Price must be a number.");
            return null;
        }

        // Check for negative numbers
        if (quantity < 0 || price < 0) {
            JOptionPane.showMessageDialog(this, "Quantity and Price cannot be negative.");
            return null;
        }

        return new Product(selectedId, name, category, quantity, price);
    }
    // Adding Data

    private void addProduct() {
        Product p = getValidProductFromForm();
        if (p == null) {
            return;
        }

        try {
            DatabaseHelper.addProduct(p);
            JOptionPane.showMessageDialog(this, "Product added successfully!");
            clearForm();
            loadAllProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
// Updating Data
    private void updateProduct() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Please click a row in the table first.");
            return;
        }

        Product p = getValidProductFromForm();
        if (p == null) {
            return;
        }

        try {
            DatabaseHelper.updateProduct(p);
            JOptionPane.showMessageDialog(this, "Product updated successfully!");
            clearForm();
            loadAllProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
// Deleting Data
    private void deleteProduct() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Please click a row in the table first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this product?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                DatabaseHelper.deleteProduct(selectedId);
                JOptionPane.showMessageDialog(this, "Product deleted successfully!");
                clearForm();
                loadAllProducts();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            }
        }
    }
// Search Data
    private void searchProducts() {
        String keyword = searchField.getText().trim();
        try {
            ArrayList<Product> results = DatabaseHelper.searchProducts(keyword);
            displayProductsInTable(results);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search Error: " + ex.getMessage());
        }
    }
// Retrieves the Data from Database
    private void loadAllProducts() {
        try {
            ArrayList<Product> list = DatabaseHelper.getAllProducts();
            displayProductsInTable(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading records: " + ex.getMessage());
        }
    }
// Displaying Table
    private void displayProductsInTable(ArrayList<Product> list) {
        tableModel.setRowCount(0); // Clear old rows
        for (int i = 0; i < list.size(); i++) {
            Product p = list.get(i);
            Object[] row = {p.getId(), p.getName(), p.getCategory(), p.getQuantity(), p.getPrice()};
            tableModel.addRow(row);
        }
        statusLabel.setText("Total Products Shown: " + list.size());
    }

    private void clearForm() {
        selectedId = -1;
        nameField.setText("");
        categoryBox.setSelectedIndex(0);
        quantityField.setText("");
        priceField.setText("");
        table.clearSelection();
    }

    // Program starts here
    public static void main(String[] args) {
        try {
            DatabaseHelper.createTable();
            InventoryApp app = new InventoryApp();
            app.setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                null,
                "Could not start database: " + ex.getMessage()
                + "\nMake sure sqlite-jdbc JAR is inside the lib/ folder."
            );
        }
    }
}
