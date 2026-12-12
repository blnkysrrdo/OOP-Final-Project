package gui;

import exception.InvalidOperationException;
import model.Supplier;
import service.InventoryManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SupplierPanel extends JPanel {

    private final InventoryManager inventoryManager;

    private final JTextField supplierIdField;
    private final JTextField supplierNameField;
    private final JTextField contactField;
    private final JCheckBox activeCheckBox;

    private final JTable supplierTable;
    private final DefaultTableModel tableModel;

    public SupplierPanel(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        supplierIdField = new JTextField();
        supplierNameField = new JTextField();
        contactField = new JTextField();
        activeCheckBox = new JCheckBox("Active", true);

        // Supplier input form
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        formPanel.add(new JLabel("Supplier ID:"));
        formPanel.add(supplierIdField);

        formPanel.add(new JLabel("Supplier Name:"));
        formPanel.add(supplierNameField);

        formPanel.add(new JLabel("Contact:"));
        formPanel.add(contactField);

        formPanel.add(new JLabel("Status:"));
        formPanel.add(activeCheckBox);

        // Supplier management buttons
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Top section
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("Supplier Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Supplier table
        String[] columnNames = {
            "Supplier ID",
            "Supplier Name",
            "Contact",
            "Status"
        };

        tableModel = new DefaultTableModel(columnNames, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        supplierTable = new JTable(tableModel);

        supplierTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        supplierTable.setRowHeight(25);

        add(new JScrollPane(supplierTable), BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(event -> addSupplier());
        updateButton.addActionListener(event -> updateSupplier());
        deleteButton.addActionListener(event -> deleteSupplier());
        clearButton.addActionListener(event -> clearFields());

        // Display selected supplier in the form
        supplierTable.getSelectionModel().addListSelectionListener(
            event -> {
                if (!event.getValueIsAdjusting()) {
                    displaySelectedSupplier();
                }
            }
        );

        refreshTable();
    }

    private void addSupplier() {

        String supplierId = supplierIdField.getText().trim();
        String supplierName = supplierNameField.getText().trim();
        String contact = contactField.getText().trim();
        boolean active = activeCheckBox.isSelected();

        try {
            Supplier supplier = new Supplier(
                supplierId,
                supplierName,
                contact,
                active
            );

            inventoryManager.addSupplier(supplier);

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(
                this,
                "Supplier added successfully."
            );

        } catch (InvalidOperationException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateSupplier() {

        if (supplierTable.getSelectedRow() == -1) {
            showError("Please select a supplier to update.");
            return;
        }

        String supplierId = supplierIdField.getText().trim();
        String supplierName = supplierNameField.getText().trim();
        String contact = contactField.getText().trim();
        boolean active = activeCheckBox.isSelected();

        try {
            inventoryManager.updateSupplier(
                supplierId,
                supplierName,
                contact,
                active
            );

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(
                this,
                "Supplier updated successfully."
            );

        } catch (InvalidOperationException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteSupplier() {

        if (supplierTable.getSelectedRow() == -1) {
            showError("Please select a supplier to delete.");
            return;
        }

        String supplierId = supplierIdField.getText().trim();

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this supplier?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            inventoryManager.deleteSupplier(supplierId);

            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(
                this,
                "Supplier deleted successfully."
            );

        } catch (InvalidOperationException exception) {
            showError(exception.getMessage());
        }
    }

    private void displaySelectedSupplier() {

        int selectedRow = supplierTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        String supplierId =
            tableModel.getValueAt(selectedRow, 0).toString();

        Supplier supplier =
            inventoryManager.findSupplier(supplierId);

        if (supplier == null) {
            return;
        }

        supplierIdField.setText(supplier.getId());
        supplierNameField.setText(supplier.getName());
        contactField.setText(supplier.getContact());
        activeCheckBox.setSelected(supplier.isActive());

        supplierIdField.setEditable(false);
    }

    private void clearFields() {

        supplierTable.clearSelection();

        supplierIdField.setText("");
        supplierNameField.setText("");
        contactField.setText("");

        activeCheckBox.setSelected(true);
        supplierIdField.setEditable(true);
    }

    public void refreshTable() {

        tableModel.setRowCount(0);

        for (Supplier supplier : inventoryManager.getSuppliers()) {

            Object[] supplierData = {
                supplier.getId(),
                supplier.getName(),
                supplier.getContact(),
                supplier.isActive() ? "Active" : "Inactive"
            };

            tableModel.addRow(supplierData);
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
