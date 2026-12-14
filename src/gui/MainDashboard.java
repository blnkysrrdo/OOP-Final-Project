
package gui;

import service.InventoryManager;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    private final InventoryManager inventoryManager;

    private ProductPanel productPanel;
    private SupplierPanel supplierPanel;
    private PurchaseOrderPanel purchaseOrderPanel;
    private ReportPanel reportPanel;
    private StorePanel storePanel;

    private JTabbedPane tabbedPane;

    public MainDashboard(InventoryManager inventoryManager) {

        this.inventoryManager = inventoryManager;

        setTitle("ChuChu Gadgets - Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create panels
        productPanel = new ProductPanel(inventoryManager);
        supplierPanel = new SupplierPanel(inventoryManager);
        purchaseOrderPanel = new PurchaseOrderPanel(inventoryManager);
        reportPanel = new ReportPanel(inventoryManager);
        storePanel = new StorePanel(inventoryManager);

        // Create tabbed navigation
        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Products", productPanel);
        tabbedPane.addTab("Suppliers", supplierPanel);
        tabbedPane.addTab("Purchase Orders", purchaseOrderPanel);
        tabbedPane.addTab("Reports", reportPanel);
        tabbedPane.addTab("Store", storePanel);

        // Header
        JLabel titleLabel = new JLabel(
            "CHUCHU GADGETS",
            SwingConstants.CENTER
        );

        titleLabel.setFont(
            new Font("Arial", Font.BOLD, 26)
        );

        JLabel subtitleLabel = new JLabel(
            "Purchase Order and Supplier Management System",
            SwingConstants.CENTER
        );

        subtitleLabel.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);

        // Main layout
        setLayout(new BorderLayout());

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        // Refresh information when switching tabs
        tabbedPane.addChangeListener(event -> refreshCurrentPanel());
    }

    private void refreshCurrentPanel() {

        int selectedTab = tabbedPane.getSelectedIndex();

        switch (selectedTab) {

            case 0:
                productPanel.refreshTable();
                break;

            case 1:
                supplierPanel.refreshTable();
                break;

            case 2:
                purchaseOrderPanel.refreshData();
                break;

            case 3:
                reportPanel.refreshReports();
                break;

            case 4:
                storePanel.refresh();
                break;
        }
    }
}
