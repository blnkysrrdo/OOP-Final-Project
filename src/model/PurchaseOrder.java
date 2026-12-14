package model;

import exception.InvalidOperationException;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrder {

    public enum Status {
        DRAFT,
        APPROVED,
        ORDERED,
        PARTIALLY_RECEIVED,
        RECEIVED,
        CANCELLED
    }

    private final String poNumber;
    private final Supplier supplier;
    private final List<OrderLine> items;
    private Status status;

    public PurchaseOrder(String poNumber, Supplier supplier) {
        this.poNumber = poNumber;
        this.supplier = supplier;
        this.items = new ArrayList<>();
        this.status = Status.DRAFT;
    }

    public String getPoNumber() {
        return poNumber;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public List<OrderLine> getItems() {
        return new ArrayList<>(items);
    }

    public Status getStatus() {
        return status;
    }

    public double getTotal() {
        double total = 0;

        for (OrderLine item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    public boolean isActive() {
        return status != Status.RECEIVED
            && status != Status.CANCELLED;
    }

    public void addItem(Product product, int quantity, double unitPrice)
            throws InvalidOperationException {

        if (status != Status.DRAFT) {
            throw new InvalidOperationException(
                "Items can only be added to a draft purchase order."
            );
        }

        if (product == null) {
            throw new InvalidOperationException("Please select a product.");
        }

        if (quantity <= 0) {
            throw new InvalidOperationException("Quantity must be positive.");
        }

        if (!Double.isFinite(unitPrice) || unitPrice <= 0) {
            throw new InvalidOperationException("Unit price must be positive.");
        }

        for (OrderLine item : items) {
            if (item.getProduct() == product) {

                if (Double.compare(item.getUnitPrice(), unitPrice) != 0) {
                    throw new InvalidOperationException(
                        "Product already exists with a different unit price."
                    );
                }

                item.addQuantity(quantity);
                return;
            }
        }

        items.add(new OrderLine(product, quantity, unitPrice));
    }

    public void advance() throws InvalidOperationException {

        switch (status) {

            case DRAFT:
                if (items.isEmpty()) {
                    throw new InvalidOperationException(
                        "Cannot approve an empty purchase order."
                    );
                }

                status = Status.APPROVED;
                break;

            case APPROVED:
                status = Status.ORDERED;
                break;

            default:
                throw new InvalidOperationException(
                    "Purchase order cannot advance from its current status."
                );
        }
    }

    public void cancel() throws InvalidOperationException {

        if (status == Status.DRAFT
                || status == Status.APPROVED
                || status == Status.ORDERED) {

            status = Status.CANCELLED;

        } else {
            throw new InvalidOperationException(
                "This purchase order cannot be cancelled."
            );
        }
    }

    public void receive(Product product, int quantityToReceive)
            throws InvalidOperationException {

        if (status != Status.ORDERED
                && status != Status.PARTIALLY_RECEIVED) {

            throw new InvalidOperationException(
                "Purchase order is not ready for receiving."
            );
        }

        OrderLine selectedItem = null;

        for (OrderLine item : items) {
            if (item.getProduct() == product) {
                selectedItem = item;
                break;
            }
        }

        if (selectedItem == null) {
            throw new InvalidOperationException(
                "Product is not included in this purchase order."
            );
        }

        selectedItem.receive(quantityToReceive);

        boolean allItemsReceived = true;

        for (OrderLine item : items) {
            if (!item.isFullyReceived()) {
                allItemsReceived = false;
                break;
            }
        }

        if (allItemsReceived) {
            status = Status.RECEIVED;
        } else {
            status = Status.PARTIALLY_RECEIVED;
        }
    }

    @Override
    public String toString() {
        return poNumber + " - " + supplier.getName();
    }
}
