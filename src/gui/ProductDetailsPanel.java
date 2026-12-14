
package gui;

import model.Product;
import service.InventoryManager;

import javax.swing.*;
import java.awt.*;

public class ProductDetailsPanel extends JPanel {

    private final InventoryManager manager;
    private final Runnable onBack;
    private final Runnable onCheckout;

    private Product selectedProduct;

    private final JLabel nameLabel = new JLabel();
    private final JLabel descriptionLabel = new JLabel();
    private final JLabel priceLabel = new JLabel();
    private final JLabel stockLabel = new JLabel();

    private final JSpinner quantitySpinner =
            new JSpinner(new SpinnerNumberModel(1, 1, 4, 1));

    public ProductDetailsPanel(
            InventoryManager manager,
            Runnable onBack,
            Runnable onCheckout) {

        this.manager = manager;
        this.onBack = onBack;
        this.onCheckout = onCheckout;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JButton backButton = new JButton("< Back to Store");
        backButton.addActionListener(e -> onBack.run());

        JPanel top = new JPanel(new BorderLayout());
        top.add(backButton, BorderLayout.WEST);

        JPanel details = new JPanel(new GridLayout(0, 1, 10, 10));

        nameLabel.setFont(new Font("Arial", Font.BOLD, 24));
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        priceLabel.setFont(new Font("Arial", Font.BOLD, 20));

        details.add(nameLabel);
        details.add(descriptionLabel);
        details.add(priceLabel);
        details.add(stockLabel);

        JPanel purchase = new JPanel(new FlowLayout(FlowLayout.LEFT));
        purchase.add(new JLabel("Quantity:"));
        purchase.add(quantitySpinner);

        JButton addButton = new JButton("Add to Cart");
        JButton checkoutButton = new JButton("Go to Checkout");

        purchase.add(addButton);
        purchase.add(checkoutButton);

        addButton.addActionListener(e -> addToCart());
        checkoutButton.addActionListener(e -> onCheckout.run());

        add(top, BorderLayout.NORTH);
        add(details, BorderLayout.CENTER);
        add(purchase, BorderLayout.SOUTH);
    }

    public void show(Product product) {
        selectedProduct = product;

        if (product == null) {
            nameLabel.setText("Product not found");
            descriptionLabel.setText("");
            priceLabel.setText("");
            stockLabel.setText("");
            return;
        }

        nameLabel.setText(product.getName());
        descriptionLabel.setText(product.getDescription());
        priceLabel.setText(String.format("PHP %,.2f", product.getPrice()));
        stockLabel.setText("Available stock: " + product.getStock());

        quantitySpinner.setValue(1);
        quantitySpinner.setEnabled(product.getStock() > 0);
    }

    private void addToCart() {
        if (selectedProduct == null) {
            return;
        }

        try {
            int quantity = (Integer) quantitySpinner.getValue();

            manager.addToCart(selectedProduct, quantity);

            JOptionPane.showMessageDialog(
                    this,
                    "Product added to cart successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            onCheckout.run();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Unable to Add Product",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
