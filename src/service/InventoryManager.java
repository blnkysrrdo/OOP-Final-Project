
package service;

import exception.InvalidOperationException;
import model.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryManager {

    // Do not rename these so it is uniform
    public static final int MAX_QTY = 4;

    private final List<Product> products = new ArrayList<>();
    private final List<Supplier> suppliers = new ArrayList<>();
    private final List<PurchaseOrder> purchaseOrders = new ArrayList<>();
    private final List<CustomerOrder> customerOrders = new ArrayList<>();
    private final List<OrderLine> cart = new ArrayList<>();

    private User defaultUser;
    private int poCounter = 1, orderCounter = 1;

    // Getters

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

    // ==========================================
    // MEMBER 2: SAMPLE DATA
    // ==========================================

    public void loadSampleData() {

        // Prevent duplicate sample data
        if (!products.isEmpty() || !suppliers.isEmpty()) {
            return;
        }

        // Default customer
        defaultUser = new User(
            "Juan Dela Cruz",
            "Manila, Philippines",
            "09XX-XXX-XXXX"
        );

        // Sample suppliers
        suppliers.add(new Supplier(
            "SUP-001",
            "Pacific Mobile Distributors",
            "0917-000-0001",
            true
        ));

        suppliers.add(new Supplier(
            "SUP-002",
            "Metro Gadget Supply",
            "0917-000-0002",
            true
        ));

        // Sample products

        products.add(new Product(
            "P-001",
            "iPhone Duo",
            "Foldable iPhone, 1TB",
            159990,
            5,
            2
        ));

        products.add(new Product(
            "P-002",
            "iPhone 18 Pro",
            "iPhone 18 Pro, 1TB",
            94990,
            10,
            3
        ));

        products.add(new Product(
            "P-003",
            "iPhone Air",
            "iPhone Air, 1TB",
            84990,
            8,
            3
        ));

        products.add(new Product(
            "P-004",
            "iPhone 17",
            "iPhone 17, 1TB",
            69990,
            2,
            5
        ));

        products.add(new Product(
            "P-005",
            "iPhone 7e",
            "iPhone 7e, 1TB",
            54990,
            6,
            2
        ));

        products.add(new Product(
            "P-006",
            "iPhone 16",
            "iPhone 16, 1TB",
            62990,
            7,
            3
        ));

        products.add(new Product(
            "P-007",
            "Magic Keyboard",
            "White Magic Keyboard",
            6990,
            12,
            3
        ));

        products.add(new Product(
            "P-008",
            "Apple Pencil Pro",
            "White Apple Pencil Pro",
            8690,
            10,
            3
        ));

        products.add(new Product(
            "P-009",
            "AirPods Pro 3",
            "White AirPods Pro 3",
            16490,
            0,
            3
        ));

        products.add(new Product(
            "P-010",
            "AirPods Max 2",
            "White AirPods Max 2",
            36490,
            5,
            2
        ));
    }

    // ==========================================
    // MEMBER 1: SUPPLIERS
    // ==========================================

    public void addSupplier(Supplier supplier)
            throws InvalidOperationException {

        if (supplier == null) {
            throw new InvalidOperationException(
                "Supplier is required."
            );
        }

        if (supplier.getId() == null
                || supplier.getId().isBlank()) {
            throw new InvalidOperationException(
                "Supplier ID is required."
            );
        }

        if (supplier.getName() == null
                || supplier.getName().isBlank()) {
            throw new InvalidOperationException(
                "Supplier name is required."
            );
        }

        if (findSupplier(supplier.getId()) != null) {
            throw new InvalidOperationException(
                "Supplier ID already exists."
            );
        }

        suppliers.add(supplier);
    }

    public Supplier findSupplier(String supplierId) {

        if (supplierId == null) {
            return null;
        }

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
            throw new InvalidOperationException(
                "Supplier not found."
            );
        }

        if (name == null || name.isBlank()) {
            throw new InvalidOperationException(
                "Supplier name is required."
            );
        }

        supplier.setName(name);
        supplier.setContact(contact);
        supplier.setActive(active);
    }

    public void deleteSupplier(String supplierId)
            throws InvalidOperationException {

        Supplier supplier = findSupplier(supplierId);

        if (supplier == null) {
            throw new InvalidOperationException(
                "Supplier not found."
            );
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

    // ==========================================
    // MEMBER 1: PURCHASE ORDERS AND RECEIVING
    // ==========================================

    public PurchaseOrder createPurchaseOrder(String supplierId)
            throws InvalidOperationException {

        Supplier supplier = findSupplier(supplierId);

        if (supplier == null) {
            throw new InvalidOperationException(
                "Supplier not found."
            );
        }

        if (!supplier.isActive()) {
            throw new InvalidOperationException(
                "Supplier is inactive."
            );
        }

        String purchaseOrderNumber =
            String.format("PO-%04d", poCounter++);

        PurchaseOrder purchaseOrder =
            new PurchaseOrder(purchaseOrderNumber, supplier);

        purchaseOrders.add(purchaseOrder);

        return purchaseOrder;
    }

    public PurchaseOrder findPurchaseOrder(
            String purchaseOrderNumber) {

        if (purchaseOrderNumber == null) {
            return null;
        }

        for (PurchaseOrder purchaseOrder : purchaseOrders) {
            if (purchaseOrder.getPoNumber()
                    .equalsIgnoreCase(purchaseOrderNumber)) {

                return purchaseOrder;
            }
        }

        return null;
    }

    public void addPurchaseOrderItem(
            String purchaseOrderNumber,
            Product product,
            int quantity,
            double unitPrice)
            throws InvalidOperationException {

        PurchaseOrder purchaseOrder =
            findPurchaseOrder(purchaseOrderNumber);

        if (purchaseOrder == null) {
            throw new InvalidOperationException(
                "Purchase order not found."
            );
        }

        if (product == null || !products.contains(product)) {
            throw new InvalidOperationException(
                "Product not found."
            );
        }

        purchaseOrder.addItem(product, quantity, unitPrice);
    }

    public void advancePurchaseOrder(String purchaseOrderNumber)
            throws InvalidOperationException {

        PurchaseOrder purchaseOrder =
            findPurchaseOrder(purchaseOrderNumber);

        if (purchaseOrder == null) {
            throw new InvalidOperationException(
                "Purchase order not found."
            );
        }

        purchaseOrder.advance();
    }

    public void cancelPurchaseOrder(String purchaseOrderNumber)
            throws InvalidOperationException {

        PurchaseOrder purchaseOrder =
            findPurchaseOrder(purchaseOrderNumber);

        if (purchaseOrder == null) {
            throw new InvalidOperationException(
                "Purchase order not found."
            );
        }

        purchaseOrder.cancel();
    }

    public void receiveStock(
            String purchaseOrderNumber,
            Product product,
            int quantityToReceive)
            throws InvalidOperationException {

        PurchaseOrder purchaseOrder =
            findPurchaseOrder(purchaseOrderNumber);

        if (purchaseOrder == null) {
            throw new InvalidOperationException(
                "Purchase order not found."
            );
        }

        if (product == null || !products.contains(product)) {
            throw new InvalidOperationException(
                "Product not found."
            );
        }

        purchaseOrder.receive(product, quantityToReceive);

        product.addStock(quantityToReceive);
    }

    // ==========================================
    // MEMBER 2: PRODUCT MANAGEMENT
    // ==========================================

    // Add a new product
    public void addProduct(Product product)
            throws InvalidOperationException {

        if (product == null) {
            throw new InvalidOperationException(
                "Product is required."
            );
        }

        if (findProduct(product.getId()) != null) {
            throw new InvalidOperationException(
                "Product ID already exists."
            );
        }

        products.add(product);
    }

    // Find a product using its ID
    public Product findProduct(String productId) {

        if (productId == null) {
            return null;
        }

        for (Product product : products) {
            if (product.getId().equalsIgnoreCase(productId)) {
                return product;
            }
        }

        return null;
    }

    // Update product information
    public void updateProduct(
            String productId,
            String name,
            String description,
            double price,
            int reorderLevel)
            throws InvalidOperationException {

        Product product = findProduct(productId);

        if (product == null) {
            throw new InvalidOperationException(
                "Product not found."
            );
        }

        try {
            // Validate all new values before updating
            Product updatedProduct = new Product(
                product.getId(),
                name,
                description,
                price,
                product.getStock(),
                reorderLevel
            );

            product.setName(updatedProduct.getName());
            product.setDescription(updatedProduct.getDescription());
            product.setPrice(updatedProduct.getPrice());
            product.setReorderLevel(updatedProduct.getReorderLevel());

        } catch (IllegalArgumentException e) {
            throw new InvalidOperationException(e.getMessage());
        }
    }

    // ==========================================
    // MEMBER 3: CUSTOMER SIDE
    // ==========================================

    public void addToCart(Product p, int qty)
            throws InvalidOperationException {

        if (p == null || !products.contains(p)) {
            throw new InvalidOperationException(
                "Product not found."
            );
        }

        if (!p.isInStock()) {
            throw new InvalidOperationException(
                p.getName() + " is out of stock."
            );
        }

        if (qty < 1 || qty > MAX_QTY) {
            throw new InvalidOperationException(
                "Quantity must be 1 to " + MAX_QTY + "."
            );
        }

        OrderLine existing = null;

        for (OrderLine c : cart) {
            if (c.getProduct() == p) {
                existing = c;
                break;
            }
        }

        int newQty = qty
            + (existing == null ? 0 : existing.getQuantity());

        if (newQty > MAX_QTY) {
            throw new InvalidOperationException(
                "Maximum of " + MAX_QTY + " per item."
            );
        }

        if (newQty > p.getStock()) {
            throw new InvalidOperationException(
                "Only " + p.getStock() + " left in stock."
            );
        }

        if (existing == null) {
            cart.add(new OrderLine(p, qty, p.getPrice()));
        } else {
            existing.addQuantity(qty);
        }
    }

    public CustomerOrder placeOrder()
            throws InvalidOperationException {

        if (cart.isEmpty()) {
            throw new InvalidOperationException(
                "Your cart is empty."
            );
        }

        if (defaultUser == null) {
            throw new InvalidOperationException(
                "Default customer is not initialized."
            );
        }

        // Check stock before deducting anything
        for (OrderLine c : cart) {
            if (c.getQuantity() > c.getProduct().getStock()) {
                throw new InvalidOperationException(
                    c.getProduct().getName() + " is out of stock."
                );
            }
        }

        // Deduct stock
        for (OrderLine c : cart) {
            c.getProduct().deductStock(c.getQuantity());
        }

        CustomerOrder order = new CustomerOrder(
            String.format("ORD-%04d", orderCounter++),
            defaultUser,
            new ArrayList<>(cart)
        );

        customerOrders.add(order);
        cart.clear();

        return order;
    }

    public void advanceDelivery(String orderNo)
            throws InvalidOperationException {

        for (CustomerOrder o : customerOrders) {
            if (o.getOrderNo().equals(orderNo)) {
                o.advance();
                return;
            }
        }

        throw new InvalidOperationException(
            "Order not found."
        );
    }

    // ==========================================
    // MEMBER 2: REPORTS
    // ==========================================

    // Get all products that need restocking
    public List<Product> getLowStockProducts() {

        List<Product> lowStockProducts = new ArrayList<>();

        for (Product p : products) {
            if (p.isLowStock()) {
                lowStockProducts.add(p);
            }
        }

        return lowStockProducts;
    }

    // Get all products that are out of stock
    public List<Product> getOutOfStockProducts() {

        List<Product> outOfStockProducts = new ArrayList<>();

        for (Product p : products) {
            if (!p.isInStock()) {
                outOfStockProducts.add(p);
            }
        }

        return outOfStockProducts;
    }

    // Count all products
    public int getTotalProducts() {
        return products.size();
    }

    // Calculate total inventory value
    public double getTotalInventoryValue() {

        double total = 0;

        for (Product p : products) {
            total += p.getPrice() * p.getStock();
        }

        return total;
    }

    // Search products by ID or name
    public List<Product> searchProducts(String keyword) {

        List<Product> results = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        String search = keyword.trim().toLowerCase();

        for (Product p : products) {

            if (p.getId().toLowerCase().contains(search)
                    || p.getName().toLowerCase().contains(search)) {

                results.add(p);
            }
        }

        return results;
    }
}
