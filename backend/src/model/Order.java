package model;

import java.time.LocalDateTime;
import structures.OrderItemList;
import structures.OrderItemNode;

public class Order {
    private int orderId;
    private int tableNumber;
    private int paymentId;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private final OrderItemList items = new OrderItemList();
    private int pendingKitchenItemTasks;
    private boolean mainPreparationComplete;

    public Order(int orderId, int tableNumber, LocalDateTime createdAt, OrderStatus status) {
        this.orderId = orderId;
        this.tableNumber = tableNumber;
        this.createdAt = createdAt;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public boolean isPaid() {
        return paymentId > 0;
    }

    public void setPaymentId(int paymentId) {
        if (paymentId < 0) {
            throw new IllegalArgumentException("Ödeme numarası negatif olamaz.");
        }
        this.paymentId = paymentId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public void addPendingKitchenItemTask() {
        pendingKitchenItemTasks++;

        if (status == OrderStatus.READY) {
            status = OrderStatus.PREPARING;
        }
    }

    public void completeMainPreparation() {
        mainPreparationComplete = true;

        if (pendingKitchenItemTasks == 0 && status == OrderStatus.PREPARING) {
            status = OrderStatus.READY;
        }
    }

    public boolean isMainPreparationComplete() {
        return mainPreparationComplete;
    }

    public void setMainPreparationComplete(boolean complete) {
        mainPreparationComplete = complete;
    }

    public void completePendingKitchenItemTask() {
        if (pendingKitchenItemTasks > 0) {
            pendingKitchenItemTasks--;
        }

        if (pendingKitchenItemTasks == 0 && mainPreparationComplete && status == OrderStatus.PREPARING) {
            status = OrderStatus.READY;
        }
    }

    public boolean hasPendingKitchenItemTasks() {
        return pendingKitchenItemTasks > 0;
    }

    public boolean addItem(OrderItem item) {
        return items.addItem(item);
    }

    public boolean hasItems() {
        return !items.isEmpty();
    }

    public OrderItemNode getItemsHead() {
        return items.getHead();
    }

    public OrderItem findItemByProductId(int productId) {
        return items.findItemByProductId(productId);
    }

    public boolean removeItemByProductId(int productId) {
        return items.removeItemByProductId(productId);
    }

    public void printItems() {
        items.printItems();
    }

    public double calculateTotal() {
        return items.calculateTotal();
    }

    public String getItemsText() {
        return items.getItemsText();
    }

    @Override
    public String toString() {
        return "Order{" + "orderId=" + orderId + ", tableNumber=" + tableNumber + ", createdAt=" + createdAt + ", status=" + status +  '}';
    }
}



