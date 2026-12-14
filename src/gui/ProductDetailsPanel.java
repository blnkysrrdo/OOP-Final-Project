package gui;

import exception.InvalidOperationException;
import model.Product;
import service.InventoryManager;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ProductDetailsPanel extends JPanel {
    private final InventoryManager manager;
    private final Runnable onBuyNow;
    private Product product;

    private final JLabel lblImage = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblName = new JLabel(), lblDesc = new JLabel(), lblPrice = new JLabel();
    private final JLabel lblSidePrice = new JLabel(), lblDelivery = new JLabel(),
            lblLocation = new JLabel(), lblStock = new JLabel();
    private final JComboBox<Integer> cbQty = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private final JButton btnAdd = new JButton("Add to Cart"), btnBuy = new JButton("Buy Now");

    public ProductDetailsPanel(InventoryManager manager, Runnable onBack, Runnable onBuyNow) {
        this.manager = manager;
        this.onBuyNow = onBuyNow;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JButton btnBack = new JButton("< Back");
        btnBack.addActionListener(e -> onBack.run());
        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));
        north.add(btnBack);

        lblImage.setPreferredSize(new Dimension(320, 300));
        lblImage.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblName.setFont(lblName.getFont().deriveFont(Font.BOLD, 20f));
        lblPrice.setFont(lblPrice.getFont().deriveFont(Font.BOLD, 16f));
        JPanel info = new JPanel(new GridLayout(0, 1, 5, 5));
        info.add(lblName); info.add(lblDesc); info.add(lblPrice);
        JPanel left = new JPanel(new BorderLayout(10, 10));
        left.add(lblImage, BorderLayout.CENTER);
        left.add(info, BorderLayout.SOUTH);

        JPanel side = new JPanel(new GridLayout(0, 1, 6, 6));
        side.setBorder(BorderFactory.createTitledBorder("Order details"));
        side.setPreferredSize(new Dimension(260, 300));
        JPanel qtyRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        qtyRow.add(new JLabel("Quantity (max 4):")); qtyRow.add(cbQty);
        side.add(lblSidePrice); side.add(lblDelivery); side.add(lblLocation);
        side.add(lblStock); side.add(qtyRow); side.add(btnAdd); side.add(btnBuy);

        add(north, BorderLayout.NORTH);
        add(left, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);

        btnAdd.addActionListener(e -> {
            if (addToCart()) JOptionPane.showMessageDialog(this, "Added to cart.", "Success", JOptionPane.INFORMATION_MESSAGE);
        });
        btnBuy.addActionListener(e -> { if (addToCart()) this.onBuyNow.run(); });
    }

    public void show(Product p) {
        product = p;
        lblName.setText(p.getName());
        lblDesc.setText(p.getDescription());
        lblPrice.setText(String.format("PHP %,.2f", p.getPrice()));
        lblSidePrice.setText(String.format("Price: PHP %,.2f", p.getPrice()));
        DateTimeFormatter f = DateTimeFormatter.ofPattern("MMM d");
        lblDelivery.setText("Est. delivery: " + LocalDate.now().plusDays(3).format(f)
                + " - " + LocalDate.now().plusDays(5).format(f));
        lblLocation.setText("Location: " + manager.getDefaultUser().getLocation());
        lblStock.setText("Stock: " + (p.isInStock() ? "In stock" : "Out of stock"));
        btnAdd.setEnabled(p.isInStock());
        btnBuy.setEnabled(p.isInStock());
        cbQty.setSelectedIndex(0);

        File img = new File("images/products/" + p.getId() + ".png");
        if (img.exists()) { lblImage.setIcon(new ImageIcon(img.getPath())); lblImage.setText(""); }
        else { lblImage.setIcon(null); lblImage.setText("[Product image]"); }
    }

    private boolean addToCart() {
        try {
            manager.addToCart(product, (Integer) cbQty.getSelectedItem());
            return true;
        } catch (InvalidOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Warning", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
}
