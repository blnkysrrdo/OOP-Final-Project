
package gui;

import model.Product;
import service.InventoryManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReportPanel extends JPanel {

    private InventoryManager manager;

    private JLabel totalProductsLabel;
    private JLabel inventoryValueLabel;
    private JLabel lowStockLabel;
    private JLabel outOfStockLabel;

    private JTable reportTable;
    private DefaultTableModel tableModel;

    public ReportPanel(InventoryManager manager) {

        this.manager = manager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ==============================
        // TITLE
        // ==============================

        JLabel title = new JLabel("INVENTORY REPORTS");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // ==============================
        // SUMMARY CARDS
        // ==============================

        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 10, 10));

        totalProductsLabel = new JLabel("0", SwingConstants.CENTER);
        inventoryValueLabel = new JLabel("₱0.00", SwingConstants.CENTER);
        lowStockLabel = new JLabel("0", SwingConstants.CENTER);
        outOfStockLabel = new JLabel("0", SwingConstants.CENTER);

        summaryPanel.add(createSummaryCard(
            "TOTAL PRODUCTS", totalProductsLabel
        ));

        summaryPanel.add(createSummaryCard(
            "INVENTORY VALUE", inventoryValueLabel
        ));

        summaryPanel.add(createSummaryCard(
            "LOW STOCK ITEMS", lowStockLabel
        ));

        summaryPanel.add(createSummaryCard(
            "OUT OF STOCK", outOfStockLabel
        ));

        // ==============================
        // REPORT TABLE
        // ==============================

        String[] columns = {
            "Product ID",
            "Product Name",
            "Price",
            "Stock",
            "Reorder Level",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(25);
        reportTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(reportTable);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));

        JLabel tableTitle = new JLabel("PRODUCT INVENTORY DETAILS");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 16));

        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // ==============================
        // BUTTONS
        // ==============================

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        JButton refreshButton = new JButton("Refresh Reports");
        JButton lowStockButton = new JButton("Show Low Stock");
        JButton outOfStockButton = new JButton("Show Out of Stock");
        JButton showAllButton = new JButton("Show All Products");

        refreshButton.addActionListener(e -> refreshReports());

        lowStockButton.addActionListener(e -> showLowStock());

        outOfStockButton.addActionListener(e -> showOutOfStock());

        showAllButton.addActionListener(e -> loadAllProducts());

        buttonPanel.add(lowStockButton);
        buttonPanel.add(outOfStockButton);
        buttonPanel.add(showAllButton);
        buttonPanel.add(refreshButton);

        // ==============================
        // MAIN LAYOUT
        // ==============================

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(summaryPanel, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load initial reports
        refreshReports();
    }

    // ==============================
    // SUMMARY CARD
    // ==============================

    private JPanel createSummaryCard(
            String title, JLabel valueLabel) {

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));

        JLabel titleLabel = new JLabel(
            title, SwingConstants.CENTER
        );

        titleLabel.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        valueLabel.setFont(
            new Font("Arial", Font.BOLD, 20)
        );

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // ==============================
    // REFRESH REPORTS
    // ==============================

    public void refreshReports() {

        totalProductsLabel.setText(
            String.valueOf(manager.getTotalProducts())
        );

        inventoryValueLabel.setText(
            String.format(
                "₱%,.2f",
                manager.getTotalInventoryValue()
            )
        );

        lowStockLabel.setText(
            String.valueOf(manager.getLowStockProducts().size())
        );

        outOfStockLabel.setText(
            String.valueOf(manager.getOutOfStockProducts().size())
        );

        loadAllProducts();
    }

    // ==============================
    // LOAD ALL PRODUCTS
    // ==============================

    private void loadAllProducts() {

        tableModel.setRowCount(0);

        for (Product p : manager.getProducts()) {

            tableModel.addRow(new Object[] {
                p.getId(),
                p.getName(),
                String.format("₱%,.2f", p.getPrice()),
                p.getStock(),
                p.getReorderLevel(),
                getProductStatus(p)
            });
        }
    }

    // ==============================
    // SHOW LOW STOCK PRODUCTS
    // ==============================

    private void showLowStock() {

        tableModel.setRowCount(0);

        List<Product> lowStockProducts =
            manager.getLowStockProducts();

        for (Product p : lowStockProducts) {

            tableModel.addRow(new Object[] {
                p.getId(),
                p.getName(),
                String.format("₱%,.2f", p.getPrice()),
                p.getStock(),
                p.getReorderLevel(),
                getProductStatus(p)
            });
        }

        if (lowStockProducts.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "There are no low-stock products.",
                "Inventory Report",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // ==============================
    // SHOW OUT OF STOCK PRODUCTS
    // ==============================

    private void showOutOfStock() {

        tableModel.setRowCount(0);

        List<Product> outOfStockProducts =
            manager.getOutOfStockProducts();

        for (Product p : outOfStockProducts) {

            tableModel.addRow(new Object[] {
                p.getId(),
                p.getName(),
                String.format("₱%,.2f", p.getPrice()),
                p.getStock(),
                p.getReorderLevel(),
                getProductStatus(p)
            });
        }

        if (outOfStockProducts.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "There are no out-of-stock products.",
                "Inventory Report",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // ==============================
    // PRODUCT STATUS
    // ==============================

    private String getProductStatus(Product p) {

        if (!p.isInStock()) {
            return "OUT OF STOCK";
        }

        if (p.isLowStock()) {
            return "LOW STOCK";
        }

        return "AVAILABLE";
    }
}
