package service;

import exception.InvalidOperationException;
import model.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryManager {
  //do no rename these so it is uniform
  public static final int MAX_QTY = 4;

  private final List<Product> products = new ArrayList<>();
  private final List<Supplier> suppliers = new ArrayList<>();
  private final List<PurchaseOrder> purchaseOrders = new ArrayList<>();
  private final List<CustomerOrder> customerOrders = new ArrayList<>();
  private final List<OrderLine> cart = new ArrayList<>();
  private User defaultUser;
  private int poCounter = 1, orderCounter = 1;

  public User getDefaultUser() {
    return defaultUser;
  }

  public List<Product> getProducts() {
    return products;
  }

  public List<Supplier> getSuppliers() {
    return suppliers;
  }

  public List<PurchaseOrder> getPurchaseOrders() {
    return purchaseOrders;
  }

  public List<CustomerOrder> getCustomerOrders() {
    return customerOrders;
  }

  public List<OrderLine> getCart() {
    return cart;
  }

  //Member 2: Sample Data
  public void loadSampleData() {

  }

  //Member 1: Suppliers
  public void addSupplier(Supplier supplier)
      throws InvalidOperationException {

    if (supplier == null) {
      throw new InvalidOperationException("Supplier is required.");
    }

    if (supplier.getId() == null || supplier.getId().isBlank()) {
      throw new InvalidOperationException("Supplier ID is required.");
    }

    if (supplier.getName() == null || supplier.getName().isBlank()) {
      throw new InvalidOperationException("Supplier name is required.");
    }

    if (findSupplier(supplier.getId()) != null) {
      throw new InvalidOperationException("Supplier ID already exists.");
    }

    suppliers.add(supplier);
  }

  public Supplier findSupplier(String supplierId) {

    for (Supplier supplier : suppliers) {
      if (supplier.getId().equalsIgnoreCase(supplierId)) {
        return supplier;
      }
    }

    return null;
  }

  public void updateSupplier(String supplierId, String name,
      String contact, boolean active)
      throws InvalidOperationException {

    Supplier supplier = findSupplier(supplierId);

    if (supplier == null) {
      throw new InvalidOperationException("Supplier not found.");
    }

    if (name == null || name.isBlank()) {
      throw new InvalidOperationException("Supplier name is required.");
    }

    supplier.setName(name);
    supplier.setContact(contact);
    supplier.setActive(active);
  }

  public void deleteSupplier(String supplierId)
      throws InvalidOperationException {

    Supplier supplier = findSupplier(supplierId);

    if (supplier == null) {
      throw new InvalidOperationException("Supplier not found.");
    }

    for (PurchaseOrder purchaseOrder : purchaseOrders) {
      if (purchaseOrder.getSupplier() == supplier
          && purchaseOrder.isActive()) {

        throw new InvalidOperationException(
            "Cannot delete a supplier with an active purchase order."
        );
      }
    }

    suppliers.remove(supplier);
  }

  //Member 1: purchase orders and receiving
  public PurchaseOrder createPurchaseOrder(String supplierId)
      throws InvalidOperationException {

    Supplier supplier = findSupplier(supplierId);

    if (supplier == null) {
      throw new InvalidOperationException("Supplier not found.");
    }

    if (!supplier.isActive()) {
      throw new InvalidOperationException("Supplier is inactive.");
    }

    String purchaseOrderNumber =
        String.format("PO-%04d", poCounter++);

    PurchaseOrder purchaseOrder =
        new PurchaseOrder(purchaseOrderNumber, supplier);

    purchaseOrders.add(purchaseOrder);

    return purchaseOrder;
  }

  public PurchaseOrder findPurchaseOrder(String purchaseOrderNumber) {

    for (PurchaseOrder purchaseOrder : purchaseOrders) {
      if (purchaseOrder.getPoNumber()
          .equalsIgnoreCase(purchaseOrderNumber)) {

        return purchaseOrder;
      }
    }

    return null;
  }

  public void addPurchaseOrderItem(String purchaseOrderNumber,
      Product product, int quantity, double unitPrice)
      throws InvalidOperationException {

    PurchaseOrder purchaseOrder =
        findPurchaseOrder(purchaseOrderNumber);

    if (purchaseOrder == null) {
      throw new InvalidOperationException("Purchase order not found.");
    }

    if (product == null || !products.contains(product)) {
      throw new InvalidOperationException("Product not found.");
    }

    purchaseOrder.addItem(product, quantity, unitPrice);
  }

  public void advancePurchaseOrder(String purchaseOrderNumber)
      throws InvalidOperationException {

    PurchaseOrder purchaseOrder =
        findPurchaseOrder(purchaseOrderNumber);

    if (purchaseOrder == null) {
      throw new InvalidOperationException("Purchase order not found.");
    }

    purchaseOrder.advance();
  }

  public void cancelPurchaseOrder(String purchaseOrderNumber)
      throws InvalidOperationException {

    PurchaseOrder purchaseOrder =
        findPurchaseOrder(purchaseOrderNumber);

    if (purchaseOrder == null) {
      throw new InvalidOperationException("Purchase order not found.");
    }

    purchaseOrder.cancel();
  }

  public void receiveStock(String purchaseOrderNumber,
      Product product, int quantityToReceive)
      throws InvalidOperationException {

    PurchaseOrder purchaseOrder =
        findPurchaseOrder(purchaseOrderNumber);

    if (purchaseOrder == null) {
      throw new InvalidOperationException("Purchase order not found.");
    }

    if (product == null || !products.contains(product)) {
      throw new InvalidOperationException("Product not found.");
    }

    purchaseOrder.receive(product, quantityToReceive);

    product.addStock(quantityToReceive);
  }

  //Member 2: products

  //Member 3: Customer side
  public void addToCart(Product p, int qty) throws InvalidOperationException {
    if (!p.isInStock()) {
      throw new InvalidOperationException(p.getName() + " is out of stock.");
    }

    if (qty < 1 || qty > MAX_QTY) {
      throw new InvalidOperationException("Quantity must be 1 to " + MAX_QTY + ".");
    }

    OrderLine existing = null;
    for (OrderLine c : cart) {
      if (c.getProduct() == p) {
        existing = c;
      }
    }

    int newQty = qty + (existing == null ? 0 : existing.getQuantity());
    if (newQty > MAX_QTY) {
      throw new InvalidOperationException("Maximum of " + MAX_QTY + " per item.");
    }

    if (newQty > p.getStock()) {
      throw new InvalidOperationException("Only " + p.getStock() + " left in stock.");
    }

    if (existing == null) {
      cart.add(new OrderLine(p, qty, p.getPrice()));
    } else {
      existing.addQuantity(qty);
    }
  }

  public CustomerOrder placeOrder() throws InvalidOperationException {
    if (cart.isEmpty()) {
      throw new InvalidOperationException("Your cart is empty.");
    }

    for (OrderLine c : cart) {
      if (c.getQuantity() > c.getProduct().getStock()) {
        throw new InvalidOperationException(c.getProduct().getName() + " is out of stock.");
      }
    }

    for (OrderLine c : cart) {
      c.getProduct().deductStock(c.getQuantity());
    }

    CustomerOrder order = new CustomerOrder(String.format("ORD-%04d", orderCounter++),
             defaultUser, new ArrayList<>(cart));
    customerOrders.add(order);
    cart.clear();
    return order;
  }

  public void advanceDelivery(String orderNo) throws InvalidOperationException {
    for (CustomerOrder o : customerOrders) {
      if (o.getOrderNo().equals(orderNo)) {
        o.advance();
        return;
      }
    }
    throw new InvalidOperationException("Order not found.");
  }

  //Member 2: Report
}