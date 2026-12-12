package model;

import exception.InvalidOperationException;

public class OrderLine {

    private final Product product;
    private int quantity;
    private final double unitPrice;
    private int receivedQuantity;

    public OrderLine(Product product, int quantity, double unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.receivedQuantity = 0;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getReceivedQuantity() {
        return receivedQuantity;
    }

    public int getRemainingQuantity() {
        return quantity - receivedQuantity;
    }

    public double getSubtotal() {
        return quantity * unitPrice;
    }

    public void addQuantity(int additionalQuantity) throws InvalidOperationException {
        if (additionalQuantity <= 0) {
            throw new InvalidOperationException("Quantity must be positive.");
        }

        quantity += additionalQuantity;
    }

    public void receive(int quantityToReceive) throws InvalidOperationException {
        if (quantityToReceive <= 0 || quantityToReceive > getRemainingQuantity()) {
            throw new InvalidOperationException("Invalid received quantity.");
        }

        receivedQuantity += quantityToReceive;
    }

    public boolean isFullyReceived() {
        return receivedQuantity == quantity;
    }
}