package gui;

import exception.InvalidOperationException;
import model.CustomerOrder;
import service.InventoryManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class OrderTrackingPanel extends JPanel {
  private final InventoryManager manager;
  private final DefaultTableModel model = new DefaultTableModel(
          new String[]{"Order No", "Items", "Total", "Status"}, 0);
  private final JTable table = new JTable(model);
  private final JLabel lblProgress = new JLabel(" ", SwingConstants.CENTER);
  private final JLabel lblCustomer = new JLabel();

  public OrderTrackingPanel(InventoryManager manager, Runnable onBack) {
    this.manager = manager;
    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

    JButton btnBack = new JButton("<  Back"), btnNext = new JButton("Next delivery status");
    btnBack.addActionListener(e -> onBack.run());
    btnNext.addActionListener(e -> advance());
    
    JPanel top = new JPanel(new BorderLayout());
    top.add(btnBack, BorderLayout.WEST);
    top.add(lblCustomer, BorderLayout.CENTER);

    JPanel bottom = new JPanel(new BorderLayout(5, 5));
    bottom.add(btnNext, BorderLayout.NORTH);
    bottom.add(lblProgress, BorderLayout.CENTER);

    add(top, BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(bottom, BorderLayout.SOUTH);

    table.getSelectionModel().addListSelectionListener(e -> showProgress());
  }

  private CustomerOrder selectedOrder() {
    int r = table.getSelectedRow();
    if (r < 0) {
      return null;
    }
    
    String no = (String) model.getValueAt(r, 0);
    for (CustomerOrder o : manager.getCustomerOrders()) {
      if (o.getOrderNo().equals(no)) {
        return o;
      }
    }
    return null;
  }
  
  private void showProgress() {
      CustomerOrder o = selectedOrder();
      if (o == null) {
        lblProgress.setText(" ");
        return;
      }
      
      StringBuilder sb = new StringBuilder("<html><center>");
      for (int i = 0; i < CustomerOrder.FLOW.length; i++) {
        sb.append(i <= o.getStatusIndex() ? "(*) " : "( ) ").append(CustomerOrder.FLOW[i]);
        if (i < CustomerOrder.FLOW.length - 1) {
          sb.append(" --- ");
        }
      }
      lblProgress.setText(sb.append("</center></html>").toString());
    }

    private void advance() {
      CustomerOrder o = selectedOrder();
      if (o == null) {
        JOptionPane.showMessageDialog(this, "Select an order first.", "Warning",
                JOptionPane.WARNING_MESSAGE);
        return;
      } 

      try {
        String no = o.getOrderNo();
        manager.advanceDelivery(no);
        JOptionPane.showMessageDialog(this, no + " is now " + o.getStatus(), "Success",
                JOptionPane.INFORMATION_MESSAGE);
        refresh();
        for (int i = 0; i < model.getRowCount(); i++) {
          if (model.getValueAt(i, 0).equals(no)) {
            table.setRowSelectionInterval(i, i);
          }
        } 
      } catch (InvalidOperationException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Warning",
                JOptionPane.WARNING_MESSAGE);
      }
  }
  
  public void refresh() {
    lblCustomer.setText(" Customer: " + manager.getDefaultUser().getName()
            + " " + manager.getDefaultUser().getPhone() + ", " + manager.getDefaultUser().getLocation());
    model.setRowCount(0);
    for (CustomerOrder o : manager.getCustomerOrders()) {
      model.addRow(new Object[]{o.getOrderNo(), o.getItemCount(),
               String.format("PHP %,.2f", o.getGrandTotal()), o.getStatus()});
    }
    lblProgress.setText(" ");
  }
}
