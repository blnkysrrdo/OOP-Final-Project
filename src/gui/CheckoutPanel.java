package gui;

import exception.InvalidOperationException;
import model.CustomerOrder;
import model.OrderLine;
import model.User;
import service.InventoryManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CheckoutPanel extends JPanel {
  private final InventoryManager manager;
  private final Runnable onOrderPlaced;
  private final DefaultTableModel model = new DefaultTableModel(
          new String[]{"Product", "Qty", "Price"}, 0);
  private final JLabel lblUser = new JLabel(), lblLocation = new JLabel(), lblArrival = new JLabel(),
          lblCount = new JLabel(), lblMerch = new JLabel(), lblShip = new JLabel(),
          lblPayTotal = new JLabel(), lblTotal = new JLabel();

  public CheckoutPanel(InventoryManager manager, Runnable onBack, Runnable onOrderPlaced) {
    this.manager = manager;
    this.onOrderPlaced = onOrderPlaced;
    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

    JButton btnBack = new JButton("< Back");
    btnBack.addActionListener(e -> onBack.run());
    JPanel who = new JPanel(new GridLayout(0, 1));
    who.add(lblUser); 
    who.add(lblLocation);
    JPanel top = new JPanel(new BorderLayout());
    top.add(btnBack, BorderLayout.WEST);
    top.add(who, BorderLayout.CENTER);

    JPanel center = new JPanel(new BorderLayout(5, 5));
    center.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
    JPanel under = new JPanel(new GridLayout(0, 1));
    under.add(lblArrival);
    under.add(lblCount);
    center.add(under, BorderLayout.SOUTH);

    JPanel pay = new JPanel(new GridLayout(0, 1, 4, 4));
    pay.setBorder(BorderFactory.createTitledBorder("Payment"));
    pay.setPreferredSize(new Dimension(280, 200));
    JRadioButton cod = new JRadioButton("Cash on Delivery (only option)", true);
    cod.setEnabled(false);
    pay.add(cod);
    pay.add(new JLabel("Payment details"));
    pay.add(lblMerch);
    pay.add(lblShip);
    pay.add(lblPayTotal);

    JButton btnClear = new JButton("Clear cart"), btnPlace = new JButton("Place Order");
    JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    bottom.add(lblTotal);
    bottom.add(btnClear);
    bottom.add(btnPlace);

    add(top, BorderLayout.NORTH);
    add(center, BorderLayout.CENTER);
    add(pay, BorderLayout.EAST);
    add(bottom, BorderLayout.SOUTH);

    btnClear.addActionListener(e -> { 
      manager.getCart().clear(); refresh(); 
    });
    btnPlace.addActionListener(e -> placeOrder());
  }

  private void placeOrder() {
    try {
      CustomerOrder order = manager.placeOrder();
      showReceipt(order);
      refresh();
      onOrderPlaced.run();
    } catch (InvalidOperationException ex) {
      JOptionPane.showMessageDialog(this, ex.getMessage(), "Warning", JOptionPane.WARNING_MESSAGE);
    }
  }

  private void showReceipt(CustomerOrder o) {
    StringBuilder sb = new StringBuilder();
    sb.append("Receipt no. ").append(o.getOrderNo()).append("\n");
    sb.append("ChuChu Gadgets\n");
    sb.append("-------------------------------------------------\n");
    sb.append(String.format("%-5s %-26s %11s%n", "QTY", "ORDER", "AMT"));
    for (OrderLine c : o.getItems()) {
      sb.append(String.format("%-5s %-26s %11.2f%n", c.getQuantity(), c.getProduct().getName(), c.getSubtotal()));
    }
    sb.append("-------------------------------------------------\n");
    sb.append(String.format("ITEM COUNT    %d%n", o.getItemCount()));
    sb.append(String.format("SUBTOTAL    %,.2f%n", o.getTotal()));
    sb.append(String.format("SHIPPING     %,.2f%n", o.getShipping()));
    sb.append(String.format("TOTAL    %,.2f   (Cash on Delivery)%n", o.getGrandTotal()));
    sb.append("-------------------------------------------------\n");
    sb.append("Thank you for choosing ChuChu Gadgets!\n");
    sb.append("We hope you had a wonderful experience!\n\n");
    sb.append("   ||| || ||||| | ||| |||| || |||\n");
    sb.append("             ").append(o.getOrderNo()).append("\n");

    JTextArea area = new JTextArea(sb.toString());
    area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
    area.setEditable(false);
    JOptionPane.showMessageDialog(this, area, "Receipt", JOptionPane.INFORMATION_MESSAGE);
  }

  public void refresh() {
    User u = manager.getDefaultUser();
    lblUser.setText("User: " + u.getName());
    lblLocation.setText("Location: " + u.getLocation());
    DateTimeFormatter f = DateTimeFormatter.ofPattern("MMM d");
    lblArrival.setText("Estimated arrival: " + LocalDate.now().plusDays(3).format(f)
            + " - " + LocalDate.now().plusDays(5).format(f));

    model.setRowCount(0);
    double merch = 0;
    int count = 0;
    for (OrderLine c : manager.getCart()) {
      model.addRow(new Object[]{c.getProduct().getName(), c.getQuantity(),
              String.format("PHP %,.2f", c.getSubtotal())
      });
      merch += c.getSubtotal();
      count += c.getQuantity();
    }

    double ship = manager.getCart().isEmpty() ? 0 : CustomerOrder.SHIPPING_FEE;
    lblCount.setText("Total (" + count + ") item(s) = " + String.format("PHP %,.2f", merch));
    lblMerch.setText(String.format("Merchandise subtotal: PHP %,.2f", merch));
    lblShip.setText(String.format("Shipping subtotal: PHP %,.2f", ship));
    lblPayTotal.setText(String.format("Total payment: PHP %,.2f", merch + ship));
    lblTotal.setText(String.format("Total PHP %,.2f  ", merch + ship));
  }
}
