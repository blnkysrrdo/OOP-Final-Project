# ChuChu Gadgets: Purchase Order and Supplier Management System

A Java Swing application that lets shop staff manage suppliers, products and purchase orders, with a customer store that sells from the same inventory. Received stock raises the inventory and customer orders lower it, so purchasing and selling stay connected.

## Features

**Staff**

- Add, search and update products with price, stock and reorder level
- Add, update and delete suppliers, with an Active checkbox
- Create purchase orders and move them through Draft, Approved, Ordered, Partially Received and Received
- Cancel a purchase order that has not received items
- Receive stock, including partial deliveries, with inventory updated automatically
- Inventory report with low-stock and out-of-stock lists

**Customer (default user, no login)**

- Browse all products with In stock or Out of stock labels
- View product details and order up to 4 of an item
- Add to cart or Buy Now, then check out with Cash on Delivery
- Get a receipt and track delivery: Shipped, In Transit, Out for Delivery, Delivered

## Requirements

- JDK 11 or later
- Windows Command Prompt, or any IDE that can run Java

## Project Structure

    OOP-Final-Project/
    |-- README.md
    |-- docs/screenshots/
    |-- images/products/        P-001.png to P-010.png (named by product ID)
    `-- src/
        |-- Main.java
        |-- model/       Product, Supplier, PurchaseOrder, OrderLine, CustomerOrder, User
        |-- service/     InventoryManager
        |-- exception/   InvalidOperationException
        `-- gui/         MainDashboard, ProductPanel, SupplierPanel, PurchaseOrderPanel,
                         ReportPanel, StorePanel, ProductDetailsPanel, CheckoutPanel,
                         OrderTrackingPanel

## How to Run (Command Prompt)

1. Download the repository as a ZIP, or clone it, and open Command Prompt in the project root, the folder that contains `src`, `images` and `README.md`.
2. Compile all source files:

        dir /s /b src\*.java > sources.txt
        javac -d out @sources.txt

3. Run the program from the same folder so the product images load:

        java -cp out Main

If `Main.java` starts with a `package` line, run `java -cp out <package>.Main` instead. Data is kept in memory, so restarting the program resets it to the sample data.

## How to Use

Tabs: Products, Suppliers, Purchase Orders, Reports and Store.

**Receiving stock**

1. Suppliers tab: add or choose an active supplier.
2. Purchase Orders tab: create a PO, add items while it is a Draft, then click Advance Status to Approved and Ordered.
3. Select the product, enter the received quantity and click Receive Stock.

**Buying from the store**

1. Store tab: click a product and choose a quantity (maximum 4).
2. Click Add to Cart or Buy Now, then open Cart.
3. Click Place Order. The receipt appears and stock is deducted.
4. Open Orders, select the order and click Next delivery status to advance it.

## Business Rules

- Duplicate product and supplier IDs are rejected. PO and order numbers are generated (PO-0001, ORD-0001).
- A supplier with an active PO cannot be deleted, and an inactive supplier cannot receive new POs.
- Items can only be added while a PO is a Draft.
- A received quantity must be above 0 and no more than what remains on the PO.
- A PO can be cancelled only before any item is received.
- Customers can buy at most 4 of an item and not more than the stock available.
- Shipping is a flat PHP 150.00. Cash on Delivery is the only payment method.
- Delivery status moves forward one step at a time.

## Sample Data

Two fictional suppliers (Pacific Mobile Distributors, Metro Gadget Supply), ten products, and the default customer Juan Dela Cruz. No real customer data is used.

The product information (names, descriptions, specifications and images) was taken from the official Apple website, [apple.com](https://www.apple.com), and is used for educational purposes only. Apple and its product names and images belong to Apple Inc. This project is not affiliated with or endorsed by Apple.

| ID | Product | Price (PHP) | Starting stock |
|---|---|---|---|
| P-001 | iPhone Duo (foldable) | 159,990 | 5 |
| P-002 | iPhone 18 Pro | 94,990 | 10 |
| P-003 | iPhone Air | 84,990 | 8 |
| P-004 | iPhone 17 | 69,990 | 2 |
| P-005 | iPhone 7e | 54,990 | 6 |
| P-006 | iPhone 16 | 62,990 | 7 |
| P-007 | Magic Keyboard | 6,990 | 12 |
| P-008 | Apple Pencil Pro | 8,690 | 10 |
| P-009 | AirPods Pro 3 | 16,490 | 0 |
| P-010 | AirPods Max 2 | 36,490 | 5 |

## Screenshots

| | |
|---|---|
| ![Store home](docs/screenshots/01-store-home.png) | ![Product details](docs/screenshots/02-product-details.png) |
| ![Cart and checkout](docs/screenshots/03-cart-checkout.png) | ![Receipt](docs/screenshots/04-receipt.png) |
| ![Order tracking](docs/screenshots/05-order-tracking.png) | ![Delivered order](docs/screenshots/06-delivered.png) |

## Team

| Member | Role |
|---|---|
| Blinky Sardido | Suppliers and purchase orders |
| CJ Gabriel Impas | Products and core |
| Jannah Cawaling | Customer store |

