package gui;

import exception.InvalidOperationException;
import model.Supplier;
import model.Product;
import model.PurchaseOrder;
import model.OrderLine;
import service.InventoryManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PurchaseOrderPanel extends JPanel {

    private final InventoryManager inventoryManager;

    private final JComboBox<Supplier> supplierComboBox;
    private final JComboBox<PurchaseOrder> purchaseOrderComboBox;
    private final JComboBox<Product> productComboBox;

    private final JTextField quantityField;
    private final JTextField unitPriceField;
    private final JTextField receivedQuantityField;

    private final JTable purchaseOrderTable;
    private final JTable itemTable;

    private final DefaultTableModel purchaseOrderTableModel;
    private final DefaultTableModel itemTableModel;

    public PurchaseOrderPanel(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        supplierComboBox = new JComboBox<>();
        purchaseOrderComboBox = new JComboBox<>();
        productComboBox = new JComboBox<>();

        quantityField = new JTextField(5);
        unitPriceField = new JTextField(8);
        receivedQuantityField = new JTextField(5);

        // Purchase order creation
        JButton createButton = new JButton("Create PO");

        JPanel createPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        createPanel.add(new JLabel("Supplier:"));
        createPanel.add(supplierComboBox);
        createPanel.add(createButton);

        // Purchase order management
        JButton addItemButton = new JButton("Add Item");
        JButton advanceButton = new JButton("Advance Status");
        JButton cancelButton = new JButton("Cancel PO");

        JPanel managePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        managePanel.add(new JLabel("Purchase Order:"));
        managePanel.add(purchaseOrderComboBox);

        managePanel.add(new JLabel("Product:"));
        managePanel.add(productComboBox);

        managePanel.add(new JLabel("Quantity:"));
        managePanel.add(quantityField);

        managePanel.add(new JLabel("Unit Price:"));
        managePanel.add(unitPriceField);

        managePanel.add(addItemButton);
        managePanel.add(advanceButton);
        managePanel.add(cancelButton);

        // Stock receiving
        JButton receiveButton = new JButton("Receive Stock");
        JButton refreshButton = new JButton("Refresh");

        JPanel receivePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        receivePanel.add(new JLabel("Received Quantity:"));
        receivePanel.add(receivedQuantityField);
        receivePanel.add(receiveButton);
        receivePanel.add(refreshButton);

        // Top section
        JLabel titleLabel = new JLabel("Purchase Order Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        JPanel controlPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        controlPanel.add(createPanel);
        controlPanel.add(managePanel);
        controlPanel.add(receivePanel);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(controlPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Purchase order table
        String[] purchaseOrderColumns = {
            "PO Number",
            "Supplier",
            "Status",
            "Total"
        };

        purchaseOrderTableModel =
            new DefaultTableModel(purchaseOrderColumns, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        purchaseOrderTable = new JTable(purchaseOrderTableModel);

        purchaseOrderTable.setRowHeight(25);
        purchaseOrderTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        // Ordered items table
        String[] itemColumns = {
            "Product",
            "Ordered Quantity",
            "Unit Price",
            "Received Quantity",
            "Remaining Quantity",
            "Subtotal"
        };

        itemTableModel = new DefaultTableModel(itemColumns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(itemTableModel);

        itemTable.setRowHeight(25);
        itemTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JPanel tablePanel = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel purchaseOrderTablePanel = new JPanel(new BorderLayout());

        purchaseOrderTablePanel.add(
            new JLabel("Purchase Orders"),
            BorderLayout.NORTH
        );

        purchaseOrderTablePanel.add(
            new JScrollPane(purchaseOrderTable),
            BorderLayout.CENTER
        );

        JPanel itemTablePanel = new JPanel(new BorderLayout());

        itemTablePanel.add(
            new JLabel("Ordered Items"),
            BorderLayout.NORTH
        );

        itemTablePanel.add(
            new JScrollPane(itemTable),
            BorderLayout.CENTER
        );

        tablePanel.add(purchaseOrderTablePanel);
        tablePanel.add(itemTablePanel);

        add(tablePanel, BorderLayout.CENTER);

        // Button actions
        createButton.addActionListener(event -> createPurchaseOrder());
        addItemButton.addActionListener(event -> addItem());
        advanceButton.addActionListener(event -> advanceStatus());
        cancelButton.addActionListener(event -> cancelPurchaseOrder());
        receiveButton.addActionListener(event -> receiveStock());
        refreshButton.addActionListener(event -> refreshData());

        // Display items belonging to the selected purchase order
        purchaseOrderComboBox.addActionListener(
            event -> refreshItemTable()
        );

        // Select purchase order from the table
        purchaseOrderTable.getSelectionModel().addListSelectionListener(
            event -> {
                if (!event.getValueIsAdjusting()) {
                    selectPurchaseOrderFromTable();
                }
            }
        );

        refreshData();
    }

    private void createPurchaseOrder() {

        Supplier supplier =
            (Supplier) supplierComboBox.getSelectedItem();

        if (supplier == null) {
            showError("Please select a supplier.");
            return;
        }

        try {
            PurchaseOrder purchaseOrder =
                inventoryManager.createPurchaseOrder(supplier.getId());

            refreshData();

            purchaseOrderComboBox.setSelectedItem(purchaseOrder);

            JOptionPane.showMessageDialog(
                this,
                "Purchase order created: " + purchaseOrder.getPoNumber()
            );

        } catch (InvalidOperationException exception) {
            showError(exception.getMessage());
        }
    }

    private void addItem() {

        PurchaseOrder purchaseOrder =
            (PurchaseOrder) purchaseOrderComboBox.getSelectedItem();

        Product product =
            (Product) productComboBox.getSelectedItem();

        if (purchaseOrder == null || product == null) {
            showError("Please select a purchase order and product.");
            return;
        }

        try {
            int quantity =
                Integer.parseInt(quantityField.getText().trim());

            double unitPrice =
                Double.parseDouble(unitPriceField.getText().trim());

            inventoryManager.addPurchaseOrderItem(
                purchaseOrder.getPoNumber(),
                product,
                quantity,
                unitPrice
            );

            refreshPurchaseOrderTable();
            refreshItemTable();

            quantityField.setText("");
            unitPriceField.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Item added successfully."
            );

        } catch (NumberFormatException exception) {
            showError("Please enter a valid quantity and unit price.");

        } catch (InvalidOperationException exception) {
            showError(exception.getMessage());
        }
    }

    private void advanceStatus() {

        PurchaseOrder purchaseOrder =
            (PurchaseOrder) purchaseOrderComboBox.getSelectedItem();

        if (purchaseOrder == null) {
            showError("Please select a purchase order.");
            return;
        }

        try {
            inventoryManager.advancePurchaseOrder(
                purchaseOrder.getPoNumber()
            );

            refreshPurchaseOrderTable();
            refreshItemTable();

            JOptionPane.showMessageDialog(
                this,
                "Purchase order status: " + purchaseOrder.getStatus()
            );

        } catch (InvalidOperationException exception) {
            showError(exception.getMessage());
        }
    }

    private void cancelPurchaseOrder() {

        PurchaseOrder purchaseOrder =
            (PurchaseOrder) purchaseOrderComboBox.getSelectedItem();

        if (purchaseOrder == null) {
            showError("Please select a purchase order.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to cancel this purchase order?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            inventoryManager.cancelPurchaseOrder(
                purchaseOrder.getPoNumber()
            );

            refreshPurchaseOrderTable();
            refreshItemTable();

            JOptionPane.showMessageDialog(
                this,
                "Purchase order cancelled successfully."
            );

        } catch (InvalidOperationException exception) {
            showError(exception.getMessage());
        }
    }

    private void receiveStock() {

        PurchaseOrder purchaseOrder =
            (PurchaseOrder) purchaseOrderComboBox.getSelectedItem();

        Product product =
            (Product) productComboBox.getSelectedItem();

        if (purchaseOrder == null || product == null) {
            showError("Please select a purchase order and product.");
            return;
        }

        try {
            int quantityToReceive = Integer.parseInt(
                receivedQuantityField.getText().trim()
            );

            inventoryManager.receiveStock(
                purchaseOrder.getPoNumber(),
                product,
                quantityToReceive
            );

            refreshPurchaseOrderTable();
            refreshItemTable();

            receivedQuantityField.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Stock received successfully."
            );

        } catch (NumberFormatException exception) {
            showError("Please enter a valid received quantity.");

        } catch (InvalidOperationException exception) {
            showError(exception.getMessage());
        }
    }

    public void refreshData() {

        Supplier selectedSupplier =
            (Supplier) supplierComboBox.getSelectedItem();

        Product selectedProduct =
            (Product) productComboBox.getSelectedItem();

        PurchaseOrder selectedPurchaseOrder =
            (PurchaseOrder) purchaseOrderComboBox.getSelectedItem();

        // Refresh active suppliers
        supplierComboBox.removeAllItems();

        for (Supplier supplier : inventoryManager.getSuppliers()) {
            if (supplier.isActive()) {
                supplierComboBox.addItem(supplier);
            }
        }

        if (selectedSupplier != null
                && selectedSupplier.isActive()
                && inventoryManager.getSuppliers().contains(selectedSupplier)) {

            supplierComboBox.setSelectedItem(selectedSupplier);
        }

        // Refresh products
        productComboBox.removeAllItems();

        for (Product product : inventoryManager.getProducts()) {
            productComboBox.addItem(product);
        }

        if (selectedProduct != null
                && inventoryManager.getProducts().contains(selectedProduct)) {

            productComboBox.setSelectedItem(selectedProduct);
        }

        // Refresh purchase orders
        purchaseOrderComboBox.removeAllItems();

        for (PurchaseOrder purchaseOrder :
                inventoryManager.getPurchaseOrders()) {

            purchaseOrderComboBox.addItem(purchaseOrder);
        }

        if (selectedPurchaseOrder != null
                && inventoryManager.getPurchaseOrders()
                    .contains(selectedPurchaseOrder)) {

            purchaseOrderComboBox.setSelectedItem(selectedPurchaseOrder);
        }

        refreshPurchaseOrderTable();
        refreshItemTable();
    }

    private void refreshPurchaseOrderTable() {

        purchaseOrderTableModel.setRowCount(0);

        for (PurchaseOrder purchaseOrder :
                inventoryManager.getPurchaseOrders()) {

            Object[] purchaseOrderData = {
                purchaseOrder.getPoNumber(),
                purchaseOrder.getSupplier().getName(),
                purchaseOrder.getStatus(),
                String.format("%.2f", purchaseOrder.getTotal())
            };

            purchaseOrderTableModel.addRow(purchaseOrderData);
        }
    }

    private void refreshItemTable() {

        itemTableModel.setRowCount(0);

        PurchaseOrder purchaseOrder =
            (PurchaseOrder) purchaseOrderComboBox.getSelectedItem();

        if (purchaseOrder == null) {
            return;
        }

        for (OrderLine orderLine : purchaseOrder.getItems()) {

            Object[] itemData = {
                orderLine.getProduct().getName(),
                orderLine.getQuantity(),
                String.format("%.2f", orderLine.getUnitPrice()),
                orderLine.getReceivedQuantity(),
                orderLine.getRemainingQuantity(),
                String.format("%.2f", orderLine.getSubtotal())
            };

            itemTableModel.addRow(itemData);
        }
    }

    private void selectPurchaseOrderFromTable() {

        int selectedRow = purchaseOrderTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        String purchaseOrderNumber =
            purchaseOrderTableModel.getValueAt(selectedRow, 0).toString();

        PurchaseOrder purchaseOrder =
            inventoryManager.findPurchaseOrder(purchaseOrderNumber);

        if (purchaseOrder != null) {
            purchaseOrderComboBox.setSelectedItem(purchaseOrder);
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
