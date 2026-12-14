package gui;

import model.Product;
import service.InventoryManager;
import javax.swing.*;
import java.awt.*;

public class StorePanel extends JPanel {
  private final InventoryManager manager;
  private final CardLayout cards = new CardLayout();
  private final JPanel container = new JPanel(cards);
  private final JPanel grid = new JPanel(new GridLayout(0, 5, 10, 10));
  private final ProductDetailsPanel details;
  private final CheckoutPanel checkout;
  private final OrderTrackingPanel orders;

  public StorePanel(InventoryManager manager) {
    this.manager = manager;
    setLayout(new BorderLayout());

    details = new ProductDetailsPanel(manager, this::showHome, this::showCheckout);
    checkout = new CheckoutPanel(manager, this::showHome, this::showOrders);
    orders = new OrderTrackingPanel(manager, this::showHome);

    container.add(new JScrollPane(grid), "HOME");
    container.add(details, "DETAILS");
    container.add(checkout, "CHECKOUT");
    container.add(orders, "ORDERS");

    JLabel title = new JLabel(" ChuChu Gadgets");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
    JButton btnCart = new JButton("Cart"), btnOrders = new JButton("Orders");
    btnCart.addActionListener(e -> showCheckout());
    btnOrders.addActionListener(e -> showOrders());
    JPanel buttons = new JPanel();
    buttons.add(btnCart); buttons.add(btnOrders);
    JPanel top = new JPanel(new BorderLayout());
    top.add(title, BorderLayout.WEST);
    top.add(buttons, BorderLayout.EAST);

    add(top, BorderLayout.NORTH);
    add(container, BorderLayout.CENTER);
    showHome();
  }

  private void showHome() {
    grid.removeAll();
    for (Product p : manager.getProducts()) {
      String stock = p.isInStock() ? "In stock" : "Out of stock";
      JButton card = new JButton(String.format("<html><center>%s<br>%s<br>PHP %,.2f<br>%s</center></html>",
                                              p.getName(), p.getDescription(), p.getPrice(), stock));
      card.setPreferredSize(new Dimension(150, 130));
      card.addActionListener(e -> showDetails(p));
      grid.add(card);                     
    }
    grid.revalidate();
    grid.repaint();
    cards.show(container, "HOME");
  }

  private void showDetails(Product p) {
    details.show(p);
    cards.show(container, "DETAILS");
  }

  private void showCheckout() {
    checkout.refresh();
    cards.show(container, "CHECKOUT");
  }

  private void showOrders() {
    orders.refresh();
    cards.show(container, "ORDERS");
  }
  
  public void refresh() {
    showHome();
  }
}
