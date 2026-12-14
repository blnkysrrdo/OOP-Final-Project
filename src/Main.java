
import javax.swing.SwingUtilities;

import service.InventoryManager;
import gui.MainDashboard;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Create the inventory manager
            InventoryManager manager = new InventoryManager();

            // Load the sample products, suppliers, and user
            manager.loadSampleData();

            // Open the main dashboard
            MainDashboard dashboard = new MainDashboard(manager);
            dashboard.setVisible(true);

        });
    }
}
