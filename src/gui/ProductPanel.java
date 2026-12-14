
package gui;

import model.Product;
import service.InventoryManager;
import exception.InvalidOperationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProductPanel extends JPanel {

    private InventoryManager manager;

    private JTable productTable;
    private DefaultTableModel tableModel;

    private JTextField idField;
    private JTextField nameField;
    private JTextField descriptionField;
    private JTextField priceField;
    private JTextField stockField;
    private JTextField reorderField;
    private JTextField searchField;

    public ProductPanel(InventoryManager manager) {

        this.manager = manager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("PRODUCT MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        // Main content
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));

        // Product table
        String[] columns = {
            "Product ID", "Name", "Description",
            "Price", "Stock", "Reorder Level", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setRowHeight(25);
        productTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(productTable);

        // Search section
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchButton.addActionListener(e -> searchProducts());
        showAllButton.addActionListener(e -> refreshTable());

        searchPanel.add(new JLabel("Search Product:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(tablePanel, BorderLayout.CENTER);

        // Product form
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 8, 8));
        formPanel.setBorder(
            BorderFactory.createTitledBorder("Product Information")
        );

        idField = new JTextField();
        nameField = new JTextField();
        descriptionField = new JTextField();
        priceField = new JTextField();
        stockField = new JTextField();
        reorderField = new JTextField();

        formPanel.add(new JLabel("Product ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Product Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Description:"));
        formPanel.add(descriptionField);

        formPanel.add(new JLabel("Price:"));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Stock:"));
        formPanel.add(stockField);

        formPanel.add(new JLabel("Reorder Level:"));
        formPanel.add(reorderField);

        JButton addButton = new JButton("Add Product");
        JButton updateButton = new JButton("Update Product");

        formPanel.add(addButton);
        formPanel.add(updateButton);

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());

        // Selecting a product fills the form
        productTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = productTable.getSelectedRow();

                if (row >= 0) {

                    idField.setText(
                        tableModel.getValueAt(row, 0).toString()
                    );

                    nameField.setText(
                        tableModel.getValueAt(row, 1).toString()
                    );

                    descriptionField.setText(
                        tableModel.getValueAt(row, 2).toString()
                    );

                    priceField.setText(
                        tableModel.getValueAt(row, 3).toString()
                    );

                    stockField.setText(
                        tableModel.getValueAt(row, 4).toString()
                    );

                    reorderField.setText(
                        tableModel.getValueAt(row, 5).toString()
                    );

                    idField.setEditable(false);
                    stockField.setEditable(false);
                }
            }
        });

        contentPanel.add(formPanel, BorderLayout.SOUTH);

        add(contentPanel, BorderLayout.CENTER);

        refreshTable();
    }

    // Display products
    public void refreshTable() {

        tableModel.setRowCount(0);

        for (Product p : manager.getProducts()) {

            String status;

            if (!p.isInStock()) {
                status = "OUT OF STOCK";
            } else if (p.isLowStock()) {
                status = "LOW STOCK";
            } else {
                status = "AVAILABLE";
            }

            tableModel.addRow(new Object[] {
                p.getId(),
                p.getName(),
                p.getDescription(),
                String.format("₱%.2f", p.getPrice()),
                p.getStock(),
                p.getReorderLevel(),
                status
            });
        }
    }

    // Add product
    private void addProduct() {

        try {

            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();

            double price = Double.parseDouble(priceField.getText());
            int stock = Integer.parseInt(stockField.getText());
            int reorderLevel = Integer.parseInt(reorderField.getText());

            Product product = new Product(
                id, name, description, price, stock, reorderLevel
            );

            manager.addProduct(product);

            JOptionPane.showMessageDialog(
                this, "Product added successfully!"
            );

            refreshTable();
            clearFields();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this, "Enter valid numbers for price, stock, and reorder level."
            );

        } catch (InvalidOperationException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this, e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Update product
    private void updateProduct() {

        try {

            String id = idField.getText().trim();

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Select a product first."
                );
                return;
            }

            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();

            double price = Double.parseDouble(priceField.getText());
            int reorderLevel = Integer.parseInt(reorderField.getText());

            manager.updateProduct(
                id, name, description, price, reorderLevel
            );

            JOptionPane.showMessageDialog(
                this, "Product updated successfully!"
            );

            refreshTable();
            clearFields();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this, "Enter valid numbers for price and reorder level."
            );

        } catch (InvalidOperationException e) {

            JOptionPane.showMessageDialog(
                this, e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Search product
    private void searchProducts() {

        String keyword = searchField.getText().trim();

        tableModel.setRowCount(0);

        for (Product p : manager.searchProducts(keyword)) {

            String status;

            if (!p.isInStock()) {
                status = "OUT OF STOCK";
            } else if (p.isLowStock()) {
                status = "LOW STOCK";
            } else {
                status = "AVAILABLE";
            }

            tableModel.addRow(new Object[] {
                p.getId(),
                p.getName(),
                p.getDescription(),
                String.format("₱%.2f", p.getPrice()),
                p.getStock(),
                p.getReorderLevel(),
                status
            });
        }
    }

    // Clear form
    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        descriptionField.setText("");
        priceField.setText("");
        stockField.setText("");
        reorderField.setText("");

        idField.setEditable(true);
        stockField.setEditable(true);

        productTable.clearSelection();
    }
}
