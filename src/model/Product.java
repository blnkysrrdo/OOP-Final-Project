
package model;

import exception.InvalidOperationException;

public class Product {

    private String id;
    private String name;
    private String description;
    private double price;
    private int stock;
    private int reorderLevel;

    public Product(String id, String name, String description,
                   double price, int stock, int reorderLevel) {

        setId(id);
        setName(name);
        setDescription(description);
        setPrice(price);
        setStock(stock);
        setReorderLevel(reorderLevel);
    }

    // Getters

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    // Setters with validation

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Product ID is required.");
        }
        this.id = id.trim();
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Product name is required.");
        }
        this.name = name.trim();
    }

    public void setDescription(String description) {
        if (description == null) {
            throw new IllegalArgumentException(
                "Description is required.");
        }
        this.description = description.trim();
    }

    public void setPrice(double price) {
        if (price < 0 || Double.isNaN(price)
                || Double.isInfinite(price)) {
            throw new IllegalArgumentException(
                "Invalid product price.");
        }
        this.price = price;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException(
                "Stock cannot be negative.");
        }
        this.stock = stock;
    }

    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel < 0) {
            throw new IllegalArgumentException(
                "Reorder level cannot be negative.");
        }
        this.reorderLevel = reorderLevel;
    }

    // Stock management       
    // Stock management

    public void addStock(int quantity)
            throws InvalidOperationException {

        if (quantity <= 0) {
            throw new InvalidOperationException(
                "Quantity must be greater than zero.");
        }

        stock += quantity;
    }

    public void deductStock(int quantity)
            throws InvalidOperationException {

            throw new InvalidOperationException(
			if (quantity <= 0) {
        if (quantity <= 0) {
            throw new InvalidOperationException(
                "Quantity must be greater than zero.");
        }

        if (quantity > stock) {
            throw new InvalidOperationException(
                "Insufficient stock.");
        }

        stock -= quantity;
    }

    // Check stock status

    public boolean isInStock() {
        return stock > 0;
    }

    public boolean isLowStock() {
        return stock <= reorderLevel;
    }

    // Display product information

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
