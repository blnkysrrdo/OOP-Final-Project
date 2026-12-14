package model;

import exception.InvalidOperationException;
import java.time.LocalDate;
import java.util.List;

public class CustomerOrder {
  public static final String[] FLOW = {"SHIPPED", "IN_TRANSIT", "OUT_FOR_DELIVERY", "DELIVERED"};
  public static final double SHIPPING_FEE = 100.00;

  private final String orderNo;
  private final User customer;
  private final List<OrderLine> items;
  private final LocalDate orderDate = LocalDate.now();
  private int statusIndex = 0;

  public CustomerOrder(String orderNo, User customer, List<OrderLine> items) {
    this.orderNo = orderNo;
    this.customer = customer;
    this.items = items;
  }

  public String getOrderNo() {
    return orderNo;
  }

  public User getCustomer() {
    return customer;
  }

  public List<OrderLine> getItems() {
    return items;
  }

  public LocalDate getOrderDate() {
    return orderDate;
  }

  public String getStatus() {
    return FLOW[statusIndex];
  }

  public int getStatusIndex() {
    return statusIndex;
  }

  public double getTotal() {
    double total = 0;
    for (OrderLine c : items) total += c.getSubtotal();
    return total;
  }

  public double getShipping() {
    return SHIPPING_FEE;
  }

  public double getGrandTotal() {
    return getTotal() + getShipping();
  }

  public int getItemCount() {
    int n = 0;
    for (OrderLine c : items) n += c.getQuantity();
    return n;
  }

  public void advance() throws InvalidOperationException {
    if (statusIndex >= FLOW.length - 1) throw new InvalidOperationException("This order is already delivered.");
    statusIndex++;
  }
}

